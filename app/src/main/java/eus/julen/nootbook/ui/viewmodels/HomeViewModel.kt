package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.entity.Sesion
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.data.local.relation.LibroConLecturas
import eus.julen.nootbook.data.local.relation.NotaConLibro
import eus.julen.nootbook.data.repository.LecturaRepository
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaActions
import eus.julen.nootbook.data.repository.NotaRepository
import eus.julen.nootbook.data.repository.SesionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

data class LibroConLecturaItem(
    val libro: Libro,
    val lecturaActiva: Lectura?,
    val totalLecturasCompletadas: Int = 0
)

data class RachaInfo(
    val diasRacha: Int = 0,
    val leidoHoy: Boolean = false
)

class HomeViewModel(
    private val libroRepository: LibroRepository,
    private val lecturaRepository: LecturaRepository,
    private val sesionRepository: SesionRepository,
    private val notaRepository: NotaRepository,
    private val notaActions: NotaActions
) : ViewModel() {

    val todosLosLibrosConLecturas: StateFlow<List<LibroConLecturas>> = libroRepository
        .obtenerTodosConLecturas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val todosLosLibros: StateFlow<List<Libro>> = todosLosLibrosConLecturas
        .map { lista -> lista.map { it.libro } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val librosLeyendoUiState: StateFlow<List<LibroConLecturaItem>> = todosLosLibrosConLecturas
        .map { lista ->
            lista.mapNotNull { item ->
                val lecturaActiva = item.lecturas.find { it.estado == ReadingStatus.READING }
                if (lecturaActiva != null) {
                    val completadas = item.lecturas.count { it.estado == ReadingStatus.FINISHED }
                    LibroConLecturaItem(item.libro, lecturaActiva, completadas)
                } else null
            }.sortedByDescending { it.lecturaActiva?.ultimaLectura ?: it.lecturaActiva?.fechaInicio ?: it.libro.creadoEn }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val totalPendientesCount: StateFlow<Int> = todosLosLibrosConLecturas
        .map { lista ->
            lista.count { item ->
                val ultima = item.lecturas.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }
                ultima == null || ultima.estado == ReadingStatus.TO_READ
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = 0
        )

    val rachaUiState: StateFlow<RachaInfo> = sesionRepository
        .obtenerTodasLasFechas()
        .map { fechas -> calcularRacha(fechas) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RachaInfo()
        )

    val notasUiState: StateFlow<List<NotaConLibro>> = notaRepository
        .obtenerTodasConLibro()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    fun seleccionarLibroParaLeer(
        libro: Libro,
        tipoProgreso: TrackingMode = TrackingMode.PAGES
    ) {
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val ultimaLectura = lecturaRepository.obtenerUltimaLectura(libro.id)

            if (ultimaLectura != null && ultimaLectura.estado == ReadingStatus.PAUSED) {
                lecturaRepository.actualizarLectura(
                    ultimaLectura.copy(
                        estado = ReadingStatus.READING,
                        tipoProgreso = tipoProgreso,
                        ultimaLectura = ahora
                    )
                )
            } else {
                lecturaRepository.insertarLectura(
                    Lectura(
                        libroId = libro.id,
                        estado = ReadingStatus.READING,
                        tipoProgreso = tipoProgreso,
                        fechaInicio = ahora,
                        ultimaLectura = ahora
                    )
                )
            }
        }
    }

    fun pausarLibro(libro: Libro) {
        viewModelScope.launch {
            val lectura = lecturaRepository.obtenerUltimaLectura(libro.id)
            if (lectura != null && lectura.estado == ReadingStatus.READING) {
                lecturaRepository.actualizarLectura(
                    lectura.copy(estado = ReadingStatus.PAUSED)
                )
            }
        }
    }

    fun incrementarLecturas(item: NotaConLibro) {
        viewModelScope.launch {
            notaActions.incrementarLecturas(item.nota)
        }
    }

    fun restablecerLecturas(item: NotaConLibro) {
        viewModelScope.launch {
            notaActions.restablecerLecturas(item.nota)
        }
    }

    fun alternarFavorito(item: NotaConLibro) {
        viewModelScope.launch {
            notaActions.alternarFavorito(item.nota)
        }
    }

    fun borrarNota(notaId: Int) {
        viewModelScope.launch {
            notaActions.borrarNota(notaId)
        }
    }

    fun registrarSesion(
        libro: Libro,
        nuevoProgreso: Int,
        marcarTerminado: Boolean
    ) {
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val lectura = lecturaRepository.obtenerUltimaLectura(libro.id) ?: return@launch
            val esPorCapitulos = lectura.tipoProgreso == TrackingMode.CHAPTERS

            val sesion = if (esPorCapitulos) {
                Sesion(
                    lecturaId = lectura.id,
                    fecha = ahora,
                    capituloInicial = lectura.capituloActual ?: 0,
                    capituloFinal = nuevoProgreso
                )
            } else {
                Sesion(
                    lecturaId = lectura.id,
                    fecha = ahora,
                    paginaInicial = lectura.paginaActual ?: 0,
                    paginaFinal = nuevoProgreso
                )
            }
            sesionRepository.insertarSesion(sesion)

            val lecturaActualizada = if (esPorCapitulos) {
                val total = libro.totalCapitulos ?: 0
                val capituloFinal = when {
                    marcarTerminado && total > 0 -> total
                    total > 0 -> nuevoProgreso.coerceIn(0, total)
                    else -> nuevoProgreso.coerceAtLeast(0)
                }
                lectura.copy(
                    capituloActual = capituloFinal,
                    estado = if (marcarTerminado) ReadingStatus.FINISHED else ReadingStatus.READING,
                    fechaInicio = lectura.fechaInicio ?: ahora,
                    fechaFin = if (marcarTerminado) (lectura.fechaFin ?: ahora) else null,
                    ultimaLectura = ahora
                )
            } else {
                val total = libro.totalPaginas ?: 0
                val paginaFinal = when {
                    marcarTerminado && total > 0 -> total
                    total > 0 -> nuevoProgreso.coerceIn(0, total)
                    else -> nuevoProgreso.coerceAtLeast(0)
                }
                lectura.copy(
                    paginaActual = paginaFinal,
                    estado = if (marcarTerminado) ReadingStatus.FINISHED else ReadingStatus.READING,
                    fechaInicio = lectura.fechaInicio ?: ahora,
                    fechaFin = if (marcarTerminado) (lectura.fechaFin ?: ahora) else null,
                    ultimaLectura = ahora
                )
            }

            lecturaRepository.actualizarLectura(lecturaActualizada)
        }
    }

    private fun calcularRacha(fechas: List<Long>): RachaInfo {
        if (fechas.isEmpty()) return RachaInfo(diasRacha = 0, leidoHoy = false)

        val timeZone = TimeZone.getDefault()
        fun inicioDelDia(millis: Long): Long {
            val cal = Calendar.getInstance(timeZone)
            cal.timeInMillis = millis
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        val hoyInicio = inicioDelDia(System.currentTimeMillis())
        val unDiaMs = 24 * 60 * 60 * 1000L

        val diasUnicos = fechas.map { inicioDelDia(it) }.toSet()

        val leidoHoy = diasUnicos.contains(hoyInicio)
        val leidoAyer = diasUnicos.contains(hoyInicio - unDiaMs)

        if (!leidoHoy && !leidoAyer) {
            return RachaInfo(diasRacha = 0, leidoHoy = false)
        }

        var diasRacha = 0
        var diaActual = if (leidoHoy) hoyInicio else (hoyInicio - unDiaMs)

        while (diasUnicos.contains(diaActual)) {
            diasRacha++
            diaActual -= unDiaMs
        }

        return RachaInfo(diasRacha = diasRacha, leidoHoy = leidoHoy)
    }
}

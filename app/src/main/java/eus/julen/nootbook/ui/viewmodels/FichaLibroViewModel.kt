package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.data.local.relation.NotaConLibro
import eus.julen.nootbook.data.repository.LecturaRepository
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaActions
import eus.julen.nootbook.data.repository.NotaRepository
import eus.julen.nootbook.data.repository.SesionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class FichaLibroUiState(
    val libro: Libro? = null,
    val lecturas: List<Lectura> = emptyList(),
    val lecturaActiva: Lectura? = null,
    val totalLecturasCompletadas: Int = 0,
    val notas: List<NotaConLibro> = emptyList(),
    val isLoading: Boolean = true
)

class FichaLibroViewModel(
    savedStateHandle: SavedStateHandle,
    private val libroRepository: LibroRepository,
    private val lecturaRepository: LecturaRepository,
    private val sesionRepository: SesionRepository,
    private val notaRepository: NotaRepository,
    private val notaActions: NotaActions
) : ViewModel() {

    private val libroId: Int = checkNotNull(savedStateHandle["libroId"])

    val uiState: StateFlow<FichaLibroUiState> = combine(
        libroRepository.obtenerTodosConLecturas(),
        notaRepository.obtenerTodasConLibro()
    ) { todosLosLibrosConLecturas, todasLasNotas ->
        val itemLibro = todosLosLibrosConLecturas.find { it.libro.id == libroId }
        val libroActual = itemLibro?.libro
        val lecturasDelLibro = itemLibro?.lecturas ?: emptyList()

        val lecturaActiva = lecturasDelLibro.find { it.estado == ReadingStatus.READING }
            ?: lecturasDelLibro.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }

        val lecturasCompletadas = lecturasDelLibro.count { it.estado == ReadingStatus.FINISHED }
        val notasDelLibro = todasLasNotas.filter { it.libro.id == libroId }

        FichaLibroUiState(
            libro = libroActual,
            lecturas = lecturasDelLibro,
            lecturaActiva = lecturaActiva,
            totalLecturasCompletadas = lecturasCompletadas,
            notas = notasDelLibro,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FichaLibroUiState()
    )

    fun alternarFavoritoLibro() {
        val libro = uiState.value.libro ?: return
        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(favorito = !libro.favorito)
            )
        }
    }

    /**
     * Marca la lectura activa/actual como FINISHED o incrementa.
     */
    fun marcarLeidoOIncrementar() {
        val libro = uiState.value.libro ?: return
        val lecturaActiva = uiState.value.lecturaActiva
        val ahora = System.currentTimeMillis()

        viewModelScope.launch {
            if (lecturaActiva == null || lecturaActiva.estado != ReadingStatus.READING) {
                // Crear nueva lectura terminada
                val totalPags = libro.totalPaginas ?: 0
                val totalCaps = libro.totalCapitulos ?: 0
                lecturaRepository.insertarLectura(
                    Lectura(
                        libroId = libro.id,
                        estado = ReadingStatus.FINISHED,
                        tipoProgreso = TrackingMode.PAGES,
                        paginaActual = totalPags,
                        capituloActual = totalCaps,
                        fechaInicio = ahora,
                        fechaFin = ahora,
                        ultimaLectura = ahora
                    )
                )
            } else {
                // Marcar lectura activa como FINISHED
                val totalPags = libro.totalPaginas ?: lecturaActiva.paginaActual
                val totalCaps = libro.totalCapitulos ?: lecturaActiva.capituloActual
                lecturaRepository.actualizarLectura(
                    lecturaActiva.copy(
                        estado = ReadingStatus.FINISHED,
                        paginaActual = totalPags,
                        capituloActual = totalCaps,
                        fechaFin = ahora,
                        ultimaLectura = ahora
                    )
                )
            }
        }
    }

    /**
     * Inicia una nueva lectura (relectura) con progreso a 0.
     */
    fun iniciarRelectura() {
        val libro = uiState.value.libro ?: return
        val ahora = System.currentTimeMillis()

        viewModelScope.launch {
            lecturaRepository.insertarLectura(
                Lectura(
                    libroId = libro.id,
                    estado = ReadingStatus.READING,
                    tipoProgreso = TrackingMode.PAGES,
                    paginaActual = 0,
                    capituloActual = 0,
                    fechaInicio = ahora,
                    ultimaLectura = ahora
                )
            )
        }
    }

    fun actualizarValoracion(estrellas: Float?) {
        val libro = uiState.value.libro ?: return

        val valorEntero = if (estrellas == null || estrellas <= 0f) {
            null
        } else {
            (estrellas * 2f).roundToInt().coerceIn(1, 10)
        }

        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(valoracion = valorEntero)
            )
        }
    }

    fun guardarResena(nuevaResena: String) {
        val libro = uiState.value.libro ?: return

        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(resena = nuevaResena.trim().ifEmpty { null })
            )
        }
    }

    fun borrarLibro(onDeleted: () -> Unit) {
        val libro = uiState.value.libro ?: return

        viewModelScope.launch {
            libroRepository.eliminarLibro(libro)
            onDeleted()
        }
    }

    fun incrementarLecturasNota(item: NotaConLibro) {
        viewModelScope.launch {
            notaActions.incrementarLecturas(item.nota)
        }
    }

    fun restablecerLecturasNota(item: NotaConLibro) {
        viewModelScope.launch {
            notaActions.restablecerLecturas(item.nota)
        }
    }

    fun alternarFavoritoNota(item: NotaConLibro) {
        viewModelScope.launch {
            notaActions.alternarFavorito(item.nota)
        }
    }

    fun borrarNota(notaId: Int) {
        viewModelScope.launch {
            notaActions.borrarNota(notaId)
        }
    }
}

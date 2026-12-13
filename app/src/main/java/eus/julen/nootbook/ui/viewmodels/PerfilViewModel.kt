package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.entity.Sesion
import eus.julen.nootbook.data.local.relation.LibroConLecturas
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaRepository
import eus.julen.nootbook.data.repository.SesionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class MesLecturaStat(
    val mesNombre: String,
    val paginas: Int
)

data class PerfilUiState(
    val nombreUsuario: String = "Julen",
    val citaUsuario: String = "“Un hogar sin libros es como un cuerpo sin alma.” — Cicerón",
    val librosFavoritos: List<LibroConLecturas> = emptyList(),
    val totalLecturasCompletadas: Int = 0,
    val totalNotas: Int = 0,
    val rachaDias: Int = 0,
    val estadisticasMeses: List<MesLecturaStat> = emptyList()
)

class PerfilViewModel(
    private val libroRepository: LibroRepository,
    private val notaRepository: NotaRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    val uiState: StateFlow<PerfilUiState> = combine(
        libroRepository.obtenerTodosConLecturas(),
        notaRepository.obtenerTodasConLibro(),
        sesionRepository.obtenerTodas()
    ) { librosConLecturas, notas, sesiones ->

        val favoritos = librosConLecturas.filter { it.libro.favorito }
        val completadas = librosConLecturas.count { item ->
            item.lecturas.any { it.estado == ReadingStatus.FINISHED }
        }

        val statsMeses = calcularStatsMeses(sesiones)
        val racha = calcularRacha(sesiones)

        PerfilUiState(
            nombreUsuario = "Julen",
            citaUsuario = "“Un hogar sin libros es como un cuerpo sin alma.” — Cicerón",
            librosFavoritos = favoritos,
            totalLecturasCompletadas = completadas,
            totalNotas = notas.size,
            rachaDias = racha,
            estadisticasMeses = statsMeses
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PerfilUiState()
    )

    private fun calcularStatsMeses(sesiones: List<Sesion>): List<MesLecturaStat> {
        val nombresMeses = arrayOf("Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic")
        val cal = Calendar.getInstance()
        val mesActual = cal.get(Calendar.MONTH)

        val mesesMap = LinkedHashMap<Int, Int>()
        for (i in 5 downTo 0) {
            val m = (mesActual - i + 12) % 12
            mesesMap[m] = 0
        }

        sesiones.forEach { sesion ->
            cal.timeInMillis = sesion.fecha
            val m = cal.get(Calendar.MONTH)
            if (mesesMap.containsKey(m)) {
                val pags = (sesion.paginaFinal ?: 0) - (sesion.paginaInicial ?: 0)
                val pagsPositivas = if (pags > 0) pags else (sesion.duracionMinutos ?: 1)
                mesesMap[m] = (mesesMap[m] ?: 0) + pagsPositivas
            }
        }

        return mesesMap.map { (mesIndex, paginas) ->
            MesLecturaStat(
                mesNombre = nombresMeses[mesIndex],
                paginas = paginas
            )
        }
    }

    private fun calcularRacha(sesiones: List<Sesion>): Int {
        if (sesiones.isEmpty()) return 0
        val cal = Calendar.getInstance()
        val diasUnicos = sesiones.map { sesion ->
            cal.timeInMillis = sesion.fecha
            cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        }.toSet().sortedDescending()

        val calHoy = Calendar.getInstance()
        val hoyKey = calHoy.get(Calendar.YEAR) * 1000 + calHoy.get(Calendar.DAY_OF_YEAR)
        calHoy.add(Calendar.DAY_OF_YEAR, -1)
        val ayerKey = calHoy.get(Calendar.YEAR) * 1000 + calHoy.get(Calendar.DAY_OF_YEAR)

        var racha = 0
        var diaEsperado = if (diasUnicos.contains(hoyKey)) hoyKey else if (diasUnicos.contains(ayerKey)) ayerKey else return 0

        val calTemp = Calendar.getInstance()
        while (diasUnicos.contains(diaEsperado)) {
            racha++
            calTemp.set(Calendar.YEAR, diaEsperado / 1000)
            calTemp.set(Calendar.DAY_OF_YEAR, diaEsperado % 1000)
            calTemp.add(Calendar.DAY_OF_YEAR, -1)
            diaEsperado = calTemp.get(Calendar.YEAR) * 1000 + calTemp.get(Calendar.DAY_OF_YEAR)
        }

        return racha
    }
}

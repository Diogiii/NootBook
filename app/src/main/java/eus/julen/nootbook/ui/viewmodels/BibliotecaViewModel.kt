package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.relation.LibroConLecturas
import eus.julen.nootbook.data.repository.LibroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import java.util.TimeZone

import androidx.lifecycle.SavedStateHandle

data class BibliotecaUiState(
    val listaLibros: List<LibroConLecturas> = emptyList(),
    val filtrosState: FiltroBibliotecaState = FiltroBibliotecaState(),
    val mostrarBottomSheetFiltros: Boolean = false,
    val isLoading: Boolean = false
)

class BibliotecaViewModel(
    savedStateHandle: SavedStateHandle? = null,
    private val libroRepository: LibroRepository
) : ViewModel() {

    private val estadoArg: String? = savedStateHandle?.get<String>("estado")

    private val _filtrosState = MutableStateFlow(
        if (estadoArg.equals("PENDIENTE", ignoreCase = true)) {
            FiltroBibliotecaState(estadosSeleccionados = setOf(EstadoOption.PENDIENTE))
        } else {
            FiltroBibliotecaState()
        }
    )
    private val _mostrarBottomSheetFiltros = MutableStateFlow(false)

    val uiState: StateFlow<BibliotecaUiState> = combine(
        libroRepository.obtenerTodosConLecturas(),
        _filtrosState,
        _mostrarBottomSheetFiltros
    ) { librosConLecturas, filtros, mostrarFiltros ->

        val librosFiltrados = librosConLecturas.filter { item ->
            val libro = item.libro
            val lecturas = item.lecturas
            val ultimaLectura = lecturas.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }
            val lecturasCompletadas = lecturas.count { it.estado == ReadingStatus.FINISHED }

            // 1. Buscador (Título o Autor)
            val coincideBusqueda = filtros.busquedaQuery.isBlank() ||
                    libro.titulo.contains(filtros.busquedaQuery, ignoreCase = true) ||
                    (libro.autor?.contains(filtros.busquedaQuery, ignoreCase = true) == true)

            // 2. Estado (asociado a la lectura activa o última lectura)
            val coincideEstado = filtros.estadosSeleccionados.isEmpty() ||
                    filtros.estadosSeleccionados.any { opcion ->
                        val estadoTarget = when (opcion) {
                            EstadoOption.PENDIENTE -> ReadingStatus.TO_READ
                            EstadoOption.LEYENDO -> ReadingStatus.READING
                            EstadoOption.PAUSA -> ReadingStatus.PAUSED
                            EstadoOption.TERMINADO -> ReadingStatus.FINISHED
                            EstadoOption.ABANDONADO -> ReadingStatus.DROPPED
                        }
                        if (estadoTarget == ReadingStatus.FINISHED) {
                            lecturasCompletadas > 0 || ultimaLectura?.estado == ReadingStatus.FINISHED
                        } else {
                            ultimaLectura?.estado == estadoTarget
                        }
                    }

            // 3. Valoración mínima
            val coincideValoracion = filtros.valoracionSeleccionada == null ||
                    (libro.valoracion != null && (libro.valoracion / 2f) >= filtros.valoracionSeleccionada)

            // 4. Género
            val coincideGenero = filtros.generosSeleccionados.isEmpty() ||
                    (libro.genero != null && filtros.generosSeleccionados.any {
                        it.equals(libro.genero, ignoreCase = true)
                    })

            // 5. Idioma
            val coincideIdioma = filtros.idiomasSeleccionados.isEmpty() ||
                    (libro.idioma != null && filtros.idiomasSeleccionados.any {
                        it.equals(libro.idioma, ignoreCase = true)
                    })

            // 6. Año de Lectura
            val fechaLectura = ultimaLectura?.fechaFin ?: ultimaLectura?.fechaInicio ?: libro.creadoEn
            val anoLibro = obtenerAnoDesdeMillis(fechaLectura)
            val coincideAno = filtros.anosSeleccionados.isEmpty() ||
                    filtros.anosSeleccionados.contains(anoLibro)

            // 7. Solo Favoritos
            val coincideFavorito = !filtros.soloFavoritos || libro.favorito

            coincideBusqueda && coincideEstado && coincideValoracion && coincideGenero && coincideIdioma && coincideAno && coincideFavorito
        }.sortedWith { a, b ->
            val uA = a.lecturas.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }
            val uB = b.lecturas.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }

            val comparacion = when (filtros.ordenSeleccionado) {
                OrdenBibliotecaOption.TITULO -> a.libro.titulo.compareTo(b.libro.titulo, ignoreCase = true)
                OrdenBibliotecaOption.AUTOR -> (a.libro.autor ?: "").compareTo(b.libro.autor ?: "", ignoreCase = true)
                OrdenBibliotecaOption.ANADIDO -> a.libro.creadoEn.compareTo(b.libro.creadoEn)
                OrdenBibliotecaOption.FECHA_LECTURA -> (uA?.fechaFin ?: uA?.fechaInicio ?: a.libro.creadoEn)
                    .compareTo(uB?.fechaFin ?: uB?.fechaInicio ?: b.libro.creadoEn)
                OrdenBibliotecaOption.VALORACION -> (a.libro.valoracion ?: 0).compareTo(b.libro.valoracion ?: 0)
                OrdenBibliotecaOption.PAGINAS -> (a.libro.totalPaginas ?: 0).compareTo(b.libro.totalPaginas ?: 0)
            }
            if (filtros.ordenAscendente) comparacion else -comparacion
        }

        BibliotecaUiState(
            listaLibros = librosFiltrados,
            filtrosState = filtros,
            mostrarBottomSheetFiltros = mostrarFiltros,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = BibliotecaUiState(isLoading = true)
    )

    fun onBusquedaChanged(nuevaQuery: String) {
        _filtrosState.value = _filtrosState.value.copy(busquedaQuery = nuevaQuery)
    }

    fun toggleMostrarFiltros(mostrar: Boolean) {
        _mostrarBottomSheetFiltros.value = mostrar
    }

    fun aplicarFiltros(nuevosFiltros: FiltroBibliotecaState) {
        _filtrosState.value = nuevosFiltros
    }

    fun restablecerFiltros() {
        _filtrosState.value = FiltroBibliotecaState()
    }

    private fun obtenerAnoDesdeMillis(millis: Long): Int {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = millis
        return calendar.get(Calendar.YEAR)
    }
}

package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.repository.LibroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import java.util.TimeZone

data class BibliotecaUiState(
    val listaLibros: List<Libro> = emptyList(),
    val filtrosState: FiltroBibliotecaState = FiltroBibliotecaState(),
    val mostrarBottomSheetFiltros: Boolean = false,
    val isLoading: Boolean = false
)

class BibliotecaViewModel(
    private val libroRepository: LibroRepository
) : ViewModel() {

    private val _filtrosState = MutableStateFlow(FiltroBibliotecaState())
    private val _mostrarBottomSheetFiltros = MutableStateFlow(false)

    val uiState: StateFlow<BibliotecaUiState> = combine(
        libroRepository.obtenerTodos(),
        _filtrosState,
        _mostrarBottomSheetFiltros
    ) { libros, filtros, mostrarFiltros ->

        val librosFiltrados = libros.filter { libro ->
            // 1. Buscador (Título o Autor)
            val coincideBusqueda = filtros.busquedaQuery.isBlank() ||
                    libro.titulo.contains(filtros.busquedaQuery, ignoreCase = true) ||
                    (libro.autor?.contains(filtros.busquedaQuery, ignoreCase = true) == true)

            // 2. Estado (si se filtra por TERMINADO, también incluye libros en relectura)
            val coincideEstado = filtros.estadosSeleccionados.isEmpty() ||
                    filtros.estadosSeleccionados.any { opcion ->
                        val esOpcionTerminado = opcion.name.equals("TERMINADO", ignoreCase = true)
                        val coincideDirecto = opcion.state.equals(libro.estado, ignoreCase = true) ||
                                opcion.name.equals(libro.estado, ignoreCase = true)
                        coincideDirecto || (esOpcionTerminado && libro.lecturasCount > 0)
                    }

            // 3. Valoración mínima (libro.valoracion va de 0 a 10; las estrellas de 0.0 a 5.0)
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

            // 6. Año de Lectura (obtenido de fechaFin, fechaInicio o creadoEn)
            val anoLibro = obtenerAnoDesdeMillis(libro.fechaFin ?: libro.fechaInicio ?: libro.creadoEn)
            val coincideAno = filtros.anosSeleccionados.isEmpty() ||
                    filtros.anosSeleccionados.contains(anoLibro)

            // 7. Solo Favoritos
            val coincideFavorito = !filtros.soloFavoritos || libro.favorito

            coincideBusqueda && coincideEstado && coincideValoracion && coincideGenero && coincideIdioma && coincideAno && coincideFavorito
        }.sortedWith { a, b ->
            val comparacion = when (filtros.ordenSeleccionado) {
                OrdenBibliotecaOption.TITULO -> a.titulo.compareTo(b.titulo, ignoreCase = true)
                OrdenBibliotecaOption.AUTOR -> (a.autor ?: "").compareTo(b.autor ?: "", ignoreCase = true)
                OrdenBibliotecaOption.ANADIDO -> a.creadoEn.compareTo(b.creadoEn)
                OrdenBibliotecaOption.FECHA_LECTURA -> (a.fechaFin ?: a.fechaInicio ?: a.creadoEn)
                    .compareTo(b.fechaFin ?: b.fechaInicio ?: b.creadoEn)
                OrdenBibliotecaOption.VALORACION -> (a.valoracion ?: 0).compareTo(b.valoracion ?: 0)
                OrdenBibliotecaOption.PAGINAS -> (a.paginas ?: 0).compareTo(b.paginas ?: 0)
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
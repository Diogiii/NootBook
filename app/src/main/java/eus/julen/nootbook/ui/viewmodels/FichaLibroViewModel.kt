package eus.julen.nootbook.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.relation.NotaConLibro
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaActions
import eus.julen.nootbook.data.repository.NotaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class FichaLibroUiState(
    val libro: Libro? = null,
    val notas: List<NotaConLibro> = emptyList(),
    val isLoading: Boolean = true
)

class FichaLibroViewModel(
    savedStateHandle: SavedStateHandle,
    private val libroRepository: LibroRepository,
    private val notaRepository: NotaRepository,
    private val notaActions: NotaActions
) : ViewModel() {

    private val libroId: Int = checkNotNull(savedStateHandle["libroId"])

    val uiState: StateFlow<FichaLibroUiState> = combine(
        libroRepository.obtenerTodos(),
        notaRepository.obtenerTodasConLibro()
    ) { libros, todasLasNotas ->
        val libroActual = libros.find { it.id == libroId }
        val notasDelLibro = todasLasNotas.filter { it.libro.id == libroId }

        FichaLibroUiState(
            libro = libroActual,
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
     * Si el libro aún no se había terminado, lo marca como TERMINADO (1 lectura).
     * Si ya tiene lecturas previas, suma +1 al contador de lecturas.
     */
    fun marcarLeidoOIncrementar() {
        val libro = uiState.value.libro ?: return
        val ahora = System.currentTimeMillis()
        val esTerminado = libro.estado.equals("TERMINADO", ignoreCase = true)
        val lecturasActuales = maxOf(libro.lecturasCount, if (esTerminado) 1 else 0)

        viewModelScope.launch {
            if (lecturasActuales == 0) {
                val totalPags = libro.totalPaginas ?: libro.paginas ?: libro.paginaActual
                val totalCaps = libro.totalCapitulos ?: libro.capituloActual
                libroRepository.actualizarLibro(
                    libro.copy(
                        estado = "TERMINADO",
                        lecturasCount = 1,
                        paginaActual = if (totalPags > 0) totalPags else libro.paginaActual,
                        capituloActual = if (totalCaps > 0) totalCaps else libro.capituloActual,
                        fechaInicio = libro.fechaInicio ?: ahora,
                        fechaFin = libro.fechaFin ?: ahora,
                        ultimaLectura = ahora
                    )
                )
            } else {
                libroRepository.actualizarLibro(
                    libro.copy(
                        lecturasCount = lecturasActuales + 1,
                        fechaFin = ahora,
                        ultimaLectura = ahora
                    )
                )
            }
        }
    }

    /**
     * Inicia una nueva vuelta de lectura poniendo el progreso a 0
     * pero conservando el historial de lecturas completadas.
     */
    fun iniciarRelectura() {
        val libro = uiState.value.libro ?: return
        val ahora = System.currentTimeMillis()
        val esTerminado = libro.estado.equals("TERMINADO", ignoreCase = true)
        val lecturasPrevias = maxOf(libro.lecturasCount, if (esTerminado) 1 else 0)

        viewModelScope.launch {
            libroRepository.actualizarLibro(
                libro.copy(
                    estado = "LEYENDO",
                    lecturasCount = lecturasPrevias,
                    paginaActual = 0,
                    capituloActual = 0,
                    fechaInicio = ahora,
                    ultimaLectura = ahora
                )
            )
        }
    }

    /**
     * Recibe estrellas de 0.5f a 5.0f (o null para quitar valoración)
     * y las almacena como Int (1..10) en Libro.valoracion.
     */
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
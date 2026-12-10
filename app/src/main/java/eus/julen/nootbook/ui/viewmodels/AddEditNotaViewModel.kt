package eus.julen.nootbook.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.Nota
import eus.julen.nootbook.data.repository.LibroRepository
import eus.julen.nootbook.data.repository.NotaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NotaFormDetails(
    val id: Int = 0,
    val libroId: Int? = null,
    val contenido: String = "",
    val tipo: String = "Resumen",
    val capitulo: String = "",
    val pagina: String = "",
    val lecturasCount: Int = 0,
    val favorito: Boolean = false,
    val creadoEnMillis: Long = System.currentTimeMillis(),
    val fechaFormatted: String = "Hoy"
)

data class AddEditNotaUiState(
    val notaDetails: NotaFormDetails = NotaFormDetails(),
    val isEntryValid: Boolean = false,
    val esEdicion: Boolean = false,
    val mostrarErrores: Boolean = false
)

class AddEditNotaViewModel(
    savedStateHandle: SavedStateHandle? = null,
    private val notaRepository: NotaRepository,
    private val libroRepository: LibroRepository
) : ViewModel() {

    var uiState by mutableStateOf(AddEditNotaUiState())
        private set

    // Lista de libros para el selector desplegable de la cabecera
    val listaLibros: StateFlow<List<Libro>> = libroRepository.obtenerTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val notaId: Int? = savedStateHandle?.get<Int>("notaId")
    private val libroIdArg: Int? = savedStateHandle?.get<Int>("libroId")?.takeIf { it > 0 }

    init {
        if (notaId != null && notaId > 0) {
            viewModelScope.launch {
                notaRepository.obtenerPorId(notaId)?.let { nota ->
                    uiState = AddEditNotaUiState(
                        notaDetails = nota.toNotaFormDetails(),
                        isEntryValid = true,
                        esEdicion = true,
                        mostrarErrores = false
                    )
                }
            }
        } else if (libroIdArg != null) {
            val detailsConLibro = uiState.notaDetails.copy(libroId = libroIdArg)
            uiState = uiState.copy(
                notaDetails = detailsConLibro,
                isEntryValid = validateInput(detailsConLibro)
            )
        }
    }

    fun updateUiState(details: NotaFormDetails) {
        uiState = AddEditNotaUiState(
            notaDetails = details,
            isEntryValid = validateInput(details),
            esEdicion = uiState.esEdicion,
            mostrarErrores = uiState.mostrarErrores
        )
    }

    private fun validateInput(details: NotaFormDetails = this.uiState.notaDetails): Boolean {
        return details.contenido.isNotBlank() && details.libroId != null && details.libroId > 0
    }

    fun guardarNota(onSuccess: () -> Unit) {
        val details = uiState.notaDetails
        if (!validateInput(details)) {
            uiState = uiState.copy(isEntryValid = false, mostrarErrores = true)
            return
        }
        val libroId = details.libroId ?: return

        viewModelScope.launch {
            val nota = Nota(
                id = details.id,
                libroId = libroId,
                contenido = details.contenido.trim(),
                tipo = details.tipo,
                capitulo = details.capitulo.toIntOrNull(),
                pagina = details.pagina.toIntOrNull(),
                lecturasCount = details.lecturasCount,
                favorito = details.favorito,
                creadoEn = if (uiState.esEdicion) details.creadoEnMillis else System.currentTimeMillis()
            )

            if (uiState.esEdicion) {
                notaRepository.actualizarNota(nota)
            } else {
                notaRepository.insertarNota(nota)
            }
            onSuccess()
        }
    }
}

fun Nota.toNotaFormDetails(): NotaFormDetails {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return NotaFormDetails(
        id = id,
        libroId = libroId,
        contenido = contenido,
        tipo = tipo ?: "Resumen",
        capitulo = capitulo?.toString() ?: "",
        pagina = pagina?.toString() ?: "",
        lecturasCount = lecturasCount,
        favorito = favorito,
        creadoEnMillis = creadoEn,
        fechaFormatted = sdf.format(Date(creadoEn))
    )
}
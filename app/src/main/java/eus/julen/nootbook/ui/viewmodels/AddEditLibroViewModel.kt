package eus.julen.nootbook.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.data.repository.LecturaRepository
import eus.julen.nootbook.data.repository.LibroRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class LibroFormDetails(
    val id: Int = 0,
    val lecturaId: Int = 0,
    val titulo: String = "",
    val autor: String = "",
    val genero: String = "",
    val idioma: String = "Español",
    val isbn: String = "",
    val editorial: String = "",
    val anoPublicacion: String = "",
    val tipoProgreso: TrackingMode = TrackingMode.PAGES,
    val capituloActual: String = "0",
    val paginaActual: String = "0",
    val totalCapitulos: String = "",
    val totalPaginas: String = "",
    val lecturasCount: Int = 0,
    val sinopsis: String = "",
    val portadaUri: String? = null,
    val estado: ReadingStatus = ReadingStatus.TO_READ,
    val fechaInicio: String = "",
    val fechaFin: String = "",
    val valoracion: Int? = null,
    val resena: String = "",
    val favorito: Boolean = false
)

data class AddEditLibroUiState(
    val libroDetails: LibroFormDetails = LibroFormDetails(),
    val isEntryValid: Boolean = false,
    val esEdicion: Boolean = false,
    val mostrarErrores: Boolean = false
)

class AddEditLibroViewModel(
    savedStateHandle: SavedStateHandle? = null,
    private val libroRepository: LibroRepository,
    private val lecturaRepository: LecturaRepository
) : ViewModel() {

    var uiState by mutableStateOf(AddEditLibroUiState())
        private set

    private val libroId: Int? = savedStateHandle?.get<Int>("libroId")
    private var creadoEnOriginal: Long? = null
    private var ultimaLecturaOriginal: Long? = null

    init {
        libroId?.let { id ->
            if (id > 0) {
                viewModelScope.launch {
                    val item = libroRepository.obtenerConLecturasPorId(id)
                    if (item != null) {
                        val libro = item.libro
                        creadoEnOriginal = libro.creadoEn
                        val ultimaLectura = item.lecturas.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }
                        ultimaLecturaOriginal = ultimaLectura?.ultimaLectura
                        val formDetails = toLibroFormDetails(libro, ultimaLectura, item.lecturas.count { it.estado == ReadingStatus.FINISHED })
                        uiState = AddEditLibroUiState(
                            libroDetails = formDetails,
                            isEntryValid = validateInput(formDetails),
                            esEdicion = true,
                            mostrarErrores = false
                        )
                    }
                }
            }
        }
    }

    fun updateUiState(details: LibroFormDetails) {
        uiState = AddEditLibroUiState(
            libroDetails = details,
            isEntryValid = validateInput(details),
            esEdicion = uiState.esEdicion,
            mostrarErrores = uiState.mostrarErrores
        )
    }

    private fun validateInput(details: LibroFormDetails = this.uiState.libroDetails): Boolean {
        val camposTextoValidos = details.titulo.isNotBlank() &&
                details.autor.isNotBlank() &&
                details.genero.isNotBlank()

        val paginasValidas = (details.totalPaginas.toIntOrNull() ?: 0) > 0
        val capitulosValidos = (details.totalCapitulos.toIntOrNull() ?: 0) > 0

        return camposTextoValidos && paginasValidas && capitulosValidos
    }

    fun guardarLibro(onSuccess: () -> Unit) {
        val details = uiState.libroDetails
        if (!validateInput(details)) {
            uiState = uiState.copy(isEntryValid = false, mostrarErrores = true)
            return
        }

        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val hoy = hoyMillis()

            val esTerminadoAhora = details.estado == ReadingStatus.FINISHED

            val fechaInicioFinal = if (details.fechaInicio.isBlank()) {
                hoy
            } else {
                stringToMillis(details.fechaInicio) ?: hoy
            }

            val fechaFinFinal = when {
                esTerminadoAhora -> {
                    if (details.fechaFin.isBlank()) hoy else (stringToMillis(details.fechaFin) ?: hoy)
                }
                else -> null
            }

            val ultimaLecturaFinal = if (details.estado == ReadingStatus.READING) {
                ultimaLecturaOriginal ?: ahora
            } else {
                ultimaLecturaOriginal
            }

            val libro = Libro(
                id = details.id,
                titulo = details.titulo.trim(),
                autor = details.autor.trim(),
                genero = details.genero.trim(),
                idioma = details.idioma.trim().ifEmpty { null },
                isbn = details.isbn.trim().ifEmpty { null },
                editorial = details.editorial.trim().ifEmpty { null },
                anoPublicacion = details.anoPublicacion.toIntOrNull(),
                totalCapitulos = details.totalCapitulos.toIntOrNull(),
                totalPaginas = details.totalPaginas.toIntOrNull(),
                sinopsis = details.sinopsis.trim().ifEmpty { null },
                portadaUri = details.portadaUri,
                valoracion = details.valoracion,
                resena = details.resena.trim().ifEmpty { null },
                favorito = details.favorito,
                creadoEn = creadoEnOriginal ?: ahora
            )

            val savedLibroId = if (uiState.esEdicion) {
                libroRepository.actualizarLibro(libro)
                details.id
            } else {
                libroRepository.insertarLibro(libro).toInt()
            }

            val lectura = Lectura(
                id = details.lecturaId,
                libroId = savedLibroId,
                estado = details.estado,
                tipoProgreso = details.tipoProgreso,
                capituloActual = details.capituloActual.toIntOrNull() ?: 0,
                paginaActual = details.paginaActual.toIntOrNull() ?: 0,
                fechaInicio = fechaInicioFinal,
                fechaFin = fechaFinFinal,
                ultimaLectura = ultimaLecturaFinal
            )

            if (details.lecturaId > 0) {
                lecturaRepository.actualizarLectura(lectura)
            } else {
                lecturaRepository.insertarLectura(lectura)
            }

            onSuccess()
        }
    }

    private fun hoyMillis(): Long {
        val hoyStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        return stringToMillis(hoyStr) ?: System.currentTimeMillis()
    }

    private fun stringToMillis(dateStr: String): Long? {
        if (dateStr.isBlank()) return null
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(dateStr)?.time
        } catch (e: Exception) {
            null
        }
    }
}

fun toLibroFormDetails(
    libro: Libro,
    lectura: Lectura?,
    totalLecturasCompletadas: Int
): LibroFormDetails {
    return LibroFormDetails(
        id = libro.id,
        lecturaId = lectura?.id ?: 0,
        titulo = libro.titulo,
        autor = libro.autor ?: "",
        genero = libro.genero ?: "",
        idioma = libro.idioma ?: "Español",
        isbn = libro.isbn ?: "",
        editorial = libro.editorial ?: "",
        anoPublicacion = libro.anoPublicacion?.toString() ?: "",
        tipoProgreso = lectura?.tipoProgreso ?: TrackingMode.PAGES,
        capituloActual = lectura?.capituloActual?.toString() ?: "0",
        paginaActual = lectura?.paginaActual?.toString() ?: "0",
        totalCapitulos = libro.totalCapitulos?.toString() ?: "",
        totalPaginas = libro.totalPaginas?.toString() ?: "",
        lecturasCount = totalLecturasCompletadas,
        sinopsis = libro.sinopsis ?: "",
        portadaUri = libro.portadaUri,
        estado = lectura?.estado ?: ReadingStatus.TO_READ,
        fechaInicio = millisToString(lectura?.fechaInicio),
        fechaFin = millisToString(lectura?.fechaFin),
        valoracion = libro.valoracion,
        resena = libro.resena ?: "",
        favorito = libro.favorito
    )
}

private fun millisToString(millis: Long?): String {
    if (millis == null || millis <= 0) return ""
    return try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.format(Date(millis))
    } catch (e: Exception) {
        ""
    }
}

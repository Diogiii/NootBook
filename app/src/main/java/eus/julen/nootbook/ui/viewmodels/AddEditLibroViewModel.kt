package eus.julen.nootbook.ui.viewmodels

import android.os.Debug
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.repository.LibroRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class LibroFormDetails(
    val id: Int = 0,
    val titulo: String = "",
    val autor: String = "",
    val genero: String = "",
    val idioma: String = "Español",
    val tipoProgreso: String = "PAGINAS", // "PAGINAS" o "CAPITULOS"
    val capituloActual: String = "0",
    val paginaActual: String = "0",
    val totalCapitulos: String = "",
    val totalPaginas: String = "",
    val lecturasCount: Int = 0,
    val sinopsis: String = "",
    val portadaUri: String? = null,
    val estado: String = "PENDIENTE",
    val enBusca: Boolean = false,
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
    private val libroRepository: LibroRepository
) : ViewModel() {

    var uiState by mutableStateOf(AddEditLibroUiState())
        private set

    private val libroId: Int? = savedStateHandle?.get<Int>("libroId")
    private var creadoEnOriginal: Long? = null
    private var ultimaLecturaOriginal: Long? = null
    private var estadoOriginal: String? = null

    init {
        libroId?.let { id ->
            if (id > 0) {
                viewModelScope.launch {
                    libroRepository.obtenerPorId(id)?.let { libro ->
                        creadoEnOriginal = libro.creadoEn
                        ultimaLecturaOriginal = libro.ultimaLectura
                        val formDetails = libro.toLibroFormDetails()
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

            val esTerminadoAhora = details.estado.equals("TERMINADO", ignoreCase = true)
            val estabaTerminadoAntes = estadoOriginal.equals("TERMINADO", ignoreCase = true)

            val lecturasCountFinal = when {
                esTerminadoAhora && !estabaTerminadoAntes -> details.lecturasCount + 1
                esTerminadoAhora && details.lecturasCount == 0 -> 1
                else -> details.lecturasCount
            }

            val fechaInicioFinal = if (details.fechaInicio.isBlank()) {
                hoy
            } else {
                stringToMillis(details.fechaInicio) ?: hoy
            }

            val fechaFinFinal = when {
                esTerminadoAhora -> {
                    if (details.fechaFin.isBlank()) hoy else (stringToMillis(details.fechaFin) ?: hoy)
                }
                lecturasCountFinal > 0 -> stringToMillis(details.fechaFin)
                else -> null
            }

            val ultimaLecturaFinal = if (details.estado == "LEYENDO") {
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
                tipoProgreso = details.tipoProgreso,
                capituloActual = details.capituloActual.toIntOrNull() ?: 0,
                paginaActual = details.paginaActual.toIntOrNull() ?: 0,
                totalCapitulos = details.totalCapitulos.toIntOrNull(),
                totalPaginas = details.totalPaginas.toIntOrNull(),
                lecturasCount = lecturasCountFinal,
                sinopsis = details.sinopsis.trim().ifEmpty { null },
                portadaUri = details.portadaUri,
                estado = details.estado,
                enBusca = details.enBusca,
                fechaInicio = fechaInicioFinal,
                fechaFin = fechaFinFinal,
                valoracion = details.valoracion,
                resena = details.resena.trim().ifEmpty { null },
                favorito = details.favorito,
                creadoEn = creadoEnOriginal ?: ahora,
                ultimaLectura = ultimaLecturaFinal
            )

            if (uiState.esEdicion) {
                libroRepository.actualizarLibro(libro)
            } else {
                libroRepository.insertarLibro(libro)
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

fun Libro.toLibroFormDetails(): LibroFormDetails {
    val esTerminado = estado.equals("TERMINADO", ignoreCase = true)
    return LibroFormDetails(
        id = id,
        titulo = titulo,
        autor = autor ?: "",
        genero = genero ?: "",
        idioma = idioma ?: "Español",
        tipoProgreso = tipoProgreso,
        capituloActual = capituloActual.toString(),
        paginaActual = paginaActual.toString(),
        totalCapitulos = totalCapitulos?.toString() ?: "",
        totalPaginas = totalPaginas?.toString() ?: "",
        lecturasCount = maxOf(lecturasCount, if (esTerminado) 1 else 0),
        sinopsis = sinopsis ?: "",
        portadaUri = portadaUri,
        estado = estado,
        enBusca = enBusca,
        fechaInicio = millisToString(fechaInicio),
        fechaFin = millisToString(fechaFin),
        valoracion = valoracion,
        resena = resena ?: "",
        favorito = favorito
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
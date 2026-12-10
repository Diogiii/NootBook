package eus.julen.nootbook.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.ui.theme.EstadoAbandonado
import eus.julen.nootbook.ui.theme.EstadoLeyendo
import eus.julen.nootbook.ui.theme.EstadoPausa
import eus.julen.nootbook.ui.theme.EstadoPendiente
import eus.julen.nootbook.ui.theme.EstadoTerminado
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.viewmodels.AddEditLibroViewModel
import eus.julen.nootbook.ui.viewmodels.AppViewModelProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddEditLibroScreen(
    modifier: Modifier = Modifier,
    viewModel: AddEditLibroViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackClick: () -> Unit = {},
    onSaveActionReady: (() -> Unit) -> Unit = {}
) {
    val uiState = viewModel.uiState
    val details = uiState.libroDetails

    val fechaHoyPlaceholder = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }

    LaunchedEffect(Unit) {
        onSaveActionReady {
            viewModel.guardarLibro(onSuccess = onBackClick)
        }
    }

    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val rutaInterna = copiarImagenAAlmacenamientoInterno(context, it)
            if (rutaInterna != null) {
                viewModel.updateUiState(details.copy(portadaUri = rutaInterna))
            }
        }
    }

    val estados = listOf(
        "PENDIENTE" to "Pendiente",
        "LEYENDO" to "Leyendo",
        "TERMINADO" to "Terminado",
        "PAUSA" to "En Pausa",
        "ABANDONADO" to "Abandonado"
    )

    val tiposProgreso = listOf(
        "PAGINAS" to "Por Páginas",
        "CAPITULOS" to "Por Capítulos"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera: Portada a la izquierda + Título y Autor a la derecha
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Portada estilo libro (110dp x 160dp)
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NootBookWhite)
                    .border(
                        width = 1.dp,
                        color = NootBookMuted.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val portada = details.portadaUri
                if (!portada.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(
                                if (portada.startsWith("content://")) Uri.parse(portada) else File(portada)
                            )
                            .crossfade(true)
                            .build(),
                        contentDescription = "Portada del libro",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Seleccionar portada",
                            tint = NootBookBlue,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Añadir\nportada",
                            style = MaterialTheme.typography.bodySmall,
                            color = NootBookMuted,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Título y Autor (ambos obligatorios)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = details.titulo,
                    onValueChange = { viewModel.updateUiState(details.copy(titulo = it)) },
                    label = { Text("Título *") },
                    singleLine = true,
                    isError = uiState.mostrarErrores && details.titulo.isBlank(),
                    leadingIcon = {
                        Icon(Icons.Outlined.Book, contentDescription = null, tint = NootBookBlue)
                    },
                    colors = textFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = details.autor,
                    onValueChange = { viewModel.updateUiState(details.copy(autor = it)) },
                    label = { Text("Autor *") },
                    singleLine = true,
                    isError = uiState.mostrarErrores && details.autor.isBlank(),
                    leadingIcon = {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = NootBookBlue)
                    },
                    colors = textFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Género (obligatorio) e Idioma
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = details.genero,
                onValueChange = { viewModel.updateUiState(details.copy(genero = it)) },
                label = { Text("Género *") },
                singleLine = true,
                isError = uiState.mostrarErrores && details.genero.isBlank(),
                leadingIcon = {
                    Icon(Icons.Outlined.Category, contentDescription = null, tint = NootBookBlue)
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = details.idioma,
                onValueChange = { viewModel.updateUiState(details.copy(idioma = it)) },
                label = { Text("Idioma") },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = NootBookBlue)
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }

        // Totales obligatorios (Páginas y Capítulos)
        val errorTotalPaginas = uiState.mostrarErrores && (details.totalPaginas.toIntOrNull() ?: 0) <= 0
        val errorTotalCapitulos = uiState.mostrarErrores && (details.totalCapitulos.toIntOrNull() ?: 0) <= 0

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = details.totalPaginas,
                onValueChange = { input ->
                    if (input.all { it.isDigit() }) {
                        viewModel.updateUiState(details.copy(totalPaginas = input))
                    }
                },
                label = { Text("Total págs. *") },
                singleLine = true,
                isError = errorTotalPaginas,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = NootBookBlue)
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = details.totalCapitulos,
                onValueChange = { input ->
                    if (input.all { it.isDigit() }) {
                        viewModel.updateUiState(details.copy(totalCapitulos = input))
                    }
                },
                label = { Text("Total caps. *") },
                singleLine = true,
                isError = errorTotalCapitulos,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = NootBookBlue)
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }

        // Selección de Estado de Lectura (mismo color neutro al estar deseleccionados)
        Column {
            Text(
                text = "Estado de lectura",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = NootBookInk,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                estados.forEach { (claveBd, textoUi) ->
                    val isSelected = details.estado == claveBd
                    val colorEstado = getEstadoColor(claveBd)

                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updateUiState(details.copy(estado = claveBd)) },
                        label = {
                            Text(
                                text = textoUi,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorEstado,
                            selectedLabelColor = NootBookWhite,
                            containerColor = NootBookWhite,
                            labelColor = NootBookInk
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = NootBookMuted.copy(alpha = 0.4f),
                            selectedBorderColor = colorEstado
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }

        // Modo de seguimiento y progreso actual (solo si ya no está en Pendiente)
        if (details.estado != "PENDIENTE") {
            Column {
                Text(
                    text = "Medir progreso por",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NootBookInk,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    tiposProgreso.forEach { (clave, label) ->
                        val isSelected = details.tipoProgreso == clave
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updateUiState(details.copy(tipoProgreso = clave)) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite,
                                containerColor = NootBookWhite,
                                labelColor = NootBookInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = NootBookMuted.copy(alpha = 0.4f),
                                selectedBorderColor = NootBookBlue
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (details.tipoProgreso == "PAGINAS") {
                OutlinedTextField(
                    value = details.paginaActual,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            viewModel.updateUiState(details.copy(paginaActual = input))
                        }
                    },
                    label = { Text("Página actual") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = NootBookBlue)
                    },
                    colors = textFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = details.capituloActual,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            viewModel.updateUiState(details.copy(capituloActual = input))
                        }
                    },
                    label = { Text("Capítulo actual") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = NootBookBlue)
                    },
                    colors = textFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Fechas de Lectura (si se dejan vacías, usan la fecha de hoy al guardar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = details.fechaInicio,
                onValueChange = { viewModel.updateUiState(details.copy(fechaInicio = it)) },
                label = { Text("Inicio (dd/mm/aaaa)") },
                placeholder = { Text(fechaHoyPlaceholder) },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = NootBookBlue)
                },
                colors = textFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )

            if (details.estado == "TERMINADO") {
                OutlinedTextField(
                    value = details.fechaFin,
                    onValueChange = { viewModel.updateUiState(details.copy(fechaFin = it)) },
                    label = { Text("Fin (dd/mm/aaaa)") },
                    placeholder = { Text(fechaHoyPlaceholder) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = NootBookBlue)
                    },
                    colors = textFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sinopsis
        OutlinedTextField(
            value = details.sinopsis,
            onValueChange = { viewModel.updateUiState(details.copy(sinopsis = it)) },
            label = { Text("Sinopsis / Resumen") },
            minLines = 3,
            maxLines = 5,
            colors = textFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun getEstadoColor(estado: String): Color {
    return when (estado) {
        "LEYENDO" -> EstadoLeyendo
        "TERMINADO" -> EstadoTerminado
        "PAUSA" -> EstadoPausa
        "ABANDONADO" -> EstadoAbandonado
        else -> EstadoPendiente
    }
}

@Composable
private fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NootBookBlue,
    unfocusedBorderColor = NootBookMuted.copy(alpha = 0.4f),
    focusedLabelColor = NootBookBlue,
    unfocusedLabelColor = NootBookMuted,
    focusedContainerColor = NootBookWhite,
    unfocusedContainerColor = NootBookWhite
)

fun copiarImagenAAlmacenamientoInterno(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, "portada_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)

        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
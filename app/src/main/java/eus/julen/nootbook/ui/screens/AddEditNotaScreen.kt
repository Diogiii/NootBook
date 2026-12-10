package eus.julen.nootbook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import eus.julen.nootbook.ui.theme.TagCita
import eus.julen.nootbook.ui.theme.TagPensamiento
import eus.julen.nootbook.ui.theme.TagPregunta
import eus.julen.nootbook.ui.theme.TagResumen
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookBorder
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.viewmodels.AddEditNotaViewModel
import eus.julen.nootbook.ui.viewmodels.AppViewModelProvider

@Composable
fun AddEditNotaScreen(
    modifier: Modifier = Modifier,
    viewModel: AddEditNotaViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackClick: () -> Unit = {},
    onSaveActionReady: (() -> Unit) -> Unit = {}
) {
    val uiState = viewModel.uiState
    val details = uiState.notaDetails
    val libros by viewModel.listaLibros.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        onSaveActionReady {
            viewModel.guardarNota(onSuccess = onBackClick)
        }
    }

    var expandirLibros by remember { mutableStateOf(false) }
    var expandirTipos by remember { mutableStateOf(false) }

    val tiposNota = listOf("Resumen", "Pensamiento", "Cita", "Pregunta")
    val libroSeleccionado = libros.find { it.id == details.libroId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookPaper)
            .padding(16.dp)
    ) {
        // --- Tarjeta con Estilo Libreta ---
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = NootBookWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Cabecera: Desplegable Libro + Badge Tipo de Nota
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Selector de Libro
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .clickable { expandirLibros = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = libroSeleccionado?.titulo ?: "Seleccionar libro",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NootBookInk,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Cambiar libro",
                                tint = NootBookMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = expandirLibros,
                            onDismissRequest = { expandirLibros = false }
                        ) {
                            libros.forEach { libro ->
                                DropdownMenuItem(
                                    text = { Text(libro.titulo) },
                                    onClick = {
                                        viewModel.updateUiState(details.copy(libroId = libro.id))
                                        expandirLibros = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Badge de Tipo de Nota
                    Box {
                        val colorTag = getTagColor(details.tipo)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorTag)
                                .clickable { expandirTipos = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = details.tipo,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = expandirTipos,
                            onDismissRequest = { expandirTipos = false }
                        ) {
                            tiposNota.forEach { tipo ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = tipo,
                                            color = getTagColor(tipo),
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    onClick = {
                                        viewModel.updateUiState(details.copy(tipo = tipo))
                                        expandirTipos = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Fila de Metadatos: Capítulo, Página y Fecha
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Capítulo
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Cap. ",
                            fontSize = 13.sp,
                            color = NootBookMuted,
                            fontWeight = FontWeight.Medium
                        )
                        OutlinedTextField(
                            value = details.capitulo,
                            onValueChange = { viewModel.updateUiState(details.copy(capitulo = it)) },
                            placeholder = { Text("—", fontSize = 13.sp, color = NootBookMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = miniTextFieldColors(),
                            modifier = Modifier.width(55.dp)
                        )
                    }

                    // Página
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Pág. ",
                            fontSize = 13.sp,
                            color = NootBookMuted,
                            fontWeight = FontWeight.Medium
                        )
                        OutlinedTextField(
                            value = details.pagina,
                            onValueChange = { viewModel.updateUiState(details.copy(pagina = it)) },
                            placeholder = { Text("—", fontSize = 13.sp, color = NootBookMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = miniTextFieldColors(),
                            modifier = Modifier.width(60.dp)
                        )
                    }

                    // Fecha
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = NootBookMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = details.fechaFormatted,
                            fontSize = 13.sp,
                            color = NootBookMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = NootBookBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Canvas Rayado
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .notebookPaperBackground()
                ) {
                    BasicTextField(
                        value = details.contenido,
                        onValueChange = { viewModel.updateUiState(details.copy(contenido = it)) },
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            lineHeight = 28.sp,
                            color = NootBookInk,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 24.dp, top = 2.dp, end = 8.dp),
                        decorationBox = { innerTextField ->
                            if (details.contenido.isEmpty()) {
                                Text(
                                    text = "Escribe aquí tu nota o reflexión...",
                                    style = TextStyle(
                                        fontSize = 15.sp,
                                        lineHeight = 28.sp,
                                        color = NootBookMuted.copy(alpha = 0.5f),
                                        fontFamily = FontFamily.Serif
                                    ),
                                    modifier = Modifier.padding(start = 24.dp, top = 2.dp)
                                )
                            }
                            innerTextField()
                        }
                    )
                }
            }
        }
    }
}

fun Modifier.notebookPaperBackground(
    lineSpacingDp: Dp = 28.dp,
    marginLeftDp: Dp = 16.dp,
    lineColor: Color = Color(0xFFE3DED4),
    marginColor: Color = Color(0xFFE89A9A)
): Modifier = this.drawBehind {
    val lineSpacingPx = lineSpacingDp.toPx()
    val marginLeftPx = marginLeftDp.toPx()

    drawLine(
        color = marginColor,
        start = Offset(marginLeftPx, 0f),
        end = Offset(marginLeftPx, size.height),
        strokeWidth = 1.dp.toPx()
    )

    var y = lineSpacingPx
    while (y < size.height) {
        drawLine(
            color = lineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
        y += lineSpacingPx
    }
}

private fun getTagColor(tipo: String): Color {
    return when (tipo.uppercase()) {
        "RESUMEN" -> TagResumen
        "PENSAMIENTO" -> TagPensamiento
        "CITA" -> TagCita
        "PREGUNTA" -> TagPregunta
        else -> TagResumen
    }
}

@Composable
private fun miniTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NootBookBlue,
    unfocusedBorderColor = NootBookBorder,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedTextColor = NootBookInk,
    unfocusedTextColor = NootBookInk
)
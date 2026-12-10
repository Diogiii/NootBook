package eus.julen.nootbook.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.ui.components.NotaCard
import eus.julen.nootbook.ui.components.SelectorValoracionEstrellas
import eus.julen.nootbook.ui.components.TopBar
import eus.julen.nootbook.ui.components.TopBarType
import eus.julen.nootbook.ui.components.dashedBorder
import eus.julen.nootbook.ui.components.obtenerTextoValoracion
import eus.julen.nootbook.ui.theme.EstadoAbandonado
import eus.julen.nootbook.ui.theme.EstadoLeyendo
import eus.julen.nootbook.ui.theme.EstadoPausa
import eus.julen.nootbook.ui.theme.EstadoPendiente
import eus.julen.nootbook.ui.theme.EstadoTerminado
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookGold
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookRed
import eus.julen.nootbook.ui.theme.NootBookSage
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.viewmodels.AppViewModelProvider
import eus.julen.nootbook.ui.viewmodels.FichaLibroViewModel
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FichaLibroScreen(
    modifier: Modifier = Modifier,
    viewModel: FichaLibroViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onBackClick: () -> Unit = {},
    onEditarLibroClick: (Int) -> Unit = {},
    onAddNotaLibroClick: (Int) -> Unit = {},
    onEditarNotaClick: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val libro = uiState.libro
    val lecturaActiva = uiState.lecturaActiva

    var menuExpanded by remember { mutableStateOf(false) }
    var mostrarSelectorValoracion by remember { mutableStateOf(false) }
    var mostrarEditorResena by remember { mutableStateOf(false) }
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }

    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NootBookPaper),
            contentAlignment = Alignment.Center
        ) {
            Text("Cargando...", color = NootBookMuted)
        }
        return
    }

    if (libro == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NootBookPaper),
            contentAlignment = Alignment.Center
        ) {
            Text("No se ha encontrado el libro", color = NootBookMuted)
        }
        return
    }

    val lecturasReales = uiState.totalLecturasCompletadas
    val esTerminado = lecturaActiva?.estado == ReadingStatus.FINISHED
    val yaLeido = esTerminado || lecturasReales > 0
    val estrellasActuales = libro.valoracion?.let { it / 2f }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookPaper)
    ) {
        // --- BARRA SUPERIOR ---
        TopBar(
            type = TopBarType.SECONDARY,
            showTitle = false,
            isFavorite = libro.favorito,
            onBackClick = onBackClick,
            onFavoriteClick = { viewModel.alternarFavoritoLibro() },
            onMenuClick = { menuExpanded = true },
            menuExpanded = menuExpanded,
            onDismissMenu = { menuExpanded = false },
            menuContent = {
                DropdownMenuItem(
                    text = { Text("Editar", color = NootBookInk, fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = NootBookInk,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onEditarLibroClick(libro.id)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Borrar", color = NootBookRed, fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = NootBookRed,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        mostrarDialogoBorrar = true
                    }
                )
            }
        )

        // --- CONTENIDO DESPLAZABLE ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. CABECERA DEL LIBRO
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                PortadaConEstado(libro = libro, lectura = lecturaActiva)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = libro.titulo,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        color = NootBookInk
                    )

                    libro.autor?.takeIf { it.isNotBlank() }?.let { autor ->
                        Text(
                            text = autor,
                            fontSize = 14.sp,
                            color = NootBookMuted
                        )
                    }

                    // Píldoras de metadatos (Género, Idioma, Páginas)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        libro.genero?.takeIf { it.isNotBlank() }?.let { genero ->
                            MetadataPill(texto = genero)
                        }
                        libro.idioma?.takeIf { it.isNotBlank() }?.let { idioma ->
                            MetadataPill(texto = idioma)
                        }
                        val totalPags = libro.totalPaginas ?: 0
                        if (totalPags > 0) {
                            val pagsFormateadas = NumberFormat.getIntegerInstance(Locale("es", "ES")).format(totalPags)
                            MetadataPill(texto = "$pagsFormateadas págs.")
                        }
                    }

                    // Tick de lecturas completadas + botón de relectura
                    LecturasTickRow(
                        lecturasCount = lecturasReales,
                        esTerminado = esTerminado,
                        onTickClick = { viewModel.marcarLeidoOIncrementar() },
                        onReleerClick = { viewModel.iniciarRelectura() }
                    )

                    // Píldora de valoración
                    if (yaLeido || estrellasActuales != null) {
                        RatingBadgePill(
                            estrellas = estrellasActuales,
                            onClick = { mostrarSelectorValoracion = true }
                        )
                    }
                }
            }

            // 2. BARRA DE PROGRESO
            val (textoProgreso, porcentaje, ratio) = calcularDetalleProgreso(libro, lecturaActiva)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = textoProgreso,
                        fontSize = 13.sp,
                        color = NootBookMuted
                    )
                    Text(
                        text = "$porcentaje%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = NootBookInk
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(NootBookWhite)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(NootBookBlue)
                    )
                }
            }

            // 3. SINOPSIS
            libro.sinopsis?.takeIf { it.isNotBlank() }?.let { sinopsis ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SINOPSIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NootBookMuted
                    )
                    Text(
                        text = sinopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NootBookInk,
                        lineHeight = 22.sp
                    )
                }
            }

            // 4. RESEÑA / MI OPINIÓN
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "RESEÑA / OPINIÓN",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NootBookMuted
                )

                val tieneResena = !libro.resena.isNullOrBlank()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mostrarEditorResena = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NootBookWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    if (tieneResena) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = libro.resena.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NootBookInk,
                                lineHeight = 22.sp
                            )
                            Text(
                                text = "Pulsa para editar la reseña",
                                fontSize = 11.sp,
                                color = NootBookMuted
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RateReview,
                                contentDescription = null,
                                tint = NootBookBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Añadir tu opinión sobre este libro...",
                                fontSize = 13.sp,
                                color = NootBookMuted
                            )
                        }
                    }
                }
            }

            // 5. TARJETA DE FECHAS
            FechasResumenCard(libro = libro, lectura = lecturaActiva, lecturasReales = lecturasReales)

            // 6. NOTAS DE ESTE LIBRO
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "NOTAS DE ESTE LIBRO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NootBookMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                DashedEscribirNotaCard(
                    onClick = { onAddNotaLibroClick(libro.id) }
                )

                uiState.notas.forEach { notaItem ->
                    key(notaItem.nota.id) {
                        NotaCard(
                            notaConLibro = notaItem,
                            onTickClick = { viewModel.incrementarLecturasNota(notaItem) },
                            onFavoritoClick = { viewModel.alternarFavoritoNota(notaItem) },
                            onEditClick = { onEditarNotaClick(notaItem.nota.id) },
                            onDeleteClick = { viewModel.borrarNota(notaItem.nota.id) },
                            onResetLecturasClick = { viewModel.restablecerLecturasNota(notaItem) }
                        )
                    }
                }
            }
        }
    }

    // --- BOTTOM SHEET: SELECTOR DE VALORACIÓN ---
    if (mostrarSelectorValoracion) {
        var estrellasTemp by remember(estrellasActuales) { mutableFloatStateOf(estrellasActuales ?: 0f) }
        ModalBottomSheet(
            onDismissRequest = { mostrarSelectorValoracion = false },
            containerColor = NootBookWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "VALORAR LIBRO",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NootBookMuted
                )
                SelectorValoracionEstrellas(
                    valoracion = estrellasTemp,
                    onValoracionChange = { estrellasTemp = it }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (estrellasActuales != null) {
                        TextButton(
                            onClick = {
                                viewModel.actualizarValoracion(null)
                                mostrarSelectorValoracion = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Quitar valoración", color = NootBookRed)
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.actualizarValoracion(estrellasTemp)
                            mostrarSelectorValoracion = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NootBookBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Guardar", color = NootBookWhite)
                    }
                }
            }
        }
    }

    // --- DIÁLOGO PARA ESCRIBIR / EDITAR RESEÑA ---
    if (mostrarEditorResena) {
        var textoResena by remember(libro.resena) { mutableStateOf(libro.resena ?: "") }
        AlertDialog(
            onDismissRequest = { mostrarEditorResena = false },
            containerColor = NootBookWhite,
            title = {
                Text(
                    text = "Tu reseña",
                    fontWeight = FontWeight.Bold,
                    color = NootBookInk
                )
            },
            text = {
                OutlinedTextField(
                    value = textoResena,
                    onValueChange = { textoResena = it },
                    placeholder = { Text("¿Qué te ha parecido este libro?") },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NootBookBlue,
                        unfocusedBorderColor = NootBookMuted.copy(alpha = 0.4f),
                        focusedContainerColor = NootBookPaper.copy(alpha = 0.4f),
                        unfocusedContainerColor = NootBookPaper.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.guardarResena(textoResena)
                        mostrarEditorResena = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NootBookBlue)
                ) {
                    Text("Guardar", color = NootBookWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEditorResena = false }) {
                    Text("Cancelar", color = NootBookMuted)
                }
            }
        )
    }

    // --- DIÁLOGO DE CONFIRMACIÓN DE BORRADO DE LIBRO ---
    if (mostrarDialogoBorrar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoBorrar = false },
            containerColor = NootBookWhite,
            title = {
                Text(
                    text = "Borrar libro",
                    fontWeight = FontWeight.Bold,
                    color = NootBookInk
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar \"${libro.titulo}\" y todas sus notas? Esta acción no se puede deshacer.",
                    color = NootBookInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoBorrar = false
                        viewModel.borrarLibro(onDeleted = onBackClick)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NootBookRed)
                ) {
                    Text("Borrar", color = NootBookWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoBorrar = false }) {
                    Text("Cancelar", color = NootBookMuted)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LecturasTickRow(
    lecturasCount: Int,
    esTerminado: Boolean,
    onTickClick: () -> Unit,
    onReleerClick: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val pillBg = if (lecturasCount > 0) EstadoTerminado.copy(alpha = 0.14f) else NootBookWhite
        val contentColor = if (lecturasCount > 0) EstadoTerminado else NootBookBlue

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(pillBg)
                .border(
                    width = 1.dp,
                    color = if (lecturasCount > 0) EstadoTerminado.copy(alpha = 0.4f) else NootBookSage.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable(onClick = onTickClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Marcar lectura",
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = when (lecturasCount) {
                    0 -> "Marcar leído"
                    1 -> "Leído 1 vez"
                    else -> "Leído $lecturasCount veces"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }

        if (esTerminado) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(NootBookBlue.copy(alpha = 0.1f))
                    .clickable(onClick = onReleerClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Releer libro",
                    tint = NootBookBlue,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Releer",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NootBookBlue
                )
            }
        }
    }
}

@Composable
private fun PortadaConEstado(libro: Libro, lectura: Lectura?) {
    val (etiquetaEstado, iconoEstado, colorPill) = getEstadoVisualInfo(lectura?.estado)

    Box(
        modifier = Modifier
            .width(114.dp)
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(10.dp))
            .background(NootBookBlue)
    ) {
        val portada = libro.portadaUri
        if (!portada.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(
                        if (portada.startsWith("content://")) Uri.parse(portada) else File(portada)
                    )
                    .crossfade(true)
                    .build(),
                contentDescription = libro.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = libro.titulo,
                color = NootBookWhite,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }

        // Insignia de estado superpuesta arriba a la izquierda
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(CircleShape)
                .background(colorPill.copy(alpha = 0.92f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = iconoEstado,
                contentDescription = null,
                tint = NootBookWhite,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = etiquetaEstado,
                color = NootBookWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MetadataPill(texto: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(NootBookWhite)
            .border(1.dp, NootBookSage.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = texto,
            fontSize = 12.sp,
            color = NootBookMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RatingBadgePill(
    estrellas: Float?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NootBookGold.copy(alpha = 0.15f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = NootBookGold,
            modifier = Modifier.size(16.dp)
        )

        if (estrellas != null) {
            val textoNota = String.format(Locale("es", "ES"), "%.1f", estrellas)
            Text(
                text = textoNota,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NootBookInk
            )
            Text(
                text = "|",
                fontSize = 13.sp,
                color = NootBookMuted.copy(alpha = 0.6f)
            )
            Text(
                text = obtenerTextoValoracion(estrellas),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = NootBookInk
            )
        } else {
            Text(
                text = "Valorar libro",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = NootBookInk
            )
        }
    }
}

@Composable
private fun FechasResumenCard(
    libro: Libro,
    lectura: Lectura?,
    lecturasReales: Int
) {
    val esTerminado = lectura?.estado == ReadingStatus.FINISHED

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NootBookWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        if (esTerminado) {
            val inicio = lectura?.fechaInicio ?: libro.creadoEn
            val fin = lectura?.fechaFin ?: System.currentTimeMillis()
            val diasDuracion = TimeUnit.MILLISECONDS.toDays((fin - inicio).coerceAtLeast(0L)).coerceAtLeast(1L)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColumnaFechaItem(
                    etiqueta = "INICIO",
                    valor = formatearFechaCorta(inicio),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = NootBookSage.copy(alpha = 0.5f))
                ColumnaFechaItem(
                    etiqueta = "FIN",
                    valor = formatearFechaCorta(fin),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = NootBookSage.copy(alpha = 0.5f))
                ColumnaFechaItem(
                    etiqueta = "DURACIÓN",
                    valor = if (diasDuracion == 1L) "1 día" else "$diasDuracion días",
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val inicio = lectura?.fechaInicio ?: libro.creadoEn
            val ultima = lectura?.ultimaLectura ?: inicio

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColumnaFechaItem(
                    etiqueta = "INICIO",
                    valor = formatearFechaCorta(inicio),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(color = NootBookSage.copy(alpha = 0.5f))
                ColumnaFechaItem(
                    etiqueta = "ÚLTIMA SESIÓN",
                    valor = formatearFechaCorta(ultima),
                    subtitulo = formatearTiempoRelativo(ultima),
                    modifier = Modifier.weight(1f)
                )
                if (lecturasReales > 0) {
                    VerticalDivider(color = NootBookSage.copy(alpha = 0.5f))
                    ColumnaFechaItem(
                        etiqueta = "LECTURAS",
                        valor = "${lecturasReales}x",
                        subtitulo = "Releyendo",
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnaFechaItem(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = etiqueta,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = NootBookMuted,
                maxLines = 1,
                softWrap = false
            )
            if (subtitulo != null) {
                Box(
                    modifier = Modifier
                        .size(2.dp)
                        .clip(CircleShape)
                        .background(NootBookMuted)
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = NootBookMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = valor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NootBookInk,
            maxLines = 1
        )
    }
}

@Composable
private fun DashedEscribirNotaCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NootBookWhite)
            .dashedBorder(
                color = NootBookSage.copy(alpha = 0.8f),
                strokeWidth = 1.5.dp,
                dashLength = 6.dp,
                gapLength = 4.dp,
                cornerRadius = 16.dp
            )
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = NootBookBlue,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Escribir nota sobre este libro...",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = NootBookBlue
            )
        }
    }
}

private fun calcularDetalleProgreso(libro: Libro, lectura: Lectura?): Triple<String, Int, Float> {
    if (lectura == null) return Triple("Sin empezar", 0, 0f)
    return if (lectura.tipoProgreso == TrackingMode.CHAPTERS) {
        val total = libro.totalCapitulos ?: 0
        val actual = lectura.capituloActual ?: 0
        val ratio = if (total > 0) (actual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val porcentaje = (ratio * 100).toInt()
        val texto = if (total > 0) "Capítulo $actual de $total" else "Capítulo $actual"
        Triple(texto, porcentaje, ratio)
    } else {
        val total = libro.totalPaginas ?: 0
        val actual = lectura.paginaActual ?: 0
        val ratio = if (total > 0) (actual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val porcentaje = (ratio * 100).toInt()
        val texto = if (total > 0) "Página $actual de $total" else "Página $actual"
        Triple(texto, porcentaje, ratio)
    }
}

private fun getEstadoVisualInfo(estado: ReadingStatus?): Triple<String, ImageVector, Color> {
    return when (estado) {
        ReadingStatus.READING -> Triple("Leyendo", Icons.Default.PlayArrow, EstadoLeyendo)
        ReadingStatus.PAUSED -> Triple("En Pausa", Icons.Default.Pause, EstadoPausa)
        ReadingStatus.FINISHED -> Triple("Terminado", Icons.Default.Check, EstadoTerminado)
        ReadingStatus.DROPPED -> Triple("Abandonado", Icons.Default.OutlinedFlag, EstadoAbandonado)
        else -> Triple("Pendiente", Icons.Default.Schedule, EstadoPendiente)
    }
}

private fun obtenerTextoValoracion(estrellas: Float): String {
    return when {
        estrellas <= 0f -> "Sin valorar"
        estrellas <= 0.5f -> "Megamierdón"
        estrellas <= 1.0f -> "Mierdón"
        estrellas <= 1.5f -> "Pochete"
        estrellas <= 2.0f -> "Malillo"
        estrellas <= 2.5f -> "Meh"
        estrellas <= 3.0f -> "Bien"
        estrellas <= 3.5f -> "Bueno"
        estrellas <= 4.0f -> "Muy bueno"
        estrellas <= 4.5f -> "Lo cambia todo"
        else -> "Masterpiece"
    }
}

private fun formatearFechaCorta(millis: Long): String {
    if (millis <= 0) return "-"
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}

private fun formatearTiempoRelativo(timestampMillis: Long): String {
    val diff = System.currentTimeMillis() - timestampMillis
    val dias = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        dias <= 0L -> "hoy"
        dias == 1L -> "ayer"
        else -> "hace $dias días"
    }
}

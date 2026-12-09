package eus.julen.nootbook.ui.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.ui.components.NotaCard
import eus.julen.nootbook.ui.components.SelectorValoracionEstrellas
import eus.julen.nootbook.ui.components.TopBar
import eus.julen.nootbook.ui.components.TopBarType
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
import eus.julen.nootbook.ui.theme.NootBookSage
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.viewmodels.AppViewModelProvider
import eus.julen.nootbook.ui.viewmodels.FichaLibroViewModel
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val GoldBadgeBg = Color(0xFFECE0B8)
private val DangerRed = Color(0xFFC04A3E)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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

    var menuExpanded by remember { mutableStateOf(false) }
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }
    var mostrarSelectorValoracion by remember { mutableStateOf(false) }
    var mostrarEditorResena by remember { mutableStateOf(false) }
    var sinopsisExpandida by remember { mutableStateOf(false) }
    var sinopsisTieneOverflow by remember { mutableStateOf(false) }

    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NootBookPaper),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NootBookBlue)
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

    val esTerminado = libro.estado.equals("TERMINADO", ignoreCase = true)
    val lecturasReales = maxOf(libro.lecturasCount, if (esTerminado) 1 else 0)
    val yaLeido = esTerminado || lecturasReales > 0
    val estrellasActuales = libro.valoracion?.let { it / 2f }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookPaper)
    ) {
        // --- BARRA SUPERIOR (TopBarType.SECONDARY) ---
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
                    text = { Text("Borrar", color = DangerRed, fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = DangerRed,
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
            // 1. CABECERA DEL LIBRO (Portada + Título + Chips + Tick de lecturas + Valoración)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                PortadaConEstado(libro = libro)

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
                        val totalPags = libro.totalPaginas ?: libro.paginas ?: 0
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

                    // Píldora de valoración (visible si ya se ha leído alguna vez o tiene valoración)
                    if (yaLeido || estrellasActuales != null) {
                        RatingBadgePill(
                            estrellas = estrellasActuales,
                            onClick = { mostrarSelectorValoracion = true }
                        )
                    }
                }
            }

            // 2. BARRA DE PROGRESO
            val (textoProgreso, porcentaje, ratio) = calcularDetalleProgreso(libro)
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

            // 3. TARJETA DE SINOPSIS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NootBookWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SINOPSIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NootBookMuted
                    )

                    val sinopsisTexto = libro.sinopsis?.takeIf { it.isNotBlank() }
                        ?: "Este libro aún no tiene sinopsis."

                    Text(
                        text = sinopsisTexto,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = if (libro.sinopsis.isNullOrBlank()) NootBookMuted else NootBookInk,
                        maxLines = if (sinopsisExpandida) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { layoutResult ->
                            if (!sinopsisExpandida) {
                                sinopsisTieneOverflow = layoutResult.hasVisualOverflow
                            }
                        }
                    )

                    if (!libro.sinopsis.isNullOrBlank() && (sinopsisTieneOverflow || sinopsisExpandida)) {
                        Text(
                            text = if (sinopsisExpandida) "Leer menos" else "Leer más",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NootBookBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { sinopsisExpandida = !sinopsisExpandida }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // 4. SECCIÓN DE RESEÑA (Visible si ya se ha terminado al menos una vez)
            if (yaLeido) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RESEÑA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NootBookMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { mostrarEditorResena = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = NootBookWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                    ) {
                        Text(
                            text = libro.resena?.takeIf { it.isNotBlank() } ?: "Escribir una reseña",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = if (libro.resena.isNullOrBlank()) NootBookMuted else NootBookInk,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            }

            // 5. TARJETA DE FECHAS
            FechasResumenCard(libro = libro, lecturasReales = lecturasReales)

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

    // --- BOTTOM SHEET: SELECTOR DE VALORACIÓN (MEDIAS ESTRELLAS) ---
    if (mostrarSelectorValoracion) {
        ValoracionBottomSheet(
            valoracionInicial = estrellasActuales,
            onDismiss = { mostrarSelectorValoracion = false },
            onValoracionChanged = { nuevaNota ->
                viewModel.actualizarValoracion(nuevaNota)
            },
            onQuitarValoracion = {
                viewModel.actualizarValoracion(null)
                mostrarSelectorValoracion = false
            }
        )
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
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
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
private fun PortadaConEstado(libro: Libro) {
    val (etiquetaEstado, iconoEstado, colorPill) = getEstadoVisualInfo(libro.estado)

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
            .background(GoldBadgeBg)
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
    lecturasReales: Int
) {
    val esTerminado = libro.estado.equals("TERMINADO", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NootBookWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        if (esTerminado) {
            val inicio = libro.fechaInicio ?: libro.creadoEn
            val fin = libro.fechaFin ?: System.currentTimeMillis()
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
            val inicio = libro.fechaInicio ?: libro.creadoEn
            val ultima = libro.ultimaLectura ?: inicio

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
        Text(
            text = etiqueta,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = NootBookMuted
        )
        Text(
            text = valor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NootBookInk
        )
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                fontSize = 11.sp,
                color = NootBookMuted
            )
        }
    }
}

@Composable
private fun DashedEscribirNotaCard(onClick: () -> Unit) {
    val dashColor = NootBookMuted.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = dashColor,
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }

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
                text = "Escribir una nota",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = NootBookBlue
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ValoracionBottomSheet(
    valoracionInicial: Float?,
    onDismiss: () -> Unit,
    onValoracionChanged: (Float?) -> Unit,
    onQuitarValoracion: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var ratingActual by remember(valoracionInicial) {
        mutableFloatStateOf(valoracionInicial ?: 0f)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NootBookWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "TU VALORACIÓN",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = NootBookMuted
            )

            Text(
                text = String.format(Locale("es", "ES"), "%.1f", ratingActual),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = NootBookInk
            )

            SelectorValoracionEstrellas(
                valoracion = ratingActual,
                onValoracionChange = { nueva ->
                    ratingActual = nueva
                    onValoracionChanged(if (nueva <= 0f) null else nueva)
                },
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = if (ratingActual > 0f) obtenerTextoValoracion(ratingActual) else "Sin valorar",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (ratingActual > 0f) NootBookGold else NootBookMuted
            )

            Text(
                text = "Desliza el dedo o pulsa varias veces para ajustar",
                fontSize = 12.sp,
                color = NootBookMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = {
                    ratingActual = 0f
                    onQuitarValoracion()
                }
            ) {
                Text(
                    text = "Quitar valoración",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DangerRed
                )
            }
        }
    }
}

private fun getEstadoVisualInfo(estado: String): Triple<String, ImageVector, Color> {
    return when (estado.uppercase()) {
        "TERMINADO" -> Triple("Terminado", Icons.Default.Check, EstadoTerminado)
        "LEYENDO" -> Triple("Leyendo", Icons.Default.PlayArrow, EstadoLeyendo)
        "PAUSA" -> Triple("En Pausa", Icons.Default.Pause, EstadoPausa)
        "ABANDONADO" -> Triple("Abandonado", Icons.Default.Close, EstadoAbandonado)
        else -> Triple("Pendiente", Icons.Default.Schedule, EstadoPendiente)
    }
}

private fun calcularDetalleProgreso(libro: Libro): Triple<String, Int, Float> {
    return if (libro.tipoProgreso.equals("CAPITULOS", ignoreCase = true)) {
        val total = libro.totalCapitulos ?: 0
        val actual = libro.capituloActual
        val ratio = if (total > 0) (actual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val porcentaje = (ratio * 100).toInt()
        val texto = if (total > 0) "$actual capítulos leídos de $total" else "$actual capítulos leídos"
        Triple(texto, porcentaje, ratio)
    } else {
        val total = libro.totalPaginas ?: libro.paginas ?: 0
        val actual = libro.paginaActual
        val ratio = if (total > 0) (actual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val porcentaje = (ratio * 100).toInt()
        val texto = if (total > 0) "$actual páginas leídas de $total" else "$actual páginas leídas"
        Triple(texto, porcentaje, ratio)
    }
}

private fun formatearFechaCorta(millis: Long): String {
    return try {
        val sdf = SimpleDateFormat("d MMM yyyy", Locale("es", "ES"))
        sdf.format(Date(millis)).replace(".", "")
    } catch (e: Exception) {
        ""
    }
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
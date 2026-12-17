package eus.julen.nootbook.ui.screens

import android.R.attr.maxHeight
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import eus.julen.nootbook.R
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import eus.julen.nootbook.ui.theme.NootBookLightBlue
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
    var mostrarSheetValoracionYResena by remember { mutableStateOf(false) }
    var mostrarDialogoBorrar by remember { mutableStateOf(false) }
    var sinopsisExpandida by remember { mutableStateOf(false) }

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

    val estrellasActuales = libro.valoracion?.let { it / 2f }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookBlue)
    ) {
        val totalScreenHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
        // --- BLOQUE AZUL SUPERIOR (HERO) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            // TopBar en azul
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

            // Cabecera (Portada + Título + Autor + Metadatos + Valoración + Barra de Progreso)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PortadaConEstado(libro = libro, lectura = lecturaActiva)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = libro.titulo,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = NootBookWhite
                        )

                        libro.autor?.takeIf { it.isNotBlank() }?.let { autor ->
                            Text(
                                text = autor,
                                fontSize = 15.sp,
                                color = NootBookLightBlue
                            )
                        }

                        // Píldoras de metadatos (Género, Idioma, Páginas)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            libro.genero?.takeIf { it.isNotBlank() }?.let { genero ->
                                MetadataPillHero(texto = genero)
                            }
                            libro.idioma?.takeIf { it.isNotBlank() }?.let { idioma ->
                                MetadataPillHero(texto = idioma)
                            }
                            val totalPags = libro.totalPaginas ?: 0
                            if (totalPags > 0) {
                                val pagsFormateadas = NumberFormat.getIntegerInstance(Locale("es", "ES")).format(totalPags)
                                MetadataPillHero(texto = "$pagsFormateadas págs.")
                            }
                        }

                        // Píldora de valoración
                        RatingBadgePillHero(
                            estrellas = estrellasActuales,
                            onClick = { mostrarSheetValoracionYResena = true }
                        )
                    }
                }

                // BARRA DE PROGRESO DENTRO DE LA SECCIÓN AZUL
                val (textoProgreso, porcentaje, ratio) = calcularDetalleProgreso(libro, lecturaActiva)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = textoProgreso,
                            fontSize = 14.sp,
                            color = NootBookLightBlue
                        )
                        Text(
                            text = "$porcentaje%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NootBookWhite
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(NootBookWhite.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(NootBookGold)
                        )
                    }
                }
            }
        }

        // --- SECCIÓN INFERIOR CLARA (BORDES SUPERIORES REDONDEADOS 28.dp) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = (totalScreenHeight - 250.dp).coerceAtLeast(400.dp))
                .clip(
                    RoundedCornerShape(
                        topStart = 28.dp,
                        topEnd = 28.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp
                    )
                )
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SINOPSIS
            libro.sinopsis?.takeIf { it.isNotBlank() }?.let { sinopsis ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.ficha_sinopsis),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NootBookMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sinopsisExpandida = !sinopsisExpandida }
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = sinopsis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp,
                            maxLines = if (sinopsisExpandida) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (sinopsis.length > 120) {
                            Text(
                                text = if (sinopsisExpandida) stringResource(R.string.ficha_mostrar_menos) else stringResource(R.string.ficha_leer_mas),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NootBookBlue
                            )
                        }
                    }
                }
            }

            // RESEÑA / MI OPINIÓN
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.ficha_tu_resena),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NootBookMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                val tieneResena = !libro.resena.isNullOrBlank()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mostrarSheetValoracionYResena = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                ) {
                    if (tieneResena) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RateReview,
                                    contentDescription = null,
                                    tint = NootBookBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.ficha_tu_opinion),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = NootBookBlue
                                )
                            }

                            Text(
                                text = "“${libro.resena.orEmpty()}”",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 22.sp
                            )

                            Text(
                                text = stringResource(R.string.ficha_pulsa_editar_resena),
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
                                text = stringResource(R.string.ficha_resena_prompt),
                                fontSize = 13.sp,
                                color = NootBookMuted
                            )
                        }
                    }
                }
            }

            // TARJETA DE FECHAS
            FechasResumenCard(libro = libro, lectura = lecturaActiva)

            // NOTAS DE ESTE LIBRO
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.ficha_notas_libro),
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
    }

    // --- BOTTOM SHEET UNIFICADO: VALORACIÓN Y RESEÑA ---
    if (mostrarSheetValoracionYResena) {
        val estrellasVal = estrellasActuales ?: 0f
        var textoResena by remember(libro.resena) { mutableStateOf(libro.resena ?: "") }

        ModalBottomSheet(
            onDismissRequest = { mostrarSheetValoracionYResena = false },
            containerColor = NootBookWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cabecera con botón de cerrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.ficha_valoracion_opinion),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NootBookMuted,
                        letterSpacing = 1.sp
                    )

                    IconButton(onClick = { mostrarSheetValoracionYResena = false }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.btn_cancelar),
                            tint = NootBookMuted
                        )
                    }
                }

                Text(
                    text = libro.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                // 1. Selector de Estrellas con número y descripción
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val textoNumero = String.format(Locale("es", "ES"), "%.1f", estrellasVal)
                    Text(
                        text = if (estrellasVal > 0f) textoNumero else "-",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    SelectorValoracionEstrellas(
                        valoracion = estrellasVal,
                        onValoracionChange = { nuevaNota ->
                            viewModel.actualizarValoracion(nuevaNota)
                        }
                    )

                    Text(
                        text = obtenerTextoValoracion(estrellasVal),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                HorizontalDivider(
                    color = NootBookSage.copy(alpha = 0.5f),
                    thickness = 1.dp
                )

                // 2. Campo de Reseña
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.ficha_tu_resena),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NootBookMuted
                    )

                    OutlinedTextField(
                        value = textoResena,
                        onValueChange = { textoResena = it },
                        placeholder = { Text(stringResource(R.string.ficha_resena_prompt)) },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NootBookBlue,
                            unfocusedBorderColor = NootBookMuted.copy(alpha = 0.4f),
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. Botones de Acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (estrellasActuales != null || !libro.resena.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                viewModel.actualizarValoracion(null)
                                viewModel.guardarResena("")
                                mostrarSheetValoracionYResena = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.btn_limpiar), color = NootBookRed, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.guardarResena(textoResena)
                            mostrarSheetValoracionYResena = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NootBookBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.btn_guardar), color = NootBookWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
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

@Composable
private fun PortadaConEstado(libro: Libro, lectura: Lectura?) {
    val (etiquetaEstado, iconoEstado, colorPill) = getEstadoVisualInfo(lectura?.estado)

    Box(
        modifier = Modifier
            .width(145.dp)
            .aspectRatio(0.68f)
            .clip(RoundedCornerShape(12.dp))
            .background(NootBookRed)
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
private fun MetadataPillHero(texto: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(NootBookWhite.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = texto,
            fontSize = 13.sp,
            color = NootBookWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RatingBadgePillHero(
    estrellas: Float?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NootBookGold.copy(alpha = 0.22f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = NootBookGold,
            modifier = Modifier.size(18.dp)
        )

        if (estrellas != null) {
            val textoNota = String.format(Locale("es", "ES"), "%.1f", estrellas)
            Text(
                text = textoNota,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NootBookWhite
            )
            Text(
                text = "|",
                fontSize = 14.sp,
                color = NootBookWhite.copy(alpha = 0.6f)
            )
            Text(
                text = obtenerTextoValoracion(estrellas),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = NootBookWhite
            )
        } else {
            Text(
                text = "Valorar libro",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = NootBookWhite
            )
        }
    }
}

@Composable
private fun FechasResumenCard(
    libro: Libro,
    lectura: Lectura?
) {
    val esTerminado = lectura?.estado == ReadingStatus.FINISHED

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
            if (subtitulo != null) {
                Box(
                    modifier = Modifier
                        .size(2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = valor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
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
            .background(MaterialTheme.colorScheme.surface)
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

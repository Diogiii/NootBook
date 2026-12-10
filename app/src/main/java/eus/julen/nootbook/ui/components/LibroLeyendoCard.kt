package eus.julen.nootbook.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.ui.theme.EstadoTerminado
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookWhite
import java.io.File
import java.util.concurrent.TimeUnit

@Composable
fun LibroLeyendoCard(
    libro: Libro,
    lectura: Lectura?,
    totalLecturasCompletadas: Int = 0,
    onRegistrarSesionClick: () -> Unit,
    onAddNotaClick: () -> Unit,
    onEditarLibroClick: () -> Unit,
    onPausarClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLibroClick: () -> Unit = {}
) {
    val (textoProgreso, progresoFloat) = calcularProgresoLibro(libro, lectura)
    val subtitulo = listOfNotNull(
        libro.autor?.takeIf { it.isNotBlank() },
        libro.genero?.takeIf { it.isNotBlank() }
    ).joinToString(" • ")

    var menuExpanded by remember(libro.id) { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NootBookWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Bloque superior: Portada + Datos de lectura
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Portada
                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .aspectRatio(0.68f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NootBookBlue)
                        .clickable { onLibroClick() }
                ) {
                    if (!libro.portadaUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(
                                    libro.portadaUri.let { path ->
                                        if (path.startsWith("content://")) Uri.parse(path) else File(path)
                                    }
                                )
                                .crossfade(true)
                                .build(),
                            contentDescription = libro.titulo,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = libro.titulo,
                            color = NootBookWhite,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        )
                    }
                }

                // Información del libro
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = libro.titulo,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                            color = NootBookInk,
                            minLines = 2,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 4.dp)
                                .clickable { onLibroClick() }
                        )

                        // Botón de 3 puntos + Menú desplegable anclado
                        Box {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "Opciones del libro",
                                tint = NootBookMuted,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .clickable { menuExpanded = true }
                            )

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = NootBookWhite
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Editar libro", color = NootBookInk) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = NootBookInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onEditarLibroClick()
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Pausar lectura", color = NootBookInk) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Pause,
                                            contentDescription = null,
                                            tint = NootBookInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onPausarClick()
                                    }
                                )
                            }
                        }
                    }

                    if (subtitulo.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitulo,
                            fontSize = 12.sp,
                            color = NootBookMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = textoProgreso,
                            fontSize = 13.sp,
                            color = NootBookMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (totalLecturasCompletadas > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EstadoTerminado.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Lecturas previas",
                                    tint = EstadoTerminado,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${totalLecturasCompletadas}x",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EstadoTerminado
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(NootBookPaper)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progresoFloat)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(NootBookBlue)
                            )
                        }

                        Text(
                            text = "${(progresoFloat * 100).toInt()}%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NootBookInk
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val fechaUltima = lectura?.ultimaLectura ?: lectura?.fechaInicio ?: libro.creadoEn
                    Text(
                        text = "Última lectura: ${formatearTiempoRelativo(fechaUltima)}",
                        fontSize = 12.sp,
                        color = NootBookMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila inferior de botones: Registrar sesión + Añadir nota
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRegistrarSesionClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NootBookBlue,
                        contentColor = NootBookWhite
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Registrar sesión",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = onAddNotaClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NootBookBlue.copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Escribir nota",
                        tint = NootBookBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun calcularProgresoLibro(libro: Libro, lectura: Lectura?): Pair<String, Float> {
    if (lectura == null) return "Sin empezar" to 0f
    return if (lectura.tipoProgreso == TrackingMode.CHAPTERS) {
        val capituloActual = lectura.capituloActual ?: 0
        val total = libro.totalCapitulos ?: 0
        val ratio = if (total > 0) (capituloActual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val texto = when {
            total > 0 -> "Capítulo $capituloActual de $total"
            capituloActual > 0 -> "Capítulo $capituloActual"
            else -> "Sin empezar"
        }
        texto to ratio
    } else {
        val paginaActual = lectura.paginaActual ?: 0
        val total = libro.totalPaginas ?: 0
        val ratio = if (total > 0) (paginaActual.toFloat() / total).coerceIn(0f, 1f) else 0f
        val texto = when {
            total > 0 -> "Página $paginaActual de $total"
            paginaActual > 0 -> "Página $paginaActual"
            else -> "Sin empezar"
        }
        texto to ratio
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

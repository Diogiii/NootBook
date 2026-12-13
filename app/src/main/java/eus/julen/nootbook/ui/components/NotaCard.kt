package eus.julen.nootbook.ui.components

import android.net.Uri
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.data.local.relation.NotaConLibro
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookRed
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.theme.TagCita
import eus.julen.nootbook.ui.theme.TagPensamiento
import eus.julen.nootbook.ui.theme.TagPregunta
import eus.julen.nootbook.ui.theme.TagResumen
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RibbonTailShape(private val notchSize: Dp = 8.dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val notchPx = with(density) { notchSize.toPx() }
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - notchPx, size.height / 2f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun NotaCard(
    notaConLibro: NotaConLibro,
    onTickClick: () -> Unit,
    onFavoritoClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCopyClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onResetLecturasClick: (() -> Unit)? = null
) {
    val nota = notaConLibro.nota
    val libro = notaConLibro.libro
    var menuExpanded by remember(nota.id) { mutableStateOf(false) }
    var mostrarConfirmacionBorrar by remember(nota.id) { mutableStateOf(false) }
    var mostrarConfirmacionRestablecer by remember(nota.id) { mutableStateOf(false) }

    val fechaFormateada = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("es-ES"))
        .format(Date(nota.creadoEn))

    val colorPortada = when (libro.id % 4) {
        0 -> TagPensamiento
        1 -> TagCita
        2 -> TagResumen
        else -> TagPregunta
    }

    val tipoNormalizado = nota.tipo?.uppercase().orEmpty()
    val colorEtiqueta = when {
        tipoNormalizado.contains("CITA") -> TagCita
        tipoNormalizado.contains("RESUMEN") -> TagResumen
        tipoNormalizado.contains("PENSAMIENTO") -> TagPensamiento
        tipoNormalizado.contains("PREGUNTA") -> TagPregunta
        else -> TagResumen
    }

    val esCita = tipoNormalizado.contains("CITA")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 8.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                val endPaddingCabecera = if (!nota.tipo.isNullOrBlank()) 84.dp else 0.dp

                // Cabecera (Portada, Título y Autor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = endPaddingCabecera),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colorPortada)
                    ) {
                        if (!libro.portadaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(
                                        libro.portadaUri.let { path ->
                                            if (path.startsWith("content://")) {
                                                Uri.parse(path)
                                            } else {
                                                File(path)
                                            }
                                        }
                                    )
                                    .crossfade(true)
                                    .build(),
                                contentDescription = libro.titulo,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = libro.titulo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        libro.autor?.let { autor ->
                            Text(
                                text = autor,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = fechaFormateada,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = nota.contenido,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = if (esCita) FontStyle.Italic else FontStyle.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Barra de Acciones Inferior
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Izquierda: Tick, Favorito, Copiar
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onTickClick() }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Incrementar lecturas",
                                tint = NootBookBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${nota.lecturasCount}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NootBookBlue
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onFavoritoClick() }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (nota.favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorito",
                                tint = if (nota.favorito) NootBookRed else NootBookMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (onCopyClick != null) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onCopyClick() }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copiar texto",
                                    tint = NootBookMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Derecha: Compartir, Opciones
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onShareClick != null) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onShareClick() }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Compartir",
                                    tint = NootBookMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (onEditClick != null || onDeleteClick != null || onResetLecturasClick != null) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { menuExpanded = true }
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreHoriz,
                                        contentDescription = "Más opciones",
                                        tint = NootBookMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    containerColor = NootBookWhite,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    if (onResetLecturasClick != null) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Restablecer lecturas",
                                                    color = NootBookInk,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Restore,
                                                    contentDescription = null,
                                                    tint = NootBookInk,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                mostrarConfirmacionRestablecer = true
                                            }
                                        )
                                    }

                                    if (onEditClick != null) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Editar",
                                                    color = NootBookInk,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            },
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
                                                onEditClick()
                                            }
                                        )
                                    }

                                    if (onDeleteClick != null) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Borrar",
                                                    color = NootBookRed,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            },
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
                                                mostrarConfirmacionBorrar = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ribbon / Listón sobresaliendo del borde derecho
        nota.tipo?.let { tipo ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 12.dp, y = 16.dp)
                    .clip(RibbonTailShape(notchSize = 8.dp))
                    .background(colorEtiqueta)
                    .padding(start = 10.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tipo,
                    color = NootBookWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (mostrarConfirmacionBorrar && onDeleteClick != null) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionBorrar = false },
            containerColor = NootBookWhite,
            title = {
                Text(
                    text = "Borrar nota",
                    fontWeight = FontWeight.Bold,
                    color = NootBookInk
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar esta nota? Esta acción no se puede deshacer.",
                    color = NootBookInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarConfirmacionBorrar = false
                        onDeleteClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NootBookRed
                    )
                ) {
                    Text("Borrar", color = NootBookWhite)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarConfirmacionBorrar = false }
                ) {
                    Text("Cancelar", color = NootBookMuted)
                }
            }
        )
    }

    if (mostrarConfirmacionRestablecer && onResetLecturasClick != null) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionRestablecer = false },
            containerColor = NootBookWhite,
            title = {
                Text(
                    text = "Restablecer lecturas",
                    fontWeight = FontWeight.Bold,
                    color = NootBookInk
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres volver a poner a cero el contador de lecturas de esta nota?",
                    color = NootBookInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarConfirmacionRestablecer = false
                        onResetLecturasClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NootBookBlue
                    )
                ) {
                    Text("Restablecer", color = NootBookWhite)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarConfirmacionRestablecer = false }
                ) {
                    Text("Cancelar", color = NootBookMuted)
                }
            }
        )
    }
}
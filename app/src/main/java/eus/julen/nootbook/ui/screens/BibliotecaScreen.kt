package eus.julen.nootbook.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.data.local.entity.ReadingStatus
import eus.julen.nootbook.data.local.relation.LibroConLecturas
import eus.julen.nootbook.ui.components.EmptyStateCard
import eus.julen.nootbook.ui.components.FiltroBibliotecaBottomSheet
import eus.julen.nootbook.ui.components.TopBar
import eus.julen.nootbook.ui.components.TopBarType
import eus.julen.nootbook.ui.theme.EstadoAbandonado
import eus.julen.nootbook.ui.theme.EstadoAbandonadoBg
import eus.julen.nootbook.ui.theme.EstadoLeyendo
import eus.julen.nootbook.ui.theme.EstadoLeyendoBg
import eus.julen.nootbook.ui.theme.EstadoPausa
import eus.julen.nootbook.ui.theme.EstadoPausaBg
import eus.julen.nootbook.ui.theme.EstadoPendiente
import eus.julen.nootbook.ui.theme.EstadoPendienteBg
import eus.julen.nootbook.ui.theme.EstadoTerminado
import eus.julen.nootbook.ui.theme.EstadoTerminadoBg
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
import eus.julen.nootbook.ui.viewmodels.BibliotecaViewModel
import eus.julen.nootbook.ui.viewmodels.EstadoOption
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliotecaScreen(
    modifier: Modifier = Modifier,
    viewModel: BibliotecaViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onLibroClick: (Int) -> Unit = {},
    onAddLibroClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filtros = uiState.filtrosState
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookBlue)
    ) {
        // --- BLOQUE HERO AZUL SUPERIOR (INCLUYE TOPBAR, BUSCADOR Y CHIPS DE FILTRO) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            TopBar(
                title = "Biblioteca",
                type = TopBarType.MAIN
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 1. Buscador con botón de ajuste
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filtros.busquedaQuery,
                    onValueChange = { viewModel.onBusquedaChanged(it) },
                    placeholder = {
                        Text(text = "Buscar en tu biblioteca...", color = NootBookLightBlue, fontSize = 14.sp)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = NootBookLightBlue
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NootBookWhite.copy(alpha = 0.15f),
                        unfocusedContainerColor = NootBookWhite.copy(alpha = 0.15f),
                        focusedBorderColor = NootBookLightBlue,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = NootBookWhite,
                        unfocusedTextColor = NootBookWhite
                    ),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { viewModel.toggleMostrarFiltros(true) },
                    modifier = Modifier
                        .background(
                            if (filtros.totalFiltrosActivos > 0) NootBookGold else NootBookWhite.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filtrar",
                        tint = NootBookWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Barra de Chips y Botón Corazón
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botón Favoritos
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (filtros.soloFavoritos) NootBookRed else NootBookWhite.copy(alpha = 0.2f))
                        .clickable {
                            viewModel.aplicarFiltros(filtros.copy(soloFavoritos = !filtros.soloFavoritos))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (filtros.soloFavoritos) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritos",
                        tint = NootBookWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Chip "Todos"
                val esTodos = filtros.estadosSeleccionados.isEmpty()
                FilterChip(
                    selected = esTodos,
                    onClick = {
                        viewModel.aplicarFiltros(filtros.copy(estadosSeleccionados = emptySet()))
                    },
                    label = { Text(text = "Todos", fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = NootBookWhite.copy(alpha = 0.15f),
                        labelColor = NootBookWhite,
                        selectedContainerColor = NootBookWhite,
                        selectedLabelColor = NootBookBlue
                    )
                )

                // Chips de Estado
                EstadoOption.entries.forEach { estado ->
                    val isSelected = filtros.estadosSeleccionados.size == 1 && filtros.estadosSeleccionados.contains(estado)
                    val (colorEstado, _) = getEstadoOptionColors(estado)

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val nuevoEstadoSet = if (isSelected) emptySet() else setOf(estado)
                            viewModel.aplicarFiltros(filtros.copy(estadosSeleccionados = nuevoEstadoSet))
                        },
                        label = {
                            Text(
                                text = estado.state,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NootBookWhite.copy(alpha = 0.15f),
                            labelColor = NootBookWhite,
                            selectedContainerColor = colorEstado,
                            selectedLabelColor = NootBookWhite
                        )
                    )
                }
            }
        }

        // --- SECCIÓN INFERIOR CLARA CON BORDES SUPERIORES REDONDEADOS (28.dp) ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(
                    RoundedCornerShape(
                        topStart = 28.dp,
                        topEnd = 28.dp,
                        bottomStart = 0.dp,
                        bottomEnd = 0.dp
                    )
                )
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Grid Principal de Libros (3 Columnas)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                val soloPendientes = filtros.estadosSeleccionados.size == 1 &&
                        filtros.estadosSeleccionados.any {
                            it == EstadoOption.PENDIENTE || it.name.equals("PENDIENTE", ignoreCase = true)
                        }

                if (soloPendientes && uiState.listaLibros.isNotEmpty()) {
                    item(span = { GridItemSpan(3) }) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val libroAleatorio = uiState.listaLibros.randomOrNull()
                                    libroAleatorio?.let { onLibroClick(it.libro.id) }
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = NootBookBlue)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Casino,
                                    contentDescription = null,
                                    tint = NootBookWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = "Elegir libro aleatoriamente",
                                        color = NootBookWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Deja que la app decida qué leer",
                                        color = NootBookSage,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.listaLibros.isEmpty()) {
                    item(span = { GridItemSpan(3) }) {
                        Spacer(modifier = Modifier.height(24.dp))

                        val hayFiltrosOFirmaBuscador = filtros.busquedaQuery.isNotBlank() || filtros.totalFiltrosActivos > 0

                        EmptyStateCard(
                            icon = Icons.Outlined.AutoStories,
                            title = if (hayFiltrosOFirmaBuscador) {
                                "Sin resultados"
                            } else {
                                "Tu biblioteca está vacía"
                            },
                            description = if (hayFiltrosOFirmaBuscador) {
                                "No encontramos ningún libro que coincida con tus criterios."
                            } else {
                                "¡Añade tu primer libro para empezar a gestionar tus lecturas!"
                            },
                            buttonText = if (hayFiltrosOFirmaBuscador) {
                                "Limpiar filtros"
                            } else {
                                "Añadir libro"
                            },
                            onButtonClick = {
                                if (hayFiltrosOFirmaBuscador) {
                                    viewModel.restablecerFiltros()
                                } else {
                                    onAddLibroClick()
                                }
                            }
                        )
                    }
                } else {
                    items(
                        items = uiState.listaLibros,
                        key = { item -> item.libro.id }
                    ) { item ->
                        LibroGridItem(
                            item = item,
                            onClick = { onLibroClick(item.libro.id) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.mostrarBottomSheetFiltros) {
        FiltroBibliotecaBottomSheet(
            sheetState = sheetState,
            filtrosActuales = filtros,
            totalLibrosFiltrados = uiState.listaLibros.size,
            onDismissRequest = { viewModel.toggleMostrarFiltros(false) },
            onAplicarFiltros = { nuevosFiltros -> viewModel.aplicarFiltros(nuevosFiltros) },
            onRestablecerFiltros = { viewModel.restablecerFiltros() }
        )
    }
}

@Composable
fun LibroGridItem(
    item: LibroConLecturas,
    onClick: () -> Unit
) {
    val libro = item.libro
    val lecturas = item.lecturas
    val ultimaLectura = lecturas.maxByOrNull { it.ultimaLectura ?: it.fechaInicio ?: 0L }

    val estadoActual = ultimaLectura?.estado ?: ReadingStatus.TO_READ

    val colorPortada = when (estadoActual) {
        ReadingStatus.READING -> EstadoLeyendo
        ReadingStatus.PAUSED -> EstadoPausa
        ReadingStatus.FINISHED -> EstadoTerminado
        ReadingStatus.DROPPED -> EstadoAbandonado
        ReadingStatus.TO_READ -> EstadoPendiente
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(8.dp))
                .background(colorPortada)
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
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1f)
                        .clip(RoundedCornerShape(6.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    Text(
                        text = libro.titulo,
                        color = NootBookWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }

            // Insignia de estado actual (Invertido: exterior color intenso, interior icono blanco)
            val (iconEstado, colorBgEstado, colorIconoEstado) = when (estadoActual) {
                ReadingStatus.READING -> Triple(Icons.Default.PlayArrow, EstadoLeyendo, NootBookWhite)
                ReadingStatus.PAUSED -> Triple(Icons.Default.Pause, EstadoPausa, NootBookWhite)
                ReadingStatus.FINISHED -> Triple(Icons.Default.Check, EstadoTerminado, NootBookWhite)
                ReadingStatus.DROPPED -> Triple(Icons.Default.OutlinedFlag, EstadoAbandonado, NootBookWhite)
                ReadingStatus.TO_READ -> Triple(Icons.Default.Schedule, EstadoPendiente, NootBookWhite)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(colorBgEstado)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = iconEstado,
                    contentDescription = null,
                    tint = colorIconoEstado,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = libro.titulo,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = NootBookInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        libro.autor?.let { autor ->
            Text(
                text = autor,
                style = MaterialTheme.typography.bodySmall,
                color = NootBookMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun getEstadoOptionColors(estado: EstadoOption): Pair<Color, Color> {
    return when (estado) {
        EstadoOption.PENDIENTE -> EstadoPendiente to EstadoPendienteBg
        EstadoOption.LEYENDO -> EstadoLeyendo to EstadoLeyendoBg
        EstadoOption.PAUSA -> EstadoPausa to EstadoPausaBg
        EstadoOption.TERMINADO -> EstadoTerminado to EstadoTerminadoBg
        EstadoOption.ABANDONADO -> EstadoAbandonado to EstadoAbandonadoBg
    }
}

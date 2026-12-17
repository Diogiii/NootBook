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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import eus.julen.nootbook.R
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
import eus.julen.nootbook.ui.viewmodels.OrdenBibliotecaOption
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
        // --- BLOQUE HERO AZUL SUPERIOR ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            TopBar(
                title = stringResource(R.string.nav_biblioteca),
                type = TopBarType.MAIN
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 1. Buscador con botón de filtro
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
                        Text(text = stringResource(R.string.biblio_buscar_placeholder), color = NootBookLightBlue, fontSize = 14.sp)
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
                            if (filtros.tieneFiltrosAvanzadosActivos) NootBookGold else NootBookWhite.copy(alpha = 0.15f),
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

            // 2. Barra de Chips de Estado y Favoritos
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
                    label = { Text(text = stringResource(R.string.biblio_todos), fontSize = 13.sp) },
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

        // --- SECCIÓN INFERIOR CLARA (BORDES SUPERIORES REDONDEADOS 28.dp) ---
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
            var mostrarMenuOrden by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxSize()) {
                // Fila superior: Contador de libros a la izquierda + "Ordenar por: X ▾" a la derecha
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.listaLibros.size == 1) "1 libro" else "${uiState.listaLibros.size} libros",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NootBookMuted
                    )

                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { mostrarMenuOrden = true }
                                .padding(vertical = 4.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ordenar por: ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NootBookMuted
                            )
                            Text(
                                text = obtenerEtiquetaOrdenBiblio(filtros.ordenSeleccionado, filtros.ordenAscendente),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = NootBookBlue
                            )
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = NootBookBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = mostrarMenuOrden,
                            onDismissRequest = { mostrarMenuOrden = false },
                            containerColor = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Text(
                                text = "ORDENAR POR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NootBookMuted,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )

                            val opciones = listOf(
                                Pair(OrdenBibliotecaOption.ANADIDO, false) to "Más recientes",
                                Pair(OrdenBibliotecaOption.ANADIDO, true) to "Más antiguos",
                                null to "",
                                Pair(OrdenBibliotecaOption.TITULO, true) to "Nombre (A–Z)",
                                Pair(OrdenBibliotecaOption.TITULO, false) to "Nombre (Z–A)",
                                null to "",
                                Pair(OrdenBibliotecaOption.AUTOR, true) to "Autor (A–Z)",
                                null to "",
                                Pair(OrdenBibliotecaOption.VALORACION, false) to "Mejor valorados",
                                Pair(OrdenBibliotecaOption.VALORACION, true) to "Peor valorados"
                            )

                            opciones.forEach { item ->
                                if (item.first == null) {
                                    HorizontalDivider(color = NootBookSage.copy(alpha = 0.5f), thickness = 1.dp)
                                } else {
                                    val (orden, asc) = item.first!!
                                    val esSeleccionado = filtros.ordenSeleccionado == orden && filtros.ordenAscendente == asc

                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = item.second,
                                                    fontWeight = if (esSeleccionado) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (esSeleccionado) NootBookBlue else MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 14.sp
                                                )
                                                if (esSeleccionado) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = NootBookBlue,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        },
                                        modifier = Modifier.background(
                                            if (esSeleccionado) NootBookBlue.copy(alpha = 0.1f) else Color.Transparent
                                        ),
                                        onClick = {
                                            mostrarMenuOrden = false
                                            viewModel.aplicarFiltros(filtros.copy(ordenSeleccionado = orden, ordenAscendente = asc))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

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
                                            text = stringResource(R.string.biblio_elegir_aleatorio),
                                            color = NootBookWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = stringResource(R.string.biblio_aleatorio_desc),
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
                                    stringResource(R.string.biblio_sin_resultados)
                                } else {
                                    stringResource(R.string.biblio_vacia)
                                },
                                description = if (hayFiltrosOFirmaBuscador) {
                                    stringResource(R.string.biblio_sin_resultados_desc)
                                } else {
                                    stringResource(R.string.biblio_vacia_desc)
                                },
                                buttonText = if (hayFiltrosOFirmaBuscador) {
                                    stringResource(R.string.biblio_limpiar_filtros)
                                } else {
                                    stringResource(R.string.home_anadir_libro)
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
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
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

fun getEstadoOptionColors(estado: EstadoOption): Pair<Color, Color> {
    return when (estado) {
        EstadoOption.PENDIENTE -> EstadoPendiente to EstadoPendienteBg
        EstadoOption.LEYENDO -> EstadoLeyendo to EstadoLeyendoBg
        EstadoOption.PAUSA -> EstadoPausa to EstadoPausaBg
        EstadoOption.TERMINADO -> EstadoTerminado to EstadoTerminadoBg
        EstadoOption.ABANDONADO -> EstadoAbandonado to EstadoAbandonadoBg
    }
}

private fun obtenerEtiquetaOrdenBiblio(opcion: OrdenBibliotecaOption, ascendente: Boolean): String {
    return when (opcion) {
        OrdenBibliotecaOption.ANADIDO, OrdenBibliotecaOption.FECHA_LECTURA -> {
            if (ascendente) "Más antiguos" else "Más recientes"
        }
        OrdenBibliotecaOption.TITULO -> {
            if (ascendente) "Nombre (A–Z)" else "Nombre (Z–A)"
        }
        OrdenBibliotecaOption.AUTOR -> {
            if (ascendente) "Autor (A–Z)" else "Autor (Z–A)"
        }
        OrdenBibliotecaOption.VALORACION -> {
            if (ascendente) "Peor valorados" else "Mejor valorados"
        }
        OrdenBibliotecaOption.PAGINAS -> {
            if (ascendente) "Menos páginas" else "Más páginas"
        }
    }
}

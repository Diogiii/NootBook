package eus.julen.nootbook.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import eus.julen.nootbook.R
import eus.julen.nootbook.ui.components.EmptyStateCard
import eus.julen.nootbook.ui.components.FiltrosNotasBottomSheet
import eus.julen.nootbook.ui.components.NotaCard
import eus.julen.nootbook.ui.components.TopBar
import eus.julen.nootbook.ui.components.TopBarType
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
import eus.julen.nootbook.ui.viewmodels.NotasViewModel
import eus.julen.nootbook.ui.viewmodels.OrdenNotasOption

private fun obtenerEtiquetaOrdenNotas(opcion: OrdenNotasOption): String {
    return when (opcion) {
        OrdenNotasOption.MAS_RECIENTES -> "Más recientes"
        OrdenNotasOption.MAS_ANTIGUAS -> "Más antiguas"
        OrdenNotasOption.LIBRO_Y_CAPITULO -> "Libro (A–Z)"
        OrdenNotasOption.MAS_LEIDAS -> "Más leídas"
        OrdenNotasOption.MENOS_LEIDAS -> "Menos leídas"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotasScreen(
    modifier: Modifier = Modifier,
    viewModel: NotasViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onNotaClick: (Int) -> Unit = {},
    onAddNotaClick: () -> Unit = {},
    onEditarNotaClick: (Int) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current
    val filtros = uiState.filtrosState
    val soloFavoritas = filtros.soloFavoritas
    val hayFiltrosOBusqueda = uiState.busquedaQuery.isNotBlank() || filtros.totalFiltrosActivos > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NootBookBlue)
    ) {
        // --- BLOQUE HERO AZUL SUPERIOR (INCLUYE TOPBAR, BUSCADOR Y BOTONES) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            TopBar(
                title = stringResource(R.string.nav_notas),
                type = TopBarType.MAIN
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 1. Buscador arriba
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.busquedaQuery,
                    onValueChange = { viewModel.onBusquedaChanged(it) },
                    placeholder = {
                        Text(text = stringResource(R.string.notas_buscar_placeholder), color = NootBookLightBlue, fontSize = 14.sp)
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

            // 2. Tarjetas de Nota Aleatoria y Favoritas debajo del buscador
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    onClick = {
                        val aleatoria = viewModel.obtenerNotaAleatoria()
                        if (aleatoria != null) {
                            onNotaClick(aleatoria.nota.id)
                        } else {
                            Toast.makeText(
                                context,
                                R.string.notas_sin_notas_toast,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = NootBookWhite.copy(alpha = 0.15f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Casino,
                            contentDescription = null,
                            tint = NootBookGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.notas_nota_aleatoria),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NootBookWhite
                        )
                    }
                }

                Card(
                    onClick = { viewModel.onFavoritasClick() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (soloFavoritas) NootBookRed else NootBookWhite.copy(alpha = 0.15f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (soloFavoritas) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Notas favoritas",
                            tint = NootBookWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.notas_favoritas),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NootBookWhite
                        )
                    }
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
            var mostrarMenuOrden by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxSize()) {
                // Fila superior: Contador de notas a la izquierda + "Ordenar por: X ▾" a la derecha
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.listaNotas.size == 1) "1 nota" else "${uiState.listaNotas.size} notas",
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
                                text = obtenerEtiquetaOrdenNotas(filtros.ordenSeleccionado),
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

                            val opcionesNotas = listOf(
                                OrdenNotasOption.MAS_RECIENTES to "Más recientes",
                                OrdenNotasOption.MAS_ANTIGUAS to "Más antiguas",
                                null to "",
                                OrdenNotasOption.LIBRO_Y_CAPITULO to "Libro (A–Z)",
                                null to "",
                                OrdenNotasOption.MAS_LEIDAS to "Más leídas",
                                OrdenNotasOption.MENOS_LEIDAS to "Menos leídas"
                            )

                            opcionesNotas.forEach { item ->
                                if (item.first == null) {
                                    HorizontalDivider(color = NootBookSage.copy(alpha = 0.5f), thickness = 1.dp)
                                } else {
                                    val ordenOption = item.first!!
                                    val esSeleccionado = filtros.ordenSeleccionado == ordenOption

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
                                            viewModel.aplicarFiltros(filtros.copy(ordenSeleccionado = ordenOption))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.listaNotas.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 24.dp),
                    ) {
                        EmptyStateCard(
                            icon = Icons.Outlined.Edit,
                            title = if (hayFiltrosOBusqueda) {
                                stringResource(R.string.biblio_sin_resultados)
                            } else {
                                stringResource(R.string.notas_vacias)
                            },
                            description = if (hayFiltrosOBusqueda) {
                                stringResource(R.string.biblio_sin_resultados_desc)
                            } else {
                                stringResource(R.string.notas_vacias_desc)
                            },
                            buttonText = if (hayFiltrosOBusqueda) {
                                stringResource(R.string.biblio_limpiar_filtros)
                            } else {
                                stringResource(R.string.home_escribir_nota)
                            },
                            onButtonClick = {
                                if (hayFiltrosOBusqueda) {
                                    viewModel.onBusquedaChanged("")
                                    viewModel.restablecerFiltros()
                                } else if (uiState.hayLibros) {
                                    onAddNotaClick()
                                } else {
                                    Toast.makeText(
                                        context,
                                        R.string.notas_sin_libros_toast,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = uiState.listaNotas,
                            key = { item -> item.nota.id }
                        ) { item ->
                            NotaCard(
                                notaConLibro = item,
                                onTickClick = { viewModel.incrementarLecturas(item) },
                                onFavoritoClick = { viewModel.alternarFavorito(item) },
                                onEditClick = { onEditarNotaClick(item.nota.id) },
                                onDeleteClick = { viewModel.borrarNota(item.nota.id) },
                                onResetLecturasClick = { viewModel.restablecerLecturas(item) }
                            )
                        }
                    }
                }
            }
        }

        if (uiState.mostrarBottomSheetFiltros) {
            FiltrosNotasBottomSheet(
                sheetState = sheetState,
                filtrosActuales = uiState.filtrosState,
                totalNotasFiltradas = uiState.listaNotas.size,
                onDismissRequest = { viewModel.toggleMostrarFiltros(false) },
                onAplicarFiltros = { nuevosFiltros ->
                    viewModel.aplicarFiltros(nuevosFiltros)
                },
                onRestablecerFiltros = {
                    viewModel.restablecerFiltros()
                }
            )
        }
    }
}

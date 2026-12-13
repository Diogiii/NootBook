package eus.julen.nootbook.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.viewmodels.AppViewModelProvider
import eus.julen.nootbook.ui.viewmodels.NotasViewModel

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
                title = "Notas",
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
                        Text(text = "Buscar en tus notas...", color = NootBookLightBlue, fontSize = 14.sp)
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
                        aleatoria?.let { onNotaClick(it.nota.id) }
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
                            text = "Nota aleatoria",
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
                            text = "Favoritas",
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
            if (uiState.listaNotas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 24.dp),
                ) {
                    EmptyStateCard(
                        icon = Icons.Outlined.Edit,
                        title = if (hayFiltrosOBusqueda) {
                            "Sin resultados"
                        } else {
                            "Tus notas están vacías"
                        },
                        description = if (hayFiltrosOBusqueda) {
                            "No encontramos ninguna nota que coincida con tus criterios."
                        } else {
                            "¡Añade tu primera nota si algo te ha llamado la atención leyendo!"
                        },
                        buttonText = if (hayFiltrosOBusqueda) {
                            "Limpiar filtros"
                        } else {
                            "Escribir nota"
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
                                    "No hay libros en tu biblioteca",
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

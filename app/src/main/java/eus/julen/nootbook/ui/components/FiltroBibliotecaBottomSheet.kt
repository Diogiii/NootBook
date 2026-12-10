package eus.julen.nootbook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import eus.julen.nootbook.ui.viewmodels.EstadoOption
import eus.julen.nootbook.ui.viewmodels.FiltroBibliotecaState
import eus.julen.nootbook.ui.viewmodels.OrdenBibliotecaOption
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FiltroBibliotecaBottomSheet(
    sheetState: SheetState,
    filtrosActuales: FiltroBibliotecaState,
    totalLibrosFiltrados: Int,
    listaGeneros: List<String> = listOf("Novela histórica", "Ciencia ficción", "Ensayo", "Fantasía"),
    listaIdiomas: List<String> = listOf("Español", "Euskara", "English"),
    listaAnos: List<Int> = listOf(2026, 2025, 2024),
    onDismissRequest: () -> Unit,
    onAplicarFiltros: (FiltroBibliotecaState) -> Unit,
    onRestablecerFiltros: () -> Unit
) {
    var state by remember(filtrosActuales) { mutableStateOf(filtrosActuales) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = NootBookPaper
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Filtros",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NootBookInk
                    )

                    if (state.totalFiltrosActivos > 0) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3E7C4))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${state.totalFiltrosActivos} activos",
                                color = Color(0xFF7A5A18),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = NootBookInk
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // --- ESTADO ---
                SeccionTitulo("ESTADO")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EstadoOption.entries.forEach { estado ->
                        val isSelected = state.estadosSeleccionados.contains(estado)
                        val colorPunto = when (estado) {
                            EstadoOption.LEYENDO -> EstadoLeyendo
                            EstadoOption.PAUSA -> EstadoPausa
                            EstadoOption.TERMINADO -> EstadoTerminado
                            EstadoOption.ABANDONADO -> EstadoAbandonado
                            EstadoOption.PENDIENTE -> EstadoPendiente
                        }

                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val nuevos = state.estadosSeleccionados.toMutableSet()
                                if (isSelected) nuevos.remove(estado) else nuevos.add(estado)
                                state = state.copy(estadosSeleccionados = nuevos)
                            },
                            label = { Text(text = estado.state, fontSize = 13.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) NootBookWhite else colorPunto)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                labelColor = NootBookInk,
                                selectedContainerColor = colorPunto,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }

                // --- VALORACIÓN ---
                val valoracionActual = state.valoracionSeleccionada ?: 0f
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeccionTitulo("VALORACIÓN MÍNIMA")

                        if (valoracionActual > 0f) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${String.format(Locale("es", "ES"), "%.1f", valoracionActual)} ★ o más",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NootBookGold
                                )
                                Text(
                                    text = "Quitar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NootBookMuted,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            state = state.copy(valoracionSeleccionada = null)
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Cualquiera",
                                fontSize = 12.sp,
                                color = NootBookMuted
                            )
                        }
                    }

                    SelectorValoracionEstrellas(
                        valoracion = valoracionActual,
                        onValoracionChange = { nueva ->
                            state = state.copy(
                                valoracionSeleccionada = if (nueva <= 0f) null else nueva
                            )
                        },
                        starSize = 34.dp
                    )
                }

                // --- GÉNERO ---
                SeccionTitulo("GÉNERO")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listaGeneros.forEach { genero ->
                        val isSelected = state.generosSeleccionados.contains(genero)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val nuevos = state.generosSeleccionados.toMutableSet()
                                if (isSelected) nuevos.remove(genero) else nuevos.add(genero)
                                state = state.copy(generosSeleccionados = nuevos)
                            },
                            label = { Text(genero, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                labelColor = NootBookInk,
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }

                // --- IDIOMA ---
                SeccionTitulo("IDIOMA")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listaIdiomas.forEach { idioma ->
                        val isSelected = state.idiomasSeleccionados.contains(idioma)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val nuevos = state.idiomasSeleccionados.toMutableSet()
                                if (isSelected) nuevos.remove(idioma) else nuevos.add(idioma)
                                state = state.copy(idiomasSeleccionados = nuevos)
                            },
                            label = { Text(idioma, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                labelColor = NootBookInk,
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }

                // --- AÑO DE LECTURA ---
                SeccionTitulo("AÑO DE LECTURA")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listaAnos.forEach { ano ->
                        val isSelected = state.anosSeleccionados.contains(ano)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val nuevos = state.anosSeleccionados.toMutableSet()
                                if (isSelected) nuevos.remove(ano) else nuevos.add(ano)
                                state = state.copy(anosSeleccionados = nuevos)
                            },
                            label = { Text(ano.toString(), fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                labelColor = NootBookInk,
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }

                // --- SOLO LIBROS CON NOTAS (SWITCH) ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solo libros con notas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NootBookInk
                    )
                    Switch(
                        checked = state.soloConNotas,
                        onCheckedChange = { state = state.copy(soloConNotas = it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NootBookWhite,
                            checkedTrackColor = NootBookBlue,
                            uncheckedThumbColor = NootBookWhite,
                            uncheckedTrackColor = NootBookSage.copy(alpha = 0.5f)
                        )
                    )
                }

                // --- ORDENAR POR ---
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SeccionTitulo("ORDENAR POR")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OrdenBibliotecaOption.entries.forEach { orden ->
                            val isSelected = state.ordenSeleccionado == orden
                            FilterChip(
                                selected = isSelected,
                                onClick = { state = state.copy(ordenSeleccionado = orden) },
                                label = { Text(orden.label, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = NootBookWhite,
                                    labelColor = NootBookInk,
                                    selectedContainerColor = NootBookBlue,
                                    selectedLabelColor = NootBookWhite
                                )
                            )
                        }
                    }

                    // Selector dinámico de sentido del orden (con flecha e indicadora visual)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { state = state.copy(ordenAscendente = !state.ordenAscendente) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (state.ordenAscendente) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = NootBookBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = obtenerTextoSentidoOrden(state.ordenSeleccionado, state.ordenAscendente),
                            color = NootBookBlue,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            HorizontalDivider(
                color = NootBookSage.copy(alpha = 0.4f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // 3. ACCIONES INFERIORES (LIMPIAR / VER X LIBROS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        state = FiltroBibliotecaState()
                        onRestablecerFiltros()
                    },
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NootBookInk)
                ) {
                    Text(text = "Limpiar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Button(
                    onClick = {
                        onAplicarFiltros(state)
                        onDismissRequest()
                    },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NootBookBlue,
                        contentColor = NootBookWhite
                    )
                ) {
                    Text(
                        text = "Ver $totalLibrosFiltrados libros",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionTitulo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = NootBookMuted,
        letterSpacing = 0.5.sp
    )
}

private fun obtenerTextoSentidoOrden(opcion: OrdenBibliotecaOption, ascendente: Boolean): String {
    return when (opcion) {
        OrdenBibliotecaOption.FECHA_LECTURA, OrdenBibliotecaOption.ANADIDO -> {
            if (ascendente) "Más antiguo primero" else "Más reciente primero"
        }
        OrdenBibliotecaOption.TITULO, OrdenBibliotecaOption.AUTOR -> {
            if (ascendente) "A-Z primero" else "Z-A primero"
        }
        OrdenBibliotecaOption.VALORACION -> {
            if (ascendente) "Menor valoración primero" else "Mayor valoración primero"
        }
        OrdenBibliotecaOption.PAGINAS -> {
            if (ascendente) "Menos páginas primero" else "Más páginas primero"
        }
    }
}
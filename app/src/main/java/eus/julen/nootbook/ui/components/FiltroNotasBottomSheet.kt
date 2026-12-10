package eus.julen.nootbook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookSage
import eus.julen.nootbook.ui.theme.NootBookWhite
import eus.julen.nootbook.ui.theme.TagCita
import eus.julen.nootbook.ui.theme.TagPensamiento
import eus.julen.nootbook.ui.theme.TagPregunta
import eus.julen.nootbook.ui.theme.TagResumen
import eus.julen.nootbook.ui.viewmodels.FechaEscrituraOption
import eus.julen.nootbook.ui.viewmodels.FiltrosNotasState
import eus.julen.nootbook.ui.viewmodels.OrdenNotasOption
import eus.julen.nootbook.ui.viewmodels.TipoNotaOption
import eus.julen.nootbook.ui.viewmodels.VecesLeidaOption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FiltrosNotasBottomSheet(
    sheetState: SheetState,
    filtrosActuales: FiltrosNotasState,
    totalNotasFiltradas: Int,
    onDismissRequest: () -> Unit,
    onAplicarFiltros: (FiltrosNotasState) -> Unit,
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
            // Cabecera del desplegable
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtros",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NootBookInk
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = NootBookInk
                    )
                }
            }

            // Contenido desplazable
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. TIPO DE NOTA
                SeccionTitulo("TIPO DE NOTA")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TipoNotaOption.entries.forEach { tipo ->
                        val isSelected = state.tiposSeleccionados.contains(tipo)
                        val colorPunto = when (tipo) {
                            TipoNotaOption.RESUMEN -> TagResumen
                            TipoNotaOption.PENSAMIENTO -> TagPensamiento
                            TipoNotaOption.CITA -> TagCita
                            TipoNotaOption.PREGUNTA -> TagPregunta
                        }

                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val nuevosTipos = state.tiposSeleccionados.toMutableSet()
                                if (isSelected) nuevosTipos.remove(tipo) else nuevosTipos.add(tipo)
                                state = state.copy(tiposSeleccionados = nuevosTipos)
                            },
                            label = { Text(text = tipo.label, fontSize = 13.sp) },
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

                // 2. FECHA DE ESCRITURA
                SeccionTitulo("FECHA DE ESCRITURA")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FechaEscrituraOption.entries.forEach { fecha ->
                        val isSelected = state.fechaSeleccionada == fecha
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                state = state.copy(fechaSeleccionada = if (isSelected) null else fecha)
                            },
                            label = { Text(fecha.label) },
                            leadingIcon = if (fecha == FechaEscrituraOption.PERSONALIZADO) {
                                { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }

                // 3. VECES LEÍDA
                SeccionTitulo("VECES LEÍDA")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VecesLeidaOption.entries.forEach { opcion ->
                        val isSelected = state.vecesLeidaSeleccionada == opcion
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                state = state.copy(vecesLeidaSeleccionada = if (isSelected) null else opcion)
                            },
                            label = { Text(opcion.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }

                // 4. SOLO FAVORITAS (SWITCH)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solo favoritas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NootBookInk
                    )
                    Switch(
                        checked = state.soloFavoritas,
                        onCheckedChange = { state = state.copy(soloFavoritas = it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NootBookWhite,
                            checkedTrackColor = NootBookBlue,
                            uncheckedThumbColor = NootBookWhite,
                            uncheckedTrackColor = NootBookSage.copy(alpha = 0.5f)
                        )
                    )
                }

                // 5. ORDENAR POR
                SeccionTitulo("ORDENAR POR")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OrdenNotasOption.entries.forEach { orden ->
                        val isSelected = state.ordenSeleccionado == orden
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                state = state.copy(ordenSeleccionado = orden)
                            },
                            label = { Text(orden.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NootBookWhite,
                                selectedContainerColor = NootBookBlue,
                                selectedLabelColor = NootBookWhite
                            )
                        )
                    }
                }
            }

            HorizontalDivider(
                color = NootBookSage.copy(alpha = 0.4f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // Botones del pie ("Limpiar" y "Ver X notas")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        state = FiltrosNotasState()
                        onRestablecerFiltros()
                    },
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NootBookInk)
                ) {
                    Text(
                        text = "Limpiar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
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
                        text = "Ver $totalNotasFiltradas notas",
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

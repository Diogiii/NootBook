package eus.julen.nootbook.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.ui.theme.EstadoTerminado
import eus.julen.nootbook.ui.theme.EstadoTerminadoBg
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookInk
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookPaper
import eus.julen.nootbook.ui.theme.NootBookWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarSesionBottomSheet(
    libro: Libro,
    onDismiss: () -> Unit,
    onConfirmar: (nuevoProgreso: Int, marcarTerminado: Boolean) -> Unit
) {
    val esPorCapitulos = libro.tipoProgreso.equals("CAPITULOS", ignoreCase = true)
    val valorInicial = if (esPorCapitulos) libro.capituloActual else libro.paginaActual
    val total = if (esPorCapitulos) {
        libro.totalCapitulos ?: 0
    } else {
        libro.totalPaginas ?: libro.paginas ?: 0
    }

    var valorTexto by remember(libro.id) {
        mutableStateOf(if (valorInicial > 0) valorInicial.toString() else "")
    }
    var marcarTerminado by remember(libro.id) { mutableStateOf(false) }

    val valorNumerico = valorTexto.toIntOrNull() ?: 0
    val diferencia = (valorNumerico - valorInicial).coerceAtLeast(0)
    val porcentajeResultante = if (total > 0) {
        ((valorNumerico.toFloat() / total) * 100).toInt().coerceIn(0, 100)
    } else {
        null
    }

    fun actualizarValor(nuevoValor: Int) {
        val ajustado = if (total > 0) nuevoValor.coerceIn(0, total) else nuevoValor.coerceAtLeast(0)
        valorTexto = ajustado.toString()
        if (total > 0) {
            marcarTerminado = ajustado >= total
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NootBookWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cabecera
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "REGISTRAR SESIÓN",
                    style = MaterialTheme.typography.labelMedium,
                    color = NootBookMuted
                )
                Text(
                    text = libro.titulo,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = NootBookInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatearSubtituloActual(esPorCapitulos, valorInicial, total),
                    fontSize = 13.sp,
                    color = NootBookMuted
                )
            }

            // Campo numérico principal + botones rápidos
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            val num = input.toIntOrNull() ?: 0
                            if (total > 0 && num > total) {
                                actualizarValor(total)
                            } else {
                                valorTexto = input
                                if (total > 0) {
                                    marcarTerminado = num >= total
                                }
                            }
                        }
                    },
                    label = {
                        Text(if (esPorCapitulos) "Capítulo actual" else "Página actual")
                    },
                    placeholder = { Text(valorInicial.toString()) },
                    suffix = if (total > 0) {
                        { Text("de $total", color = NootBookMuted) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NootBookBlue,
                        unfocusedBorderColor = NootBookMuted.copy(alpha = 0.4f),
                        focusedLabelColor = NootBookBlue,
                        focusedContainerColor = NootBookPaper.copy(alpha = 0.5f),
                        unfocusedContainerColor = NootBookPaper.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Atajos de incremento rápido
                val incrementos = if (esPorCapitulos) listOf(1, 2, 3, 5) else listOf(5, 10, 20, 30)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    incrementos.forEach { paso ->
                        OutlinedButton(
                            onClick = { actualizarValor(valorNumerico + paso) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NootBookBlue.copy(alpha = 0.35f)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "+$paso",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NootBookBlue
                            )
                        }
                    }
                }

                // Resumen del avance en esta sesión
                if (diferencia > 0 || porcentajeResultante != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val unidad = if (esPorCapitulos) {
                            if (diferencia == 1) "capítulo leído" else "capítulos leídos"
                        } else {
                            if (diferencia == 1) "página leída" else "páginas leídas"
                        }
                        Text(
                            text = if (diferencia > 0) "+$diferencia $unidad hoy" else "Sin avance nuevo",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (diferencia > 0) NootBookBlue else NootBookMuted
                        )
                        if (porcentajeResultante != null) {
                            Text(
                                text = "Progreso: $porcentajeResultante%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NootBookInk
                            )
                        }
                    }
                }
            }

            // Opción para marcar el libro como terminado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (marcarTerminado) EstadoTerminadoBg else NootBookPaper)
                    .clickable {
                        val nuevoEstado = !marcarTerminado
                        marcarTerminado = nuevoEstado
                        if (nuevoEstado && total > 0) {
                            valorTexto = total.toString()
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (marcarTerminado) EstadoTerminado else NootBookMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Marcar libro como terminado",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (marcarTerminado) EstadoTerminado else NootBookInk
                        )
                        Text(
                            text = "Lo moverá a Terminados en tu biblioteca",
                            fontSize = 12.sp,
                            color = NootBookMuted
                        )
                    }
                }

                Switch(
                    checked = marcarTerminado,
                    onCheckedChange = { checked ->
                        marcarTerminado = checked
                        if (checked && total > 0) {
                            valorTexto = total.toString()
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NootBookWhite,
                        checkedTrackColor = EstadoTerminado
                    )
                )
            }

            // Botón guardar
            Button(
                onClick = {
                    val progresoFinal = if (valorTexto.isBlank()) valorInicial else valorNumerico
                    onConfirmar(progresoFinal, marcarTerminado)
                },
                enabled = valorTexto.isNotBlank() || marcarTerminado,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (marcarTerminado) EstadoTerminado else NootBookBlue,
                    contentColor = NootBookWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdded,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (marcarTerminado) "Finalizar libro" else "Guardar sesión",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

private fun formatearSubtituloActual(
    esPorCapitulos: Boolean,
    actual: Int,
    total: Int
): String {
    return if (esPorCapitulos) {
        when {
            total > 0 -> "Ahora mismo vas por el capítulo $actual de $total"
            actual > 0 -> "Ahora mismo vas por el capítulo $actual"
            else -> "Aún no has empezado este libro"
        }
    } else {
        when {
            total > 0 -> "Ahora mismo vas por la página $actual de $total"
            actual > 0 -> "Ahora mismo vas por la página $actual"
            else -> "Aún no has empezado este libro"
        }
    }
}
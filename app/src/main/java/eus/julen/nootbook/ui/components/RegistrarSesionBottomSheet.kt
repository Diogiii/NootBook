package eus.julen.nootbook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eus.julen.nootbook.data.local.entity.Lectura
import eus.julen.nootbook.data.local.entity.Libro
import eus.julen.nootbook.data.local.entity.TrackingMode
import eus.julen.nootbook.ui.theme.EstadoTerminado
import eus.julen.nootbook.ui.theme.EstadoTerminadoBg
import eus.julen.nootbook.ui.theme.NootBookBlue
import eus.julen.nootbook.ui.theme.NootBookMuted
import eus.julen.nootbook.ui.theme.NootBookSage
import eus.julen.nootbook.ui.theme.NootBookWhite
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegistrarSesionBottomSheet(
    libro: Libro,
    lectura: Lectura?,
    onDismiss: () -> Unit,
    onConfirmar: (nuevoProgreso: Int, marcarTerminado: Boolean) -> Unit
) {
    val esPorCapitulos = lectura?.tipoProgreso == TrackingMode.CHAPTERS
    val valorInicial = if (esPorCapitulos) (lectura?.capituloActual ?: 0) else (lectura?.paginaActual ?: 0)
    val total = if (esPorCapitulos) {
        libro.totalCapitulos ?: 0
    } else {
        libro.totalPaginas ?: 0
    }

    var valorTexto by remember(libro.id) {
        mutableStateOf(if (valorInicial > 0) valorInicial.toString() else "0")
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
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabecera con botón de cerrar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REGISTRAR SESIÓN",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NootBookMuted,
                    letterSpacing = 1.sp
                )

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = NootBookMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Título del libro
            Text(
                text = libro.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Indicador de avance (+X páginas leídas hoy)
            Text(
                text = if (esPorCapitulos) {
                    "+$diferencia capítulo(s) leídos"
                } else {
                    "+$diferencia páginas leídas hoy"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NootBookBlue
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Selector de progreso (- / campo de texto / +)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { actualizarValor(valorNumerico - 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Restar 1",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = { texto ->
                        val filtrado = texto.filter { it.isDigit() }
                        valorTexto = filtrado
                        val num = filtrado.toIntOrNull() ?: 0
                        if (total > 0 && num >= total) {
                            marcarTerminado = true
                        }
                    },
                    modifier = Modifier.width(110.dp),
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NootBookBlue,
                        unfocusedBorderColor = NootBookMuted.copy(alpha = 0.4f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { actualizarValor(valorNumerico + 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Sumar 1",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BARRA DESLIZANTE FLUÍDA (SLIDER)
            val maxRange = if (total > 0) total.toFloat() else (valorNumerico + 100).toFloat()
            Slider(
                value = valorNumerico.toFloat().coerceIn(0f, maxRange),
                onValueChange = { nuevoValor ->
                    actualizarValor(nuevoValor.roundToInt())
                },
                valueRange = 0f..maxRange,
                colors = SliderDefaults.colors(
                    thumbColor = NootBookBlue,
                    activeTrackColor = NootBookBlue,
                    inactiveTrackColor = NootBookSage.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Texto descriptivo (de Y páginas o porcentaje)
            val subtexto = if (total > 0) {
                if (esPorCapitulos) {
                    "de $total capítulos${if (porcentajeResultante != null) " ($porcentajeResultante%)" else ""}"
                } else {
                    "de $total páginas${if (porcentajeResultante != null) " ($porcentajeResultante%)" else ""}"
                }
            } else {
                if (esPorCapitulos) "capítulo actual" else "página actual"
            }

            Text(
                text = subtexto,
                fontSize = 12.sp,
                color = NootBookMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            // CHIPS DE INCREMENTO RÁPIDO (+5, +10, +25, +50)
            Text(
                text = "AVANCE RÁPIDO",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = NootBookMuted,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val incrementos = if (esPorCapitulos) {
                    listOf(1, 2, 3)
                } else {
                    listOf(5, 10, 20, 50)
                }

                incrementos.forEach { inc ->
                    FilterChip(
                        selected = false,
                        onClick = { actualizarValor(valorNumerico + inc) },
                        label = {
                            Text(
                                text = "+$inc ${if (esPorCapitulos) "caps" else "págs"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            labelColor = NootBookBlue
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Switch para marcar libro terminado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (marcarTerminado) EstadoTerminadoBg else MaterialTheme.colorScheme.background)
                    .border(
                        width = 1.dp,
                        color = if (marcarTerminado) EstadoTerminado.copy(alpha = 0.4f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (marcarTerminado) EstadoTerminado else NootBookMuted.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = NootBookWhite,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Text(
                        text = "Marcar libro como terminado",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (marcarTerminado) EstadoTerminado else MaterialTheme.colorScheme.onSurface
                    )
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
                        checkedTrackColor = EstadoTerminado,
                        uncheckedThumbColor = NootBookWhite,
                        uncheckedTrackColor = NootBookMuted.copy(alpha = 0.3f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botón de confirmación
            Button(
                onClick = {
                    onConfirmar(valorNumerico, marcarTerminado)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NootBookBlue,
                    contentColor = NootBookWhite
                )
            ) {
                Text(
                    text = if (marcarTerminado) "Finalizar libro" else "Guardar sesión",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

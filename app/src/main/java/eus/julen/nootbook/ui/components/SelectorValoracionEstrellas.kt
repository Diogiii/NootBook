package eus.julen.nootbook.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eus.julen.nootbook.ui.theme.NootBookGold
import kotlin.math.roundToInt

@Composable
fun SelectorValoracionEstrellas(
    valoracion: Float,
    onValoracionChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    starSize: Dp = 38.dp,
    spaceBetween: Dp = 8.dp,
    activeColor: Color = NootBookGold,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
) {
    var anchoTotalPx by remember { mutableFloatStateOf(0f) }
    val valoracionActual by rememberUpdatedState(valoracion)
    val onChangeActual by rememberUpdatedState(onValoracionChange)

    fun calcularValoracionPorArrastre(posX: Float): Float {
        if (anchoTotalPx <= 0f) return 0f
        val proporcion = (posX / anchoTotalPx).coerceIn(0f, 1f)
        return ((proporcion * 10f).roundToInt() / 2f).coerceIn(0f, 5f)
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(spaceBetween),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .onSizeChanged { anchoTotalPx = it.width.toFloat() }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val nueva = calcularValoracionPorArrastre(change.position.x)
                    if (nueva != valoracionActual) {
                        onChangeActual(nueva)
                    }
                }
            }
    ) {
        for (i in 1..5) {
            val estadoEstrella = when {
                valoracionActual >= i -> 1f
                valoracionActual >= i - 0.5f -> 0.5f
                else -> 0f
            }

            Box(
                modifier = Modifier.pointerInput(i) {
                    detectTapGestures {
                        val nuevaValoracion = when (valoracionActual) {
                            i.toFloat() -> i - 0.5f        // 2.º toque: media estrella
                            i - 0.5f -> (i - 1).toFloat()  // 3.º toque: vacía esa estrella
                            else -> i.toFloat()            // 1.º toque: estrella entera
                        }
                        onChangeActual(nuevaValoracion)
                    }
                }
            ) {
                EstrellaMediaInteractiva(
                    llenado = estadoEstrella,
                    size = starSize,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor
                )
            }
        }
    }
}

@Composable
fun EstrellaMediaInteractiva(
    llenado: Float,
    size: Dp = 38.dp,
    activeColor: Color = NootBookGold,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
) {
    Box(modifier = Modifier.size(size)) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = inactiveColor,
            modifier = Modifier.fillMaxSize()
        )

        when {
            llenado >= 1f -> {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.fillMaxSize()
                )
            }
            llenado >= 0.5f -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.StarHalf,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

fun obtenerTextoValoracion(estrellas: Float): String {
    return when {
        estrellas <= 0f -> "Sin valorar"
        estrellas <= 0.5f -> "Megamierdón"
        estrellas <= 1.0f -> "Mierdón"
        estrellas <= 1.5f -> "Pochete"
        estrellas <= 2.0f -> "Malillo"
        estrellas <= 2.5f -> "Meh"
        estrellas <= 3.0f -> "Bien"
        estrellas <= 3.5f -> "Bueno"
        estrellas <= 4.0f -> "Muy bueno"
        estrellas <= 4.5f -> "Lo cambia todo"
        else -> "Masterpiece"
    }
}

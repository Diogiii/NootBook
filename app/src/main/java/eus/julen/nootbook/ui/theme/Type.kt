
package eus.julen.nootbook.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import eus.julen.nootbook.R

// DM SANS - Textos generales

private val DmSansRegular = Font(
    resId = R.font.dmsans_regular,
    weight = FontWeight.Normal,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(400)
    )
)

private val DmSansMedium = Font(
    resId = R.font.dmsans_medium,
    weight = FontWeight.Medium,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(500)
    )
)

private val DmSansSemiBold = Font(
    resId = R.font.dmsans_semibold,
    weight = FontWeight.SemiBold,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(600)
    )
)

private val DmSansBold = Font(
    resId = R.font.dmsans_bold,
    weight = FontWeight.Bold,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(700)
    )
)

val DmSans = FontFamily(
    DmSansRegular,
    DmSansMedium,
    DmSansSemiBold,
    DmSansBold
)

// LORA - Títulos

private val LoraRegular = Font(
    resId = R.font.lora_regular,
    weight = FontWeight.Normal
)

private val LoraSemiBold = Font(
    resId = R.font.lora_semibold,
    weight = FontWeight.SemiBold
)

private val LoraBold = Font(
    resId = R.font.lora_bold,
    weight = FontWeight.Bold
)

val Lora = FontFamily(
    LoraRegular,
    LoraSemiBold,
    LoraBold
)

// TIPOGRAFÍA GENERAL DE LA APLICACIÓN

val Typography = Typography(

    // Títulos grandes: Lora

    displayLarge = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp
    ),

    headlineLarge = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),

    headlineMedium = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp
    ),

    // Títulos de secciones: Lora

    titleLarge = TextStyle(
        fontFamily = Lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp
    ),

    // Textos generales: DM Sans

    titleMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),

    titleSmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
    ),

    bodyLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),

    bodyMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),

    bodySmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),

    // Botones y etiquetas: DM Sans

    labelLarge = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp
    ),

    labelMedium = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    ),

    labelSmall = TextStyle(
        fontFamily = DmSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp
    )
)

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.data.AssetArtworkType
import com.example.data.ImageEncodingUtils
import com.example.ui.theme.CyberCrimson
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.LegendaryGold
import com.example.ui.theme.NeonCyan
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-contrast bespoke vector/Canvas artwork badge (or Admin-uploaded gallery image)
 * for every bundle, emote, dynamic item, and Evo gun skin using exact theme colors.
 */
@Composable
fun ItemArtworkBox(
    artwork: AssetArtworkType,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    imageBase64: String? = null,
    contentDesc: String? = null
) {
    val decodedBitmap = remember(imageBase64) {
        ImageEncodingUtils.decodeBase64ToImageBitmap(imageBase64)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.28f),
                        secondaryColor.copy(alpha = 0.14f),
                        Color(0xFF0A0D18)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = primaryColor.copy(alpha = 0.40f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(if (decodedBitmap != null) 2.dp else 6.dp)
    ) {
        if (decodedBitmap != null) {
            Image(
                bitmap = decodedBitmap,
                contentDescription = contentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(11.dp))
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f

            // Subtle target reticle behind every item
            drawCircle(
                color = primaryColor.copy(alpha = 0.18f),
                radius = minOf(w, h) * 0.42f,
                center = Offset(cx, cy),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = secondaryColor.copy(alpha = 0.14f),
                radius = minOf(w, h) * 0.27f,
                center = Offset(cx, cy)
            )

            when (artwork) {
                // Bundles
                AssetArtworkType.SAKURA_S1 -> drawSakuraCrest(cx, cy, w, h)
                AssetArtworkType.HIPHOP_S2 -> drawHipHopCrest(cx, cy, w, h)
                AssetArtworkType.SAMURAI_S3 -> drawSamuraiMask(cx, cy, w, h)
                AssetArtworkType.REVELRY_S10 -> drawAnubisCrest(cx, cy, w, h, primaryColor, secondaryColor)
                AssetArtworkType.GOLDEN_SHADE_S7 -> drawGoldenGoggles(cx, cy, w, h)
                AssetArtworkType.SCORPIO_EVO_BUNDLE -> drawEvoCrownArmor(cx, cy, w, h, primaryColor, secondaryColor)

                // 1. AR (9)
                AssetArtworkType.AK47_BLUE_FLAME_DRACO -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.AK_DRAGON)
                AssetArtworkType.SCAR_MEGALODON_ALPHA -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.SCAR_SHARK)
                AssetArtworkType.XM8_DESTINY_GUARDIAN -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.XM8_LIGHTNING)
                AssetArtworkType.FAMAS_DEMONIC_GRIN -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.FAMAS_DEMON)
                AssetArtworkType.M4A1_INFERNAL_DRACO -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.M4A1_MAGMA)
                AssetArtworkType.AN94_EVIL_HOWLER -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.AN94_WOLF)
                AssetArtworkType.GROZA_BANG_POPBLASTER -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.GROZA_POP)
                AssetArtworkType.PARAFAL_LORE_CYCLONE -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.PARAFAL_WIND)
                AssetArtworkType.AUG_MARS_LANDCRUSHER -> drawAssaultRifle(cx, cy, w, h, primaryColor, secondaryColor, RifleStyle.AUG_COSMIC)

                // 2. SMG (7)
                AssetArtworkType.MP40_PREDATORY_COBRA -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.MP40_COBRA)
                AssetArtworkType.UMP_BOOYAH_DAY_2021 -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.UMP_FLAME)
                AssetArtworkType.MP5_PLATINUM_DIVINITY -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.MP5_HALO)
                AssetArtworkType.MP40_CHROMASONIC -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.MP40_SONIC)
                AssetArtworkType.THOMPSON_CINDERED_COLOSSUS -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.THOMPSON_DRUM)
                AssetArtworkType.P90_GILDED_CORROSION -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.P90_ACID)
                AssetArtworkType.UMP_BOOYAH_CLASSIC -> drawSmg(cx, cy, w, h, primaryColor, secondaryColor, SmgStyle.UMP_CLASSIC)

                // 3. Shotguns (4)
                AssetArtworkType.M1014_GREEN_FLAME_DRACO -> drawShotgun(cx, cy, w, h, primaryColor, secondaryColor, ShotgunStyle.M1014_DRAGON)
                AssetArtworkType.M1887_STERLING_CONQUEROR -> drawShotgun(cx, cy, w, h, primaryColor, secondaryColor, ShotgunStyle.M1887_COSMIC)
                AssetArtworkType.M1014_SCORPIO_SHATTER -> drawShotgun(cx, cy, w, h, primaryColor, secondaryColor, ShotgunStyle.M1014_SCORPIO)
                AssetArtworkType.M1887_CRIMSON_HEIR -> drawShotgun(cx, cy, w, h, primaryColor, secondaryColor, ShotgunStyle.M1887_ROYAL)

                // 4. Marksman / Sniper / LMG / Pistol (4)
                AssetArtworkType.WOODPECKER_MAJESTIC_PROWLER -> drawPrecisionRifle(cx, cy, w, h, primaryColor, secondaryColor, PrecisionStyle.WOODPECKER_TIGER)
                AssetArtworkType.AWM_WAVEBREAKER_KAZE -> drawPrecisionRifle(cx, cy, w, h, primaryColor, secondaryColor, PrecisionStyle.AWM_WAVE)
                AssetArtworkType.M60_DREAMBREAKER -> drawLmg(cx, cy, w, h, primaryColor, secondaryColor)
                AssetArtworkType.G18_CONQUEROR -> drawPistol(cx, cy, w, h, primaryColor, secondaryColor, isEclipse = false)

                // 5. Upcoming (2)
                AssetArtworkType.DEAGLE_SOLAR_ECLIPSE -> drawPistol(cx, cy, w, h, primaryColor, secondaryColor, isEclipse = true)
                AssetArtworkType.AC80_CYBERNETIC_VIPER -> drawPrecisionRifle(cx, cy, w, h, primaryColor, secondaryColor, PrecisionStyle.AC80_MATRIX)

                // Emotes
                AssetArtworkType.THRONE_EMOTE -> drawGoldenThrone(cx, cy, w, h)
                AssetArtworkType.PIRATE_FLAG_EMOTE -> drawPirateFlag(cx, cy, w, h)
                AssetArtworkType.ROSE_EMOTE -> drawNeonRose(cx, cy, w, h)
                AssetArtworkType.DRACO_SUMMON_EMOTE -> drawDragonSigil(cx, cy, w, h, primaryColor, secondaryColor)
                AssetArtworkType.COBRA_RAGE_EMOTE -> drawDragonSigil(cx, cy, w, h, primaryColor, secondaryColor)
                AssetArtworkType.MEGALODON_BITE_EMOTE -> drawSharkJaws(cx, cy, w, h)
            }
        }
        }
    }
}

private enum class RifleStyle {
    AK_DRAGON, SCAR_SHARK, XM8_LIGHTNING, FAMAS_DEMON, M4A1_MAGMA,
    AN94_WOLF, GROZA_POP, PARAFAL_WIND, AUG_COSMIC
}

private enum class SmgStyle {
    MP40_COBRA, UMP_FLAME, MP5_HALO, MP40_SONIC, THOMPSON_DRUM, P90_ACID, UMP_CLASSIC
}

private enum class ShotgunStyle {
    M1014_DRAGON, M1887_COSMIC, M1014_SCORPIO, M1887_ROYAL
}

private enum class PrecisionStyle {
    WOODPECKER_TIGER, AWM_WAVE, AC80_MATRIX
}

private fun DrawScope.drawAssaultRifle(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    style: RifleStyle
) {
    val isBullpup = style == RifleStyle.FAMAS_DEMON || style == RifleStyle.GROZA_POP || style == RifleStyle.AUG_COSMIC
    val rifle = Path().apply {
        if (isBullpup) {
            moveTo(cx - w * 0.36f, cy + h * 0.14f)
            lineTo(cx - w * 0.30f, cy - h * 0.02f)
            lineTo(cx + w * 0.28f, cy - h * 0.20f)
            lineTo(cx + w * 0.38f, cy - h * 0.12f)
            lineTo(cx + w * 0.05f, cy + h * 0.06f)
            lineTo(cx - w * 0.14f, cy + h * 0.28f)
            lineTo(cx - w * 0.22f, cy + h * 0.26f)
            lineTo(cx - w * 0.22f, cy + h * 0.14f)
            close()
        } else {
            moveTo(cx - w * 0.38f, cy + h * 0.18f)
            lineTo(cx - w * 0.18f, cy + h * 0.02f)
            lineTo(cx + w * 0.28f, cy - h * 0.18f)
            lineTo(cx + w * 0.38f, cy - h * 0.12f)
            lineTo(cx + w * 0.02f, cy + h * 0.08f)
            lineTo(cx + w * 0.06f, cy + h * 0.28f)
            lineTo(cx - w * 0.04f, cy + h * 0.26f)
            lineTo(cx - w * 0.12f, cy + h * 0.12f)
            lineTo(cx - w * 0.32f, cy + h * 0.26f)
            close()
        }
    }
    drawPath(rifle, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(rifle, color = Color.White.copy(alpha = 0.9f), style = Stroke(width = 2f, join = StrokeJoin.Round))

    when (style) {
        RifleStyle.AK_DRAGON, RifleStyle.M4A1_MAGMA -> {
            // Dragon wing blades
            drawLine(primary, Offset(cx - w * 0.08f, cy - h * 0.02f), Offset(cx - w * 0.25f, cy - h * 0.34f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(secondary, Offset(cx + w * 0.04f, cy - h * 0.08f), Offset(cx - w * 0.06f, cy - h * 0.36f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
        RifleStyle.SCAR_SHARK -> {
            // Shark dorsal fin
            val fin = Path().apply {
                moveTo(cx - w * 0.06f, cy - h * 0.06f)
                quadraticTo(cx + w * 0.04f, cy - h * 0.34f, cx + w * 0.14f, cy - h * 0.14f)
                close()
            }
            drawPath(fin, color = primary)
        }
        RifleStyle.XM8_LIGHTNING -> {
            // Lightning bolt aura
            val bolt = Path().apply {
                moveTo(cx - w * 0.10f, cy - h * 0.34f)
                lineTo(cx - w * 0.02f, cy - h * 0.14f)
                lineTo(cx + w * 0.08f, cy - h * 0.16f)
                lineTo(cx - w * 0.04f, cy - h * 0.02f)
            }
            drawPath(bolt, color = primary, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }
        RifleStyle.FAMAS_DEMON -> {
            // Demon horns on top rail
            drawLine(primary, Offset(cx - w * 0.12f, cy - h * 0.08f), Offset(cx - w * 0.22f, cy - h * 0.32f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(primary, Offset(cx + w * 0.08f, cy - h * 0.14f), Offset(cx + w * 0.16f, cy - h * 0.34f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
        RifleStyle.AN94_WOLF -> {
            // Claw slash lines
            drawLine(primary, Offset(cx - w * 0.24f, cy - h * 0.26f), Offset(cx - w * 0.08f, cy - h * 0.08f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(primary, Offset(cx - w * 0.14f, cy - h * 0.30f), Offset(cx + w * 0.02f, cy - h * 0.12f), strokeWidth = 3f, cap = StrokeCap.Round)
        }
        RifleStyle.GROZA_POP -> {
            // Pop-art starburst dots
            drawCircle(secondary, radius = 5f, center = Offset(cx - w * 0.16f, cy - h * 0.22f))
            drawCircle(primary, radius = 4f, center = Offset(cx + w * 0.18f, cy + h * 0.18f))
        }
        RifleStyle.PARAFAL_WIND -> {
            // Wind cyclone arc
            drawArc(
                color = primary,
                startAngle = 200f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.24f, cy - h * 0.30f),
                size = Size(w * 0.48f, h * 0.30f),
                style = Stroke(width = 3f)
            )
        }
        RifleStyle.AUG_COSMIC -> {
            // Martian orbit ring
            drawCircle(secondary, radius = 7f, center = Offset(cx - w * 0.06f, cy - h * 0.20f), style = Stroke(width = 2.5f))
        }
    }
    drawCircle(color = primary, radius = 5.5f, center = Offset(cx + w * 0.38f, cy - h * 0.16f))
}

private fun DrawScope.drawSmg(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    style: SmgStyle
) {
    val body = Path().apply {
        when (style) {
            SmgStyle.P90_ACID -> {
                moveTo(cx - w * 0.34f, cy + h * 0.14f)
                lineTo(cx - w * 0.18f, cy - h * 0.12f)
                lineTo(cx + w * 0.30f, cy - h * 0.14f)
                lineTo(cx + w * 0.34f, cy - h * 0.02f)
                lineTo(cx + w * 0.06f, cy + h * 0.12f)
                lineTo(cx - w * 0.26f, cy + h * 0.22f)
                close()
            }
            else -> {
                moveTo(cx - w * 0.32f, cy + h * 0.06f)
                lineTo(cx + w * 0.26f, cy - h * 0.14f)
                lineTo(cx + w * 0.36f, cy - h * 0.04f)
                lineTo(cx + w * 0.04f, cy + h * 0.10f)
                lineTo(cx + w * 0.02f, cy + h * 0.32f)
                lineTo(cx - w * 0.08f, cy + h * 0.30f)
                lineTo(cx - w * 0.10f, cy + h * 0.12f)
                lineTo(cx - w * 0.28f, cy + h * 0.18f)
                close()
            }
        }
    }
    drawPath(body, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(body, color = Color.White.copy(alpha = 0.88f), style = Stroke(width = 2f))

    when (style) {
        SmgStyle.MP40_COBRA -> {
            // Cobra fangs
            drawCircle(primary, radius = 6f, center = Offset(cx + w * 0.24f, cy - h * 0.22f))
            drawLine(Color.White, Offset(cx + w * 0.20f, cy - h * 0.18f), Offset(cx + w * 0.18f, cy - h * 0.08f), strokeWidth = 2.5f)
        }
        SmgStyle.THOMPSON_DRUM -> {
            drawCircle(primary, radius = minOf(w, h) * 0.13f, center = Offset(cx + w * 0.04f, cy + h * 0.18f))
            drawCircle(Color.White, radius = minOf(w, h) * 0.13f, center = Offset(cx + w * 0.04f, cy + h * 0.18f), style = Stroke(width = 2f))
        }
        SmgStyle.MP40_SONIC -> {
            // Sonic equalizer bars
            drawLine(secondary, Offset(cx - w * 0.16f, cy - h * 0.26f), Offset(cx - w * 0.16f, cy - h * 0.14f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(primary, Offset(cx - w * 0.06f, cy - h * 0.32f), Offset(cx - w * 0.06f, cy - h * 0.12f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(secondary, Offset(cx + w * 0.04f, cy - h * 0.24f), Offset(cx + w * 0.04f, cy - h * 0.14f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
        SmgStyle.MP5_HALO -> {
            drawCircle(secondary, radius = 9f, center = Offset(cx, cy - h * 0.24f), style = Stroke(width = 2.5f))
        }
        else -> {
            drawCircle(primary, radius = 5f, center = Offset(cx + w * 0.34f, cy - h * 0.12f))
        }
    }
}

private fun DrawScope.drawShotgun(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    style: ShotgunStyle
) {
    val sg = Path().apply {
        moveTo(cx - w * 0.38f, cy + h * 0.20f)
        lineTo(cx - w * 0.18f, cy + h * 0.04f)
        lineTo(cx + w * 0.36f, cy - h * 0.18f)
        lineTo(cx + w * 0.38f, cy - h * 0.08f)
        lineTo(cx - w * 0.10f, cy + h * 0.14f)
        lineTo(cx - w * 0.28f, cy + h * 0.28f)
        close()
    }
    drawPath(sg, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(sg, color = Color.White, style = Stroke(width = 2f))

    // Double barrel / heavy under-tube
    drawLine(
        color = secondary,
        start = Offset(cx - w * 0.04f, cy + h * 0.06f),
        end = Offset(cx + w * 0.32f, cy - h * 0.08f),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round
    )

    if (style == ShotgunStyle.M1014_SCORPIO || style == ShotgunStyle.M1014_DRAGON) {
        drawLine(primary, Offset(cx - w * 0.08f, cy - h * 0.06f), Offset(cx - w * 0.20f, cy - h * 0.30f), strokeWidth = 4f, cap = StrokeCap.Round)
    } else {
        drawCircle(secondary, radius = 6f, center = Offset(cx, cy - h * 0.22f))
    }
}

private fun DrawScope.drawPrecisionRifle(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    style: PrecisionStyle
) {
    // Long precision barrel + tactical scope
    val sniper = Path().apply {
        moveTo(cx - w * 0.40f, cy + h * 0.20f)
        lineTo(cx - w * 0.18f, cy + h * 0.04f)
        lineTo(cx + w * 0.40f, cy - h * 0.20f)
        lineTo(cx + w * 0.42f, cy - h * 0.14f)
        lineTo(cx - w * 0.04f, cy + h * 0.08f)
        lineTo(cx - w * 0.04f, cy + h * 0.22f)
        lineTo(cx - w * 0.16f, cy + h * 0.14f)
        lineTo(cx - w * 0.34f, cy + h * 0.28f)
        close()
    }
    drawPath(sniper, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(sniper, color = Color.White, style = Stroke(width = 1.8f))

    // Scope silhouette
    drawLine(
        color = secondary,
        start = Offset(cx - w * 0.12f, cy - h * 0.08f),
        end = Offset(cx + w * 0.12f, cy - h * 0.18f),
        strokeWidth = 6f,
        cap = StrokeCap.Round
    )

    if (style == PrecisionStyle.AWM_WAVE) {
        drawArc(
            color = primary,
            startAngle = 190f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.20f, cy - h * 0.34f),
            size = Size(w * 0.40f, h * 0.24f),
            style = Stroke(width = 3f)
        )
    } else if (style == PrecisionStyle.AC80_MATRIX) {
        drawCircle(primary, radius = 5f, center = Offset(cx + w * 0.26f, cy - h * 0.26f), style = Stroke(width = 2f))
    }
}

private fun DrawScope.drawLmg(cx: Float, cy: Float, w: Float, h: Float, primary: Color, secondary: Color) {
    val lmg = Path().apply {
        moveTo(cx - w * 0.38f, cy + h * 0.18f)
        lineTo(cx - w * 0.18f, cy)
        lineTo(cx + w * 0.36f, cy - h * 0.18f)
        lineTo(cx + w * 0.38f, cy - h * 0.08f)
        lineTo(cx + w * 0.06f, cy + h * 0.08f)
        lineTo(cx + w * 0.08f, cy + h * 0.28f)
        lineTo(cx - w * 0.14f, cy + h * 0.28f)
        lineTo(cx - w * 0.18f, cy + h * 0.14f)
        lineTo(cx - w * 0.34f, cy + h * 0.24f)
        close()
    }
    drawPath(lmg, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(lmg, color = Color.White, style = Stroke(width = 2f))
    drawCircle(primary, radius = 4.5f, center = Offset(cx - w * 0.14f, cy - h * 0.22f))
    drawCircle(secondary, radius = 4f, center = Offset(cx + w * 0.08f, cy - h * 0.26f))
}

private fun DrawScope.drawPistol(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    isEclipse: Boolean
) {
    if (isEclipse) {
        // Blinding eclipse ring behind Desert Eagle
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF0D0D0D), primary, secondary)),
            radius = minOf(w, h) * 0.30f,
            center = Offset(cx, cy - h * 0.06f)
        )
        drawCircle(color = Color(0xFF090A0F), radius = minOf(w, h) * 0.21f, center = Offset(cx, cy - h * 0.06f))
    }

    val pistol = Path().apply {
        moveTo(cx - w * 0.24f, cy - h * 0.14f)
        lineTo(cx + w * 0.30f, cy - h * 0.14f)
        lineTo(cx + w * 0.30f, cy + h * 0.02f)
        lineTo(cx - w * 0.04f, cy + h * 0.02f)
        lineTo(cx - w * 0.12f, cy + h * 0.28f)
        lineTo(cx - w * 0.26f, cy + h * 0.26f)
        lineTo(cx - w * 0.20f, cy + h * 0.02f)
        lineTo(cx - w * 0.24f, cy + h * 0.02f)
        close()
    }
    drawPath(pistol, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(pistol, color = Color.White, style = Stroke(width = 2f))
}

private fun DrawScope.drawSakuraCrest(cx: Float, cy: Float, w: Float, h: Float) {
    val petalColor = Color(0xFFFF66B2)
    val r = minOf(w, h) * 0.25f
    for (i in 0 until 5) {
        val angle = (i * 72.0 - 90.0) * Math.PI / 180.0
        val px = cx + (cos(angle) * r * 0.72f).toFloat()
        val py = cy + (sin(angle) * r * 0.72f).toFloat()
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, petalColor)),
            radius = r * 0.56f,
            center = Offset(px, py)
        )
    }
    drawCircle(color = LegendaryGold, radius = r * 0.34f, center = Offset(cx, cy))
    drawLine(
        color = NeonCyan,
        start = Offset(cx - w * 0.32f, cy + h * 0.28f),
        end = Offset(cx + w * 0.32f, cy - h * 0.28f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawHipHopCrest(cx: Float, cy: Float, w: Float, h: Float) {
    val capPath = Path().apply {
        moveTo(cx - w * 0.28f, cy + h * 0.04f)
        quadraticTo(cx, cy - h * 0.34f, cx + w * 0.26f, cy + h * 0.04f)
        lineTo(cx + w * 0.38f, cy + h * 0.12f)
        lineTo(cx - w * 0.30f, cy + h * 0.12f)
        close()
    }
    drawPath(capPath, brush = Brush.linearGradient(listOf(ElectricPurple, NeonCyan)))
    drawPath(capPath, color = Color.White, style = Stroke(width = 2.5f))
    drawCircle(
        color = LegendaryGold,
        radius = minOf(w, h) * 0.13f,
        center = Offset(cx, cy + h * 0.26f),
        style = Stroke(width = 4f)
    )
    drawCircle(color = NeonCyan, radius = minOf(w, h) * 0.06f, center = Offset(cx, cy + h * 0.26f))
}

private fun DrawScope.drawSamuraiMask(cx: Float, cy: Float, w: Float, h: Float) {
    val horns = Path().apply {
        moveTo(cx - w * 0.14f, cy - h * 0.12f)
        lineTo(cx - w * 0.32f, cy - h * 0.36f)
        lineTo(cx - w * 0.06f, cy - h * 0.20f)
        moveTo(cx + w * 0.14f, cy - h * 0.12f)
        lineTo(cx + w * 0.32f, cy - h * 0.36f)
        lineTo(cx + w * 0.06f, cy - h * 0.20f)
    }
    drawPath(horns, color = LegendaryGold, style = Stroke(width = 5f, cap = StrokeCap.Round))
    val mask = Path().apply {
        moveTo(cx - w * 0.24f, cy - h * 0.10f)
        lineTo(cx + w * 0.24f, cy - h * 0.10f)
        lineTo(cx + w * 0.18f, cy + h * 0.24f)
        lineTo(cx, cy + h * 0.34f)
        lineTo(cx - w * 0.18f, cy + h * 0.24f)
        close()
    }
    drawPath(mask, brush = Brush.verticalGradient(listOf(CyberCrimson, Color(0xFF5A0B24))))
    drawPath(mask, color = LegendaryGold, style = Stroke(width = 2.5f))
    drawLine(NeonCyan, Offset(cx - w * 0.14f, cy + h * 0.02f), Offset(cx - w * 0.04f, cy + h * 0.06f), strokeWidth = 4f)
    drawLine(NeonCyan, Offset(cx + w * 0.14f, cy + h * 0.02f), Offset(cx + w * 0.04f, cy + h * 0.06f), strokeWidth = 4f)
}

private fun DrawScope.drawAnubisCrest(cx: Float, cy: Float, w: Float, h: Float, primary: Color, secondary: Color) {
    val jackal = Path().apply {
        moveTo(cx - w * 0.20f, cy - h * 0.34f)
        lineTo(cx - w * 0.08f, cy - h * 0.12f)
        lineTo(cx + w * 0.08f, cy - h * 0.12f)
        lineTo(cx + w * 0.20f, cy - h * 0.34f)
        lineTo(cx + w * 0.24f, cy + h * 0.16f)
        lineTo(cx, cy + h * 0.34f)
        lineTo(cx - w * 0.24f, cy + h * 0.16f)
        close()
    }
    drawPath(jackal, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(jackal, color = Color.White, style = Stroke(width = 2.2f))
    drawCircle(color = LegendaryGold, radius = 5f, center = Offset(cx - w * 0.08f, cy + h * 0.02f))
    drawCircle(color = LegendaryGold, radius = 5f, center = Offset(cx + w * 0.08f, cy + h * 0.02f))
}

private fun DrawScope.drawGoldenGoggles(cx: Float, cy: Float, w: Float, h: Float) {
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(LegendaryGold, Color(0xFFFF6B00), LegendaryGold)),
        topLeft = Offset(cx - w * 0.34f, cy - h * 0.14f),
        size = Size(w * 0.68f, h * 0.28f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawCircle(color = Color(0xFF10131F), radius = w * 0.10f, center = Offset(cx - w * 0.15f, cy))
    drawCircle(color = NeonCyan, radius = w * 0.06f, center = Offset(cx - w * 0.15f, cy))
    drawCircle(color = Color(0xFF10131F), radius = w * 0.10f, center = Offset(cx + w * 0.15f, cy))
    drawCircle(color = NeonCyan, radius = w * 0.06f, center = Offset(cx + w * 0.15f, cy))
}

private fun DrawScope.drawEvoCrownArmor(cx: Float, cy: Float, w: Float, h: Float, primary: Color, secondary: Color) {
    val crown = Path().apply {
        moveTo(cx - w * 0.30f, cy + h * 0.18f)
        lineTo(cx - w * 0.32f, cy - h * 0.16f)
        lineTo(cx - w * 0.14f, cy - h * 0.02f)
        lineTo(cx, cy - h * 0.30f)
        lineTo(cx + w * 0.14f, cy - h * 0.02f)
        lineTo(cx + w * 0.32f, cy - h * 0.16f)
        lineTo(cx + w * 0.30f, cy + h * 0.18f)
        close()
    }
    drawPath(crown, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(crown, color = Color.White, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
}

private fun DrawScope.drawGoldenThrone(cx: Float, cy: Float, w: Float, h: Float) {
    val throne = Path().apply {
        moveTo(cx - w * 0.20f, cy - h * 0.30f)
        lineTo(cx, cy - h * 0.38f)
        lineTo(cx + w * 0.20f, cy - h * 0.30f)
        lineTo(cx + w * 0.18f, cy + h * 0.08f)
        lineTo(cx + w * 0.28f, cy + h * 0.08f)
        lineTo(cx + w * 0.28f, cy + h * 0.30f)
        lineTo(cx - w * 0.28f, cy + h * 0.30f)
        lineTo(cx - w * 0.28f, cy + h * 0.08f)
        lineTo(cx - w * 0.18f, cy + h * 0.08f)
        close()
    }
    drawPath(throne, brush = Brush.verticalGradient(listOf(LegendaryGold, Color(0xFFB86B00))))
    drawPath(throne, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.5f))
}

private fun DrawScope.drawPirateFlag(cx: Float, cy: Float, w: Float, h: Float) {
    drawLine(
        color = LegendaryGold,
        start = Offset(cx - w * 0.24f, cy - h * 0.34f),
        end = Offset(cx - w * 0.24f, cy + h * 0.36f),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    val flag = Path().apply {
        moveTo(cx - w * 0.22f, cy - h * 0.30f)
        quadraticTo(cx, cy - h * 0.36f, cx + w * 0.30f, cy - h * 0.22f)
        lineTo(cx + w * 0.26f, cy + h * 0.08f)
        quadraticTo(cx, cy, cx - w * 0.22f, cy + h * 0.08f)
        close()
    }
    drawPath(flag, brush = Brush.linearGradient(listOf(CyberCrimson, ElectricPurple)))
    drawCircle(color = Color.White, radius = minOf(w, h) * 0.09f, center = Offset(cx + w * 0.04f, cy - h * 0.12f))
}

private fun DrawScope.drawNeonRose(cx: Float, cy: Float, w: Float, h: Float) {
    drawLine(
        color = CyberGreen,
        start = Offset(cx, cy),
        end = Offset(cx - w * 0.08f, cy + h * 0.34f),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, CyberCrimson, ElectricPurple)),
        radius = minOf(w, h) * 0.20f,
        center = Offset(cx, cy - h * 0.08f)
    )
    drawCircle(
        color = NeonCyan,
        radius = minOf(w, h) * 0.10f,
        center = Offset(cx, cy - h * 0.08f),
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawDragonSigil(cx: Float, cy: Float, w: Float, h: Float, primary: Color, secondary: Color) {
    val hex = Path().apply {
        for (i in 0 until 6) {
            val angle = (i * 60.0 - 30.0) * Math.PI / 180.0
            val px = cx + (cos(angle) * w * 0.30f).toFloat()
            val py = cy + (sin(angle) * h * 0.30f).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(hex, brush = Brush.linearGradient(listOf(primary, secondary)))
    drawPath(hex, color = Color.White, style = Stroke(width = 2.5f))
    drawCircle(color = LegendaryGold, radius = minOf(w, h) * 0.11f, center = Offset(cx, cy))
}

private fun DrawScope.drawSharkJaws(cx: Float, cy: Float, w: Float, h: Float) {
    val fin = Path().apply {
        moveTo(cx - w * 0.28f, cy + h * 0.20f)
        quadraticTo(cx - w * 0.04f, cy - h * 0.36f, cx + w * 0.26f, cy - h * 0.22f)
        quadraticTo(cx + w * 0.12f, cy + h * 0.06f, cx + w * 0.30f, cy + h * 0.20f)
        close()
    }
    drawPath(fin, brush = Brush.linearGradient(listOf(NeonCyan, CyberCrimson)))
    drawPath(fin, color = Color.White, style = Stroke(width = 2.5f))
}

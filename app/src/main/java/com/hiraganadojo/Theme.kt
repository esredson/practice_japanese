package com.hiraganadojo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Traditional Japanese colours
val Washi = Color(0xFFF3E9D2)      // 和紙 paper
val WashiLight = Color(0xFFFAF4E6)
val WashiDeep = Color(0xFFE6D6B4)
val Sumi = Color(0xFF1F1B16)       // 墨 ink
val SumiSoft = Color(0xFF6B5E4F)
val Shu = Color(0xFFB7282E)        // 朱 vermilion (torii red)
val Kin = Color(0xFFB08D3C)        // 金 gold
val Matcha = Color(0xFF4F7A34)     // 抹茶 green
val Ai = Color(0xFF26456E)         // 藍 indigo

val Serif = FontFamily.Serif

@Composable
fun HiraganaDojoTheme(content: @Composable () -> Unit) {
    val base = Typography()
    fun TextStyle.serif() = copy(fontFamily = Serif)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Shu,
            onPrimary = WashiLight,
            secondary = Kin,
            onSecondary = Sumi,
            tertiary = Ai,
            background = Washi,
            onBackground = Sumi,
            surface = WashiLight,
            onSurface = Sumi,
            onSurfaceVariant = SumiSoft,
            outline = SumiSoft,
            surfaceVariant = WashiDeep,
        ),
        typography = Typography(
            displayLarge = base.displayLarge.serif(),
            displayMedium = base.displayMedium.serif(),
            displaySmall = base.displaySmall.serif(),
            headlineLarge = base.headlineLarge.serif(),
            headlineMedium = base.headlineMedium.serif(),
            headlineSmall = base.headlineSmall.serif(),
            titleLarge = base.titleLarge.serif(),
            titleMedium = base.titleMedium.serif(),
            titleSmall = base.titleSmall.serif(),
            bodyLarge = base.bodyLarge.serif(),
            bodyMedium = base.bodyMedium.serif(),
            bodySmall = base.bodySmall.serif(),
            labelLarge = base.labelLarge.serif(),
            labelMedium = base.labelMedium.serif(),
            labelSmall = base.labelSmall.serif(),
        ),
        content = content,
    )
}

/** 青海波 Seigaiha: the classic overlapping-waves pattern. */
fun Modifier.seigaiha(
    lineColor: Color,
    fillColor: Color,
    radius: Dp = 22.dp,
): Modifier = drawBehind {
    val r = radius.toPx()
    val stroke = Stroke(width = 1.2.dp.toPx())
    clipRect {
        var row = 0
        var y = 0f
        while (y < size.height + r) {
            val offset = if (row % 2 == 0) 0f else r
            var cx = -r * 2 + offset
            while (cx < size.width + r * 2) {
                // Paint over the row above, then draw the concentric arcs
                drawArc(
                    color = fillColor, startAngle = 180f, sweepAngle = 180f, useCenter = true,
                    topLeft = Offset(cx - r, y - r), size = Size(2 * r, 2 * r),
                )
                for (k in 0 until 4) {
                    val rr = r * (1f - k * 0.23f)
                    drawArc(
                        color = lineColor, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                        topLeft = Offset(cx - rr, y - rr), size = Size(2 * rr, 2 * rr), style = stroke,
                    )
                }
                cx += 2 * r
            }
            y += r / 2
            row++
        }
    }
}

/** Washi paper background with a soft vignette. */
fun Modifier.washiBackground(): Modifier = background(
    Brush.verticalGradient(listOf(WashiLight, Washi, WashiDeep))
)

/** A wooden-plaque style card with a double gold border. */
@Composable
fun Plaque(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier
            .background(WashiLight.copy(alpha = 0.92f), RoundedCornerShape(6.dp))
            .border(1.dp, Kin.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .padding(4.dp)
            .border(0.5.dp, Kin.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

/** A thin gold rule with a vermilion diamond in the centre. */
@Composable
fun Ornament(modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Kin))))
        Text("  ◆  ", color = Shu, fontSize = 10.sp)
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Kin, Color.Transparent))))
    }
}

/** 判子 Hanko: a red seal stamp showing the rank in vertical kanji. */
@Composable
fun Hanko(kanji: String, size: Dp, modifier: Modifier = Modifier) {
    val chars = kanji.toList()
    val fontSize = (size.value / (chars.size.coerceAtLeast(1) + 0.6f)).sp
    Box(
        modifier
            .size(size)
            .background(Shu, RoundedCornerShape(size * 0.12f))
            .padding(size * 0.06f)
            .border(size * 0.025f, WashiLight.copy(alpha = 0.85f), RoundedCornerShape(size * 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            chars.forEach {
                Text(
                    it.toString(),
                    color = WashiLight,
                    fontFamily = Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** 円相 Ensō: a brush-stroke circle, drawn with a few layered ink arcs. */
@Composable
fun Enso(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.minDimension
        val center = Offset(size.width / 2, size.height / 2)
        fun arc(inset: Float, start: Float, sweep: Float, width: Float, alpha: Float) {
            val r = w / 2 - inset
            drawArc(
                color = color.copy(alpha = alpha),
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - r, center.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = width, cap = StrokeCap.Round),
            )
        }
        val s = w / 300f
        arc(18 * s, -70f, 318f, 15 * s, 0.92f)
        arc(14 * s, -40f, 250f, 7 * s, 0.55f)
        arc(23 * s, 20f, 200f, 5 * s, 0.4f)
        arc(16 * s, 210f, 30f, 4 * s, 0.35f) // dry-brush tail
    }
}

@Composable
fun SectionTitle(jp: String, en: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text(jp, color = Shu, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.size(8.dp))
        Text(en, color = SumiSoft, style = MaterialTheme.typography.labelLarge)
    }
}

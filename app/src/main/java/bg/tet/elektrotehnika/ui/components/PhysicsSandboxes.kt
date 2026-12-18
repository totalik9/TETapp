package bg.tet.elektrotehnika.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private fun DrawScope.drawArrowVec(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 6f,
    headSize: Float = 16f
) {
    drawLine(color, start, end, strokeWidth = strokeWidth)
    val ang = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val a1 = ang + PI * 0.82
    val a2 = ang - PI * 0.82
    val p = Path().apply {
        moveTo(end.x, end.y)
        lineTo((end.x + headSize * cos(a1)).toFloat(), (end.y + headSize * sin(a1)).toFloat())
        lineTo((end.x + headSize * cos(a2)).toFloat(), (end.y + headSize * sin(a2)).toFloat())
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawLabel(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 24f,
    bold: Boolean = true
) {
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = sizePx
        textAlign = android.graphics.Paint.Align.CENTER
        typeface = if (bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}

/**
 * SANDBOX 1: Interactive Ohm's Law, Current Direction & Power Simulator
 * Drag U and R sliders -> current arrows & electrons speed up/slow down, resistor glows hotter with P = U*I!
 */
@Composable
fun OhmPowerSandboxCard(modifier: Modifier = Modifier) {
    var voltage by remember { mutableFloatStateOf(12f) }
    var resistance by remember { mutableFloatStateOf(6f) }
    val current = voltage / resistance
    val power = voltage * current

    // Speed-proportional phase accumulator (runs smoothly at display refresh rate)
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    val liveCurrent = voltage / resistance
                    val speed = (liveCurrent * 0.085f).coerceIn(0.03f, 0.9f)
                    phase = (phase + dt * speed) % 1f
                }
                lastNanos = now
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Интерактивен симулатор: Закон на Ом", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(8.dp)) {
                    Text("НА ЖИВО", color = GreenSuccess, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                }
            }
            Text("Движи плъзгачите U и R — наблюдавай скоростта на тока I (+ → −), електроните e⁻ и нагряването P!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF7FAFD))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
            ) {
                val w = size.width
                val h = size.height
                val xL = w * 0.14f
                val xR = w * 0.86f
                val yT = h * 0.24f
                val yB = h * 0.80f
                val dark = Color(0xFF0F172A)
                val red = Color(0xFFDC2626)
                val blue = Color(0xFF2563EB)

                // Circuit loop rectangle
                drawLine(dark, Offset(xL, yT), Offset(xR, yT), 5f)
                drawLine(dark, Offset(xR, yT), Offset(xR, yB), 5f)
                drawLine(dark, Offset(xR, yB), Offset(xL, yB), 5f)
                drawLine(dark, Offset(xL, yB), Offset(xL, yT), 5f)

                // Moving particles along perimeter
                val pts = listOf(Offset(xL, yT), Offset(xR, yT), Offset(xR, yB), Offset(xL, yB), Offset(xL, yT))
                val segLens = (0 until 4).map { hypot((pts[it + 1].x - pts[it].x).toDouble(), (pts[it + 1].y - pts[it].y).toDouble()).toFloat() }
                val totalLen = segLens.sum()

                fun pointAt(frac: Float): Pair<Offset, Offset> {
                    var target = ((frac % 1f) + 1f) % 1f * totalLen
                    for (k in 0 until 4) {
                        if (target <= segLens[k] || k == 3) {
                            val u = (target / segLens[k]).coerceIn(0f, 1f)
                            val p = Offset(pts[k].x + (pts[k + 1].x - pts[k].x) * u, pts[k].y + (pts[k + 1].y - pts[k].y) * u)
                            val dir = Offset((pts[k + 1].x - pts[k].x) / segLens[k], (pts[k + 1].y - pts[k].y) / segLens[k])
                            return p to dir
                        }
                        target -= segLens[k]
                    }
                    return pts[0] to Offset(1f, 0f)
                }

                // Red conventional current arrows (CW: + -> -)
                for (k in 0 until 6) {
                    val (p, dir) = pointAt(phase + k / 6f)
                    drawArrowVec(
                        Offset(p.x - dir.x * 12f, p.y - dir.y * 12f),
                        Offset(p.x + dir.x * 12f, p.y + dir.y * 12f),
                        red, strokeWidth = 4.5f, headSize = 12f
                    )
                }
                // Blue electrons (CCW: - -> +)
                for (k in 0 until 10) {
                    val (p, _) = pointAt(-phase + k / 10f)
                    drawCircle(blue, 6f, p)
                }

                // Battery on left wire
                val by = (yT + yB) / 2f
                drawRect(Color(0xFFF7FAFD), Offset(xL - 18f, by - 16f), Size(36f, 32f))
                drawLine(red, Offset(xL - 22f, by - 9f), Offset(xL + 22f, by - 9f), 5f)
                drawLine(blue, Offset(xL - 12f, by + 9f), Offset(xL + 12f, by + 9f), 8f)
                drawLabel("+", xL - 30f, by - 6f, red, 24f)
                drawLabel("−", xL - 30f, by + 20f, blue, 24f)
                drawLabel("${"%.0f".format(voltage)}V", xL + 46f, by + 8f, NavyPrimary, 22f)

                // Resistor on top wire with heat glow proportional to power
                val heat = (power / 120f).coerceIn(0f, 1f)
                val resColor = Color(
                    red = 1f,
                    green = (0.94f - 0.65f * heat).coerceIn(0.2f, 1f),
                    blue = (0.72f - 0.65f * heat).coerceIn(0.1f, 1f)
                )
                val rw = w * 0.28f
                val rh = 38f
                val rx = w * 0.50f - rw / 2f
                drawRoundRect(resColor, Offset(rx, yT - rh / 2f), Size(rw, rh), CornerRadius(8f, 8f))
                drawRoundRect(if (heat > 0.45f) red else dark, Offset(rx, yT - rh / 2f), Size(rw, rh), CornerRadius(8f, 8f), style = Stroke(4f))
                drawLabel("R = ${"%.0f".format(resistance)} Ω", w * 0.50f, yT + 8f, dark, 22f)

                // Ammeter on right wire
                drawCircle(Color(0xFFFEF2F2), 24f, Offset(xR, by))
                drawCircle(red, 24f, Offset(xR, by), style = Stroke(4f))
                drawLabel("A", xR, by + 8f, red, 24f)

                // Center live readout
                drawLabel("I = ${"%.2f".format(current)} A   |   P = ${"%.1f".format(power)} W", w * 0.50f, by + 10f, NavyPrimary, 26f)
                drawLabel("Червено: ток I (+→−) · Синьо: електрони e−", w * 0.50f, by + 40f, Color(0xFF475569), 18f, bold = false)
            }

            // Sliders
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Напрежение U: ${"%.0f".format(voltage)} V", style = MaterialTheme.typography.labelLarge, color = RedAlert)
                Text("I = U/R = ${"%.2f".format(current)} A", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = voltage,
                onValueChange = { voltage = it },
                valueRange = 1f..24f,
                colors = SliderDefaults.colors(thumbColor = RedAlert, activeTrackColor = RedAlert)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Съпротивление R: ${"%.0f".format(resistance)} Ω", style = MaterialTheme.typography.labelLarge, color = OrangeWarm)
                Text("P = U·I = ${"%.1f".format(power)} W", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = OrangeWarm)
            }
            Slider(
                value = resistance,
                onValueChange = { resistance = it },
                valueRange = 2f..50f,
                colors = SliderDefaults.colors(thumbColor = OrangeWarm, activeTrackColor = OrangeWarm)
            )
        }
    }
}

/**
 * SANDBOX 2: Interactive Ampere Force Simulator (F = B * I * l * sin(alpha))
 */
@Composable
fun AmpereForceSandboxCard(modifier: Modifier = Modifier) {
    var bField by remember { mutableFloatStateOf(0.8f) }
    var current by remember { mutableFloatStateOf(6f) }
    var angleDeg by remember { mutableFloatStateOf(90f) }
    val lengthM = 0.5f
    val forceN = bField * current * lengthM * sin(Math.toRadians(angleDeg.toDouble())).toFloat()

    val inf = rememberInfiniteTransition(label = "ampere")
    val flowPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "ampereFlow"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Симулатор: Сила на Ампер (F = B·I·l·sin α)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(8.dp)) {
                    Text("НА ЖИВО", color = GreenSuccess, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                }
            }
            Text("Променяй B, I и ъгъла α (0°–90°): виж как при α = 0° силата пада до 0 N!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEFF6FF))
                    .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(12.dp))
            ) {
                val w = size.width
                val h = size.height
                val cx = w * 0.52f
                val cy = h * 0.52f
                val blue = Color(0xFF3B82F6)
                val red = Color(0xFFDC2626)
                val green = Color(0xFF16A34A)
                val dark = Color(0xFF0F172A)

                // Horizontal blue magnetic field lines B (left -> right) so angle alpha is visibly crystal clear!
                val lineDensity = (3 + (bField * 2.5f).toInt()).coerceIn(3, 7)
                for (k in 0 until lineDensity) {
                    val y = h * 0.16f + k * (h * 0.68f / (lineDensity - 1).coerceAtLeast(1))
                    drawArrowVec(Offset(w * 0.08f, y), Offset(w * 0.92f, y), blue.copy(alpha = 0.45f), strokeWidth = 3f, headSize = 12f)
                }
                drawLabel("Поле B → (${"%.1f".format(bField)} T)", w * 0.22f, 26f, Color(0xFF1D4ED8), 21f)

                // Tilted conductor at angleDeg relative to horizontal B
                val rad = Math.toRadians(angleDeg.toDouble())
                val halfLen = h * 0.36f
                val dx = (halfLen * cos(rad)).toFloat()
                val dy = (halfLen * sin(rad)).toFloat()
                val pStart = Offset(cx - dx, cy + dy)
                val pEnd = Offset(cx + dx, cy - dy)

                // Draw conductor rod
                drawLine(dark, pStart, pEnd, strokeWidth = 22f)
                drawLine(Color(0xFFFEF08A), pStart, pEnd, strokeWidth = 15f)

                // Animated current arrows along rod
                for (k in 0 until 3) {
                    val u = ((k / 3f) + flowPhase) % 1f
                    val px = pStart.x + (pEnd.x - pStart.x) * u
                    val py = pStart.y + (pEnd.y - pStart.y) * u
                    val ux = (pEnd.x - pStart.x) / (2f * halfLen)
                    val uy = (pEnd.y - pStart.y) / (2f * halfLen)
                    drawArrowVec(
                        Offset(px - ux * 10f, py - uy * 10f),
                        Offset(px + ux * 10f, py + uy * 10f),
                        red, strokeWidth = 4.5f, headSize = 11f
                    )
                }

                // Angle arc between horizontal B and conductor
                if (angleDeg > 5f) {
                    drawArc(
                        color = OrangeWarm,
                        startAngle = -angleDeg,
                        sweepAngle = angleDeg,
                        useCenter = false,
                        topLeft = Offset(cx - 44f, cy - 44f),
                        size = Size(88f, 88f),
                        style = Stroke(4f)
                    )
                }
                drawLabel("α=${"%.0f".format(angleDeg)}°", cx + 62f, cy - 10f, OrangeWarm, 22f)

                // Green Ampere Force vector scaled by forceN (max ~15 N)
                val fNorm = (forceN / 12f).coerceIn(0f, 1f)
                if (fNorm > 0.02f) {
                    val fLen = 36f + fNorm * (w * 0.28f)
                    drawArrowVec(Offset(cx, cy), Offset(cx - fLen, cy), green, strokeWidth = 10f, headSize = 24f)
                    drawLabel("F = ${"%.2f".format(forceN)} N", cx - fLen * 0.55f, cy - 18f, green, 25f)
                } else {
                    drawLabel("F = 0 N (I ‖ B)", cx - 100f, cy - 18f, Color(0xFF64748B), 24f)
                }
            }

            Surface(color = NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "F = ${"%.1f".format(bField)} · ${"%.0f".format(current)} · 0,5 · sin(${"%.0f".format(angleDeg)}°) = ${"%.2f".format(forceN)} N",
                    color = GoldAccent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text("Индукция B: ${"%.1f".format(bField)} T", style = MaterialTheme.typography.labelLarge)
            Slider(value = bField, onValueChange = { bField = it }, valueRange = 0.1f..2.0f)

            Text("Ток I: ${"%.0f".format(current)} A   (дължина l = 0,5 m)", style = MaterialTheme.typography.labelLarge, color = RedAlert)
            Slider(value = current, onValueChange = { current = it }, valueRange = 1f..15f, colors = SliderDefaults.colors(thumbColor = RedAlert, activeTrackColor = RedAlert))

            Text("Ъгъл α между I и B: ${"%.0f".format(angleDeg)}°", style = MaterialTheme.typography.labelLarge, color = OrangeWarm)
            Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = 0f..90f, colors = SliderDefaults.colors(thumbColor = OrangeWarm, activeTrackColor = OrangeWarm))
        }
    }
}

/**
 * SANDBOX 3: Interactive AC RLC Resonance & Phasor Simulator
 */
@Composable
fun RlcResonanceSandboxCard(modifier: Modifier = Modifier) {
    var freq by remember { mutableFloatStateOf(100f) }
    var lMh by remember { mutableFloatStateOf(100f) } // 0.1 H
    var cUf by remember { mutableFloatStateOf(10f) }  // 10 uF -> f0 = 159.2 Hz!
    val rOhm = 30.0
    val uVolt = 100.0

    val lH = lMh * 1e-3
    val cF = cUf * 1e-6
    val f0 = 1.0 / (2.0 * PI * sqrt(lH * cF))
    val xl = 2.0 * PI * freq * lH
    val xc = 1.0 / (2.0 * PI * freq * cF)
    val xNet = xl - xc
    val z = hypot(rOhm, xNet)
    val iSeries = uVolt / z
    val phiRad = atan2(xNet, rOhm)
    val phiDeg = Math.toDegrees(phiRad)
    val cosPhi = rOhm / z

    val inf = rememberInfiniteTransition(label = "rlc")
    val spin by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "rlcSpin"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Симулатор: AC RLC Резонанс и Фазори", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(8.dp)) {
                    Text("НА ЖИВО", color = GreenSuccess, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                }
            }
            Text("Плъзни честотата f през резонансната f₀ — виж как I достига пик и фазорите U и I съвпадат (φ = 0°)!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF7FAFD))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
            ) {
                val w = size.width
                val h = size.height
                val dark = Color(0xFF0F172A)
                val blue = Color(0xFF2563EB)
                val red = Color(0xFFDC2626)
                val green = Color(0xFF16A34A)

                // LEFT: Series Resonance Curve I(f) for f in 20..400 Hz
                val gx = w * 0.08f
                val gw = w * 0.50f
                val gy = h * 0.80f
                val gh = h * 0.62f
                drawLine(dark, Offset(gx, gy), Offset(gx + gw, gy), 3f)
                drawLine(dark, Offset(gx, gy), Offset(gx, gy - gh), 3f)
                drawLabel("I(f)", gx + 20f, gy - gh + 10f, blue, 20f)

                val iMax = uVolt / rOhm
                val path = Path()
                for (s in 0..80) {
                    val fSample = 20.0 + 380.0 * (s / 80.0)
                    val xs = 2.0 * PI * fSample * lH - 1.0 / (2.0 * PI * fSample * cF)
                    val iVal = uVolt / hypot(rOhm, xs)
                    val px = gx + (s / 80f) * gw
                    val py = gy - ((iVal / iMax).toFloat().coerceIn(0f, 1f)) * (gh - 12f)
                    if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(path, blue, style = Stroke(5f))

                // f0 vertical line
                if (f0 in 20.0..400.0) {
                    val fx0 = gx + (((f0 - 20.0) / 380.0).toFloat()) * gw
                    drawLine(green, Offset(fx0, gy), Offset(fx0, gy - gh + 8f), 3f)
                    drawLabel("f0=${"%.0f".format(f0)}", fx0, gy + 22f, green, 19f)
                }

                // Current frequency dot
                val curX = gx + ((freq - 20f) / 380f) * gw
                val curY = gy - ((iSeries / iMax).toFloat().coerceIn(0f, 1f)) * (gh - 12f)
                drawCircle(red, 10f, Offset(curX, curY))
                drawCircle(Color.White, 4f, Offset(curX, curY))

                // RIGHT: Live Rotating Phasors U (blue) & I (red shifted by -phi)
                val pcx = w * 0.79f
                val pcy = h * 0.48f
                val pr = min(w * 0.16f, h * 0.36f)
                drawCircle(Color(0xFFE2E8F0), pr, Offset(pcx, pcy), style = Stroke(3f))
                val ux = pcx + pr * cos(spin)
                val uy = pcy - pr * sin(spin)
                drawArrowVec(Offset(pcx, pcy), Offset(ux, uy), blue, strokeWidth = 5f, headSize = 14f)

                val iLen = (pr * (0.35f + 0.60f * (iSeries / iMax).toFloat())).coerceAtMost(pr)
                val iAng = spin - phiRad.toFloat()
                val ix = pcx + iLen * cos(iAng)
                val iy = pcy - iLen * sin(iAng)
                drawArrowVec(Offset(pcx, pcy), Offset(ix, iy), red, strokeWidth = 5f, headSize = 14f)

                drawLabel("U (синьо) / I (черв.)", pcx, h * 0.90f, dark, 18f, bold = false)
                val stateLbl = when {
                    kotlin.math.abs(phiDeg) < 4.0 -> "РЕЗОНАНС! φ ≈ 0°"
                    phiDeg > 0 -> "Индуктивна (I изостава)"
                    else -> "Капацитивна (I изпреварва)"
                }
                drawLabel(stateLbl, pcx, 24f, if (kotlin.math.abs(phiDeg) < 4.0) green else NavyPrimary, 19f)
            }

            Surface(color = NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        "f = ${"%.0f".format(freq)} Hz  |  f₀ = ${"%.1f".format(f0)} Hz  |  cos φ = ${"%.2f".format(cosPhi)}",
                        color = GoldAccent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "X_L = ${"%.1f".format(xl)} Ω · X_C = ${"%.1f".format(xc)} Ω · Z = ${"%.1f".format(z)} Ω · I = ${"%.2f".format(iSeries)} A · φ = ${"%.1f".format(phiDeg)}°",
                        color = Color.White, style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Text("Честота f: ${"%.0f".format(freq)} Hz", style = MaterialTheme.typography.labelLarge, color = RedAlert)
            Slider(value = freq, onValueChange = { freq = it }, valueRange = 20f..400f, colors = SliderDefaults.colors(thumbColor = RedAlert, activeTrackColor = RedAlert))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("L: ${"%.0f".format(lMh)} mH", style = MaterialTheme.typography.labelMedium)
                    Slider(value = lMh, onValueChange = { lMh = it }, valueRange = 20f..250f)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("C: ${"%.0f".format(cUf)} μF", style = MaterialTheme.typography.labelMedium)
                    Slider(value = cUf, onValueChange = { cUf = it }, valueRange = 2f..50f)
                }
            }
        }
    }
}

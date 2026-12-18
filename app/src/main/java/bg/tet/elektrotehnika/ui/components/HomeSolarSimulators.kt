package bg.tet.elektrotehnika.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.data.AcBtuClass
import bg.tet.elektrotehnika.data.BatteryFlowState
import bg.tet.elektrotehnika.data.CableSpecLine
import bg.tet.elektrotehnika.data.InstallationKind
import bg.tet.elektrotehnika.data.RealWorldInstallationsEngine
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val WireBrown = Color(0xFF78350F)
private val WireBlue = Color(0xFF2563EB)
private val WireGreenPE = Color(0xFF16A34A)
private val WireBlack = Color(0xFF1E293B)
private val WireGrey = Color(0xFF64748B)
private val WireRedDC = Color(0xFFDC2626)

private fun DrawScope.instText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 19f,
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

private fun DrawScope.drawFlowDots(
    start: Offset,
    end: Offset,
    phase: Float,
    color: Color,
    count: Int = 3,
    reverse: Boolean = false
) {
    for (k in 0 until count) {
        val raw = (phase + k.toFloat() / count) % 1f
        val u = if (reverse) 1f - raw else raw
        val px = start.x + (end.x - start.x) * u
        val py = start.y + (end.y - start.y) * u
        drawCircle(color, 5.5f, Offset(px, py))
    }
}

private fun DrawScope.drawCableBadge(label: String, cx: Float, cy: Float, bg: Color = Color(0xFFFEF3C7), fg: Color = Color(0xFF78350F)) {
    val w = (label.length * 10.5f + 16f).coerceAtLeast(66f)
    val h = 24f
    drawRoundRect(bg, Offset(cx - w / 2f, cy - h / 2f), Size(w, h), CornerRadius(6f, 6f))
    drawRoundRect(fg, Offset(cx - w / 2f, cy - h / 2f), Size(w, h), CornerRadius(6f, 6f), style = Stroke(1.8f))
    instText(label, cx, cy + 6f, fg, 16f, bold = true)
}

/**
 * Master Hub showing all 4 Real-Time Full Scheme Diagram Simulations:
 * 1) Hot Water Boiler  2) Inverter Air Conditioner  3) Electric Oven (1f / 3f)  4) Solar Panels + 48V Batteries
 */
@Composable
fun RealWorldInstallationsHubCard(
    initialKind: InstallationKind = InstallationKind.BOILER,
    modifier: Modifier = Modifier
) {
    var selected by remember(initialKind) { mutableStateOf(initialKind) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = OrangeWarm, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    "Реални ел. схеми на живо (Дом & Солар)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Пълни инсталационни схеми по БДС HD 60364 със сечения на кабели (mm²), защити и живи токове",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InstallationKind.entries.forEach { kind ->
                FilterChip(
                    selected = selected == kind,
                    onClick = { selected = kind },
                    label = { Text(kind.shortLabel, fontWeight = if (selected == kind) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = GoldAccent
                    )
                )
            }
        }

        when (selected) {
            InstallationKind.BOILER -> BoilerInstallationSimulatorCard()
            InstallationKind.AIR_CONDITIONER -> AirConditionerSimulatorCard()
            InstallationKind.ELECTRIC_OVEN -> ElectricOvenSimulatorCard()
            InstallationKind.SOLAR_BATTERY -> SolarBatterySimulatorCard()
        }
    }
}

@Composable
private fun CableSpecsListView(lines: List<CableSpecLine>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "Сечения на кабели (mm²), цветове (БДС HD 308) и защити:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        lines.forEach { item ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.segment, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text("Кабел: ${item.cableSize}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Жила: ${item.wireColors}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Защита: ${item.protection}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = OrangeWarm)
                }
            }
        }
    }
}

// ============================================================================
// 1. HOT WATER BOILER REAL-TIME SCHEMATIC SIMULATOR
// ============================================================================

@Composable
fun BoilerInstallationSimulatorCard(modifier: Modifier = Modifier) {
    var powerKw by remember { mutableFloatStateOf(2.0f) }
    var targetTemp by remember { mutableFloatStateOf(60f) }
    var waterTemp by remember { mutableFloatStateOf(32f) }
    var thermostatOn by remember { mutableStateOf(true) }
    var cableLenM by remember { mutableFloatStateOf(12f) }
    var leakageFault by remember { mutableStateOf(false) }

    val res = RealWorldInstallationsEngine.simulateBoiler(
        powerKw = powerKw.toDouble(),
        currentTempC = waterTemp.toDouble(),
        targetTempC = targetTemp.toDouble(),
        cableLengthM = cableLenM.toDouble(),
        earthLeakageFault = leakageFault,
        thermostatActive = thermostatOn
    )

    // Real-time simulated water heating / slow cooling loop with 2.5 °C thermostat hysteresis
    LaunchedEffect(Unit) {
        while (true) {
            delay(350L)
            if (leakageFault) {
                if (waterTemp > 22f) {
                    waterTemp = (waterTemp - 0.12f).coerceAtLeast(22f)
                }
            } else if (thermostatOn) {
                waterTemp = (waterTemp + powerKw * 0.45f).coerceAtMost(targetTemp)
                if (waterTemp >= targetTemp) {
                    thermostatOn = false
                }
            } else {
                if (waterTemp > 22f) {
                    waterTemp = (waterTemp - 0.12f).coerceAtLeast(22f)
                }
                if (waterTemp <= targetTemp - 2.5f) {
                    thermostatOn = true
                }
            }
        }
    }

    val inf = rememberInfiniteTransition(label = "boilerFlow")
    val phase by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "boilerPhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.rcdTripped) RedAlert else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Схема: Електрически бойлер (230 V AC)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Surface(color = if (res.rcdTripped) RedAlert else if (res.heatingActive) OrangeWarm else GreenSuccess, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (res.rcdTripped) "ДТЗ СПРЯ!" else if (res.heatingActive) "НАГРЯВА" else "ЗАГРЯТ",
                        color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Live Full Boiler Schematic Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (res.rcdTripped) RedAlert else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height
                val yL = h * 0.28f
                val yN = h * 0.56f
                val yPE = h * 0.80f

                // 3-wire bus lines: L (brown), N (blue), PE (green)
                val xRcd = w * 0.36f
                val xSw = w * 0.56f
                val xTank = w * 0.73f

                // Board box (MCB B16/B25)
                drawRoundRect(Color(0xFFEFF6FF), Offset(w * 0.03f, h * 0.14f), Size(w * 0.15f, h * 0.72f), CornerRadius(10f, 10f))
                drawRoundRect(NavyPrimary, Offset(w * 0.03f, h * 0.14f), Size(w * 0.15f, h * 0.72f), CornerRadius(10f, 10f), style = Stroke(3f))
                instText("ТАБЛО", w * 0.105f, h * 0.25f, NavyPrimary, 16f)
                instText(if (res.recommendedCableMm2 >= 4.0) "B25" else "B16", w * 0.105f, h * 0.44f, RedAlert, 21f)
                instText("230 V", w * 0.105f, h * 0.64f, WireBlue, 17f)

                // RCD (ДТЗ 30 mA)
                drawRoundRect(if (res.rcdTripped) Color(0xFFFEE2E2) else Color(0xFFDCFCE7), Offset(xRcd - w * 0.075f, h * 0.18f), Size(w * 0.15f, h * 0.50f), CornerRadius(10f, 10f))
                drawRoundRect(if (res.rcdTripped) RedAlert else GreenSuccess, Offset(xRcd - w * 0.075f, h * 0.18f), Size(w * 0.15f, h * 0.50f), CornerRadius(10f, 10f), style = Stroke(3f))
                instText("ДТЗ", xRcd, h * 0.36f, if (res.rcdTripped) RedAlert else Color(0xFF14532D), 19f)
                instText("30 mA", xRcd, h * 0.52f, if (res.rcdTripped) RedAlert else Color(0xFF14532D), 17f)
                if (res.rcdTripped) instText("ИЗКЛ!", xRcd, h * 0.64f, RedAlert, 16f)

                // 2-Pole Boiler Switch 20A
                drawRoundRect(Color(0xFFFEF9C3), Offset(xSw - w * 0.065f, h * 0.20f), Size(w * 0.13f, h * 0.46f), CornerRadius(10f, 10f))
                drawRoundRect(NavyPrimary, Offset(xSw - w * 0.065f, h * 0.20f), Size(w * 0.13f, h * 0.46f), CornerRadius(10f, 10f), style = Stroke(2.8f))
                instText("Ключ", xSw, h * 0.36f, NavyPrimary, 16f)
                instText("2P 20A", xSw, h * 0.53f, OrangeWarm, 15f)

                // Wires connecting Board -> RCD -> Switch -> Boiler
                drawLine(WireBrown, Offset(w * 0.18f, yL), Offset(xRcd - w * 0.075f, yL), 5f)
                drawLine(WireBlue, Offset(w * 0.18f, yN), Offset(xRcd - w * 0.075f, yN), 5f)
                drawLine(WireBrown, Offset(xRcd + w * 0.075f, yL), Offset(xSw - w * 0.065f, yL), 5f)
                drawLine(WireBlue, Offset(xRcd + w * 0.075f, yN), Offset(xSw - w * 0.065f, yN), 5f)
                drawLine(WireBrown, Offset(xSw + w * 0.065f, yL), Offset(xTank, yL), 5f)
                drawLine(WireBlue, Offset(xSw + w * 0.065f, yN), Offset(xTank, yN), 5f)
                drawLine(WireGreenPE, Offset(w * 0.18f, yPE), Offset(xTank + w * 0.04f, yPE), 5f)

                // Cable Size Badge right on the main feed!
                drawCableBadge("3×${"%.1f".format(res.recommendedCableMm2)} mm²", (xSw + xTank) / 2f, h * 0.13f)
                instText("L (каф.)", w * 0.232f, yL - 10f, WireBrown, 13f)
                instText("N (син)", w * 0.232f, yN - 10f, WireBlue, 13f)
                instText("PE (жълто-зел. корпус)", w * 0.44f, yPE + 22f, WireGreenPE, 15f)

                // Animated live current dots when heating
                if (res.heatingActive) {
                    drawFlowDots(Offset(w * 0.18f, yL), Offset(xTank, yL), phase, RedAlert, 5, reverse = false)
                    drawFlowDots(Offset(w * 0.18f, yN), Offset(xTank, yN), phase, WireBlue, 5, reverse = true)
                } else if (res.rcdTripped) {
                    // Fault spark to PE ground!
                    drawLine(RedAlert, Offset(xTank + w * 0.04f, yL + 10f), Offset(xTank + w * 0.04f, yPE), 5f)
                    instText("Утечка!", xTank - 18f, h * 0.69f, RedAlert, 16f)
                }

                // Boiler Water Tank on right with temperature color gradient!
                val tankX = xTank
                val tankW = w * 0.24f
                val tempFrac = ((waterTemp - 20f) / 55f).coerceIn(0f, 1f)
                val waterColor = Color(
                    red = 0.20f + 0.78f * tempFrac,
                    green = 0.62f - 0.30f * tempFrac,
                    blue = 0.95f - 0.75f * tempFrac,
                    alpha = 0.45f
                )
                drawRoundRect(waterColor, Offset(tankX, h * 0.14f), Size(tankW, h * 0.72f), CornerRadius(18f, 18f))
                drawRoundRect(NavyPrimary, Offset(tankX, h * 0.14f), Size(tankW, h * 0.72f), CornerRadius(18f, 18f), style = Stroke(4f))

                // Heating coil inside tank
                val coilColor = if (res.heatingActive) RedAlert else Color(0xFF64748B)
                val cxT = tankX + tankW / 2f
                drawRoundRect(coilColor.copy(alpha = 0.18f), Offset(cxT - 34f, h * 0.47f), Size(68f, h * 0.26f), CornerRadius(10f, 10f))
                drawRoundRect(coilColor, Offset(cxT - 34f, h * 0.47f), Size(68f, h * 0.26f), CornerRadius(10f, 10f), style = Stroke(3.2f))
                instText("${"%.0f".format(waterTemp)}°C", cxT, h * 0.33f, NavyPrimary, 24f)
                instText("R=${"%.1f".format(res.heaterResistanceOhm)}Ω", cxT, h * 0.63f, coilColor, 14f)
                instText("80 L", cxT, h * 0.82f, NavyPrimary, 16f)
            }

            // Telemetry banner
            Surface(color = if (res.rcdTripped) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "I = ${"%.2f".format(res.currentAmp)} A  |  R = ${"%.1f".format(res.heaterResistanceOhm)} Ω  |  ΔU = ${"%.2f".format(res.voltageDropV)} V (${"%.1f".format(res.voltageDropPct)} %)  |  t(80L) ≈ ${"%.0f".format(res.heatingTimeMin80L)} мин",
                        color = GoldAccent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Interactive controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Мощност: ${"%.1f".format(powerKw)} kW", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Text("Термостат: ${"%.0f".format(targetTemp)} °C", style = MaterialTheme.typography.labelLarge, color = OrangeWarm, modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Slider(value = powerKw, onValueChange = { powerKw = it }, valueRange = 1.5f..3.5f, modifier = Modifier.weight(1f))
                Slider(
                    value = targetTemp,
                    onValueChange = {
                        targetTemp = it
                        if (waterTemp > it) {
                            waterTemp = it - 5f
                            thermostatOn = true
                        } else if (waterTemp <= it - 2.5f) {
                            thermostatOn = true
                        }
                    },
                    valueRange = 35f..75f, modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = OrangeWarm, activeTrackColor = OrangeWarm)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Дължина на кабела от таблото: ${"%.0f".format(cableLenM)} m", style = MaterialTheme.typography.labelMedium)
                Text("Кабел: 3 × ${"%.1f".format(res.recommendedCableMm2)} mm²", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            }
            Slider(value = cableLenM, onValueChange = { cableLenM = it }, valueRange = 4f..45f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (leakageFault) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (leakageFault) "СИМУЛАЦИЯ: Утечка към корпуса (30 mA) → ДТЗ изключи!"
                    else "Симулирай пробив на нагревател (тест на ДТЗ 30 mA)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (leakageFault) RedAlert else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = leakageFault, onCheckedChange = { leakageFault = it })
            }

            CableSpecsListView(res.cableTable)
        }
    }
}

// ============================================================================
// 2. INVERTER AIR CONDITIONER REAL-TIME SCHEMATIC SIMULATOR
// ============================================================================

@Composable
fun AirConditionerSimulatorCard(modifier: Modifier = Modifier) {
    var btu by remember { mutableStateOf(AcBtuClass.BTU_12K) }
    var loadPct by remember { mutableFloatStateOf(70f) }
    var isHeating by remember { mutableStateOf(false) }

    val res = RealWorldInstallationsEngine.simulateAirConditioner(
        btu = btu,
        loadPercent = loadPct.toDouble(),
        isHeatingMode = isHeating
    )

    val inf = rememberInfiniteTransition(label = "acAnim")
    val spinDeg by inf.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween((1600 - loadPct * 10).toInt().coerceAtLeast(450), easing = LinearEasing), RepeatMode.Restart),
        label = "fanSpin"
    )
    val flowPhase = (spinDeg / 360f) % 1f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Схема: Инверторен климатик (230 V AC)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Surface(color = if (isHeating) OrangeWarm else WireBlue, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (isHeating) "ОТОПЛЕНИЕ" else "ОХЛАЖДАНЕ",
                        color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // BTU Selector
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AcBtuClass.entries.forEach { item ->
                    FilterChip(
                        selected = btu == item,
                        onClick = { btu = item },
                        label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent)
                    )
                }
            }

            // Live AC Schematic Canvas: Panel (C16/C20) -> Outdoor Unit (Inverter + Fan) <-> 4x1.5mm2 -> Indoor Unit
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (isHeating) OrangeWarm else WireBlue, RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height

                // Left: Panel with MCB C16/C20 + RCD Type A
                drawRoundRect(Color(0xFFEFF6FF), Offset(w * 0.03f, h * 0.18f), Size(w * 0.17f, h * 0.64f), CornerRadius(10f, 10f))
                drawRoundRect(NavyPrimary, Offset(w * 0.03f, h * 0.18f), Size(w * 0.17f, h * 0.64f), CornerRadius(10f, 10f), style = Stroke(3f))
                instText("ТАБЛО", w * 0.115f, h * 0.30f, NavyPrimary, 16f)
                instText(if (btu == AcBtuClass.BTU_24K) "C20" else "C16", w * 0.115f, h * 0.50f, OrangeWarm, 22f)
                instText("ДТЗ A", w * 0.115f, h * 0.70f, GreenSuccess, 16f)

                // Power cable: Panel -> Outdoor Unit (3x2.5 or 3x4.0 mm2)
                val xOutL = w * 0.36f
                val xOutR = w * 0.63f
                drawLine(WireBrown, Offset(w * 0.20f, h * 0.36f), Offset(xOutL, h * 0.36f), 5f)
                drawLine(WireBlue, Offset(w * 0.20f, h * 0.50f), Offset(xOutL, h * 0.50f), 5f)
                drawLine(WireGreenPE, Offset(w * 0.20f, h * 0.64f), Offset(xOutL, h * 0.64f), 4.5f)
                drawFlowDots(Offset(w * 0.20f, h * 0.36f), Offset(xOutL, h * 0.36f), flowPhase, RedAlert, 3)
                drawCableBadge(if (btu == AcBtuClass.BTU_24K) "3×4,0 mm²" else "3×2,5 mm²", w * 0.28f, h * 0.20f)

                // Center: Outdoor Unit (Inverter Compressor + Animated Spinning Fan!)
                drawRoundRect(Color(0xFFF1F5F9), Offset(xOutL, h * 0.16f), Size(xOutR - xOutL, h * 0.68f), CornerRadius(12f, 12f))
                drawRoundRect(NavyPrimary, Offset(xOutL, h * 0.16f), Size(xOutR - xOutL, h * 0.68f), CornerRadius(12f, 12f), style = Stroke(3.5f))
                instText("ВЪНШНО ТЯЛО", (xOutL + xOutR) / 2f, h * 0.27f, NavyPrimary, 16f)

                val fcx = (xOutL + xOutR) / 2f
                val fcy = h * 0.53f
                val fr = 32f
                drawCircle(Color.White, fr, Offset(fcx, fcy))
                drawCircle(Color(0xFF475569), fr, Offset(fcx, fcy), style = Stroke(3f))
                for (b in 0..2) {
                    val rad = Math.toRadians((spinDeg + b * 120f).toDouble())
                    drawLine(
                        if (isHeating) OrangeWarm else WireBlue,
                        Offset(fcx, fcy),
                        Offset(fcx + (fr - 5f) * cos(rad).toFloat(), fcy + (fr - 5f) * sin(rad).toFloat()),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(NavyPrimary, 6f, Offset(fcx, fcy))
                instText("BLDC ${"%.0f".format(loadPct)}%", fcx, h * 0.78f, OrangeWarm, 15f)

                // Inter-unit Communication Cable (4x1.5 mm2: L, N, S-signal, PE)
                val xInL = w * 0.78f
                drawLine(WireBrown, Offset(xOutR, h * 0.34f), Offset(xInL, h * 0.34f), 3.5f)
                drawLine(WireBlue, Offset(xOutR, h * 0.45f), Offset(xInL, h * 0.45f), 3.5f)
                drawLine(Color(0xFF9333EA), Offset(xOutR, h * 0.56f), Offset(xInL, h * 0.56f), 3.5f) // S data signal!
                drawLine(WireGreenPE, Offset(xOutR, h * 0.67f), Offset(xInL, h * 0.67f), 3.5f)
                drawFlowDots(Offset(xOutR, h * 0.56f), Offset(xInL, h * 0.56f), flowPhase, Color(0xFF9333EA), 2)
                drawCableBadge(if (btu == AcBtuClass.BTU_24K) "5×1,5 mm²" else "4×1,5 mm²", (xOutR + xInL) / 2f, h * 0.20f, Color(0xFFF3E8FF), Color(0xFF6B21A8))
                instText("L·N·S·PE", (xOutR + xInL) / 2f, h * 0.80f, Color(0xFF6B21A8), 14f)

                // Right: Indoor Unit with animated cool/warm airflow waves!
                val inColor = if (isHeating) Color(0xFFFFEDD5) else Color(0xFFE0F2FE)
                val airColor = if (isHeating) OrangeWarm else WireBlue
                drawRoundRect(inColor, Offset(xInL, h * 0.22f), Size(w * 0.19f, h * 0.44f), CornerRadius(12f, 12f))
                drawRoundRect(airColor, Offset(xInL, h * 0.22f), Size(w * 0.19f, h * 0.44f), CornerRadius(12f, 12f), style = Stroke(3f))
                instText("ВЪТР.", xInL + w * 0.095f, h * 0.38f, NavyPrimary, 16f)
                instText("${"%.1f".format(res.thermalPowerKw)}kW", xInL + w * 0.095f, h * 0.55f, airColor, 18f)
                // Airflow streaks downward
                for (k in 0..2) {
                    val ax = xInL + w * (0.04f + k * 0.055f)
                    val ay = h * 0.69f + ((flowPhase + k * 0.2f) % 1f) * 26f
                    drawLine(airColor, Offset(ax, ay), Offset(ax, ay + 12f), 4f, cap = StrokeCap.Round)
                }
            }

            Surface(color = NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "P_ел = ${"%.2f".format(res.elecPowerKw)} kW  |  I = ${"%.2f".format(res.currentAmp)} A  |  cos φ = ${"%.2f".format(res.cosPhi)}  |  S = ${"%.2f".format(res.apparentKva)} kVA",
                        color = GoldAccent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Натоварване на инвертора: ${"%.0f".format(loadPct)} %", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isHeating) "Отопление" else "Охлаждане", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Switch(checked = isHeating, onCheckedChange = { isHeating = it })
                }
            }
            Slider(
                value = loadPct, onValueChange = { loadPct = it }, valueRange = 20f..100f,
                colors = SliderDefaults.colors(thumbColor = if (isHeating) OrangeWarm else WireBlue, activeTrackColor = if (isHeating) OrangeWarm else WireBlue)
            )

            CableSpecsListView(res.cableTable)
        }
    }
}

// ============================================================================
// 3. ELECTRIC OVEN & CERAMIC HOB (1-PHASE 230V vs 3-PHASE 400V) SIMULATOR
// ============================================================================

@Composable
fun ElectricOvenSimulatorCard(modifier: Modifier = Modifier) {
    var isThreePhase by remember { mutableStateOf(false) }
    var ovenOn by remember { mutableStateOf(true) }
    var hob1On by remember { mutableStateOf(true) }
    var hob2On by remember { mutableStateOf(false) }
    var hob3On by remember { mutableStateOf(false) }
    var cableMm2 by remember { mutableFloatStateOf(6.0f) } // 2.5, 4.0, 6.0 for 1-phase test!

    val res = RealWorldInstallationsEngine.simulateElectricOven(
        isThreePhase = isThreePhase,
        ovenOn = ovenOn,
        hob1On = hob1On,
        hob2On = hob2On,
        hob3On = hob3On,
        selectedCableMm2 = cableMm2.toDouble()
    )

    val inf = rememberInfiniteTransition(label = "ovenAnim")
    val phase by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "ovenPhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.breakerTripped) RedAlert else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Схема: Ел. печка и котлони", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Surface(color = if (res.breakerTripped) RedAlert else if (res.totalPowerKw > 0) OrangeWarm else GreenSuccess, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (res.breakerTripped) "MCB ИЗКЛЮЧИ!" else "${"%.1f".format(res.totalPowerKw)} kW",
                        color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // 1-Phase vs 3-Phase Toggle + 1-Phase Cable Size test chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isThreePhase,
                    onClick = { isThreePhase = false },
                    label = { Text("Монофазна 230 V", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isThreePhase,
                    onClick = { isThreePhase = true },
                    label = { Text("Трифазна 400 V", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent),
                    modifier = Modifier.weight(1f)
                )
            }

            if (!isThreePhase) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Кабел:", style = MaterialTheme.typography.labelMedium)
                    listOf(2.5f to "3×2,5 (16A)", 4.0f to "3×4,0 (25A)", 6.0f to "3×6,0 (32A)").forEach { (sz, lbl) ->
                        FilterChip(
                            selected = cableMm2 == sz,
                            onClick = { cableMm2 = sz },
                            label = { Text(lbl, style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                        )
                    }
                }
            }

            // Live Oven & Hob Schematic Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (res.breakerTripped) RedAlert else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height

                // Left: Distribution Panel + MCB
                drawRoundRect(if (res.breakerTripped) Color(0xFFFEE2E2) else Color(0xFFEFF6FF), Offset(w * 0.03f, h * 0.14f), Size(w * 0.18f, h * 0.72f), CornerRadius(10f, 10f))
                drawRoundRect(if (res.breakerTripped) RedAlert else NavyPrimary, Offset(w * 0.03f, h * 0.14f), Size(w * 0.18f, h * 0.72f), CornerRadius(10f, 10f), style = Stroke(3f))
                instText("ТАБЛО", w * 0.12f, h * 0.27f, NavyPrimary, 16f)
                instText(if (isThreePhase) "3P C16" else "C${res.breakerLimitAmp.toInt()}", w * 0.12f, h * 0.49f, if (res.breakerTripped) RedAlert else OrangeWarm, 20f)
                instText(if (res.breakerTripped) "ИЗКЛ!" else "ДТЗ 30mA", w * 0.12f, h * 0.71f, if (res.breakerTripped) RedAlert else GreenSuccess, 15f)

                val xTerm = w * 0.50f
                val xOven = w * 0.62f

                // Wires from Panel -> Terminal Block (Клеморед)
                if (isThreePhase) {
                    val ys = listOf(h * 0.24f, h * 0.37f, h * 0.50f, h * 0.63f, h * 0.76f)
                    val cols = listOf(WireBrown, WireBlack, WireGrey, WireBlue, WireGreenPE)
                    val lbls = listOf("L1", "L2", "L3", "N", "PE")
                    ys.forEachIndexed { idx, y ->
                        drawLine(cols[idx], Offset(w * 0.21f, y), Offset(xTerm, y), 4.5f)
                        instText(lbls[idx], w * 0.25f, y - 6f, cols[idx], 13f)
                    }
                    if (!res.breakerTripped && res.iL1 > 0.1) drawFlowDots(Offset(w * 0.21f, ys[0]), Offset(xTerm, ys[0]), phase, RedAlert, 3)
                    if (!res.breakerTripped && res.iL2 > 0.1) drawFlowDots(Offset(w * 0.21f, ys[1]), Offset(xTerm, ys[1]), phase, RedAlert, 3)
                    if (!res.breakerTripped && res.iL3 > 0.1) drawFlowDots(Offset(w * 0.21f, ys[2]), Offset(xTerm, ys[2]), phase, RedAlert, 3)
                    drawCableBadge("5×2,5 mm² СВТ", w * 0.36f, h * 0.12f)
                } else {
                    val yL = h * 0.32f; val yN = h * 0.54f; val yPE = h * 0.76f
                    drawLine(WireBrown, Offset(w * 0.21f, yL), Offset(xTerm, yL), 6f)
                    drawLine(WireBlue, Offset(w * 0.21f, yN), Offset(xTerm, yN), 6f)
                    drawLine(WireGreenPE, Offset(w * 0.21f, yPE), Offset(xTerm, yPE), 5f)
                    if (!res.breakerTripped && res.totalPowerKw > 0.1) {
                        drawFlowDots(Offset(w * 0.21f, yL), Offset(xTerm, yL), phase, RedAlert, 4)
                        drawFlowDots(Offset(w * 0.21f, yN), Offset(xTerm, yN), phase, WireBlue, 4, reverse = true)
                    }
                    drawCableBadge("3×${"%.1f".format(cableMm2)} mm² СВТ", w * 0.36f, h * 0.15f)
                    instText("I = ${"%.1f".format(res.maxPhaseCurrentAmp)} A", w * 0.36f, h * 0.45f, if (res.breakerTripped) RedAlert else NavyPrimary, 19f)
                }

                // Terminal Block (Клеморед — NO Schuko plug!)
                drawRoundRect(Color(0xFFFEF9C3), Offset(xTerm, h * 0.20f), Size(w * 0.10f, h * 0.60f), CornerRadius(8f, 8f))
                drawRoundRect(NavyPrimary, Offset(xTerm, h * 0.20f), Size(w * 0.10f, h * 0.60f), CornerRadius(8f, 8f), style = Stroke(2.5f))
                instText("Клеми", xTerm + w * 0.05f, h * 0.48f, NavyPrimary, 13f)
                instText("32A", xTerm + w * 0.05f, h * 0.62f, OrangeWarm, 14f)

                // Right: Electric Oven & 3 Ceramic Hobs visual
                drawLine(WireBlack, Offset(xTerm + w * 0.10f, h * 0.50f), Offset(xOven, h * 0.50f), 4f)
                val ow = w * 0.34f
                drawRoundRect(Color(0xFFE2E8F0), Offset(xOven, h * 0.12f), Size(ow, h * 0.78f), CornerRadius(14f, 14f))
                drawRoundRect(NavyPrimary, Offset(xOven, h * 0.12f), Size(ow, h * 0.78f), CornerRadius(14f, 14f), style = Stroke(3.5f))

                // 3 Hobs on top row
                val hobs = listOf(hob1On to "1.2", hob2On to "1.8", hob3On to "2.2")
                hobs.forEachIndexed { idx, (on, kwLbl) ->
                    val hx = xOven + ow * (0.20f + idx * 0.30f)
                    val hy = h * 0.29f
                    val active = on && !res.breakerTripped
                    drawCircle(if (active) Color(0xFFEF4444) else Color(0xFF334155), 18f, Offset(hx, hy))
                    drawCircle(if (active) GoldAccent else Color(0xFF94A3B8), 11f, Offset(hx, hy), style = Stroke(2.5f))
                    instText(kwLbl, hx, hy + 30f, NavyPrimary, 13f)
                }

                // Oven chamber on bottom half
                val ovenActive = ovenOn && !res.breakerTripped
                drawRoundRect(
                    if (ovenActive) Color(0xFFFED7AA) else Color(0xFFCBD5E1),
                    Offset(xOven + 14f, h * 0.49f),
                    Size(ow - 28f, h * 0.34f),
                    CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    if (ovenActive) OrangeWarm else NavyPrimary,
                    Offset(xOven + 14f, h * 0.49f),
                    Size(ow - 28f, h * 0.34f),
                    CornerRadius(10f, 10f),
                    style = Stroke(3f)
                )
                instText(if (ovenActive) "ФУРНА 2,5 kW" else "ФУРНА ИЗКЛ", xOven + ow / 2f, h * 0.69f, if (ovenActive) Color(0xFF9A3412) else Color(0xFF475569), 17f)
            }

            // Live Load Toggles (Oven + 3 Hobs)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = ovenOn, onClick = { ovenOn = !ovenOn }, label = { Text("Фурна 2,5kW") })
                FilterChip(selected = hob1On, onClick = { hob1On = !hob1On }, label = { Text("Котл.1 1,2kW") })
                FilterChip(selected = hob2On, onClick = { hob2On = !hob2On }, label = { Text("Котл.2 1,8kW") })
                FilterChip(selected = hob3On, onClick = { hob3On = !hob3On }, label = { Text("Котл.3 2,2kW") })
            }

            Surface(color = if (res.breakerTripped) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    val curLine = if (isThreePhase) {
                        "L1=${"%.1f".format(res.iL1)}A · L2=${"%.1f".format(res.iL2)}A · L3=${"%.1f".format(res.iL3)}A  |  Загуби кабел: ${"%.0f".format(res.cableLossWatt)} W"
                    } else {
                        "I = ${"%.1f".format(res.maxPhaseCurrentAmp)} A (макс ${res.breakerLimitAmp.toInt()} A)  |  Загуби кабел: ${"%.0f".format(res.cableLossWatt)} W"
                    }
                    Text(curLine, color = GoldAccent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }

            CableSpecsListView(res.cableTable)
        }
    }
}

// ============================================================================
// 4. HYBRID SOLAR PV + 48V LiFePO4 BATTERY INSTALLATION SIMULATOR
// ============================================================================

@Composable
fun SolarBatterySimulatorCard(modifier: Modifier = Modifier) {
    var sunshinePct by remember { mutableFloatStateOf(80f) }
    var homeLoadKw by remember { mutableFloatStateOf(1.8f) }
    var batterySoc by remember { mutableFloatStateOf(65f) }
    var gridAvailable by remember { mutableStateOf(true) }

    val res = RealWorldInstallationsEngine.simulateSolarBattery(
        sunshinePercent = sunshinePct.toDouble(),
        homeLoadKw = homeLoadKw.toDouble(),
        batterySocPct = batterySoc.toDouble(),
        gridAvailable = gridAvailable
    )

    val inf = rememberInfiniteTransition(label = "solarAnim")
    val phase by inf.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "solarPhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.isBackupPowerLost) RedAlert else GoldAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Схема: Соларни панели + Батерии 48 V", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Surface(
                    color = when {
                        res.isBackupPowerLost -> RedAlert
                        res.batteryFlow == BatteryFlowState.CHARGING -> GreenSuccess
                        res.batteryFlow == BatteryFlowState.DISCHARGING -> OrangeWarm
                        else -> NavyPrimary
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        when {
                            res.isBackupPowerLost -> "НЯМА ТОК"
                            res.batteryFlow == BatteryFlowState.CHARGING -> "ЗАРЕЖДА"
                            res.batteryFlow == BatteryFlowState.DISCHARGING -> "ОТ БАТЕРИЯ"
                            else -> "МРЕЖА"
                        },
                        color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Live Hybrid Solar + MPPT + 48V LiFePO4 + Inverter + Home + Grid Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (sunshinePct > 15f) Color(0xFFF8FAFC) else Color(0xFFE2E8F0))
                    .border(1.5.dp, if (res.isBackupPowerLost) RedAlert else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height

                // TOP-LEFT: Sun + PV Panels (10 x 450W = 4.5 kWp)
                val sunR = 16f + (sunshinePct / 100f) * 10f
                val sunAlpha = (sunshinePct / 100f).coerceIn(0.12f, 1f)
                drawCircle(Color(0xFFFACC15).copy(alpha = sunAlpha), sunR, Offset(w * 0.09f, h * 0.14f))
                if (sunshinePct > 20f) {
                    for (r in 0..7) {
                        val a = r * PI / 4.0 + phase * 0.5
                        drawLine(
                            OrangeWarm.copy(alpha = sunAlpha),
                            Offset(w * 0.09f + (sunR + 3f) * cos(a).toFloat(), h * 0.14f + (sunR + 3f) * sin(a).toFloat()),
                            Offset(w * 0.09f + (sunR + 10f) * cos(a).toFloat(), h * 0.14f + (sunR + 10f) * sin(a).toFloat()),
                            2.5f
                        )
                    }
                }

                val pvRect = Offset(w * 0.04f, h * 0.27f)
                val pvW = w * 0.23f
                val pvH = h * 0.28f
                drawRoundRect(Color(0xFF1E3A8A), pvRect, Size(pvW, pvH), CornerRadius(10f, 10f))
                drawRoundRect(GoldAccent, pvRect, Size(pvW, pvH), CornerRadius(10f, 10f), style = Stroke(3f))
                instText("PV 4,5 kWp", pvRect.x + pvW / 2f, pvRect.y + pvH * 0.42f, Color.White, 16f)
                instText("${"%.2f".format(res.pvPowerKw)} kW", pvRect.x + pvW / 2f, pvRect.y + pvH * 0.76f, GoldAccent, 18f)

                // DC PV String Cable (2 x 6 mm2 H1Z2Z2-K + gPV 15A + DC SPD) -> Inverter
                val invX = w * 0.41f
                val invW = w * 0.21f
                val invY = h * 0.24f
                val invH = h * 0.34f
                drawLine(WireRedDC, Offset(pvRect.x + pvW, h * 0.37f), Offset(invX, h * 0.37f), 4.5f)
                drawLine(WireBlack, Offset(pvRect.x + pvW, h * 0.45f), Offset(invX, h * 0.45f), 4.5f)
                if (res.pvPowerKw > 0.05) {
                    drawFlowDots(Offset(pvRect.x + pvW, h * 0.37f), Offset(invX, h * 0.37f), phase, GoldAccent, 3)
                }
                drawCableBadge("6 mm² PV", (pvRect.x + pvW + invX) / 2f, h * 0.23f, Color(0xFFFEE2E2), WireRedDC)
                instText("gPV 15A", (pvRect.x + pvW + invX) / 2f, h * 0.54f, WireRedDC, 13f)

                // CENTER: Hybrid Inverter 5 kW (MPPT + Charger + Inverter)
                drawRoundRect(Color(0xFFEFF6FF), Offset(invX, invY), Size(invW, invH), CornerRadius(12f, 12f))
                drawRoundRect(NavyPrimary, Offset(invX, invY), Size(invW, invH), CornerRadius(12f, 12f), style = Stroke(3.5f))
                instText("ХИБРИДЕН", invX + invW / 2f, invY + invH * 0.30f, NavyPrimary, 14f)
                instText("ИНВЕРТОР", invX + invW / 2f, invY + invH * 0.54f, NavyPrimary, 15f)
                instText("5 kW MPPT", invX + invW / 2f, invY + invH * 0.79f, OrangeWarm, 15f)

                // BOTTOM-CENTER: 48V (51.2V) LiFePO4 Battery 10 kWh + 25/35 mm2 DC cable + MEGA 125A
                val batX = w * 0.34f
                val batY = h * 0.72f
                val batW = w * 0.35f
                val batH = h * 0.24f
                val invMidX = invX + invW / 2f
                drawLine(WireRedDC, Offset(invMidX - 10f, invY + invH), Offset(invMidX - 10f, batY), 7f)
                drawLine(WireBlack, Offset(invMidX + 10f, invY + invH), Offset(invMidX + 10f, batY), 7f)

                when (res.batteryFlow) {
                    BatteryFlowState.CHARGING -> {
                        drawFlowDots(Offset(invMidX - 10f, invY + invH), Offset(invMidX - 10f, batY), phase, GreenSuccess, 2, reverse = false)
                    }
                    BatteryFlowState.DISCHARGING -> {
                        drawFlowDots(Offset(invMidX - 10f, invY + invH), Offset(invMidX - 10f, batY), phase, OrangeWarm, 2, reverse = true)
                    }
                    BatteryFlowState.IDLE -> {}
                }
                drawCableBadge("${res.recommendedBatCableMm2} mm² DC", invMidX + w * 0.16f, (invY + invH + batY) / 2f, Color(0xFFFFEDD5), Color(0xFF9A3412))
                instText("MEGA 125A", invMidX - w * 0.14f, (invY + invH + batY) / 2f + 5f, WireRedDC, 14f)

                // Battery body with live SOC fill bar
                drawRoundRect(Color.White, Offset(batX, batY), Size(batW, batH), CornerRadius(10f, 10f))
                val socFrac = (batterySoc / 100f).coerceIn(0.05f, 1f)
                val socColor = when {
                    batterySoc <= 20f -> RedAlert
                    batterySoc <= 45f -> OrangeWarm
                    else -> GreenSuccess
                }
                drawRoundRect(socColor.copy(alpha = 0.28f), Offset(batX + 3f, batY + 3f), Size((batW - 6f) * socFrac, batH - 6f), CornerRadius(8f, 8f))
                drawRoundRect(socColor, Offset(batX, batY), Size(batW, batH), CornerRadius(10f, 10f), style = Stroke(3f))
                val batDirLbl = when (res.batteryFlow) {
                    BatteryFlowState.CHARGING -> "+${"%.0f".format(res.batteryCurrentAmp)}A"
                    BatteryFlowState.DISCHARGING -> "−${"%.0f".format(res.batteryCurrentAmp)}A"
                    BatteryFlowState.IDLE -> "0 A"
                }
                instText("LiFePO₄ 51,2V · ${"%.0f".format(batterySoc)}%", batX + batW / 2f, batY + batH * 0.44f, NavyPrimary, 15f)
                instText("10 kWh ($batDirLbl)", batX + batW / 2f, batY + batH * 0.80f, socColor, 15f)

                // TOP-RIGHT: Home AC Load (230 V, 3x4/6 mm2, C25 + RCD)
                val homeX = w * 0.77f
                val homeY = h * 0.14f
                val homeW = w * 0.20f
                val homeH = h * 0.30f
                drawLine(WireBrown, Offset(invX + invW, h * 0.30f), Offset(homeX, h * 0.30f), 5f)
                drawLine(WireBlue, Offset(invX + invW, h * 0.38f), Offset(homeX, h * 0.38f), 5f)
                if (!res.isBackupPowerLost) {
                    drawFlowDots(Offset(invX + invW, h * 0.30f), Offset(homeX, h * 0.30f), phase, GreenSuccess, 3)
                }
                drawCableBadge("3×6 mm²", (invX + invW + homeX) / 2f, h * 0.17f)

                drawRoundRect(if (res.isBackupPowerLost) Color(0xFFFEE2E2) else Color(0xFFDCFCE7), Offset(homeX, homeY), Size(homeW, homeH), CornerRadius(10f, 10f))
                drawRoundRect(if (res.isBackupPowerLost) RedAlert else GreenSuccess, Offset(homeX, homeY), Size(homeW, homeH), CornerRadius(10f, 10f), style = Stroke(3f))
                instText("ДОМ 230V", homeX + homeW / 2f, homeY + homeH * 0.38f, NavyPrimary, 15f)
                instText("${"%.1f".format(res.homeLoadKw)} kW", homeX + homeW / 2f, homeY + homeH * 0.74f, if (res.isBackupPowerLost) RedAlert else Color(0xFF14532D), 17f)

                // BOTTOM-RIGHT: 230V Grid connection (import / export / off-grid!)
                val gridY = h * 0.58f
                drawLine(if (gridAvailable) WireBlue else Color(0xFF94A3B8), Offset(invX + invW, h * 0.50f), Offset(homeX, gridY + 20f), 4f)
                if (gridAvailable && res.gridPowerKw > 0.05) {
                    drawFlowDots(Offset(homeX, gridY + 20f), Offset(invX + invW, h * 0.50f), phase, WireBlue, 2)
                } else if (gridAvailable && res.gridPowerKw < -0.05) {
                    drawFlowDots(Offset(invX + invW, h * 0.50f), Offset(homeX, gridY + 20f), phase, GreenSuccess, 2)
                }
                drawRoundRect(if (gridAvailable) Color(0xFFE0F2FE) else Color(0xFFFEE2E2), Offset(homeX, gridY), Size(homeW, h * 0.32f), CornerRadius(10f, 10f))
                drawRoundRect(if (gridAvailable) WireBlue else RedAlert, Offset(homeX, gridY), Size(homeW, h * 0.32f), CornerRadius(10f, 10f), style = Stroke(2.5f))
                instText("МРЕЖА", homeX + homeW / 2f, gridY + h * 0.13f, NavyPrimary, 15f)
                val gridLbl = when {
                    !gridAvailable -> "АВАРИЯ!"
                    res.gridPowerKw > 0.05 -> "Внос ${"%.1f".format(res.gridPowerKw)}"
                    res.gridPowerKw < -0.05 -> "Износ ${"%.1f".format(-res.gridPowerKw)}"
                    else -> "0,0 kW"
                }
                instText(gridLbl, homeX + homeW / 2f, gridY + h * 0.25f, if (!gridAvailable) RedAlert else WireBlue, 14f)
            }

            // Live Telemetry Banner
            Surface(color = if (res.isBackupPowerLost) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "PV: ${"%.2f".format(res.pvPowerKw)} kW (${"%.0f".format(res.pvVoltageDc)} V / ${"%.1f".format(res.pvCurrentAmp)} A)  |  Бат. 51,2V: ${"%.1f".format(res.batteryCurrentAmp)} A  |  AC: ${"%.1f".format(res.homeCurrentAc)} A",
                        color = GoldAccent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Interactive Sliders: Sunshine, Home Load, Battery SOC, Grid Outage toggle
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Слънчева светлина (PV): ${"%.0f".format(sunshinePct)} %", style = MaterialTheme.typography.labelLarge, color = OrangeWarm)
                Text("${"%.2f".format(res.pvPowerKw)} kW", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = OrangeWarm)
            }
            Slider(
                value = sunshinePct, onValueChange = { sunshinePct = it }, valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = OrangeWarm, activeTrackColor = OrangeWarm)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Товар дом: ${"%.1f".format(homeLoadKw)} kW", style = MaterialTheme.typography.labelMedium)
                    Slider(value = homeLoadKw, onValueChange = { homeLoadKw = it }, valueRange = 0.3f..5.0f)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Батерия SOC: ${"%.0f".format(batterySoc)} %", style = MaterialTheme.typography.labelMedium, color = GreenSuccess)
                    Slider(
                        value = batterySoc, onValueChange = { batterySoc = it }, valueRange = 10f..100f,
                        colors = SliderDefaults.colors(thumbColor = GreenSuccess, activeTrackColor = GreenSuccess)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!gridAvailable) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (gridAvailable) "Ел. мрежа 230 V: НАЛИЧНА (On-Grid хибрид)"
                    else "АВАРИЯ НА МРЕЖАТА: Резервен Off-Grid режим от батерията!",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!gridAvailable) Color(0xFF9A3412) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = gridAvailable, onCheckedChange = { gridAvailable = it })
            }

            CableSpecsListView(res.cableTable)
        }
    }
}

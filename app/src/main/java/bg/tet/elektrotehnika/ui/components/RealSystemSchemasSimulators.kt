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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountTree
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import bg.tet.elektrotehnika.data.ApartmentBranch
import bg.tet.elektrotehnika.data.CableSpecLine
import bg.tet.elektrotehnika.data.EvDriveMode
import bg.tet.elektrotehnika.data.FullSystemSchemaKind
import bg.tet.elektrotehnika.data.GridCrossBorderState
import bg.tet.elektrotehnika.data.GridStorageState
import bg.tet.elektrotehnika.data.IceKeyPosition
import bg.tet.elektrotehnika.data.RealSystemSchemasEngine
import bg.tet.elektrotehnika.data.SchemaSubsystemNote
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import kotlin.math.abs

private val SysBrown = Color(0xFF78350F)
private val SysBlue = Color(0xFF2563EB)
private val SysGreenPE = Color(0xFF16A34A)
private val SysOrangeHV = Color(0xFFF97316)
private val SysRed = Color(0xFFDC2626)
private val SysSlate = Color(0xFF475569)
private val SysPurple = Color(0xFF7C3AED)

private fun DrawScope.sysText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 18f,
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

private fun DrawScope.sysFlowDots(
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
        drawCircle(color, 5f, Offset(px, py))
    }
}

private fun DrawScope.sysBox(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    fill: Color,
    border: Color,
    strokeW: Float = 3f,
    radius: Float = 10f
) {
    drawRoundRect(fill, Offset(left, top), Size(width, height), CornerRadius(radius, radius))
    drawRoundRect(border, Offset(left, top), Size(width, height), CornerRadius(radius, radius), style = Stroke(strokeW))
}

@Composable
private fun SubsystemInspectorView(notes: List<SchemaSubsystemNote>) {
    var selectedIdx by remember(notes) { mutableIntStateOf(0) }
    val safeIdx = selectedIdx.coerceIn(0, (notes.size - 1).coerceAtLeast(0))
    val current = notes[safeIdx]

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Разгледай подсистемите в схемата (докосни за подробно обяснение):",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            notes.forEachIndexed { idx, note ->
                FilterChip(
                    selected = safeIdx == idx,
                    onClick = { selectedIdx = idx },
                    label = { Text(note.title.substringBefore(" ("), style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = GoldAccent
                    )
                )
            }
        }
        Surface(
            color = NavyPrimary,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(current.title, color = GoldAccent, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                Text(current.summary, color = Color(0xFF93C5FD), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelMedium)
                Text(current.details, color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun SystemCableTableView(title: String, lines: List<CableSpecLine>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        lines.forEach { item ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.segment, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text("Кабел: ${item.cableSize}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Жила / Цвят: ${item.wireColors}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Защита: ${item.protection}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = OrangeWarm)
                }
            }
        }
    }
}

/**
 * Unified Hub for all 3 Complete System Wiring Schemas:
 * 1) Entire Apartment (230V)  2) Entire Gasoline Engine Car (12V)  3) Entire Electric Car (400/800V + 12V)
 */
@Composable
fun FullSystemSchemasHubCard(
    initialKind: FullSystemSchemaKind = FullSystemSchemaKind.APARTMENT,
    modifier: Modifier = Modifier
) {
    var selected by remember(initialKind) { mutableStateOf(initialKind) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccountTree, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    "Цялостни ел. схеми: Апартамент · Кола · EV · Мрежа БГ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Пълни реални електрически архитектури — от апартамента и автомобила до цялата 400 kV мрежа на България",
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
            FullSystemSchemaKind.entries.forEach { kind ->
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
            FullSystemSchemaKind.APARTMENT -> ApartmentWiringSimulatorCard()
            FullSystemSchemaKind.GASOLINE_CAR -> GasolineCarWiringSimulatorCard()
            FullSystemSchemaKind.ELECTRIC_CAR -> ElectricCarWiringSimulatorCard()
            FullSystemSchemaKind.BULGARIA_GRID -> BulgariaPowerGridSimulatorCard()
        }
    }
}

// ============================================================================
// 1. ENTIRE APARTMENT FULL-SYSTEM WIRING SCHEMA SIMULATOR
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApartmentWiringSimulatorCard(modifier: Modifier = Modifier) {
    var enabledBranches by remember {
        mutableStateOf(
            setOf(
                ApartmentBranch.LIGHTING,
                ApartmentBranch.LIVING_SOCKETS,
                ApartmentBranch.KITCHEN_SOCKETS,
                ApartmentBranch.BOILER,
                ApartmentBranch.AIR_COND
            )
        )
    }
    var mainBreakerA by remember { mutableIntStateOf(40) }
    var bathLeakFault by remember { mutableStateOf(false) }

    val res = RealSystemSchemasEngine.simulateApartment(
        enabledBranches = enabledBranches,
        mainBreakerAmp = mainBreakerA,
        bathroomLeakageFault = bathLeakFault
    )

    val inf = rememberInfiniteTransition(label = "aptAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "aptPhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.isAlert) RedAlert else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Цялостна схема: Апартамент (230 V TN-S)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = if (res.isAlert) RedAlert else GreenSuccess, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        when {
                            res.mainBreakerTripped -> "C$mainBreakerA ИЗКЛ!"
                            res.wetRcdTripped -> "ДТЗ 2 ИЗКЛ!"
                            else -> "${"%.1f".format(res.totalCurrentAmp)} A"
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Full Apartment Panel & 7-Branch Schematic Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(285.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (res.isAlert) RedAlert else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height

                // LEFT COLUMN: Meter Board (ЕТ) + Main Feeder (3x10mm2) + Main Protection (C40 + SPD + U-Relay)
                val etX = w * 0.02f
                val etW = w * 0.16f
                sysBox(etX, h * 0.08f, etW, h * 0.34f, Color(0xFFEFF6FF), NavyPrimary)
                sysText("ЕТ Етаж", etX + etW / 2f, h * 0.17f, NavyPrimary, 15f)
                sysText("230 V", etX + etW / 2f, h * 0.27f, SysBlue, 16f)
                sysText("3×10mm²", etX + etW / 2f, h * 0.37f, SysBrown, 13f)

                // PE + N Busbars bottom-left
                sysBox(etX, h * 0.56f, etW, h * 0.16f, Color(0xFFDBEAFE), SysBlue, 2.5f, 8f)
                sysText("Шина N", etX + etW / 2f, h * 0.66f, SysBlue, 14f)
                sysBox(etX, h * 0.76f, etW, h * 0.16f, Color(0xFFDCFCE7), SysGreenPE, 2.5f, 8f)
                sysText("Шина PE", etX + etW / 2f, h * 0.86f, Color(0xFF14532D), 14f)

                // MAIN PANEL INPUT BLOCK (C40 + SPD + U-Relay)
                val mainX = w * 0.23f
                val mainW = w * 0.17f
                val mainBg = if (res.mainBreakerTripped) Color(0xFFFEE2E2) else Color(0xFFFEF9C3)
                val mainBd = if (res.mainBreakerTripped) RedAlert else NavyPrimary
                sysBox(mainX, h * 0.08f, mainW, h * 0.42f, mainBg, mainBd)
                sysText("АТ Вход", mainX + mainW / 2f, h * 0.17f, NavyPrimary, 15f)
                sysText("C$mainBreakerA", mainX + mainW / 2f, h * 0.28f, if (res.mainBreakerTripped) RedAlert else OrangeWarm, 20f)
                sysText("SPD + U", mainX + mainW / 2f, h * 0.39f, SysSlate, 13f)
                sysText(if (res.mainBreakerTripped) "ИЗКЛ!" else "${"%.0f".format(res.totalCurrentAmp)} A", mainX + mainW / 2f, h * 0.47f, if (res.mainBreakerTripped) RedAlert else GreenSuccess, 14f)

                // Feeder wire ET -> Main
                drawLine(SysBrown, Offset(etX + etW, h * 0.22f), Offset(mainX, h * 0.22f), 5.5f)
                drawLine(SysBlue, Offset(etX + etW, h * 0.30f), Offset(mainX, h * 0.30f), 4.5f)
                drawLine(SysGreenPE, Offset(etX + etW, h * 0.84f), Offset(w * 0.97f, h * 0.84f), 3.5f)
                if (!res.mainBreakerTripped && res.totalCurrentAmp > 0.1) {
                    sysFlowDots(Offset(etX + etW, h * 0.22f), Offset(mainX, h * 0.22f), phase, RedAlert, 2)
                }

                // MIDDLE COLUMN: 3 Protection Groups (Direct B10/C32 | RCD 1 Dry | RCD 2 Wet)
                val grpX = w * 0.45f
                val grpW = w * 0.17f

                // Group A: Direct MCB bus (Lighting + Oven)
                sysBox(grpX, h * 0.05f, grpW, h * 0.20f, Color(0xFFF1F5F9), NavyPrimary, 2.5f)
                sysText("Директни", grpX + grpW / 2f, h * 0.13f, NavyPrimary, 14f)
                sysText("B10 · C32", grpX + grpW / 2f, h * 0.22f, SysSlate, 13f)

                // Group B: RCD 1 (Sockets + Kitchen + AC)
                sysBox(grpX, h * 0.29f, grpW, h * 0.24f, Color(0xFFDCFCE7), GreenSuccess, 2.5f)
                sysText("ДТЗ 1", grpX + grpW / 2f, h * 0.37f, Color(0xFF14532D), 16f)
                sysText("30mA Тип A", grpX + grpW / 2f, h * 0.46f, Color(0xFF166534), 12f)
                sysText("Стаи/Кухня", grpX + grpW / 2f, h * 0.51f, SysSlate, 11f)

                // Group C: RCD 2 / RCBO (Boiler + Washer Wet Zones)
                val rcd2Bg = if (res.wetRcdTripped) Color(0xFFFEE2E2) else Color(0xFFE0F2FE)
                val rcd2Bd = if (res.wetRcdTripped) RedAlert else SysBlue
                sysBox(grpX, h * 0.57f, grpW, h * 0.23f, rcd2Bg, rcd2Bd, 2.5f)
                sysText("ДТЗ 2", grpX + grpW / 2f, h * 0.65f, if (res.wetRcdTripped) RedAlert else NavyPrimary, 16f)
                sysText(if (res.wetRcdTripped) "УТЕЧКА!" else "30mA Мокри", grpX + grpW / 2f, h * 0.75f, if (res.wetRcdTripped) RedAlert else SysBlue, 12f)

                // Busbar from Main -> 3 Groups
                val busX = mainX + mainW + w * 0.025f
                drawLine(SysBrown, Offset(mainX + mainW, h * 0.26f), Offset(busX, h * 0.26f), 4.5f)
                drawLine(SysBrown, Offset(busX, h * 0.15f), Offset(busX, h * 0.68f), 4.5f)
                listOf(h * 0.15f, h * 0.41f, h * 0.68f).forEach { gy ->
                    drawLine(SysBrown, Offset(busX, gy), Offset(grpX, gy), 4f)
                }

                // RIGHT COLUMN: All 7 Apartment Branches (K1..K7)
                val brX = w * 0.67f
                val brW = w * 0.30f
                val branches = listOf(
                    ApartmentBranch.LIGHTING to h * 0.05f,
                    ApartmentBranch.OVEN_HOB to h * 0.16f,
                    ApartmentBranch.LIVING_SOCKETS to h * 0.27f,
                    ApartmentBranch.KITCHEN_SOCKETS to h * 0.38f,
                    ApartmentBranch.AIR_COND to h * 0.49f,
                    ApartmentBranch.BOILER to h * 0.60f,
                    ApartmentBranch.WASHER_BATH to h * 0.71f
                )
                val brH = h * 0.095f
                branches.forEach { (b, topY) ->
                    val midY = topY + brH / 2f
                    val isOn = b in res.activeBranches
                    val isRcdCut = res.wetRcdTripped && b.isWetZone && (b in enabledBranches)
                    val curA = res.branchCurrentsA[b] ?: 0.0
                    val srcY = when {
                        !b.rcdProtected -> h * 0.15f
                        b.isWetZone -> h * 0.68f
                        else -> h * 0.41f
                    }
                    val lineCol = when {
                        isRcdCut -> RedAlert
                        isOn -> SysBrown
                        else -> Color(0xFFCBD5E1)
                    }
                    drawLine(lineCol, Offset(grpX + grpW, srcY), Offset(brX, midY), if (isOn) 3.5f else 2f)
                    if (isOn && curA > 0.1) {
                        sysFlowDots(Offset(grpX + grpW, srcY), Offset(brX, midY), phase, OrangeWarm, 2)
                    }

                    val fill = when {
                        isRcdCut -> Color(0xFFFEE2E2)
                        isOn -> Color(0xFFDCFCE7)
                        else -> Color(0xFFF1F5F9)
                    }
                    val border = when {
                        isRcdCut -> RedAlert
                        isOn -> GreenSuccess
                        else -> Color(0xFF94A3B8)
                    }
                    sysBox(brX, topY, brW, brH, fill, border, 2f, 7f)
                    val sizeLbl = when (b) {
                        ApartmentBranch.LIGHTING -> "1,5mm²"
                        ApartmentBranch.OVEN_HOB -> "6mm²"
                        else -> "2,5mm²"
                    }
                    val rightTxt = when {
                        isRcdCut -> "ДТЗ!"
                        isOn -> "${"%.1f".format(curA)}A"
                        else -> "ИЗКЛ"
                    }
                    sysText("${b.code} ${b.shortName} · $sizeLbl · $rightTxt", brX + brW / 2f, midY + 5f, if (isRcdCut) RedAlert else NavyPrimary, 12.5f)
                }

                sysText("PE жълто-зелен (общ за всички контакти, бойлер и ДСУП 4 mm²)", w * 0.58f, h * 0.94f, SysGreenPE, 13.5f)
            }

            // Live Telemetry Banner
            Surface(color = if (res.isAlert) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "P_общ = ${"%.2f".format(res.totalPowerKw)} kW  |  I_общ = ${"%.1f".format(res.totalCurrentAmp)} A / $mainBreakerA A  |  ΔU (10 mm²) = ${"%.2f".format(res.feederDropVolt)} V (${"%.1f".format(res.feederDropPct)} %)",
                        color = GoldAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Main Breaker Rating Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Главен MCB:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                listOf(32, 40, 50).forEach { amp ->
                    FilterChip(
                        selected = mainBreakerA == amp,
                        onClick = { mainBreakerA = amp },
                        label = { Text("C$amp (${"%.1f".format(amp * 0.23)} kW)", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent)
                    )
                }
            }

            // Interactive 7-Branch Toggles
            Text("Включвай и изключвай кръговете в апартамента:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ApartmentBranch.entries.forEach { branch ->
                    val on = branch in enabledBranches
                    FilterChip(
                        selected = on,
                        onClick = {
                            enabledBranches = if (on) enabledBranches - branch else enabledBranches + branch
                        },
                        label = {
                            Text(
                                "${branch.code} ${branch.shortName} (${"%.1f".format(branch.nominalKw)}kW)",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }

            // Bathroom RCD 30 mA Fault Test Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (bathLeakFault) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (bathLeakFault) "ТЕСТ ДТЗ 2: Утечка в банята (30 mA) → само мокрите кръгове паднаха!"
                    else "Симулирай утечка в банята (провери селективността на ДТЗ 2)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (bathLeakFault) RedAlert else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = bathLeakFault, onCheckedChange = { bathLeakFault = it })
            }

            SubsystemInspectorView(RealSystemSchemasEngine.apartmentSubsystems)
            SystemCableTableView("Пълна таблица на кабелите, цветовете и защитите в апартамента:", res.cableTable)
        }
    }
}

// ============================================================================
// 2. ENTIRE GASOLINE ENGINE (ICE) CAR ELECTRICAL SCHEMA SIMULATOR
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GasolineCarWiringSimulatorCard(modifier: Modifier = Modifier) {
    var keyPos by remember { mutableStateOf(IceKeyPosition.ENGINE_RUNNING) }
    var headlightsOn by remember { mutableStateOf(true) }
    var radFanOn by remember { mutableStateOf(false) }
    var defrostOn by remember { mutableStateOf(false) }
    var audioOn by remember { mutableStateOf(true) }
    var altFault by remember { mutableStateOf(false) }

    val res = RealSystemSchemasEngine.simulateGasolineCar(
        keyPos = keyPos,
        headlightsOn = headlightsOn,
        radiatorFanOn = radFanOn,
        rearDefrostOn = defrostOn,
        audioOn = audioOn,
        alternatorFault = altFault
    )

    val inf = rememberInfiniteTransition(label = "iceAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "icePhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.isAlert) RedAlert else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Цялостна схема: Бензинов автомобил (12 V)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = when {
                        res.isAlert -> RedAlert
                        keyPos == IceKeyPosition.CRANKING -> OrangeWarm
                        keyPos == IceKeyPosition.ENGINE_RUNNING -> GreenSuccess
                        else -> NavyPrimary
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "${"%.1f".format(res.systemVoltageV)} V",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Key / Engine Mode Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IceKeyPosition.entries.forEach { pos ->
                    FilterChip(
                        selected = keyPos == pos,
                        onClick = { keyPos = pos },
                        label = { Text(pos.shortLabel, style = MaterialTheme.typography.labelMedium, fontWeight = if (keyPos == pos) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent)
                    )
                }
            }

            // Full Gasoline Car Electrical Architecture Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (res.isAlert) RedAlert else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height

                // TOP-LEFT: 12V Lead-Acid / AGM Battery
                val batX = w * 0.03f; val batY = h * 0.07f; val batW = w * 0.22f; val batH = h * 0.28f
                val batFill = if (res.batteryCurrentAmp < -20.0) Color(0xFFFFEDD5) else if (res.batteryCurrentAmp > 0.5) Color(0xFFDCFCE7) else Color(0xFFEFF6FF)
                sysBox(batX, batY, batW, batH, batFill, NavyPrimary)
                sysText("АКУМУЛАТОР", batX + batW / 2f, batY + batH * 0.28f, NavyPrimary, 14f)
                sysText("${"%.1f".format(res.systemVoltageV)} V · 60Ah", batX + batW / 2f, batY + batH * 0.56f, SysRed, 15f)
                val batLbl = when {
                    res.batteryCurrentAmp > 0.5 -> "+${"%.0f".format(res.batteryCurrentAmp)}A (Зар.)"
                    res.batteryCurrentAmp < -0.5 -> "${"%.0f".format(res.batteryCurrentAmp)}A (Разр.)"
                    else -> "40 mA покой"
                }
                sysText(batLbl, batX + batW / 2f, batY + batH * 0.84f, if (res.batteryCurrentAmp >= 0) GreenSuccess else OrangeWarm, 13f)

                // TOP-CENTER: Alternator (3-ph + 6-diode bridge + 14.2V reg)
                val altX = w * 0.34f; val altY = h * 0.07f; val altW = w * 0.26f; val altH = h * 0.28f
                val altActive = res.alternatorCurrentAmp > 0.5
                sysBox(
                    altX, altY, altW, altH,
                    if (res.isAlert) Color(0xFFFEE2E2) else if (altActive) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                    if (res.isAlert) RedAlert else if (altActive) GreenSuccess else SysSlate
                )
                sysText("АЛТЕРНАТОР", altX + altW / 2f, altY + altH * 0.28f, NavyPrimary, 14f)
                sysText("3ф + 6 диода", altX + altW / 2f, altY + altH * 0.54f, SysSlate, 13f)
                sysText(
                    if (res.isAlert) "АВАРИЯ 0 A!" else if (altActive) "${"%.0f".format(res.alternatorCurrentAmp)} A · 14,2V" else "0 A (спрян)",
                    altX + altW / 2f, altY + altH * 0.82f,
                    if (res.isAlert) RedAlert else if (altActive) GreenSuccess else SysSlate, 13.5f
                )

                // Cable Battery <-> Alternator (25 mm2 + MEGA 150A)
                drawLine(SysRed, Offset(batX + batW, batY + batH * 0.45f), Offset(altX, altY + altH * 0.45f), 5.5f)
                sysText("25mm²", (batX + batW + altX) / 2f, batY + batH * 0.30f, SysRed, 12f)
                if (altActive) {
                    sysFlowDots(Offset(altX, altY + altH * 0.45f), Offset(batX + batW, batY + batH * 0.45f), phase, GreenSuccess, 2)
                }

                // TOP-RIGHT: Starter Motor + Solenoid (35 mm2 direct!)
                val stX = w * 0.69f; val stY = h * 0.07f; val stW = w * 0.28f; val stH = h * 0.28f
                val cranking = res.starterCurrentAmp > 1.0
                sysBox(
                    stX, stY, stW, stH,
                    if (cranking) Color(0xFFFFEDD5) else Color(0xFFF1F5F9),
                    if (cranking) OrangeWarm else SysSlate
                )
                sysText("СТАРТЕР + ШАЛТЕР", stX + stW / 2f, stY + stH * 0.28f, NavyPrimary, 13.5f)
                sysText("35 mm² · Кл. 50", stX + stW / 2f, stY + stH * 0.56f, SysRed, 13f)
                sysText(if (cranking) "185 A ПИК!" else "0 A (покой)", stX + stW / 2f, stY + stH * 0.84f, if (cranking) RedAlert else SysSlate, 14f)

                // Direct heavy 35 mm2 bus over top to Starter
                drawLine(SysRed, Offset(batX + batW * 0.6f, batY), Offset(batX + batW * 0.6f, h * 0.025f), 5f)
                drawLine(SysRed, Offset(batX + batW * 0.6f, h * 0.025f), Offset(stX + stW * 0.5f, h * 0.025f), 5f)
                drawLine(SysRed, Offset(stX + stW * 0.5f, h * 0.025f), Offset(stX + stW * 0.5f, stY), 5f)
                if (cranking) {
                    sysFlowDots(Offset(batX + batW * 0.6f, h * 0.025f), Offset(stX + stW * 0.5f, h * 0.025f), phase, RedAlert, 5)
                }

                // MIDDLE-LEFT: PDC Fuse/Relay Box + Ignition Switch (30 -> 15 / 50)
                val pdcX = w * 0.03f; val pdcY = h * 0.46f; val pdcW = w * 0.26f; val pdcH = h * 0.34f
                sysBox(pdcX, pdcY, pdcW, pdcH, Color(0xFFFEF9C3), NavyPrimary)
                sysText("ТАБЛО PDC / BCM", pdcX + pdcW / 2f, pdcY + pdcH * 0.24f, NavyPrimary, 13.5f)
                sysText(keyPos.dinTerminal, pdcX + pdcW / 2f, pdcY + pdcH * 0.48f, OrangeWarm, 13f)
                sysText("Бушони + Релета", pdcX + pdcW / 2f, pdcY + pdcH * 0.72f, SysSlate, 12.5f)
                sysText("Товар: ${"%.1f".format(res.accessoriesAmp)} A", pdcX + pdcW / 2f, pdcY + pdcH * 0.90f, SysBlue, 13f)

                // Battery -> PDC wire (10 mm2)
                drawLine(SysRed, Offset(batX + batW * 0.45f, batY + batH), Offset(pdcX + pdcW * 0.40f, pdcY), 5f)
                if (res.totalLoadAmp > 0.5) {
                    sysFlowDots(Offset(batX + batW * 0.45f, batY + batH), Offset(pdcX + pdcW * 0.40f, pdcY), phase, RedAlert, 2)
                }

                // MIDDLE-CENTER: Engine ECU + Sensors + CAN-Bus (60 Ohm)
                val ecuX = w * 0.35f; val ecuY = h * 0.46f; val ecuW = w * 0.26f; val ecuH = h * 0.34f
                val ecuAwake = keyPos != IceKeyPosition.OFF
                sysBox(ecuX, ecuY, ecuW, ecuH, if (ecuAwake) Color(0xFFE0E7FF) else Color(0xFFF1F5F9), if (ecuAwake) SysPurple else SysSlate)
                sysText("ECU ДВИГАТЕЛ", ecuX + ecuW / 2f, ecuY + ecuH * 0.24f, NavyPrimary, 14f)
                sysText("CKP · MAF · O₂", ecuX + ecuW / 2f, ecuY + ecuH * 0.48f, SysPurple, 13f)
                sysText("CAN-Bus: 60 Ω", ecuX + ecuW / 2f, ecuY + ecuH * 0.71f, SysBlue, 13f)
                sysText(if (ecuAwake) "12V → ${"%.1f".format(res.ecuAndIgnitionAmp)} A" else "Спи (покой)", ecuX + ecuW / 2f, ecuY + ecuH * 0.90f, if (ecuAwake) GreenSuccess else SysSlate, 12.5f)

                // PDC -> ECU power + CAN line
                drawLine(if (ecuAwake) OrangeWarm else Color(0xFFCBD5E1), Offset(pdcX + pdcW, pdcY + pdcH * 0.4f), Offset(ecuX, ecuY + ecuH * 0.4f), 4f)
                drawLine(SysPurple, Offset(pdcX + pdcW, pdcY + pdcH * 0.7f), Offset(ecuX, ecuY + ecuH * 0.7f), 2.5f)
                if (ecuAwake) {
                    sysFlowDots(Offset(pdcX + pdcW, pdcY + pdcH * 0.4f), Offset(ecuX, ecuY + ecuH * 0.4f), phase, OrangeWarm, 2)
                }

                // MIDDLE-RIGHT: Ignition Coils (30 kV Spark) + Injectors + Fuel Pump
                val ignX = w * 0.67f; val ignY = h * 0.46f; val ignW = w * 0.30f; val ignH = h * 0.34f
                val sparking = res.ignitionSparkKv > 1.0
                sysBox(ignX, ignY, ignW, ignH, if (sparking) Color(0xFFFEF3C7) else Color(0xFFF1F5F9), if (sparking) OrangeWarm else SysSlate)
                sysText("БОБИНИ + ГОРИВО", ignX + ignW / 2f, ignY + ignH * 0.24f, NavyPrimary, 13.5f)
                sysText(if (sparking) "⚡ Искра ${"%.0f".format(res.ignitionSparkKv)} kV!" else "Искра: 0 kV", ignX + ignW / 2f, ignY + ignH * 0.50f, if (sparking) RedAlert else SysSlate, 14f)
                sysText("Инжектори (GND)", ignX + ignW / 2f, ignY + ignH * 0.72f, SysSlate, 12.5f)
                sysText(if (ecuAwake) "Помпа: ВКЛ (15A)" else "Помпа: ИЗКЛ", ignX + ignW / 2f, ignY + ignH * 0.90f, if (ecuAwake) GreenSuccess else SysSlate, 12.5f)

                // ECU -> Coils/Injectors control line
                drawLine(if (sparking) OrangeWarm else Color(0xFFCBD5E1), Offset(ecuX + ecuW, ecuY + ecuH * 0.5f), Offset(ignX, ignY + ignH * 0.5f), 4f)
                if (sparking) {
                    sysFlowDots(Offset(ecuX + ecuW, ecuY + ecuH * 0.5f), Offset(ignX, ignY + ignH * 0.5f), phase, RedAlert, 2)
                }

                // BOTTOM GROUND CHASSIS BUS (Клема 31 — Купето е минус!)
                val gndY = h * 0.90f
                drawLine(Color(0xFF0F172A), Offset(w * 0.04f, gndY), Offset(w * 0.96f, gndY), 6f)
                sysText("МАСА КУПЕ / ДВИГАТЕЛ (− / Клема 31 · 35 mm² обратен път за всички вериги!)", w * 0.50f, gndY + 19f, Color(0xFF0F172A), 13.5f)
            }

            // Live Telemetry Banner
            Surface(color = if (res.isAlert) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "U = ${"%.1f".format(res.systemVoltageV)} V  |  Алт. = ${"%.1f".format(res.alternatorCurrentAmp)} A  |  Товар = ${"%.1f".format(res.totalLoadAmp)} A  |  CAN = 60 Ω",
                        color = GoldAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Car Accessory Load Switches
            Text("Автомобилни консуматори (през релета и предпазители):", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = headlightsOn, onClick = { headlightsOn = !headlightsOn }, label = { Text("Фарове 110W") })
                FilterChip(selected = radFanOn, onClick = { radFanOn = !radFanOn }, label = { Text("Перка 240W (30A)") })
                FilterChip(selected = defrostOn, onClick = { defrostOn = !defrostOn }, label = { Text("Подгрев+Парно 320W") })
                FilterChip(selected = audioOn, onClick = { audioOn = !audioOn }, label = { Text("Мултимедия 120W") })
            }

            // Alternator Belt / Diode Fault Simulation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (altFault) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (altFault) "АВАРИЯ: Алтернаторът НЕ зарежда (0 A) — лампата свети червено!"
                    else "Симулирай скъсан ремък / повреден алтернатор",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (altFault) RedAlert else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = altFault, onCheckedChange = { altFault = it })
            }

            SubsystemInspectorView(RealSystemSchemasEngine.gasolineCarSubsystems)
            SystemCableTableView("Кабели, клеми DIN 72552 и предпазители в бензиновия автомобил:", res.cableTable)
        }
    }
}

// ============================================================================
// 3. ENTIRE ELECTRIC CAR (EV 400 V / 800 V + 12 V LV) SCHEMA SIMULATOR
// ============================================================================

@Composable
fun ElectricCarWiringSimulatorCard(modifier: Modifier = Modifier) {
    var is800V by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(EvDriveMode.DRIVE_ACCEL) }
    var powerKw by remember { mutableFloatStateOf(120f) }
    var hvacKw by remember { mutableFloatStateOf(1.5f) }
    var hvilFault by remember { mutableStateOf(false) }

    val res = RealSystemSchemasEngine.simulateElectricCar(
        is800V = is800V,
        mode = mode,
        driveOrChargePowerKw = powerKw.toDouble(),
        hvacKw = hvacKw.toDouble(),
        hvilOrImdFault = hvilFault
    )

    val inf = rememberInfiniteTransition(label = "evAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "evPhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.isAlert) RedAlert else SysOrangeHV),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Цялостна схема: Електромобил (EV)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = if (res.isAlert) RedAlert else SysOrangeHV, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (res.isAlert) "HV ОТВОРЕН!" else "${res.hvVoltageNomV.toInt()} V DC",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // 400 V vs 800 V Architecture Switch
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !is800V,
                    onClick = { is800V = false },
                    label = { Text("400 V DC (стандартен EV)", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = is800V,
                    onClick = { is800V = true },
                    label = { Text("800 V DC (половин ток!)", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent),
                    modifier = Modifier.weight(1f)
                )
            }

            // EV Operating Mode Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EvDriveMode.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = {
                            mode = m
                            powerKw = when (m) {
                                EvDriveMode.DRIVE_ACCEL -> 120f
                                EvDriveMode.REGEN_BRAKE -> 45f
                                EvDriveMode.DC_FAST_CHARGE -> if (is800V) 220f else 150f
                                else -> powerKw
                            }
                        },
                        label = { Text(m.shortLabel, style = MaterialTheme.typography.labelMedium, fontWeight = if (mode == m) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SysOrangeHV, selectedLabelColor = Color.White)
                    )
                }
            }

            // Full EV Dual-Voltage (Orange HV + Red 12V LV) Architecture Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(285.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (res.isAlert) RedAlert else SysOrangeHV, RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height
                val hvColor = if (res.contactorsClosed) SysOrangeHV else Color(0xFF94A3B8)

                // LEFT: HV Battery Pack (400/800V IT Isolated) + BMS + Pyrofuse + Pre-Charge Contactors
                val packX = w * 0.03f; val packY = h * 0.07f; val packW = w * 0.27f; val packH = h * 0.45f
                sysBox(
                    packX, packY, packW, packH,
                    if (res.isAlert) Color(0xFFFEE2E2) else Color(0xFFFFF7ED),
                    if (res.isAlert) RedAlert else SysOrangeHV,
                    3.5f
                )
                sysText("HV БАТЕРИЯ 75kWh", packX + packW / 2f, packY + packH * 0.17f, NavyPrimary, 13.5f)
                sysText("${res.hvBusLiveVoltageV.toInt()} V DC (IT)", packX + packW / 2f, packY + packH * 0.36f, if (res.isAlert) RedAlert else SysOrangeHV, 16f)
                sysText("BMS · Pyrofuse", packX + packW / 2f, packY + packH * 0.55f, SysSlate, 12.5f)
                sysText(
                    if (res.contactorsClosed) "Контактори: ВКЛ" else "КОНТАКТОРИ ОТВ.!",
                    packX + packW / 2f, packY + packH * 0.73f,
                    if (res.contactorsClosed) GreenSuccess else RedAlert, 12.5f
                )
                val packFlowLbl = when {
                    !res.contactorsClosed -> "0 A (Безопасно)"
                    res.hvBatteryCurrentAmp > 0.5 -> "Отдава ${"%.0f".format(res.hvBatteryCurrentAmp)} A"
                    res.hvBatteryCurrentAmp < -0.5 -> "Зарежда ${"%.0f".format(abs(res.hvBatteryCurrentAmp))} A"
                    else -> "0 A"
                }
                sysText(packFlowLbl, packX + packW / 2f, packY + packH * 0.90f, NavyPrimary, 13f)

                // CENTER-TOP: SiC Inverter (DC <-> 3-Phase AC)
                val invX = w * 0.38f; val invY = h * 0.07f; val invW = w * 0.25f; val invH = h * 0.32f
                sysBox(invX, invY, invW, invH, Color(0xFFEFF6FF), NavyPrimary)
                sysText("SiC ИНВЕРТОР", invX + invW / 2f, invY + invH * 0.26f, NavyPrimary, 14f)
                sysText("DC ↔ 3ф AC", invX + invW / 2f, invY + invH * 0.54f, SysBlue, 14f)
                sysText(
                    if (res.motorMechPowerKw < -0.5) "Реген. AC→DC" else if (res.motorMechPowerKw > 0.5) "PWM 95% КПД" else "В покой",
                    invX + invW / 2f, invY + invH * 0.82f,
                    if (res.motorMechPowerKw < -0.5) GreenSuccess else SysSlate, 12.5f
                )

                // RIGHT-TOP: 3-Phase PMSM Traction Motor
                val motX = w * 0.71f; val motY = h * 0.07f; val motW = w * 0.26f; val motH = h * 0.32f
                val motFill = when {
                    res.motorMechPowerKw > 0.5 -> Color(0xFFFFEDD5)
                    res.motorMechPowerKw < -0.5 -> Color(0xFFDCFCE7)
                    else -> Color(0xFFF1F5F9)
                }
                sysBox(motX, motY, motW, motH, motFill, if (res.motorMechPowerKw < -0.5) GreenSuccess else NavyPrimary)
                sysText("3ф МОТОР PMSM", motX + motW / 2f, motY + motH * 0.26f, NavyPrimary, 13.5f)
                sysText(
                    if (res.motorMechPowerKw < -0.5) "ГЕНЕРАТОР ${"%.0f".format(-res.motorMechPowerKw)}kW"
                    else "${"%.0f".format(res.motorMechPowerKw)} kW",
                    motX + motW / 2f, motY + motH * 0.56f,
                    if (res.motorMechPowerKw < -0.5) GreenSuccess else OrangeWarm, 15f
                )
                sysText("${"%.0f".format(res.inverterAcPhaseAmp)} A/фаза", motX + motW / 2f, motY + motH * 0.84f, SysSlate, 13f)

                // Orange HV Bus: Battery <-> Inverter
                val hvY1 = invY + invH * 0.36f
                val hvY2 = invY + invH * 0.64f
                drawLine(hvColor, Offset(packX + packW, hvY1), Offset(invX, hvY1), 5.5f)
                drawLine(hvColor, Offset(packX + packW, hvY2), Offset(invX, hvY2), 5.5f)
                if (res.contactorsClosed && abs(res.motorMechPowerKw) > 0.5) {
                    val isRegen = res.motorMechPowerKw < 0.0
                    sysFlowDots(Offset(packX + packW, hvY1), Offset(invX, hvY1), phase, if (isRegen) GreenSuccess else RedAlert, 3, reverse = isRegen)
                }

                // 3-Phase Orange U/V/W cables: Inverter <-> Motor
                listOf(0.28f, 0.50f, 0.72f).forEach { frac ->
                    val py = invY + invH * frac
                    drawLine(hvColor, Offset(invX + invW, py), Offset(motX, py), 4f)
                    if (res.contactorsClosed && abs(res.motorMechPowerKw) > 0.5) {
                        val isRegen = res.motorMechPowerKw < 0.0
                        sysFlowDots(Offset(invX + invW, py), Offset(motX, py), phase, if (isRegen) GreenSuccess else SysBlue, 2, reverse = isRegen)
                    }
                }
                sysText("U·V·W", (invX + invW + motX) / 2f, invY + invH * 0.16f, SysOrangeHV, 12f)

                // CENTER-BOTTOM: CCS2 Charging Port + OBC (11 kW AC)
                val chgX = w * 0.03f; val chgY = h * 0.63f; val chgW = w * 0.31f; val chgH = h * 0.25f
                val isCharging = res.obcPowerKw > 0.1 || res.dcChargerPowerKw > 0.1
                sysBox(chgX, chgY, chgW, chgH, if (isCharging) Color(0xFFDCFCE7) else Color(0xFFF1F5F9), if (isCharging) GreenSuccess else SysSlate)
                sysText("CCS2 + OBC ЗАРЯДНО", chgX + chgW / 2f, chgY + chgH * 0.30f, NavyPrimary, 13f)
                val chgLbl = when {
                    res.dcChargerPowerKw > 0.1 -> "DC директно: ${"%.0f".format(res.dcChargerPowerKw)} kW!"
                    res.obcPowerKw > 0.1 -> "AC→OBC: ${"%.0f".format(res.obcPowerKw)} kW (3ф)"
                    else -> "Откачен (в движение)"
                }
                sysText(chgLbl, chgX + chgW / 2f, chgY + chgH * 0.72f, if (isCharging) GreenSuccess else SysSlate, 13f)

                // Charging Orange HV cable -> HV Battery
                drawLine(hvColor, Offset(chgX + chgW * 0.45f, chgY), Offset(packX + packW * 0.50f, packY + packH), 5f)
                if (isCharging && res.contactorsClosed) {
                    sysFlowDots(Offset(chgX + chgW * 0.45f, chgY), Offset(packX + packW * 0.50f, packY + packH), phase, GreenSuccess, 2)
                }

                // MIDDLE-BOTTOM: HV Heat Pump / PTC + Isolated DC-DC (400/800V -> 14.2V)
                val auxX = w * 0.39f; val auxY = h * 0.50f; val auxW = w * 0.26f; val auxH = h * 0.38f
                sysBox(auxX, auxY, auxW, auxH, Color(0xFFFFF7ED), SysOrangeHV, 2.5f)
                sysText("HV СПОМАГАТЕЛНИ", auxX + auxW / 2f, auxY + auxH * 0.22f, NavyPrimary, 12.5f)
                sysText("Термопомпа: ${"%.1f".format(res.hvacHvPowerKw)} kW", auxX + auxW / 2f, auxY + auxH * 0.48f, OrangeWarm, 12.5f)
                sysText("DC–DC → 14,2 V", auxX + auxW / 2f, auxY + auxH * 0.72f, SysBlue, 13f)
                sysText("(замества алт.!)", auxX + auxW / 2f, auxY + auxH * 0.90f, SysSlate, 11.5f)

                // HV feed to Aux / DC-DC
                drawLine(hvColor, Offset(packX + packW, packY + packH * 0.78f), Offset(auxX, auxY + auxH * 0.35f), 4f)
                if (res.contactorsClosed) {
                    sysFlowDots(Offset(packX + packW, packY + packH * 0.78f), Offset(auxX, auxY + auxH * 0.35f), phase, SysOrangeHV, 2)
                }

                // RIGHT-BOTTOM: 12 V LV System (12V Battery + BMS/ECU/Lights/ABS)
                val lvX = w * 0.71f; val lvY = h * 0.50f; val lvW = w * 0.26f; val lvH = h * 0.38f
                sysBox(lvX, lvY, lvW, lvH, Color(0xFFFEF2F2), SysRed, 2.5f)
                sysText("12 V LV МРЕЖА", lvX + lvW / 2f, lvY + lvH * 0.22f, SysRed, 13.5f)
                sysText("12 V Акумулатор", lvX + lvW / 2f, lvY + lvH * 0.46f, NavyPrimary, 12.5f)
                sysText("BMS · ABS · Фарове", lvX + lvW / 2f, lvY + lvH * 0.68f, SysSlate, 12f)
                sysText("${"%.0f".format(res.lv12vCurrentAmp)} A @ 14,2V", lvX + lvW / 2f, lvY + lvH * 0.89f, SysRed, 12.5f)

                // Red 12V wire from DC-DC -> 12V LV
                drawLine(SysRed, Offset(auxX + auxW, auxY + auxH * 0.65f), Offset(lvX, lvY + lvH * 0.65f), 4.5f)
                if (res.contactorsClosed) {
                    sysFlowDots(Offset(auxX + auxW, auxY + auxH * 0.65f), Offset(lvX, lvY + lvH * 0.65f), phase, SysRed, 2)
                }

                // Bottom Safety Legend
                sysText(
                    "ОРАНЖЕВО = HV ${res.hvVoltageNomV.toInt()} V DC (изолирано от купето!)  ·  ЧЕРВЕНО = 12 V LV  ·  HVIL = ${if (res.hvilOrImdFault) "ПРЕКЪСНАТ!" else "OK"}",
                    w * 0.50f, h * 0.96f, if (res.hvilOrImdFault) RedAlert else NavyPrimary, 12.5f
                )
            }

            // Live Telemetry Banner
            Surface(color = if (res.isAlert) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    val timePart = res.chargeTime10to80Min?.let { "  |  10→80 % ≈ ${"%.0f".format(it)} мин" } ?: ""
                    Text(
                        "HV: ${res.hvBusLiveVoltageV.toInt()} V / ${"%.0f".format(abs(res.hvBatteryCurrentAmp))} A  |  Загуби HV кабел: ${"%.0f".format(res.hvCableLossWatt)} W$timePart",
                        color = GoldAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Interactive Power & HVAC Sliders
            if (mode == EvDriveMode.DRIVE_ACCEL || mode == EvDriveMode.REGEN_BRAKE || mode == EvDriveMode.DC_FAST_CHARGE) {
                val range = when (mode) {
                    EvDriveMode.DRIVE_ACCEL -> 20f..220f
                    EvDriveMode.REGEN_BRAKE -> 10f..75f
                    else -> 50f..(if (is800V) 250f else 150f)
                }
                val sliderVal = powerKw.coerceIn(range.start, range.endInclusive)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        when (mode) {
                            EvDriveMode.DRIVE_ACCEL -> "Мощност на мотора (педал газ):"
                            EvDriveMode.REGEN_BRAKE -> "Мощност на регенерация:"
                            else -> "Мощност на DC зарядна станция:"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text("${"%.0f".format(sliderVal)} kW", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = SysOrangeHV)
                }
                Slider(
                    value = sliderVal,
                    onValueChange = { powerKw = it },
                    valueRange = range,
                    colors = SliderDefaults.colors(thumbColor = SysOrangeHV, activeTrackColor = SysOrangeHV)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Термопомпа / PTC отопление (HV):", style = MaterialTheme.typography.labelMedium)
                Text("${"%.1f".format(hvacKw)} kW", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = OrangeWarm)
            }
            Slider(value = hvacKw, onValueChange = { hvacKw = it }, valueRange = 0f..5f)

            // HVIL / IMD Safety Interlock Fault Simulation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hvilFault) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (hvilFault) "HVIL / IMD АВАРИЯ: Главните контактори отвориха → HV шината е на 0 V!"
                    else "Симулирай откачен оранжев куплунг (HVIL) или утечка на изолация (IMD)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (hvilFault) RedAlert else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = hvilFault, onCheckedChange = { hvilFault = it })
            }

            SubsystemInspectorView(RealSystemSchemasEngine.electricCarSubsystems)
            SystemCableTableView("Високоволтови (оранжеви) и 12 V кабели, контактори и защити в EV:", res.cableTable)
        }
    }
}

// ============================================================================
// 4. ENTIRE BULGARIA NATIONAL POWER GRID (ЕСО 400 kV + ПОДСТАНЦИИ + BESS + ВЕИ)
// ============================================================================

@Composable
fun BulgariaPowerGridSimulatorCard(modifier: Modifier = Modifier) {
    // Default scenario: Sunny Midday in Bulgaria (Nuclear + Strong Solar + Wind -> BESS charging + Export!)
    var nuclearMw by remember { mutableFloatStateOf(2000f) }
    var thermalMw by remember { mutableFloatStateOf(700f) }
    var hydroMw by remember { mutableFloatStateOf(300f) }
    var solarMw by remember { mutableFloatStateOf(2800f) }
    var windMw by remember { mutableFloatStateOf(350f) }
    var loadMw by remember { mutableFloatStateOf(4200f) }
    var storageEnabled by remember { mutableStateOf(true) }
    var interconnectorsEnabled by remember { mutableStateOf(true) }
    var activePreset by remember { mutableIntStateOf(0) }

    val res = RealSystemSchemasEngine.simulateBulgariaGrid(
        nuclearMw = nuclearMw.toDouble(),
        thermalMw = thermalMw.toDouble(),
        hydroMw = hydroMw.toDouble(),
        solarMw = solarMw.toDouble(),
        windMw = windMw.toDouble(),
        nationalLoadMw = loadMw.toDouble(),
        storageEnabled = storageEnabled,
        interconnectorsEnabled = interconnectorsEnabled
    )

    val inf = rememberInfiniteTransition(label = "bgGridAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "bgGridPhase"
    )

    Column(modifier = modifier.fillMaxWidth()) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (res.isAlert) RedAlert else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Национална ел. мрежа на България (ЕСО)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (res.isAlert) RedAlert else if (res.crossBorderState == GridCrossBorderState.EXPORTING) GreenSuccess else NavyPrimary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "${"%.2f".format(res.frequencyHz)} Hz",
                        color = if (res.isAlert) Color.White else GoldAccent,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // 4 Realistic Bulgaria Grid Time-of-Day & Fault Scenarios
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf("Слънчев обяд", "Зимен пик 19ч", "Ветровита нощ", "Авария −1000 MW")
                presets.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activePreset == idx,
                        onClick = {
                            activePreset = idx
                            when (idx) {
                                0 -> { // Sunny midday surplus -> BESS charges + Export!
                                    nuclearMw = 2000f; thermalMw = 700f; hydroMw = 300f; solarMw = 2800f; windMw = 350f
                                    loadMw = 4200f; storageEnabled = true; interconnectorsEnabled = true
                                }
                                1 -> { // Winter evening peak -> 0 solar, high load -> BESS discharges + Import!
                                    nuclearMw = 2000f; thermalMw = 2300f; hydroMw = 900f; solarMw = 0f; windMw = 200f
                                    loadMw = 6600f; storageEnabled = true; interconnectorsEnabled = true
                                }
                                2 -> { // Windy spring night -> low load + wind + pumped storage
                                    nuclearMw = 2000f; thermalMw = 500f; hydroMw = 200f; solarMw = 0f; windMw = 620f
                                    loadMw = 3300f; storageEnabled = true; interconnectorsEnabled = true
                                }
                                3 -> { // Sudden 1000 MW nuclear block trip in island mode -> frequency drops!
                                    nuclearMw = 1000f; thermalMw = 1500f; hydroMw = 400f; solarMw = 0f; windMw = 150f
                                    loadMw = 5200f; storageEnabled = false; interconnectorsEnabled = false
                                }
                            }
                        },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = if (activePreset == idx) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent)
                    )
                }
            }

            // Full Country Power Grid Schematic Canvas (Generation -> 400 kV Backbone + BESS + ENTSO-E -> Substations 110/20/0.4 kV)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(315.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (res.isAlert) RedAlert else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height

                // ---- ROW 1: 5 GENERATION SOURCES ----
                data class GenNode(val label: String, val mw: Double, val fill: Color, val border: Color, val voltTag: String)
                val gens = listOf(
                    GenNode("АЕЦ", res.nuclearMw, Color(0xFFEDE9FE), SysPurple, "400kV"),
                    GenNode("ТЕЦ", res.thermalMw, Color(0xFFFFEDD5), SysBrown, "400kV"),
                    GenNode("ВЕЦ", res.hydroMw, Color(0xFFE0F2FE), SysBlue, "110kV"),
                    GenNode("ФЕЦ ☀", res.solarMw, Color(0xFFFEF9C3), OrangeWarm, "110kV"),
                    GenNode("ВяЕЦ ༄", res.windMw, Color(0xFFCCFBF1), Color(0xFF0F766E), "110kV")
                )
                val genY = h * 0.04f
                val genH = h * 0.19f
                val gap = w * 0.015f
                val genW = (w - w * 0.04f - gap * 4f) / 5f
                val busTopY = h * 0.31f

                // 400 kV Collector line across top of backbone
                drawLine(NavyPrimary, Offset(w * 0.10f, busTopY), Offset(w * 0.90f, busTopY), 4.5f)

                gens.forEachIndexed { idx, g ->
                    val gx = w * 0.02f + idx * (genW + gap)
                    val gcx = gx + genW / 2f
                    val active = g.mw > 10.0
                    sysBox(gx, genY, genW, genH, if (active) g.fill else Color(0xFFF1F5F9), if (active) g.border else Color(0xFF94A3B8), 2.2f, 8f)
                    sysText(g.label, gcx, genY + genH * 0.34f, NavyPrimary, 12.5f)
                    sysText("${"%.0f".format(g.mw)}", gcx, genY + genH * 0.66f, if (active) g.border else SysSlate, 13.5f)
                    sysText("MW", gcx, genY + genH * 0.90f, SysSlate, 10.5f, bold = false)

                    drawLine(if (active) g.border else Color(0xFFCBD5E1), Offset(gcx, genY + genH), Offset(gcx, busTopY), if (active) 3.5f else 2f)
                    if (active) {
                        sysFlowDots(Offset(gcx, genY + genH), Offset(gcx, busTopY), phase, g.border, 2)
                    }
                }

                // ---- ROW 2: BESS+ПАВЕЦ (Left) <-> 400 kV ЕСО BACKBONE (Center) <-> ENTSO-E ВНОС/ИЗНОС (Right) ----
                val midY = h * 0.37f
                val midH = h * 0.25f

                // Center: 400 kV ЕСО National Backbone
                val esoX = w * 0.34f; val esoW = w * 0.32f
                drawLine(NavyPrimary, Offset(w * 0.50f, busTopY), Offset(w * 0.50f, midY), 5f)
                sysBox(esoX, midY, esoW, midH, if (res.isAlert) Color(0xFFFEE2E2) else NavyPrimary, if (res.isAlert) RedAlert else GoldAccent, 3.2f, 12f)
                sysText("ЕСО · 400 kV", esoX + esoW / 2f, midY + midH * 0.26f, if (res.isAlert) RedAlert else GoldAccent, 14.5f)
                sysText("f = ${"%.2f".format(res.frequencyHz)} Hz", esoX + esoW / 2f, midY + midH * 0.52f, if (res.isAlert) RedAlert else Color.White, 15.5f)
                sysText("Ген: ${"%.0f".format(res.totalGenerationMw)} MW", esoX + esoW / 2f, midY + midH * 0.74f, if (res.isAlert) SysSlate else Color(0xFF93C5FD), 12f)
                sysText("Товар: ${"%.0f".format(res.nationalLoadMw)} MW", esoX + esoW / 2f, midY + midH * 0.92f, if (res.isAlert) SysSlate else Color(0xFFDBEAFE), 12f)

                // Left: BESS Batteries + ПАВЕЦ Чаира
                val batX = w * 0.02f; val batW = w * 0.26f
                val batFill = when {
                    !storageEnabled -> Color(0xFFF1F5F9)
                    res.storageState == GridStorageState.CHARGING -> Color(0xFFDCFCE7)
                    res.storageState == GridStorageState.DISCHARGING -> Color(0xFFFFEDD5)
                    else -> Color(0xFFEFF6FF)
                }
                val batBd = when {
                    !storageEnabled -> Color(0xFF94A3B8)
                    res.storageState == GridStorageState.CHARGING -> GreenSuccess
                    res.storageState == GridStorageState.DISCHARGING -> OrangeWarm
                    else -> SysBlue
                }
                sysBox(batX, midY, batW, midH, batFill, batBd, 2.5f, 10f)
                sysText("BESS + ПАВЕЦ", batX + batW / 2f, midY + midH * 0.27f, NavyPrimary, 13f)
                sysText("Батерии · Чаира", batX + batW / 2f, midY + midH * 0.50f, SysSlate, 11.5f, bold = false)
                val storTxt = when {
                    !storageEnabled -> "ИЗКЛЮЧЕНИ"
                    res.storageState == GridStorageState.CHARGING -> "ЗАР. ${"%.0f".format(-res.storageMw)} MW"
                    res.storageState == GridStorageState.DISCHARGING -> "ОТД. ${"%.0f".format(res.storageMw)} MW"
                    else -> "ГОТОВ (0 MW)"
                }
                sysText(storTxt, batX + batW / 2f, midY + midH * 0.80f, batBd, 13f)

                // Bidirectional link BESS <-> ESO
                val linkY = midY + midH * 0.50f
                drawLine(batBd, Offset(batX + batW, linkY), Offset(esoX, linkY), 4f)
                if (res.storageState == GridStorageState.CHARGING) {
                    sysFlowDots(Offset(esoX, linkY), Offset(batX + batW, linkY), phase, GreenSuccess, 2)
                } else if (res.storageState == GridStorageState.DISCHARGING) {
                    sysFlowDots(Offset(batX + batW, linkY), Offset(esoX, linkY), phase, OrangeWarm, 2)
                }

                // Right: ENTSO-E Cross-Border 400 kV (Import / Export)
                val brdX = w * 0.72f; val brdW = w * 0.26f
                val brdFill = when (res.crossBorderState) {
                    GridCrossBorderState.EXPORTING -> Color(0xFFDCFCE7)
                    GridCrossBorderState.IMPORTING -> Color(0xFFDBEAFE)
                    GridCrossBorderState.ISOLATED -> Color(0xFFFEE2E2)
                    GridCrossBorderState.BALANCED -> Color(0xFFF1F5F9)
                }
                val brdBd = when (res.crossBorderState) {
                    GridCrossBorderState.EXPORTING -> GreenSuccess
                    GridCrossBorderState.IMPORTING -> SysBlue
                    GridCrossBorderState.ISOLATED -> RedAlert
                    GridCrossBorderState.BALANCED -> SysSlate
                }
                sysBox(brdX, midY, brdW, midH, brdFill, brdBd, 2.5f, 10f)
                sysText("ENTSO-E 400kV", brdX + brdW / 2f, midY + midH * 0.27f, NavyPrimary, 12.5f)
                sysText("RO·GR·TR·RS·MK", brdX + brdW / 2f, midY + midH * 0.50f, SysSlate, 11f, bold = false)
                val brdTxt = when (res.crossBorderState) {
                    GridCrossBorderState.EXPORTING -> "ИЗНОС ${"%.0f".format(res.netCrossBorderMw)} MW"
                    GridCrossBorderState.IMPORTING -> "ВНОС ${"%.0f".format(-res.netCrossBorderMw)} MW"
                    GridCrossBorderState.ISOLATED -> "ОСТРОВ (0 MW)"
                    GridCrossBorderState.BALANCED -> "БАЛАНС 0 MW"
                }
                sysText(brdTxt, brdX + brdW / 2f, midY + midH * 0.80f, brdBd, 12.5f)

                // Bidirectional link ESO <-> ENTSO-E
                drawLine(brdBd, Offset(esoX + esoW, linkY), Offset(brdX, linkY), 4f)
                if (res.crossBorderState == GridCrossBorderState.EXPORTING) {
                    sysFlowDots(Offset(esoX + esoW, linkY), Offset(brdX, linkY), phase, GreenSuccess, 2)
                } else if (res.crossBorderState == GridCrossBorderState.IMPORTING) {
                    sysFlowDots(Offset(brdX, linkY), Offset(esoX + esoW, linkY), phase, SysBlue, 2)
                }

                // ---- ROW 3: 4-STAGE SUBSTATION VOLTAGE STEP-DOWN CASCADE (400 -> 110 -> 20 -> 0.4 kV -> HOME 230 V) ----
                val subY = h * 0.72f
                val subH = h * 0.20f
                val subGap = w * 0.03f
                val subW = (w - w * 0.04f - subGap * 3f) / 4f
                val stages = listOf(
                    Triple("Подст. ЕСО", "400→110 kV", Color(0xFFEDE9FE) to SysPurple),
                    Triple("Подст. ЕРП", "110→20 kV", Color(0xFFDBEAFE) to SysBlue),
                    Triple("Трафопост", "20→0,4 kV", Color(0xFFFEF3C7) to OrangeWarm),
                    Triple("Твоят дом", "400 / 230 V", Color(0xFFDCFCE7) to GreenSuccess)
                )

                // Feed line from ESO 400 kV Backbone down into Stage 1 (400 -> 110 kV Substation)
                val s0Cx = w * 0.02f + subW / 2f
                drawLine(SysPurple, Offset(w * 0.50f, midY + midH), Offset(w * 0.50f, h * 0.67f), 4f)
                drawLine(SysPurple, Offset(w * 0.50f, h * 0.67f), Offset(s0Cx, h * 0.67f), 4f)
                drawLine(SysPurple, Offset(s0Cx, h * 0.67f), Offset(s0Cx, subY), 4f)
                sysFlowDots(Offset(w * 0.50f, h * 0.67f), Offset(s0Cx, h * 0.67f), phase, SysPurple, 3)

                stages.forEachIndexed { idx, (title, volt, cols) ->
                    val sx = w * 0.02f + idx * (subW + subGap)
                    sysBox(sx, subY, subW, subH, cols.first, cols.second, 2.3f, 9f)
                    sysText(title, sx + subW / 2f, subY + subH * 0.36f, NavyPrimary, 12.5f)
                    sysText(volt, sx + subW / 2f, subY + subH * 0.74f, cols.second, 13f)
                    if (idx < 3) {
                        val arrowStart = Offset(sx + subW, subY + subH / 2f)
                        val arrowEnd = Offset(sx + subW + subGap, subY + subH / 2f)
                        drawLine(cols.second, arrowStart, arrowEnd, 4f, cap = StrokeCap.Round)
                        sysFlowDots(arrowStart, arrowEnd, phase, cols.second, 1)
                    }
                }

                sysText(
                    "Понижаващи подстанции: 400 kV (пренос) → 110 kV → 20 kV (ЕРП) → 400/230 V (апартамент)",
                    w * 0.50f, h * 0.97f, NavyPrimary, 12f
                )
            }

            // Live Telemetry Banner
            Surface(color = if (res.isAlert) RedAlert else NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(res.statusText, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Ген: ${"%.0f".format(res.totalGenerationMw)} MW (ВЕИ ${"%.0f".format(res.renewableSharePct)} %)  |  Загуби ~${"%.0f".format(res.gridLossesMw)} MW  |  Товар: ${"%.0f".format(res.nationalLoadMw)} MW",
                        color = GoldAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Interactive Power Plant & Load Sliders (2-column compact layout)
            Text("Диспечерски пулт (ЦДУ на ЕСО) — регулирай централите и товара:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("АЕЦ Козлодуй: ${"%.0f".format(nuclearMw)} MW", style = MaterialTheme.typography.labelMedium, color = SysPurple)
                    Slider(value = nuclearMw, onValueChange = { nuclearMw = it; activePreset = -1 }, valueRange = 0f..2000f)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ТЕЦ (въгл./газ): ${"%.0f".format(thermalMw)} MW", style = MaterialTheme.typography.labelMedium, color = SysBrown)
                    Slider(value = thermalMw, onValueChange = { thermalMw = it; activePreset = -1 }, valueRange = 0f..2600f)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ФЕЦ Соларни: ${"%.0f".format(solarMw)} MW", style = MaterialTheme.typography.labelMedium, color = OrangeWarm)
                    Slider(
                        value = solarMw, onValueChange = { solarMw = it; activePreset = -1 }, valueRange = 0f..3800f,
                        colors = SliderDefaults.colors(thumbColor = OrangeWarm, activeTrackColor = OrangeWarm)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ВяЕЦ Вятърни: ${"%.0f".format(windMw)} MW", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0F766E))
                    Slider(value = windMw, onValueChange = { windMw = it; activePreset = -1 }, valueRange = 0f..700f)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ВЕЦ Хидро: ${"%.0f".format(hydroMw)} MW", style = MaterialTheme.typography.labelMedium, color = SysBlue)
                    Slider(value = hydroMw, onValueChange = { hydroMw = it; activePreset = -1 }, valueRange = 0f..1200f)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Потребление БГ: ${"%.0f".format(loadMw)} MW", style = MaterialTheme.typography.labelMedium, color = RedAlert)
                    Slider(
                        value = loadMw, onValueChange = { loadMw = it; activePreset = -1 }, valueRange = 2800f..7200f,
                        colors = SliderDefaults.colors(thumbColor = RedAlert, activeTrackColor = RedAlert)
                    )
                }
            }

            // Storage (BESS + Chaira) & Cross-Border (ENTSO-E) toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Батерии BESS + ПАВЕЦ „Чаира“ (съхранение ±1 000 MW)",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = storageEnabled, onCheckedChange = { storageEnabled = it; activePreset = -1 })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!interconnectorsEnabled) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (interconnectorsEnabled) "ENTSO-E 400 kV Внос / Износ (RO · GR · TR · RS · MK): ВКЛ"
                    else "ОСТРОВЕН РЕЖИМ (без Внос/Износ — виж честотата f!)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (!interconnectorsEnabled) RedAlert else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = interconnectorsEnabled, onCheckedChange = { interconnectorsEnabled = it; activePreset = -1 })
            }

            SubsystemInspectorView(RealSystemSchemasEngine.bulgariaGridSubsystems)
            SystemCableTableView("Нива на напрежение, подстанции и далекопроводи в България:", res.cableTable)
        }
    }

    Spacer(Modifier.height(12.dp))
    BulgariaPowerGridMapCard(sim = res)
    }
}

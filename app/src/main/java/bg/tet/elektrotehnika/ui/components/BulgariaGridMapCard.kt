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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import bg.tet.elektrotehnika.data.BulgariaGridFlowEngine
import bg.tet.elektrotehnika.data.BulgariaGridMapNode
import bg.tet.elektrotehnika.data.BulgariaGridSimResult
import bg.tet.elektrotehnika.data.GridCrossBorderState
import bg.tet.elektrotehnika.data.GridFlowAnalysisResult
import bg.tet.elektrotehnika.data.GridNodeCategory
import bg.tet.elektrotehnika.data.LineLoadStatus
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import kotlin.math.abs
import kotlin.math.hypot

// Real WGS-84 geographic outline of Bulgaria (42 vertices clockwise from Bregovo/Vidin)
private val bulgariaBorderLatLon: List<Pair<Double, Double>> = listOf(
    44.21 to 22.67,
    44.18 to 22.92,
    43.82 to 23.24,
    43.78 to 23.75,
    43.74 to 24.42,
    43.70 to 24.90,
    43.62 to 25.35,
    43.85 to 25.95,
    44.05 to 26.62,
    44.12 to 27.27,
    43.94 to 27.95,
    43.74 to 28.58,
    43.54 to 28.61,
    43.36 to 28.46,
    43.20 to 27.92,
    42.90 to 27.90,
    42.70 to 27.72,
    42.49 to 27.47,
    42.32 to 27.78,
    42.08 to 28.00,
    41.98 to 27.52,
    42.05 to 27.05,
    41.92 to 26.55,
    41.72 to 26.35,
    41.52 to 26.12,
    41.32 to 25.65,
    41.24 to 25.30,
    41.40 to 24.75,
    41.52 to 24.08,
    41.38 to 23.36,
    41.34 to 22.95,
    41.68 to 22.95,
    42.00 to 22.82,
    42.18 to 22.52,
    42.32 to 22.36,
    42.60 to 22.45,
    42.84 to 22.52,
    43.00 to 22.84,
    43.20 to 22.96,
    43.42 to 22.65,
    43.65 to 22.48,
    43.92 to 22.42
)

private fun projectLatLon(lat: Double, lon: Double, w: Float, h: Float): Offset {
    val minLon = 21.85
    val maxLon = 29.15
    val minLat = 40.82
    val maxLat = 44.56
    val x = ((lon - minLon) / (maxLon - minLon)).toFloat() * w
    val y = ((maxLat - lat) / (maxLat - minLat)).toFloat() * h
    return Offset(x, y)
}

private fun DrawScope.mapText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 16f,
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

private fun DrawScope.mapFlowDot(start: Offset, end: Offset, phase: Float, color: Color, reverse: Boolean = false) {
    val u = if (reverse) 1f - phase else phase
    val px = start.x + (end.x - start.x) * u
    val py = start.y + (end.y - start.y) * u
    drawCircle(color, 4.8f, Offset(px, py))
}

/**
 * Interactive Geographic Map of Bulgaria's 400 kV / 110 kV Grid with REAL 14-bus DC Power Flow,
 * N-1 Outage Simulation, Generation Boosting & Cable Thermal Throughput Limits (MW / A / %)!
 */
@Composable
fun BulgariaPowerGridMapCard(
    sim: BulgariaGridSimResult,
    modifier: Modifier = Modifier
) {
    val allNodes = BulgariaGridFlowEngine.famousNodes
    var selectedNodeId by remember { mutableStateOf("kozloduy") }
    var activeScenario by remember { mutableIntStateOf(0) }
    var showFullscreen by remember { mutableStateOf(false) }

    val nodeMultipliers = remember { mutableStateMapOf<String, Double>() }
    var trippedNodes by remember { mutableStateOf(setOf<String>()) }
    var trippedLines by remember { mutableStateOf(setOf<String>()) }

    val flow = BulgariaGridFlowEngine.solveBulgariaPowerFlow(
        sim = sim,
        nodeMultipliers = nodeMultipliers.toMap(),
        trippedNodes = trippedNodes,
        trippedLines = trippedLines
    )

    val selectedNode = allNodes.firstOrNull { it.id == selectedNodeId } ?: allNodes.first()
    val selLiveMw = flow.nodeLiveGenMw[selectedNode.id] ?: 0.0
    val hasCustomState = nodeMultipliers.isNotEmpty() || trippedNodes.isNotEmpty() || trippedLines.isNotEmpty()

    fun resetGrid() {
        nodeMultipliers.clear()
        trippedNodes = emptySet()
        trippedLines = emptySet()
        activeScenario = 0
    }

    val inf = rememberInfiniteTransition(label = "bgMapAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "bgMapPhase"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (flow.isEmergency) RedAlert else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Географска карта: N-1 Аварии & Лимити на кабелите",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Изключвай централи/линии или увеличавай мощност — виж пренасочването и термичното претоварване (>100 %) на живо!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { showFullscreen = true }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Увеличи картата", tint = MaterialTheme.colorScheme.primary)
                }
            }

            // 5 Real Dispatcher N-1 / Throughput Bottleneck Scenarios
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val scenarios = listOf(
                    "Нормален (N)",
                    "Авария АЕЦ (−2000 MW)",
                    "N-1: Козлодуй–София",
                    "Соларен бум (+200 %)",
                    "Нови АЕЦ 7+8 (180 %)"
                )
                scenarios.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeScenario == idx,
                        onClick = {
                            nodeMultipliers.clear()
                            trippedNodes = emptySet()
                            trippedLines = emptySet()
                            activeScenario = idx
                            when (idx) {
                                1 -> { // Trip Kozloduy Nuclear!
                                    trippedNodes = setOf("kozloduy")
                                    selectedNodeId = "kozloduy"
                                }
                                2 -> { // Trip main 400 kV Kozloduy - Sofia West corridor (N-1 rerouting!)
                                    trippedLines = setOf("l_koz_sof")
                                    selectedNodeId = "sofia_west"
                                }
                                3 -> { // Solar boom in Thrace + Verila -> 110 kV collector congestion!
                                    nodeMultipliers["karadzhalovo"] = 2.0
                                    nodeMultipliers["verila"] = 1.8
                                    selectedNodeId = "karadzhalovo"
                                }
                                4 -> { // New Nuclear Units 7+8 -> 400 kV corridors hit thermal throughput limit!
                                    nodeMultipliers["kozloduy"] = 1.8
                                    selectedNodeId = "kozloduy"
                                }
                            }
                        },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = if (activeScenario == idx) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (idx == 0) NavyPrimary else OrangeWarm,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Real Geographic Interactive Map Canvas with Live DC Power Flow Colors & Load Badges!
            BulgariaMapCanvas(
                sim = sim,
                flow = flow,
                visibleNodes = allNodes,
                selectedNodeId = selectedNodeId,
                phase = phase,
                onSelectNode = { selectedNodeId = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.48f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, if (flow.isEmergency) RedAlert else Color(0xFF93C5FD), RoundedCornerShape(14.dp))
            )

            // Color Legend Row for Cable Throughput Load
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Кабели: 🟢 <72%  🟠 72–98%  🔴 >98% Прегряване  ╌✕ Авария",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (hasCustomState) {
                    TextButton(onClick = { resetGrid() }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Нулирай", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Live ЕСО ЦДУ Dispatch Diagnostic Banner (Explains EXACTLY what happened!)
            Surface(
                color = if (flow.isEmergency) RedAlert else if (hasCustomState) OrangeWarm else NavyPrimary,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        flow.n1StatusTitle,
                        color = if (flow.isEmergency) Color.White else GoldAccent,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        flow.diagnosticMessage,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    val borderStr = when {
                        flow.netExportMw > 15.0 -> "Износ +${"%.0f".format(flow.netExportMw)} MW"
                        flow.netExportMw < -15.0 -> "Внос ${"%.0f".format(-flow.netExportMw)} MW"
                        else -> "Баланс 0 MW"
                    }
                    Text(
                        "f = ${"%.2f".format(flow.frequencyHz)} Hz  |  BESS/Чаира: ${if (flow.storageDispatchMw >= 0) "+" else ""}${"%.0f".format(flow.storageDispatchMw)} MW  |  $borderStr  |  Загуби I²R: ${"%.1f".format(flow.totalLineLossesMw)} MW",
                        color = GoldAccent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Station Quick-Pick Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allNodes.forEach { node ->
                    val isSel = node.id == selectedNodeId
                    val isTripped = node.id in trippedNodes
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedNodeId = node.id },
                        label = {
                            Text(
                                if (isTripped) "✕ ${node.shortName}" else node.shortName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (isTripped) RedAlert else Color(node.category.colorHex),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Selected Object Interactive Dispatch Control & Connected Cables Throughput Panel!
            val selTripped = selectedNode.id in trippedNodes
            val selMult = nodeMultipliers[selectedNode.id] ?: 1.0
            val connectedLines = flow.lineFlows.filter {
                it.line.fromId == selectedNode.id || it.line.toId == selectedNode.id
            }

            Surface(
                color = NavyPrimary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = if (selTripped) RedAlert else Color(selectedNode.category.colorHex), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                if (selTripped) "АВАРИЯ / ИЗКЛЮЧЕН" else selectedNode.category.label,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            "${"%.2f".format(selectedNode.lat)}° N, ${"%.2f".format(selectedNode.lon)}° E",
                            color = Color(0xFF93C5FD),
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Text(selectedNode.fullName, color = GoldAccent, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${selectedNode.region}  ·  ${selectedNode.voltageLevel}  ·  На живо: ${"%.0f".format(selLiveMw)} MW",
                        color = Color(0xFFBFDBFE),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(selectedNode.description, color = Color.White, style = MaterialTheme.typography.bodyMedium)

                    // LIVE DISPATCH CONTROLS FOR THIS OBJECT (Outage / Reduce / Boost!)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (selectedNode.category == GridNodeCategory.SUBSTATION) "Управление на подстанцията (N-1 тест):"
                        else "Диспечерско управление на мощността (изключи или усили):",
                        color = GoldAccent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (selectedNode.category == GridNodeCategory.SUBSTATION) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !selTripped,
                                onClick = {
                                    trippedNodes = trippedNodes - selectedNode.id
                                    activeScenario = -1
                                },
                                label = { Text("ВКЛ (В мрежата)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GreenSuccess, selectedLabelColor = Color.White)
                            )
                            FilterChip(
                                selected = selTripped,
                                onClick = {
                                    trippedNodes = trippedNodes + selectedNode.id
                                    activeScenario = -1
                                },
                                label = { Text("АВАРИЯ (Изключи N-1)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RedAlert, selectedLabelColor = Color.White)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val levels = listOf(0.0 to "АВАРИЯ 0%", 0.5 to "50%", 1.0 to "100%", 1.5 to "150% ↑", 2.0 to "200% ↑↑")
                            levels.forEach { (mVal, lbl) ->
                                val isCur = if (mVal == 0.0) selTripped else (!selTripped && abs(selMult - mVal) < 0.05)
                                FilterChip(
                                    selected = isCur,
                                    onClick = {
                                        activeScenario = -1
                                        if (mVal == 0.0) {
                                            trippedNodes = trippedNodes + selectedNode.id
                                            nodeMultipliers.remove(selectedNode.id)
                                        } else {
                                            trippedNodes = trippedNodes - selectedNode.id
                                            if (mVal == 1.0) nodeMultipliers.remove(selectedNode.id) else nodeMultipliers[selectedNode.id] = mVal
                                        }
                                    },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = when {
                                            mVal == 0.0 -> RedAlert
                                            mVal > 1.0 -> OrangeWarm
                                            else -> GreenSuccess
                                        },
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Connected Transmission Lines Throughput Inspector (Live MW, Amps, % & Individual Cable Outage Toggle!)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Свързани далекопроводи към ${selectedNode.shortName} (пропускателна способност и N-1 изключване):",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                connectedLines.forEach { lf ->
                    val isLineOff = lf.status == LineLoadStatus.TRIPPED
                    val badgeCol = when (lf.status) {
                        LineLoadStatus.OVERLOADED -> RedAlert
                        LineLoadStatus.HIGH -> OrangeWarm
                        LineLoadStatus.NORMAL -> GreenSuccess
                        LineLoadStatus.TRIPPED -> Color(0xFF64748B)
                    }
                    Surface(
                        color = if (lf.status == LineLoadStatus.OVERLOADED) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp),
                        border = if (lf.status == LineLoadStatus.OVERLOADED) BorderStroke(1.2.dp, RedAlert) else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    lf.line.label,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (lf.status == LineLoadStatus.OVERLOADED) Color(0xFF7F1D1D) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    if (isLineOff) "ИЗКЛЮЧЕНА (0 MW · потокът е пренасочен!)"
                                    else "${"%.0f".format(abs(lf.flowMw))} / ${"%.0f".format(lf.line.maxThroughputMw)} MW (${"%.0f".format(lf.loadPercent)} %) · ${"%.0f".format(lf.currentAmp)} A · ΔP=${"%.1f".format(lf.lossMw)} MW",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = badgeCol,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = lf.line.id !in trippedLines,
                                enabled = lf.line.fromId !in trippedNodes && lf.line.toId !in trippedNodes,
                                onCheckedChange = { on ->
                                    activeScenario = -1
                                    trippedLines = if (on) trippedLines - lf.line.id else trippedLines + lf.line.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Fullscreen Interactive Map Dialog
    if (showFullscreen) {
        Dialog(
            onDismissRequest = { showFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE0B1120))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Карта на БГ мрежата (400 kV) — ${flow.n1StatusTitle}",
                        color = if (flow.isEmergency) Color(0xFFFCA5A5) else GoldAccent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    BulgariaMapCanvas(
                        sim = sim,
                        flow = flow,
                        visibleNodes = allNodes,
                        selectedNodeId = selectedNodeId,
                        phase = phase,
                        onSelectNode = { selectedNodeId = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.42f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(2.dp, if (flow.isEmergency) RedAlert else GoldAccent, RoundedCornerShape(14.dp))
                    )
                    Surface(color = NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(selectedNode.fullName, color = GoldAccent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("На живо: ${"%.0f".format(selLiveMw)} MW · ${selectedNode.voltageLevel}", color = Color(0xFF93C5FD), style = MaterialTheme.typography.labelMedium)
                            Text(flow.diagnosticMessage, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (hasCustomState) {
                        OutlinedButton(onClick = { resetGrid() }, border = BorderStroke(1.dp, GoldAccent)) {
                            Text("Възстанови мрежата (N)", color = GoldAccent)
                        }
                    }
                }
                IconButton(
                    onClick = { showFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 24.dp)
                        .background(Color(0x55FFFFFF), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun BulgariaMapCanvas(
    sim: BulgariaGridSimResult,
    flow: GridFlowAnalysisResult,
    visibleNodes: List<BulgariaGridMapNode>,
    selectedNodeId: String,
    phase: Float,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val nodeById = remember { BulgariaGridFlowEngine.famousNodes.associateBy { it.id } }

    Canvas(
        modifier = modifier
            .background(Color(0xFFEFF6FF))
            .pointerInput(visibleNodes) {
                detectTapGestures { tap ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    var closest: BulgariaGridMapNode? = null
                    var bestDist = 72f
                    visibleNodes.forEach { node ->
                        val p = projectLatLon(node.lat, node.lon, w, h)
                        val d = hypot((tap.x - p.x).toDouble(), (tap.y - p.y).toDouble()).toFloat()
                        if (d < bestDist) {
                            bestDist = d
                            closest = node
                        }
                    }
                    closest?.let { onSelectNode(it.id) }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // 1. Real Black Sea coastline water fill on the east
        val seaPath = Path().apply {
            val pts = listOf(
                44.56 to 28.92, 43.74 to 28.58, 43.54 to 28.61, 43.36 to 28.46,
                43.20 to 27.92, 42.90 to 27.90, 42.70 to 27.72, 42.49 to 27.47,
                42.32 to 27.78, 42.08 to 28.00, 41.55 to 28.25, 40.82 to 29.05
            )
            pts.forEachIndexed { idx, (lat, lon) ->
                val p = projectLatLon(lat, lon, w, h)
                if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            lineTo(w, h)
            lineTo(w, 0f)
            close()
        }
        drawPath(seaPath, Color(0xFFBAE6FD))
        val seaLbl = projectLatLon(42.75, 28.62, w, h)
        mapText("ЧЕРНО", seaLbl.x, seaLbl.y, Color(0xFF0369A1), 13f)
        mapText("МОРЕ", seaLbl.x, seaLbl.y + 15f, Color(0xFF0369A1), 13f)

        // 2. Real Bulgaria Geographic Polygon
        val bgPath = Path().apply {
            bulgariaBorderLatLon.forEachIndexed { idx, (lat, lon) ->
                val p = projectLatLon(lat, lon, w, h)
                if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        drawPath(bgPath, Color(0xFFF0FDF4))
        drawPath(
            bgPath,
            color = Color(0xFF0F766E),
            style = Stroke(width = 3.5f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // 3. Danube River highlight
        val danubePath = Path().apply {
            bulgariaBorderLatLon.take(10).forEachIndexed { idx, (lat, lon) ->
                val p = projectLatLon(lat, lon, w, h)
                if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }
        drawPath(danubePath, Color(0xFF38BDF8), style = Stroke(width = 4.5f, cap = StrokeCap.Round))

        // Neighbor labels
        mapText("РУМЪНИЯ (RO)", projectLatLon(44.36, 25.40, w, h).x, projectLatLon(44.36, 25.40, w, h).y, Color(0xFF64748B), 13f)
        mapText("СЪРБИЯ (RS)", projectLatLon(43.55, 22.12, w, h).x + 28f, projectLatLon(43.55, 22.12, w, h).y, Color(0xFF64748B), 12f)
        mapText("С. МАК.", projectLatLon(41.68, 22.25, w, h).x, projectLatLon(41.68, 22.25, w, h).y, Color(0xFF64748B), 12f)
        mapText("ГЪРЦИЯ (GR)", projectLatLon(41.00, 24.65, w, h).x, projectLatLon(41.00, 24.65, w, h).y, Color(0xFF64748B), 13f)
        mapText("ТУРЦИЯ (TR)", projectLatLon(41.32, 27.65, w, h).x, projectLatLon(41.32, 27.65, w, h).y, Color(0xFF64748B), 12.5f)

        val dashed = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)

        // 4. Cross-Border 400 kV Interconnectors (Driven by REAL solved flow.netExportMw!)
        val isIsolated = sim.crossBorderState == GridCrossBorderState.ISOLATED
        flow.crossBorderFlows.forEach { cbf ->
            val from = nodeById[cbf.link.fromNodeId] ?: return@forEach
            val p1 = projectLatLon(from.lat, from.lon, w, h)
            val p2 = projectLatLon(cbf.link.targetLat, cbf.link.targetLon, w, h)
            val isOff = isIsolated || cbf.link.fromNodeId in flow.nodeTripped
            val col = when {
                isOff -> Color(0xFF94A3B8)
                cbf.overloaded -> RedAlert
                cbf.flowMw > 10.0 -> GreenSuccess
                cbf.flowMw < -10.0 -> Color(0xFF2563EB)
                else -> Color(0xFF64748B)
            }
            drawLine(col, p1, p2, strokeWidth = if (cbf.overloaded) 5f else 3.4f, pathEffect = if (isOff) dashed else null)
            if (!isOff && abs(cbf.flowMw) > 10.0) {
                mapFlowDot(p1, p2, phase, col, reverse = cbf.flowMw < 0.0)
            }
            drawCircle(col, 11f, p2)
            mapText(cbf.link.neighborCode, p2.x, p2.y + 4.5f, Color.White, 11.5f)
        }

        // 5. National 400 kV & 110 kV Lines (Color-Coded by Real-Time Thermal Load %!)
        flow.lineFlows.forEach { lf ->
            val na = nodeById[lf.line.fromId] ?: return@forEach
            val nb = nodeById[lf.line.toId] ?: return@forEach
            val p1 = projectLatLon(na.lat, na.lon, w, h)
            val p2 = projectLatLon(nb.lat, nb.lon, w, h)
            val mid = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)

            when (lf.status) {
                LineLoadStatus.TRIPPED -> {
                    drawLine(Color(0xFF94A3B8), p1, p2, strokeWidth = 2.6f, pathEffect = dashed)
                    drawCircle(RedAlert, 9.5f, mid)
                    mapText("✕", mid.x, mid.y + 4.5f, Color.White, 12.5f)
                }
                LineLoadStatus.OVERLOADED -> {
                    drawLine(RedAlert.copy(alpha = 0.28f), p1, p2, strokeWidth = 11f, cap = StrokeCap.Round)
                    drawLine(RedAlert, p1, p2, strokeWidth = 5.2f, cap = StrokeCap.Round)
                    mapFlowDot(p1, p2, phase, GoldAccent, reverse = lf.flowMw < 0.0)
                    // Prominent red thermal overload badge on the line!
                    drawRoundRect(RedAlert, Offset(mid.x - 24f, mid.y - 10f), Size(48f, 20f), CornerRadius(6f, 6f))
                    mapText("${"%.0f".format(lf.loadPercent)}%!", mid.x, mid.y + 4.5f, Color.White, 11.5f)
                }
                LineLoadStatus.HIGH -> {
                    drawLine(OrangeWarm, p1, p2, strokeWidth = 4.2f, cap = StrokeCap.Round)
                    mapFlowDot(p1, p2, phase, GoldAccent, reverse = lf.flowMw < 0.0)
                    drawRoundRect(OrangeWarm, Offset(mid.x - 20f, mid.y - 9f), Size(40f, 18f), CornerRadius(5f, 5f))
                    mapText("${"%.0f".format(lf.loadPercent)}%", mid.x, mid.y + 4f, Color.White, 11f)
                }
                LineLoadStatus.NORMAL -> {
                    drawLine(Color(0xFF16A34A).copy(alpha = 0.75f), p1, p2, strokeWidth = 3.2f, cap = StrokeCap.Round)
                    if (abs(lf.flowMw) > 15.0) {
                        mapFlowDot(p1, p2, phase, NavyPrimary, reverse = lf.flowMw < 0.0)
                    }
                }
            }
        }

        // 6. Plot All 14 Famous Geographic Nodes
        visibleNodes.forEach { node ->
            val p = projectLatLon(node.lat, node.lon, w, h)
            val isSel = node.id == selectedNodeId
            val isTripped = node.id in flow.nodeTripped
            val liveGen = flow.nodeLiveGenMw[node.id] ?: 0.0
            val nodeColor = if (isTripped) Color(0xFF64748B) else Color(node.category.colorHex)

            // Active glow or selection halo
            if (!isTripped && abs(liveGen) > 120.0) {
                drawCircle(nodeColor.copy(alpha = 0.25f), 18f, p)
            }
            if (isSel) {
                drawCircle(if (isTripped) RedAlert else GoldAccent, 18f, p, style = Stroke(4.5f))
            }

            val pinR = if (node.category == GridNodeCategory.SUBSTATION) 9.5f else 12f
            drawCircle(nodeColor, pinR, p)
            drawCircle(Color.White, pinR, p, style = Stroke(2.2f))

            val sym = if (isTripped) "✕" else when (node.category) {
                GridNodeCategory.NUCLEAR -> "А"
                GridNodeCategory.THERMAL -> "Т"
                GridNodeCategory.HYDRO_PUMP -> "В"
                GridNodeCategory.SOLAR -> "☀"
                GridNodeCategory.WIND -> "༄"
                GridNodeCategory.BATTERY -> "⚡"
                GridNodeCategory.SUBSTATION -> "4"
            }
            mapText(sym, p.x, p.y + 4.5f, Color.White, 12.5f)

            val (dx, dy) = when (node.id) {
                "sofia_west" -> 0f to -16f
                "verila" -> -6f to 22f
                "blagoevgrad_sub" -> -6f to 23f
                "chaira" -> 4f to -16f
                "vacha" -> 0f to 23f
                "plovdiv_sub" -> 0f to -16f
                "karadzhalovo" -> 0f to 23f
                "maritsa" -> 8f to -16f
                "burgas_sub" -> 0f to 23f
                "sv_nikola" -> -12f to -16f
                "varna_sub" -> -8f to -16f
                else -> 0f to -16f
            }
            mapText(
                node.shortName.replace("Подст. ", ""),
                p.x + dx,
                p.y + dy,
                if (isTripped || isSel) RedAlert else NavyPrimary,
                if (isSel) 13.5f else 11.5f,
                bold = true
            )
        }

        // Bottom-left Live Grid Flow Summary Tag
        val summaryTag = when {
            flow.overloadedLines.isNotEmpty() -> "⚠ ${flow.overloadedLines.size} ПРЕТОВАРЕНИ ЛИНИИ (>100%)"
            flow.netExportMw > 20.0 -> "400 kV ИЗНОС: +${"%.0f".format(flow.netExportMw)} MW"
            flow.netExportMw < -20.0 -> "400 kV ВНОС: ${"%.0f".format(-flow.netExportMw)} MW"
            else -> "400 kV БАЛАНС · f=${"%.2f".format(flow.frequencyHz)} Hz"
        }
        mapText(summaryTag, w * 0.28f, h * 0.96f, if (flow.isEmergency) RedAlert else NavyPrimary, 12f)
    }
}

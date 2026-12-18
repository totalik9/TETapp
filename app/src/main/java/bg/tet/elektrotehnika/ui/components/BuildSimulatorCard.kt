package bg.tet.elektrotehnika.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import bg.tet.elektrotehnika.data.ChainPartType
import bg.tet.elektrotehnika.data.ChainSlot
import bg.tet.elektrotehnika.data.CircuitSimulatorEngine
import bg.tet.elektrotehnika.data.CircuitStatus
import bg.tet.elektrotehnika.data.HintSeverity
import bg.tet.elektrotehnika.data.PowerSourceType
import bg.tet.elektrotehnika.data.RedHintBalloon
import bg.tet.elektrotehnika.data.StudyProgressStore
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSoft
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private fun DrawScope.simText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 20f,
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

private fun DrawScope.simArrow(start: Offset, end: Offset, color: Color) {
    drawLine(color, start, end, 4f)
    val ang = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val head = 11f
    val p = Path().apply {
        moveTo(end.x, end.y)
        lineTo((end.x + head * cos(ang + PI * 0.8)).toFloat(), (end.y + head * sin(ang + PI * 0.8)).toFloat())
        lineTo((end.x + head * cos(ang - PI * 0.8)).toFloat(), (end.y + head * sin(ang - PI * 0.8)).toFloat())
        close()
    }
    drawPath(p, color)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildSimulatorCard(
    store: StudyProgressStore,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var source by remember { mutableStateOf(PowerSourceType.BATTERY_12V) }
    var nextUid by remember { mutableIntStateOf(10) }
    // Start with a relatable starter chain (Switch + Lamp + Ammeter) ready to run & edit!
    val slots = remember {
        mutableStateListOf(
            ChainSlot("s1", ChainPartType.SWITCH, toggleState = true),
            ChainSlot("s2", ChainPartType.LAMP, value = 6.0),
            ChainSlot("s3", ChainPartType.AMMETER)
        )
    }
    var inspectedPart by remember { mutableStateOf<ChainPartType?>(null) }
    var activeChallengeIdx by remember { mutableIntStateOf(-1) }

    val sim = CircuitSimulatorEngine.simulate(
        source = source,
        slots = slots.toList(),
        completedLessons = store.completedLessons
    )

    // Combine inspected-part red hint balloon + simulation red hint balloons
    val allRedBalloons = buildList {
        inspectedPart?.let { p ->
            val pLabel = if (p.nameBg.contains("(${p.symbol})")) p.nameBg else "${p.nameBg} (${p.symbol})"
            add(
                RedHintBalloon(
                    id = "inspect_${p.name}",
                    title = "Как работи: $pLabel?",
                    message = p.shortDesc,
                    formula = p.formulaHint,
                    severity = HintSeverity.KNOWLEDGE,
                    lessonId = p.requiredLessonId,
                    lessonLabel = p.requiredLessonLabel
                )
            )
        }
        addAll(sim.redHints)
    }.distinctBy { it.title }

    fun applyQuickFix(action: String) {
        when {
            action.startsWith("ADD_RESISTOR") -> {
                val requestedR = action.substringAfter(":", "20").toDoubleOrNull()?.coerceIn(5.0, 1000.0) ?: 20.0
                val existingR = slots.indexOfFirst { it.type == ChainPartType.RESISTOR }
                when {
                    slots.size < 6 -> {
                        slots.add(ChainSlot("s${nextUid++}", ChainPartType.RESISTOR, value = requestedR))
                    }
                    existingR >= 0 -> {
                        val updated = (slots[existingR].value + requestedR).coerceIn(5.0, 1000.0)
                        slots[existingR] = slots[existingR].copy(value = updated)
                    }
                    else -> {
                        val replaceIdx = slots.indexOfLast { it.type != ChainPartType.FUSE }.takeIf { it >= 0 } ?: (slots.size - 1)
                        slots[replaceIdx] = ChainSlot("s${nextUid++}", ChainPartType.RESISTOR, value = requestedR)
                    }
                }
            }
            action == "ADD_LED_RESISTOR" -> {
                val ledCount = slots.count { it.type == ChainPartType.LED }.coerceAtLeast(1)
                val recR = ((source.voltage - ledCount * 2.0) / 0.020).coerceIn(100.0, 1000.0)
                val existingR = slots.indexOfFirst { it.type == ChainPartType.RESISTOR }
                when {
                    existingR >= 0 -> {
                        slots[existingR] = slots[existingR].copy(value = recR)
                    }
                    slots.size < 6 -> {
                        slots.add(ChainSlot("s${nextUid++}", ChainPartType.RESISTOR, value = recR))
                    }
                    else -> {
                        val replaceIdx = slots.indexOfLast { it.type != ChainPartType.LED }.takeIf { it >= 0 } ?: (slots.size - 1)
                        slots[replaceIdx] = ChainSlot("s${nextUid++}", ChainPartType.RESISTOR, value = recR)
                    }
                }
            }
            action == "CLOSE_SWITCH" -> {
                slots.indices.forEach { i ->
                    if (slots[i].type == ChainPartType.SWITCH) slots[i] = slots[i].copy(toggleState = true)
                }
            }
            action == "ENERGIZE_RELAY" -> {
                slots.indices.forEach { i ->
                    if (slots[i].type == ChainPartType.RELAY_12V) slots[i] = slots[i].copy(toggleState = true)
                }
            }
            action == "FLIP_DIODE" -> {
                slots.indices.forEach { i ->
                    if (slots[i].type == ChainPartType.DIODE) slots[i] = slots[i].copy(toggleState = true)
                }
            }
            action == "SWAP_V_TO_A" -> {
                slots.indices.forEach { i ->
                    if (slots[i].type == ChainPartType.VOLTMETER_SERIES) {
                        slots[i] = ChainSlot("s${nextUid++}", ChainPartType.AMMETER)
                    }
                }
            }
            action == "SWITCH_TO_AC" -> source = PowerSourceType.MAINS_230V
            action == "SWITCH_TO_12V" -> source = PowerSourceType.BATTERY_12V
        }
    }

    // Current animation phase proportional to live current
    var flowPhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(sim.currentAmp) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L && sim.currentAmp > 0.001 && sim.status != CircuitStatus.DANGER) {
                    val dt = (now - lastNanos) / 1_000_000_000f
                    val speed = (sim.currentAmp.toFloat() * 0.14f).coerceIn(0.05f, 0.95f)
                    flowPhase = (flowPhase + dt * speed) % 1f
                }
                lastNanos = now
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Hero card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Build Simulator · Сглоби верига",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Сглоби собствена верига с изучените елементи — при грешка или непознат елемент излиза червен балон с подсказка!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Guided Build Challenges strip
                Text("Предизвикателства (избери задача):", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CircuitSimulatorEngine.challenges.forEachIndexed { idx, ch ->
                        val passed = ch.check(source, slots.toList(), sim)
                        FilterChip(
                            selected = activeChallengeIdx == idx,
                            onClick = { activeChallengeIdx = if (activeChallengeIdx == idx) -1 else idx },
                            leadingIcon = if (passed) {
                                { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text(ch.title, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                if (activeChallengeIdx in CircuitSimulatorEngine.challenges.indices) {
                    val ch = CircuitSimulatorEngine.challenges[activeChallengeIdx]
                    val passed = ch.check(source, slots.toList(), sim)
                    Surface(
                        color = if (passed) GreenSoft else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (passed) GreenSuccess else MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (passed) Icons.Default.CheckCircle else Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = if (passed) GreenSuccess else OrangeWarm,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (passed) "БРАВО! Изпълни: ${ch.title}!" else "Цел: ${ch.goal}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (passed) Color(0xFF14532D) else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Power Source Picker
                Text("1. Избери източник на захранване:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PowerSourceType.entries.forEach { src ->
                        FilterChip(
                            selected = source == src,
                            onClick = { source = src },
                            label = { Text(src.label, fontWeight = if (source == src) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = GoldAccent
                            )
                        )
                    }
                }

                // Live Animated Custom Circuit Canvas
                val borderCol = when (sim.status) {
                    CircuitStatus.OK -> GreenSuccess
                    CircuitStatus.DANGER -> RedAlert
                    CircuitStatus.WARNING, CircuitStatus.BLOCKED -> OrangeWarm
                    CircuitStatus.OPEN -> Color(0xFF94A3B8)
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(2.dp, borderCol, RoundedCornerShape(14.dp))
                ) {
                    drawCustomChainCanvas(
                        source = source,
                        slots = slots,
                        sim = sim,
                        phase = flowPhase
                    )
                }

                // Live Telemetry Bar
                val statusBg = when (sim.status) {
                    CircuitStatus.OK -> GreenSuccess
                    CircuitStatus.DANGER -> RedAlert
                    CircuitStatus.WARNING, CircuitStatus.BLOCKED -> OrangeWarm
                    CircuitStatus.OPEN -> NavyPrimary
                }
                Surface(color = statusBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            sim.statusLabel,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        val iStr = if (sim.currentAmp in 0.0001..0.099) {
                            "${"%.1f".format(sim.currentAmp * 1000)} mA"
                        } else {
                            "${"%.2f".format(sim.currentAmp)} A"
                        }
                        val zStr = if (sim.totalImpedanceOhm.isInfinite()) "∞ Ω" else "${"%.1f".format(sim.totalImpedanceOhm)} Ω"
                        Text(
                            "U = ${"%.0f".format(source.voltage)} V  |  ${if (source.isAc) "Z" else "R"} = $zStr  |  I = $iStr  |  P = ${"%.2f".format(sim.totalPowerWatt)} W",
                            color = GoldAccent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // RED-COLORED HINT BALLOONS (whenever something is wrong, unknown, or unlearned!)
        AnimatedVisibility(visible = allRedBalloons.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                allRedBalloons.forEach { balloon ->
                    RedHintBalloonView(
                        balloon = balloon,
                        onDismiss = if (balloon.id.startsWith("inspect_")) {
                            { inspectedPart = null }
                        } else null,
                        onQuickFix = balloon.quickFixAction?.let { act -> { applyQuickFix(act) } },
                        onOpenLesson = balloon.lessonId?.let { id -> { onOpenLesson(id) } }
                    )
                }
            }
        }

        // Active Chain Slots Editor
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "2. Твоята верига (${slots.size} / 6 елемента)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = { slots.clear(); inspectedPart = null }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp), tint = RedAlert)
                        Spacer(Modifier.width(4.dp))
                        Text("Изчисти", color = RedAlert)
                    }
                }

                if (slots.isEmpty()) {
                    Text(
                        "Добави елементи от палитрата по-долу, за да сглобиш веригата.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    slots.forEachIndexed { idx, slot ->
                        val isLearned = store.completedLessons[slot.type.requiredLessonId] == true
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.dp,
                                if (isLearned) GreenSuccess.copy(alpha = 0.4f) else RedAlert.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Surface(color = NavyPrimary, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            slot.type.symbol,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(slot.type.nameBg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        if (slot.type.unit.isNotBlank() && slot.type.maxValue > slot.type.minValue) {
                                            val fmtVal = if (slot.type == ChainPartType.FUSE) "%.1f".format(slot.value) else "%.0f".format(slot.value)
                                            Text(
                                                "Стойност: $fmtVal ${slot.type.unit}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    // Switch / Relay / Diode live toggle
                                    if (slot.type == ChainPartType.SWITCH || slot.type == ChainPartType.RELAY_12V) {
                                        Text(
                                            if (slot.type == ChainPartType.RELAY_12V) {
                                                if (slot.toggleState) "85–86 ВКЛ" else "85–86 ИЗКЛ"
                                            } else {
                                                if (slot.toggleState) "ВКЛ" else "ИЗКЛ"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Switch(
                                            checked = slot.toggleState,
                                            onCheckedChange = { slots[idx] = slot.copy(toggleState = it) }
                                        )
                                    } else if (slot.type == ChainPartType.DIODE) {
                                        OutlinedButton(
                                            onClick = { slots[idx] = slot.copy(toggleState = !slot.toggleState) },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(if (slot.toggleState) "Права" else "Обратна", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }

                                    IconButton(onClick = { inspectedPart = slot.type }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Подсказка", tint = RedAlert)
                                    }
                                    IconButton(onClick = { slots.removeAt(idx) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Премахни", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                // Adjustable value slider for R, R||R, Fuse, C, L
                                if (slot.type.maxValue > slot.type.minValue) {
                                    Slider(
                                        value = slot.value.toFloat().coerceIn(slot.type.minValue.toFloat(), slot.type.maxValue.toFloat()),
                                        onValueChange = { slots[idx] = slot.copy(value = it.toDouble()) },
                                        valueRange = slot.type.minValue.toFloat()..slot.type.maxValue.toFloat(),
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Knowledge-Aware Component Palette
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "3. Добави елемент или уред (докосни за добавяне, ? за червена подсказка):",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Зелена отметка = вече си минал урока. Червен маркер = нов елемент (ще получиш червен балон с обяснение!).",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChainPartType.entries.forEach { part ->
                        val known = store.completedLessons[part.requiredLessonId] == true
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (known) GreenSoft else Color(0xFFFEF2F2),
                            border = BorderStroke(
                                1.2.dp,
                                if (known) GreenSuccess.copy(alpha = 0.6f) else RedAlert.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.clickable {
                                if (slots.size < 6) {
                                    slots.add(ChainSlot("s${nextUid++}", part))
                                    if (!known) inspectedPart = part
                                }
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (known) GreenSuccess else RedAlert),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (known) Icons.Default.Add else Icons.AutoMirrored.Filled.HelpOutline,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "${part.symbol} · ${part.nameBg}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (known) Color(0xFF14532D) else Color(0xFF991B1B)
                                )
                            }
                        }
                    }
                }

                // Quick Sandbox Presets (including one that deliberately triggers red balloons to teach!)
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            source = PowerSourceType.BATTERY_12V
                            slots.clear()
                            slots.add(ChainSlot("s${nextUid++}", ChainPartType.LED))
                            inspectedPart = null
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Тест: LED без R!", style = MaterialTheme.typography.labelMedium, color = RedAlert, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            source = PowerSourceType.BATTERY_12V
                            slots.clear()
                            slots.add(ChainSlot("s${nextUid++}", ChainPartType.SWITCH, toggleState = true))
                            slots.add(ChainSlot("s${nextUid++}", ChainPartType.FUSE, value = 3.0))
                            slots.add(ChainSlot("s${nextUid++}", ChainPartType.LAMP, value = 6.0))
                            slots.add(ChainSlot("s${nextUid++}", ChainPartType.AMMETER))
                            inspectedPart = null
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Готова лампа 12 V", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

/**
 * Vivid Red Speech-Bubble Hint Balloon for unknown tools, unlearned theory, and circuit mistakes!
 */
@Composable
fun RedHintBalloonView(
    balloon: RedHintBalloon,
    onDismiss: (() -> Unit)? = null,
    onQuickFix: (() -> Unit)? = null,
    onOpenLesson: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Speech-bubble pointer triangle pointing up toward the circuit
        Canvas(
            modifier = Modifier
                .padding(start = 28.dp)
                .size(width = 22.dp, height = 11.dp)
        ) {
            val tri = Path().apply {
                moveTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(tri, Color(0xFFDC2626))
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFB91C1C), // Rich vivid red balloon!
            border = BorderStroke(2.dp, Color(0xFFFCA5A5)),
            shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (balloon.severity == HintSeverity.KNOWLEDGE) Icons.AutoMirrored.Filled.HelpOutline else Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        balloon.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (onDismiss != null) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Затвори", tint = Color.White)
                        }
                    }
                }

                Text(
                    balloon.message,
                    color = Color(0xFFFEE2E2),
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!balloon.formula.isNullOrBlank()) {
                    Surface(
                        color = Color(0xFF7F1D1D),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            balloon.formula,
                            color = GoldAccent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (onQuickFix != null || onOpenLesson != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onQuickFix != null && balloon.quickFixLabel != null) {
                            Button(
                                onClick = onQuickFix,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = NavyPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(balloon.quickFixLabel, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (onOpenLesson != null && balloon.lessonLabel != null) {
                            OutlinedButton(
                                onClick = onOpenLesson,
                                border = BorderStroke(1.2.dp, Color.White),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Урок →", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Live Custom Circuit Canvas Drawing ----------

private fun DrawScope.drawCustomChainCanvas(
    source: PowerSourceType,
    slots: List<ChainSlot>,
    sim: bg.tet.elektrotehnika.data.CircuitSimulationResult,
    phase: Float
) {
    val w = size.width
    val h = size.height
    val xL = w * 0.13f
    val xR = w * 0.89f
    val yT = h * 0.24f
    val yB = h * 0.78f
    val dark = Color(0xFF0F172A)
    val red = Color(0xFFDC2626)
    val blue = Color(0xFF2563EB)

    // Wire loop
    val wireColor = if (sim.status == CircuitStatus.DANGER) red else dark
    drawLine(wireColor, Offset(xL, yT), Offset(xR, yT), 5f)
    drawLine(wireColor, Offset(xR, yT), Offset(xR, yB), 5f)
    drawLine(wireColor, Offset(xR, yB), Offset(xL, yB), 5f)
    drawLine(wireColor, Offset(xL, yB), Offset(xL, yT), 5f)

    // Animated current arrows & electrons when current flows!
    if (sim.currentAmp > 0.001 && sim.status != CircuitStatus.DANGER) {
        val pts = listOf(Offset(xL, yT), Offset(xR, yT), Offset(xR, yB), Offset(xL, yB), Offset(xL, yT))
        val lens = (0 until 4).map { hypot((pts[it + 1].x - pts[it].x).toDouble(), (pts[it + 1].y - pts[it].y).toDouble()).toFloat() }
        val total = lens.sum()

        fun ptAt(frac: Float): Pair<Offset, Offset> {
            var d = ((frac % 1f) + 1f) % 1f * total
            for (k in 0 until 4) {
                if (d <= lens[k] || k == 3) {
                    val u = (d / lens[k]).coerceIn(0f, 1f)
                    val p = Offset(pts[k].x + (pts[k + 1].x - pts[k].x) * u, pts[k].y + (pts[k + 1].y - pts[k].y) * u)
                    val dir = Offset((pts[k + 1].x - pts[k].x) / lens[k], (pts[k + 1].y - pts[k].y) / lens[k])
                    return p to dir
                }
                d -= lens[k]
            }
            return pts[0] to Offset(1f, 0f)
        }

        for (k in 0 until 6) {
            val (p, dir) = ptAt(phase + k / 6f)
            simArrow(Offset(p.x - dir.x * 10f, p.y - dir.y * 10f), Offset(p.x + dir.x * 10f, p.y + dir.y * 10f), red)
        }
        for (k in 0 until 8) {
            val (p, _) = ptAt(-phase + k / 8f)
            drawCircle(blue, 5.5f, p)
        }
    }

    // Power Source on left wire
    val sy = (yT + yB) / 2f
    drawRect(Color(0xFFF8FAFC), Offset(xL - 22f, sy - 22f), Size(44f, 44f))
    if (source.isAc) {
        drawCircle(Color(0xFFEFF6FF), 22f, Offset(xL, sy))
        drawCircle(blue, 22f, Offset(xL, sy), style = Stroke(4f))
        simText("~", xL, sy + 10f, blue, 32f)
    } else {
        drawLine(red, Offset(xL - 20f, sy - 9f), Offset(xL + 20f, sy - 9f), 5f)
        drawLine(blue, Offset(xL - 11f, sy + 9f), Offset(xL + 11f, sy + 9f), 8f)
        simText("+", xL - 28f, sy - 4f, red, 22f)
        simText("−", xL - 28f, sy + 20f, blue, 22f)
    }
    simText("${"%.0f".format(source.voltage)}V", xL + 44f, sy + 7f, NavyPrimary, 21f)

    // Place up to 6 chain components: first 3 on top wire, next 3 on bottom wire
    val topSlots = slots.take(3)
    val botSlots = slots.drop(3).take(3)

    topSlots.forEachIndexed { idx, slot ->
        val cx = xL + (xR - xL) * ((idx + 1f) / (topSlots.size + 1f))
        drawSlotComponent(slot, Offset(cx, yT), isTop = true, sim = sim)
    }
    botSlots.forEachIndexed { idx, slot ->
        val cx = xR - (xR - xL) * ((idx + 1f) / (botSlots.size + 1f))
        drawSlotComponent(slot, Offset(cx, yB), isTop = false, sim = sim)
    }

    if (slots.isEmpty()) {
        simText("Добави елементи по-долу ↓", (xL + xR) / 2f, sy + 8f, Color(0xFF64748B), 22f)
    }
}

private fun DrawScope.drawSlotComponent(
    slot: ChainSlot,
    center: Offset,
    isTop: Boolean,
    sim: bg.tet.elektrotehnika.data.CircuitSimulationResult
) {
    val bg = Color(0xFFF8FAFC)
    val dark = Color(0xFF0F172A)
    val red = Color(0xFFDC2626)
    val blue = Color(0xFF2563EB)
    val green = Color(0xFF16A34A)
    val labelY = if (isTop) center.y - 30f else center.y + 42f

    // Clear wire behind component
    drawRect(bg, Offset(center.x - 32f, center.y - 20f), Size(64f, 40f))

    when (slot.type) {
        ChainPartType.SWITCH -> {
            drawCircle(dark, 5f, Offset(center.x - 22f, center.y))
            drawCircle(dark, 5f, Offset(center.x + 22f, center.y))
            if (slot.toggleState) {
                drawLine(green, Offset(center.x - 22f, center.y), Offset(center.x + 22f, center.y), 5f)
            } else {
                drawLine(red, Offset(center.x - 22f, center.y), Offset(center.x + 18f, center.y - 18f), 5f)
            }
            simText(if (slot.toggleState) "S ВКЛ" else "S ИЗКЛ", center.x, labelY, if (slot.toggleState) green else red, 19f)
        }

        ChainPartType.FUSE -> {
            drawRect(if (sim.fuseBlown) Color(0xFFFEE2E2) else Color(0xFFFEF9C3), Offset(center.x - 24f, center.y - 11f), Size(48f, 22f))
            drawRect(if (sim.fuseBlown) red else dark, Offset(center.x - 24f, center.y - 11f), Size(48f, 22f), style = Stroke(3.5f))
            if (sim.fuseBlown) {
                simText("✕", center.x, center.y + 7f, red, 22f)
            } else {
                drawLine(dark, Offset(center.x - 24f, center.y), Offset(center.x + 24f, center.y), 3f)
            }
            simText("F ${"%.1f".format(slot.value)}A", center.x, labelY, if (sim.fuseBlown) red else NavyPrimary, 19f)
        }

        ChainPartType.RELAY_12V -> {
            val col = if (slot.toggleState) green else red
            drawRoundRect(if (slot.toggleState) Color(0xFFDCFCE7) else Color(0xFFFEE2E2), Offset(center.x - 28f, center.y - 16f), Size(56f, 32f), CornerRadius(8f, 8f))
            drawRoundRect(col, Offset(center.x - 28f, center.y - 16f), Size(56f, 32f), CornerRadius(8f, 8f), style = Stroke(3.5f))
            if (slot.toggleState) {
                drawLine(green, Offset(center.x - 18f, center.y), Offset(center.x + 18f, center.y), 4.5f)
            } else {
                drawLine(red, Offset(center.x - 18f, center.y), Offset(center.x + 14f, center.y - 10f), 4.5f)
            }
            simText(if (slot.toggleState) "K 30-87" else "K ИЗКЛ", center.x, labelY, col, 18f)
        }

        ChainPartType.RESISTOR -> {
            drawRoundRect(Color(0xFFFEF3C7), Offset(center.x - 28f, center.y - 13f), Size(56f, 26f), CornerRadius(6f, 6f))
            drawRoundRect(dark, Offset(center.x - 28f, center.y - 13f), Size(56f, 26f), CornerRadius(6f, 6f), style = Stroke(3.5f))
            simText("R", center.x, center.y + 7f, dark, 20f)
            simText("${"%.0f".format(slot.value)} Ω", center.x, labelY, NavyPrimary, 19f)
        }

        ChainPartType.PARALLEL_RESISTORS -> {
            drawLine(dark, Offset(center.x - 28f, center.y - 14f), Offset(center.x - 28f, center.y + 14f), 3.5f)
            drawLine(dark, Offset(center.x + 28f, center.y - 14f), Offset(center.x + 28f, center.y + 14f), 3.5f)
            drawRect(Color(0xFFDBEAFE), Offset(center.x - 22f, center.y - 21f), Size(44f, 14f))
            drawRect(dark, Offset(center.x - 22f, center.y - 21f), Size(44f, 14f), style = Stroke(2.5f))
            drawRect(Color(0xFFDCFCE7), Offset(center.x - 22f, center.y + 7f), Size(44f, 14f))
            drawRect(dark, Offset(center.x - 22f, center.y + 7f), Size(44f, 14f), style = Stroke(2.5f))
            simText("${"%.0f".format(slot.value)}‖${"%.0f".format(slot.value)}Ω", center.x, labelY, NavyPrimary, 18f)
        }

        ChainPartType.LAMP -> {
            if (!sim.lampBurned && sim.lampBrightness > 0.1f) {
                drawCircle(Color(0xFFFACC15).copy(alpha = (0.25f + sim.lampBrightness * 0.5f).coerceAtMost(0.85f)), 32f, center)
            }
            drawCircle(if (sim.lampBurned) Color(0xFFFEE2E2) else Color(0xFFFEF9C3), 19f, center)
            drawCircle(if (sim.lampBurned) red else dark, 19f, center, style = Stroke(3.5f))
            val d = 12f
            drawLine(if (sim.lampBurned) red else dark, Offset(center.x - d, center.y - d), Offset(center.x + d, center.y + d), 3f)
            drawLine(if (sim.lampBurned) red else dark, Offset(center.x + d, center.y - d), Offset(center.x - d, center.y + d), 3f)
            simText(if (sim.lampBurned) "ИЗГОРЯ!" else "Лампа", center.x, labelY, if (sim.lampBurned) red else OrangeWarm, 19f)
        }

        ChainPartType.LED -> {
            if (sim.ledLit && !sim.ledBurned) {
                drawCircle(Color(0x5522C55E), 28f, center)
            }
            val tri = Path().apply {
                moveTo(center.x - 14f, center.y - 13f)
                lineTo(center.x + 14f, center.y)
                lineTo(center.x - 14f, center.y + 13f)
                close()
            }
            drawPath(tri, if (sim.ledBurned) Color(0xFFFEE2E2) else if (sim.ledLit) Color(0xFF86EFAC) else Color(0xFFDBEAFE))
            drawPath(tri, if (sim.ledBurned) red else green, style = Stroke(3.5f))
            drawLine(if (sim.ledBurned) red else green, Offset(center.x + 14f, center.y - 14f), Offset(center.x + 14f, center.y + 14f), 4f)
            simText(if (sim.ledBurned) "LED ✕" else if (sim.ledLit) "LED СВЕТИ" else "LED", center.x, labelY, if (sim.ledBurned) red else green, 18f)
        }

        ChainPartType.DIODE -> {
            val dir = if (slot.toggleState) 1f else -1f
            val tri = Path().apply {
                moveTo(center.x - 14f * dir, center.y - 13f)
                lineTo(center.x + 14f * dir, center.y)
                lineTo(center.x - 14f * dir, center.y + 13f)
                close()
            }
            drawPath(tri, Color(0xFFDBEAFE))
            drawPath(tri, dark, style = Stroke(3.5f))
            drawLine(red, Offset(center.x + 14f * dir, center.y - 14f), Offset(center.x + 14f * dir, center.y + 14f), 4f)
            simText(if (slot.toggleState) "VD →" else "VD ←", center.x, labelY, if (slot.toggleState) NavyPrimary else red, 19f)
        }

        ChainPartType.CAPACITOR -> {
            drawLine(dark, Offset(center.x - 32f, center.y), Offset(center.x - 7f, center.y), 4f)
            drawLine(dark, Offset(center.x + 7f, center.y), Offset(center.x + 32f, center.y), 4f)
            drawLine(blue, Offset(center.x - 7f, center.y - 18f), Offset(center.x - 7f, center.y + 18f), 5f)
            drawLine(blue, Offset(center.x + 7f, center.y - 18f), Offset(center.x + 7f, center.y + 18f), 5f)
            simText("${"%.0f".format(slot.value)} μF", center.x, labelY, blue, 19f)
        }

        ChainPartType.INDUCTOR -> {
            val arcW = 16f
            for (k in 0 until 3) {
                drawArc(
                    color = OrangeWarm,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - 24f + k * arcW, center.y - 10f),
                    size = Size(arcW, 20f),
                    style = Stroke(4f)
                )
            }
            simText("${"%.0f".format(slot.value)} mH", center.x, labelY, OrangeWarm, 19f)
        }

        ChainPartType.AMMETER -> {
            drawCircle(Color(0xFFFEF2F2), 19f, center)
            drawCircle(red, 19f, center, style = Stroke(3.5f))
            simText("A", center.x, center.y + 7f, red, 22f)
            simText("${"%.2f".format(sim.currentAmp)} A", center.x, labelY, red, 18f)
        }

        ChainPartType.VOLTMETER_SERIES -> {
            drawCircle(Color(0xFFFEE2E2), 19f, center)
            drawCircle(red, 19f, center, style = Stroke(4f))
            simText("V", center.x, center.y + 7f, red, 22f)
            simText("V (ГРЕШКА!)", center.x, labelY, red, 18f)
        }
    }
}

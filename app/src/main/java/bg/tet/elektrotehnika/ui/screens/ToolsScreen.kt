package bg.tet.elektrotehnika.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.data.FormulaTrianglesCatalog
import bg.tet.elektrotehnika.data.StudyProgressStore
import bg.tet.elektrotehnika.ui.components.AmpereForceSandboxCard
import bg.tet.elektrotehnika.ui.components.BuildSimulatorCard
import bg.tet.elektrotehnika.ui.components.FullSystemSchemasHubCard
import bg.tet.elektrotehnika.ui.components.FuseAndCarSizingCard
import bg.tet.elektrotehnika.ui.components.InteractiveFormulaTrianglesSection
import bg.tet.elektrotehnika.ui.components.OhmPowerSandboxCard
import bg.tet.elektrotehnika.ui.components.RealWorldInstallationsHubCard
import bg.tet.elektrotehnika.ui.components.Relay12VInteractiveCard
import bg.tet.elektrotehnika.ui.components.RlcResonanceSandboxCard
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

@Composable
fun ToolsScreen(
    store: StudyProgressStore,
    selectedTool: Int,
    onSelectTool: (Int) -> Unit,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val toolTitles = listOf("Build Simulator", "Дом & Солар", "Цялостни схеми", "Триъгълници", "Симулатори", "Резистори", "Ом & Мощност", "AC / RLC", "Трифазен & Двигател", "LED резистор")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Симулатори и калкулатори", style = MaterialTheme.typography.headlineSmall)
            Text("Сглобявай вериги, изследвай реални домашни и соларни схеми със сечения на кабели и проверявай сметките си", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                toolTitles.forEachIndexed { idx, title ->
                    FilterChip(
                        selected = selectedTool == idx,
                        onClick = { onSelectTool(idx) },
                        label = { Text(title) }
                    )
                }
            }
        }

        when (selectedTool) {
            0 -> {
                item {
                    BuildSimulatorCard(
                        store = store,
                        onOpenLesson = onOpenLesson
                    )
                }
            }
            1 -> {
                item {
                    RealWorldInstallationsHubCard()
                }
            }
            2 -> {
                item {
                    FullSystemSchemasHubCard()
                }
            }
            3 -> {
                item {
                    InteractiveFormulaTrianglesSection(
                        triangles = FormulaTrianglesCatalog.allCoreTriangles,
                        pythagoreanTriangles = listOf(
                            FormulaTrianglesCatalog.pythagoreanImpedance,
                            FormulaTrianglesCatalog.pythagoreanPower
                        )
                    )
                }
            }
            4 -> {
                item { OhmPowerSandboxCard() }
                item { AmpereForceSandboxCard() }
                item { RlcResonanceSandboxCard() }
                item { FuseAndCarSizingCard() }
                item { Relay12VInteractiveCard() }
            }
            else -> {
                item {
                    when (selectedTool) {
                        5 -> ResistorDecoderTool()
                        6 -> OhmPowerTool()
                        7 -> AcRlcTool()
                        8 -> ThreePhaseMotorTool()
                        else -> LedResistorTool()
                    }
                }
            }
        }
    }
}

private data class BandColor(val name: String, val color: Color, val digit: Int?, val mult: Double?, val tol: String?)

private val resistorColors = listOf(
    BandColor("Черен", Color(0xFF111827), 0, 1.0, null),
    BandColor("Кафяв", Color(0xFF78350F), 1, 10.0, "±1 %"),
    BandColor("Червен", Color(0xFFDC2626), 2, 100.0, "±2 %"),
    BandColor("Оранжев", Color(0xFFF97316), 3, 1_000.0, null),
    BandColor("Жълт", Color(0xFFFACC15), 4, 10_000.0, null),
    BandColor("Зелен", Color(0xFF16A34A), 5, 100_000.0, "±0,5 %"),
    BandColor("Син", Color(0xFF2563EB), 6, 1_000_000.0, "±0,25 %"),
    BandColor("Виолетов", Color(0xFF7C3AED), 7, 10_000_000.0, "±0,1 %"),
    BandColor("Сив", Color(0xFF64748B), 8, null, null),
    BandColor("Бял", Color(0xFFF8FAFC), 9, null, null),
    BandColor("Златен", Color(0xFFD97706), null, 0.1, "±5 %"),
    BandColor("Сребърен", Color(0xFF94A3B8), null, 0.01, "±10 %")
)

@Composable
private fun ResistorDecoderTool() {
    var fiveBand by remember { mutableStateOf(false) }
    var d1 by remember { mutableIntStateOf(1) } // Кафяв
    var d2 by remember { mutableIntStateOf(0) } // Черен
    var d3 by remember { mutableIntStateOf(0) } // Черен (5-band)
    var mulIdx by remember { mutableIntStateOf(2) } // Червен x100
    var tolIdx by remember { mutableIntStateOf(10) } // Златен ±5%

    val baseVal = if (fiveBand) (d1 * 100 + d2 * 10 + d3).toDouble() else (d1 * 10 + d2).toDouble()
    val multiplier = resistorColors[mulIdx].mult ?: 1.0
    val ohms = baseVal * multiplier
    val tolText = resistorColors[tolIdx].tol ?: "±5 %"
    val formatted = when {
        ohms >= 1_000_000 -> "%.2f MΩ".format(ohms / 1_000_000)
        ohms >= 1_000 -> "%.2f kΩ".format(ohms / 1_000)
        else -> "%.2f Ω".format(ohms)
    }

    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Декодер на резистори (IEC 60062)", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fiveBand) "5 ленти" else "4 ленти", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(6.dp))
                    Switch(checked = fiveBand, onCheckedChange = { fiveBand = it })
                }
            }

            // Live resistor Canvas rendering
            Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                val cy = size.height / 2f
                val bodyLeft = size.width * 0.16f
                val bodyW = size.width * 0.68f
                val bodyH = size.height * 0.66f
                // Leads
                drawLine(Color(0xFF94A3B8), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 12f)
                // Body
                val bodyColor = if (fiveBand) Color(0xFF93C5FD) else Color(0xFFF3D5A5)
                drawRoundRect(bodyColor, Offset(bodyLeft, cy - bodyH / 2), Size(bodyW, bodyH), CornerRadius(24f, 24f))
                val bandColors = if (fiveBand) {
                    listOf(resistorColors[d1].color, resistorColors[d2].color, resistorColors[d3].color, resistorColors[mulIdx].color, resistorColors[tolIdx].color)
                } else {
                    listOf(resistorColors[d1].color, resistorColors[d2].color, resistorColors[mulIdx].color, resistorColors[tolIdx].color)
                }
                val positions = if (fiveBand) listOf(0.14f, 0.30f, 0.46f, 0.62f, 0.84f) else listOf(0.18f, 0.38f, 0.58f, 0.84f)
                bandColors.forEachIndexed { i, col ->
                    val bx = bodyLeft + bodyW * positions[i]
                    drawRect(col, Offset(bx, cy - bodyH / 2), Size(22f, bodyH))
                }
            }

            Surface(color = NavyPrimary, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$formatted  $tolText", color = GoldAccent, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Monospace)
                    Text("Точна стойност: ${"%.2f".format(ohms)} Ω", color = Color(0xFFDBEAFE), style = MaterialTheme.typography.labelMedium)
                }
            }

            BandPickerRow("1-ва цифра", (0..9).toList(), d1) { d1 = it }
            BandPickerRow("2-ра цифра", (0..9).toList(), d2) { d2 = it }
            if (fiveBand) {
                BandPickerRow("3-та цифра", (0..9).toList(), d3) { d3 = it }
            }
            BandPickerRow("Множител", listOf(0, 1, 2, 3, 4, 5, 6, 7, 10, 11), mulIdx) { mulIdx = it }
            BandPickerRow("Толеранс", listOf(1, 2, 5, 6, 7, 10, 11), tolIdx) { tolIdx = it }
        }
    }
}

@Composable
private fun BandPickerRow(label: String, indices: List<Int>, selected: Int, onPick: (Int) -> Unit) {
    Column {
        Text("$label: ${resistorColors[selected].name}", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            indices.forEach { idx ->
                val bc = resistorColors[idx]
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(bc.color)
                        .border(
                            width = if (idx == selected) 3.dp else 1.dp,
                            color = if (idx == selected) OrangeWarm else Color(0xFF94A3B8),
                            shape = CircleShape
                        )
                        .clickable { onPick(idx) }
                )
            }
        }
    }
}

@Composable
private fun OhmPowerTool() {
    var uStr by remember { mutableStateOf("230") }
    var rStr by remember { mutableStateOf("46") }
    val u = uStr.replace(",", ".").toDoubleOrNull() ?: 0.0
    val r = rStr.replace(",", ".").toDoubleOrNull() ?: 0.0
    val i = if (r > 0) u / r else 0.0
    val p = u * i

    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Закон на Ом и Мощност (DC / активен товар)", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumField("Напрежение U [V]", uStr, { uStr = it }, Modifier.weight(1f))
                NumField("Съпротивление R [Ω]", rStr, { rStr = it }, Modifier.weight(1f))
            }
            ResultBox(
                listOf(
                    "Ток I = U / R = ${"%.3f".format(i)} A (${"%.1f".format(i * 1000)} mA)",
                    "Мощност P = U·I = ${"%.2f".format(p)} W (${"%.3f".format(p / 1000)} kW)",
                    "Топлина за 1 час = ${"%.3f".format(p / 1000)} kWh = ${"%.2f".format(p * 3600 / 1_000_000)} MJ"
                )
            )
        }
    }
}

@Composable
private fun AcRlcTool() {
    var rStr by remember { mutableStateOf("30") }
    var lStr by remember { mutableStateOf("254.6") } // mH (~80 Ohm at 50Hz)
    var cStr by remember { mutableStateOf("79.6") }  // uF (~40 Ohm at 50Hz)
    var fStr by remember { mutableStateOf("50") }
    var uStr by remember { mutableStateOf("230") }

    val r = rStr.replace(",", ".").toDoubleOrNull() ?: 0.0
    val lH = (lStr.replace(",", ".").toDoubleOrNull() ?: 0.0) * 1e-3
    val cF = (cStr.replace(",", ".").toDoubleOrNull() ?: 0.0) * 1e-6
    val f = fStr.replace(",", ".").toDoubleOrNull() ?: 50.0
    val u = uStr.replace(",", ".").toDoubleOrNull() ?: 230.0

    val xl = 2 * PI * f * lH
    val xc = if (f > 0 && cF > 0) 1.0 / (2 * PI * f * cF) else 0.0
    val x = xl - xc
    val z = hypot(r, x)
    val i = if (z > 0) u / z else 0.0
    val cosPhi = if (z > 0) r / z else 1.0
    val phiDeg = Math.toDegrees(atan2(x, r))
    val sVA = u * i
    val pW = sVA * cosPhi
    val qVar = sVA * kotlin.math.sin(Math.toRadians(phiDeg))
    val f0 = if (lH > 0 && cF > 0) 1.0 / (2 * PI * sqrt(lH * cF)) else 0.0

    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Последователна AC RLC верига и Резонанс", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("R [Ω]", rStr, { rStr = it }, Modifier.weight(1f))
                NumField("L [mH]", lStr, { lStr = it }, Modifier.weight(1f))
                NumField("C [μF]", cStr, { cStr = it }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("Честота f [Hz]", fStr, { fStr = it }, Modifier.weight(1f))
                NumField("Напрежение U [V]", uStr, { uStr = it }, Modifier.weight(1f))
            }
            ResultBox(
                listOf(
                    "X_L = ${"%.2f".format(xl)} Ω   |   X_C = ${"%.2f".format(xc)} Ω",
                    "Импеданс Z = ${"%.2f".format(z)} Ω   |   Ток I = ${"%.2f".format(i)} A",
                    "cos φ = ${"%.3f".format(cosPhi)}   |   φ = ${"%.1f".format(phiDeg)}° (${if (x >= 0) "индуктивен" else "капацитивен"})",
                    "P = ${"%.1f".format(pW)} W  |  Q = ${"%.1f".format(qVar)} var  |  S = ${"%.1f".format(sVA)} VA",
                    "Резонансна честота f₀ = ${"%.1f".format(f0)} Hz"
                )
            )
        }
    }
}

@Composable
private fun ThreePhaseMotorTool() {
    var pKwStr by remember { mutableStateOf("7.5") }
    var uLStr by remember { mutableStateOf("400") }
    var cosStr by remember { mutableStateOf("0.85") }
    var etaStr by remember { mutableStateOf("0.90") }

    val pVal = (pKwStr.replace(",", ".").toDoubleOrNull() ?: 0.0) * 1000.0
    val uL = uLStr.replace(",", ".").toDoubleOrNull() ?: 400.0
    val cosPhi = (cosStr.replace(",", ".").toDoubleOrNull() ?: 0.85).coerceIn(0.1, 1.0)
    val eta = (etaStr.replace(",", ".").toDoubleOrNull() ?: 0.90).coerceIn(0.1, 1.0)

    val pEl = pVal / eta
    val iL = if (uL > 0) pEl / (sqrt(3.0) * uL * cosPhi) else 0.0
    val sVA = sqrt(3.0) * uL * iL
    val iPhaseDelta = iL / sqrt(3.0)

    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Трифазен двигател (с к.п.д. η и cos φ)", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("P_вал [kW]", pKwStr, { pKwStr = it }, Modifier.weight(1f))
                NumField("U_л [V]", uLStr, { uLStr = it }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("cos φ", cosStr, { cosStr = it }, Modifier.weight(1f))
                NumField("к.п.д. η (0..1)", etaStr, { etaStr = it }, Modifier.weight(1f))
            }
            ResultBox(
                listOf(
                    "Електрическа мощност P_ел = P_вал / η = ${"%.2f".format(pEl / 1000)} kW",
                    "Линеен ток I_л = ${"%.2f".format(iL)} A",
                    "Фазен ток: Звезда = ${"%.2f".format(iL)} A  |  Триъгълник = ${"%.2f".format(iPhaseDelta)} A",
                    "Пълна мощност S = ${"%.2f".format(sVA / 1000)} kVA"
                )
            )
        }
    }
}

@Composable
private fun LedResistorTool() {
    var uSupply by remember { mutableStateOf("12") }
    var uLed by remember { mutableStateOf("2.0") }
    var iMa by remember { mutableStateOf("20") }

    val us = uSupply.replace(",", ".").toDoubleOrNull() ?: 12.0
    val ul = uLed.replace(",", ".").toDoubleOrNull() ?: 2.0
    val ima = iMa.replace(",", ".").toDoubleOrNull() ?: 20.0
    val iA = ima / 1000.0
    val rNeeded = if (iA > 0 && us > ul) (us - ul) / iA else 0.0
    val pR = if (iA > 0 && us > ul) (us - ul) * iA else 0.0

    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Токоограничаващ резистор за LED", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("U_захр [V]", uSupply, { uSupply = it }, Modifier.weight(1f))
                NumField("U_LED [V]", uLed, { uLed = it }, Modifier.weight(1f))
                NumField("I_LED [mA]", iMa, { iMa = it }, Modifier.weight(1f))
            }
            ResultBox(
                listOf(
                    "Необходим резистор R = (U − U_LED)/I = ${"%.1f".format(rNeeded)} Ω",
                    "Разсейвана мощност в R: P_R = ${"%.3f".format(pR)} W (${if (pR < 0.2) "достатъчен е 0,25 W" else "избери ≥ 0,5 W!"})",
                    "Ориентир U_LED: червен ~2,0 V · зелен ~2,2 V · син/бял ~3,2 V"
                )
            )
        }
    }
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun ResultBox(lines: List<String>) {
    Surface(color = NavyPrimary, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            lines.forEachIndexed { idx, line ->
                Text(
                    line,
                    color = if (idx == 0) GoldAccent else Color.White,
                    fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

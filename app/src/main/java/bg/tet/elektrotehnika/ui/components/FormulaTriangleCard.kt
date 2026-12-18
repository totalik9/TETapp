package bg.tet.elektrotehnika.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.data.FormulaTriangleSpec
import bg.tet.elektrotehnika.data.PythagoreanTriangleSpec
import bg.tet.elektrotehnika.data.TriangleVar
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyLight
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import bg.tet.elektrotehnika.ui.theme.TealSecondary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sqrt

private enum class TriSlot { TOP, BOTTOM_LEFT, BOTTOM_RIGHT }
private enum class PythSlot { HYP, ADJ, OPP }

private fun formatSmart(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "—"
    val a = abs(value)
    return when {
        a >= 1000.0 -> "%.0f".format(value)
        a >= 100.0 -> "%.1f".format(value)
        a >= 10.0 -> "%.2f".format(value)
        a >= 1.0 -> "%.2f".format(value)
        a >= 0.01 -> "%.3f".format(value)
        else -> "%.4f".format(value)
    }
}

private fun DrawScope.drawCenteredText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float,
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
 * Container shown inside every lesson that has formula triangles and/or Pythagorean AC triangles.
 * Lets the student switch cleanly between all triangles belonging to the lesson.
 */
@Composable
fun InteractiveFormulaTrianglesSection(
    triangles: List<FormulaTriangleSpec>,
    pythagoreanTriangles: List<PythagoreanTriangleSpec> = emptyList(),
    modifier: Modifier = Modifier
) {
    val totalCount = triangles.size + pythagoreanTriangles.size
    if (totalCount == 0) return

    var selectedIndex by remember(triangles, pythagoreanTriangles) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, totalCount - 1)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (totalCount == 1) "Интерактивен триъгълник на формулата"
                    else "Интерактивни триъгълници ($totalCount)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (totalCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                triangles.forEachIndexed { idx, t ->
                    FilterChip(
                        selected = safeIndex == idx,
                        onClick = { selectedIndex = idx },
                        label = {
                            Text(
                                "${t.top.symbol} – ${t.bottomLeft.symbol} – ${t.bottomRight.symbol}",
                                fontWeight = if (safeIndex == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
                pythagoreanTriangles.forEachIndexed { pIdx, p ->
                    val globalIdx = triangles.size + pIdx
                    FilterChip(
                        selected = safeIndex == globalIdx,
                        onClick = { selectedIndex = globalIdx },
                        label = {
                            Text(
                                "⊿ ${p.hyp.symbol}–${p.adj.symbol}–${p.opp.symbol}",
                                fontWeight = if (safeIndex == globalIdx) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }

        if (safeIndex < triangles.size) {
            FormulaTriangleCard(spec = triangles[safeIndex])
        } else {
            PythagoreanTriangleCard(spec = pythagoreanTriangles[safeIndex - triangles.size])
        }
    }
}

/**
 * Interactive 3-zone Formula Pyramid Triangle:
 * - Tap ANY of the 3 zones on the Canvas OR the quick-switch pills below to switch which quantity is solved.
 * - Active target zone highlights in gold/navy with "?" badge; active operator (÷ or ×) glows.
 * - Live sliders let students test real numbers and see the values inside the triangle update instantly!
 */
@Composable
fun FormulaTriangleCard(
    spec: FormulaTriangleSpec,
    modifier: Modifier = Modifier
) {
    // Pick initial solvable slot (prefer first non-constant slot, usually TOP)
    val initialSlot = remember(spec.id) {
        when {
            !spec.top.isConstant -> TriSlot.TOP
            !spec.bottomLeft.isConstant -> TriSlot.BOTTOM_LEFT
            else -> TriSlot.BOTTOM_RIGHT
        }
    }
    var targetSlot by remember(spec.id) { mutableIntStateOf(initialSlot.ordinal) }
    val activeSlot = TriSlot.entries[targetSlot]

    // Interactive numeric values for the 3 slots
    var topVal by remember(spec.id) { mutableDoubleStateOf(spec.top.defaultVal) }
    var blVal by remember(spec.id) { mutableDoubleStateOf(spec.bottomLeft.defaultVal) }
    var brVal by remember(spec.id) { mutableDoubleStateOf(spec.bottomRight.defaultVal) }

    // Keep computed value synchronized with the two known values
    fun effectiveTop(v: Double) = if (spec.squareTop) v * v else v
    fun effectiveBl(v: Double) = if (spec.squareBottomLeft) v * v else v

    val displayTop: Double
    val displayBl: Double
    val displayBr: Double
    when (activeSlot) {
        TriSlot.TOP -> {
            val blEff = effectiveBl(if (spec.bottomLeft.isConstant) spec.bottomLeft.defaultVal else blVal)
            val brEff = if (spec.bottomRight.isConstant) spec.bottomRight.defaultVal else brVal
            val prod = blEff * brEff
            displayTop = if (spec.squareTop) sqrt(max(0.0, prod)) else prod
            displayBl = if (spec.bottomLeft.isConstant) spec.bottomLeft.defaultVal else blVal
            displayBr = if (spec.bottomRight.isConstant) spec.bottomRight.defaultVal else brVal
        }
        TriSlot.BOTTOM_LEFT -> {
            val topEff = effectiveTop(if (spec.top.isConstant) spec.top.defaultVal else topVal)
            val brEff = (if (spec.bottomRight.isConstant) spec.bottomRight.defaultVal else brVal).coerceAtLeast(1e-6)
            val quot = topEff / brEff
            displayTop = if (spec.top.isConstant) spec.top.defaultVal else topVal
            displayBl = if (spec.squareBottomLeft) sqrt(max(0.0, quot)) else quot
            displayBr = if (spec.bottomRight.isConstant) spec.bottomRight.defaultVal else brVal
        }
        TriSlot.BOTTOM_RIGHT -> {
            val topEff = effectiveTop(if (spec.top.isConstant) spec.top.defaultVal else topVal)
            val blEff = effectiveBl(if (spec.bottomLeft.isConstant) spec.bottomLeft.defaultVal else blVal).coerceAtLeast(1e-6)
            displayTop = if (spec.top.isConstant) spec.top.defaultVal else topVal
            displayBl = if (spec.bottomLeft.isConstant) spec.bottomLeft.defaultVal else blVal
            displayBr = topEff / blEff
        }
    }

    fun isSolvable(slot: TriSlot): Boolean = when (slot) {
        TriSlot.TOP -> !spec.top.isConstant
        TriSlot.BOTTOM_LEFT -> !spec.bottomLeft.isConstant
        TriSlot.BOTTOM_RIGHT -> !spec.bottomRight.isConstant
    }

    fun selectSlot(newSlot: TriSlot) {
        if (!isSolvable(newSlot)) return
        // Carry over the coherent values so switching never produces jarring jumps
        topVal = displayTop.coerceIn(spec.top.minVal, spec.top.maxVal)
        blVal = displayBl.coerceIn(spec.bottomLeft.minVal, spec.bottomLeft.maxVal)
        brVal = displayBr.coerceIn(spec.bottomRight.minVal, spec.bottomRight.maxVal)
        targetSlot = newSlot.ordinal
    }

    fun cycleSlot() {
        val order = listOf(TriSlot.TOP, TriSlot.BOTTOM_LEFT, TriSlot.BOTTOM_RIGHT)
        val start = order.indexOf(activeSlot)
        for (offset in 1..3) {
            val candidate = order[(start + offset) % 3]
            if (isSolvable(candidate)) {
                selectSlot(candidate)
                return
            }
        }
    }

    val topFill by animateColorAsState(
        targetValue = if (activeSlot == TriSlot.TOP) NavyPrimary else Color(0xFFDBEAFE),
        animationSpec = tween(220),
        label = "topFill"
    )
    val blFill by animateColorAsState(
        targetValue = if (activeSlot == TriSlot.BOTTOM_LEFT) NavyPrimary else Color(0xFFDCFCE7),
        animationSpec = tween(220),
        label = "blFill"
    )
    val brFill by animateColorAsState(
        targetValue = if (activeSlot == TriSlot.BOTTOM_RIGHT) NavyPrimary else Color(0xFFFFEDD5),
        animationSpec = tween(220),
        label = "brFill"
    )

    val activeFormula = when (activeSlot) {
        TriSlot.TOP -> spec.formulaTop
        TriSlot.BOTTOM_LEFT -> spec.formulaBottomLeft
        TriSlot.BOTTOM_RIGHT -> spec.formulaBottomRight
    }
    val activeUnits = when (activeSlot) {
        TriSlot.TOP -> spec.unitCheckTop
        TriSlot.BOTTOM_LEFT -> spec.unitCheckBottomLeft
        TriSlot.BOTTOM_RIGHT -> spec.unitCheckBottomRight
    }
    val activeExplain = when (activeSlot) {
        TriSlot.TOP -> spec.explainTop
        TriSlot.BOTTOM_LEFT -> spec.explainBottomLeft
        TriSlot.BOTTOM_RIGHT -> spec.explainBottomRight
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        spec.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        spec.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { cycleSlot() }) {
                    Icon(Icons.Default.Autorenew, contentDescription = "Превключи", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Смени", fontWeight = FontWeight.Bold)
                }
            }

            // Interactive Canvas Triangle with direct tap hit-testing
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(225.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .pointerInput(spec.id, displayTop, displayBl, displayBr) {
                        detectTapGestures { offset ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val apexY = h * 0.08f
                            val baseY = h * 0.92f
                            val splitY = apexY + (baseY - apexY) * 0.50f
                            val cx = w / 2f
                            val halfBase = (w * 0.44f).coerceAtMost((baseY - apexY) * 0.72f)

                            // Check if point is near/inside triangle vertical bounds
                            if (offset.y in (apexY - 12f)..(baseY + 12f)) {
                                val t = ((offset.y - apexY) / (baseY - apexY)).coerceIn(0f, 1f)
                                val maxDx = halfBase * t + 28f
                                if (abs(offset.x - cx) <= maxDx) {
                                    when {
                                        offset.y < splitY -> selectSlot(TriSlot.TOP)
                                        offset.x < cx -> selectSlot(TriSlot.BOTTOM_LEFT)
                                        else -> selectSlot(TriSlot.BOTTOM_RIGHT)
                                    }
                                }
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val apexY = h * 0.08f
                val baseY = h * 0.92f
                val triH = baseY - apexY
                val halfBase = (w * 0.44f).coerceAtMost(triH * 0.78f)
                val splitFrac = 0.50f
                val splitY = apexY + triH * splitFrac
                val splitHalfW = halfBase * splitFrac

                val apex = Offset(cx, apexY)
                val midL = Offset(cx - splitHalfW, splitY)
                val midR = Offset(cx + splitHalfW, splitY)
                val midC = Offset(cx, splitY)
                val botL = Offset(cx - halfBase, baseY)
                val botR = Offset(cx + halfBase, baseY)
                val botC = Offset(cx, baseY)

                // Paths for the 3 regions
                val topPath = Path().apply {
                    moveTo(apex.x, apex.y)
                    lineTo(midR.x, midR.y)
                    lineTo(midL.x, midL.y)
                    close()
                }
                val blPath = Path().apply {
                    moveTo(midL.x, midL.y)
                    lineTo(midC.x, midC.y)
                    lineTo(botC.x, botC.y)
                    lineTo(botL.x, botL.y)
                    close()
                }
                val brPath = Path().apply {
                    moveTo(midC.x, midC.y)
                    lineTo(midR.x, midR.y)
                    lineTo(botR.x, botR.y)
                    lineTo(botC.x, botC.y)
                    close()
                }

                // Fill 3 regions
                drawPath(topPath, topFill)
                drawPath(blPath, blFill)
                drawPath(brPath, brFill)

                // Outer border & dividers
                val outerPath = Path().apply {
                    moveTo(apex.x, apex.y)
                    lineTo(botR.x, botR.y)
                    lineTo(botL.x, botL.y)
                    close()
                }
                val isDivision = activeSlot != TriSlot.TOP
                val horizColor = if (isDivision) RedAlert else Color(0xFF334155)
                val vertColor = if (!isDivision) GreenSuccess else Color(0xFF334155)

                drawPath(
                    outerPath,
                    color = NavyPrimary,
                    style = Stroke(width = 6f, join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
                drawLine(horizColor, midL, midR, strokeWidth = if (isDivision) 8f else 5f)
                drawLine(vertColor, midC, botC, strokeWidth = if (!isDivision) 8f else 5f)

                // Highlight border on selected target region
                val targetPath = when (activeSlot) {
                    TriSlot.TOP -> topPath
                    TriSlot.BOTTOM_LEFT -> blPath
                    TriSlot.BOTTOM_RIGHT -> brPath
                }
                drawPath(targetPath, GoldAccent, style = Stroke(width = 7f, join = StrokeJoin.Round))

                // Operator badges (÷ on horizontal line, × on vertical line)
                val divBadgeX = cx + splitHalfW * 0.62f
                drawCircle(
                    color = if (isDivision) RedAlert else Color(0xFF94A3B8),
                    radius = 18f,
                    center = Offset(divBadgeX, splitY)
                )
                drawCenteredText("÷", divBadgeX, splitY + 9f, Color.White, 28f, bold = true)

                val mulBadgeY = (splitY + baseY) * 0.52f
                drawCircle(
                    color = if (!isDivision) GreenSuccess else Color(0xFF94A3B8),
                    radius = 18f,
                    center = Offset(cx, mulBadgeY)
                )
                drawCenteredText("×", cx, mulBadgeY + 9f, Color.White, 28f, bold = true)

                // Text inside TOP zone
                val topIsTarget = activeSlot == TriSlot.TOP
                val topSymColor = if (topIsTarget) GoldAccent else NavyPrimary
                val topValColor = if (topIsTarget) Color.White else Color(0xFF1E3A8A)
                val topCy = apexY + triH * 0.32f
                if (topIsTarget) {
                    drawCenteredText("ТЪРСИМ", cx, topCy - 32f, GoldAccent, 16f, bold = true)
                }
                drawCenteredText(spec.top.symbol, cx, topCy + 7f, topSymColor, 36f, bold = true)
                val topReadout = "${formatSmart(displayTop)} ${spec.top.unit}".trim()
                drawCenteredText(topReadout, cx, topCy + 35f, topValColor, 21f, bold = topIsTarget)

                // Text inside BOTTOM-LEFT zone
                val blIsTarget = activeSlot == TriSlot.BOTTOM_LEFT
                val blSymColor = if (blIsTarget) GoldAccent else Color(0xFF14532D)
                val blValColor = if (blIsTarget) Color.White else Color(0xFF166534)
                val blCx = cx - halfBase * 0.43f
                val botCy = splitY + (baseY - splitY) * 0.46f
                if (blIsTarget) {
                    drawCenteredText("ТЪРСИМ", blCx, botCy - 26f, GoldAccent, 17f, bold = true)
                }
                drawCenteredText(spec.bottomLeft.symbol, blCx, botCy + 5f, blSymColor, 36f, bold = true)
                val blReadout = "${formatSmart(displayBl)} ${spec.bottomLeft.unit}".trim()
                drawCenteredText(blReadout, blCx, botCy + 32f, blValColor, 21f, bold = blIsTarget)

                // Text inside BOTTOM-RIGHT zone
                val brIsTarget = activeSlot == TriSlot.BOTTOM_RIGHT
                val brSymColor = if (brIsTarget) GoldAccent else Color(0xFF9A3412)
                val brValColor = if (brIsTarget) Color.White else Color(0xFFC2410C)
                val brCx = cx + halfBase * 0.43f
                if (brIsTarget) {
                    drawCenteredText("ТЪРСИМ", brCx, botCy - 26f, GoldAccent, 17f, bold = true)
                }
                drawCenteredText(spec.bottomRight.symbol, brCx, botCy + 5f, brSymColor, 36f, bold = true)
                val brReadout = "${formatSmart(displayBr)} ${spec.bottomRight.unit}".trim()
                drawCenteredText(brReadout, brCx, botCy + 32f, brValColor, 21f, bold = brIsTarget)
            }

            // Quick-switch variable pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Закрий:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(
                    TriSlot.TOP to spec.top,
                    TriSlot.BOTTOM_LEFT to spec.bottomLeft,
                    TriSlot.BOTTOM_RIGHT to spec.bottomRight
                ).forEach { (slot, v) ->
                    val isSelected = activeSlot == slot
                    FilterChip(
                        selected = isSelected,
                        enabled = !v.isConstant,
                        onClick = { selectSlot(slot) },
                        label = {
                            Text(
                                v.symbol,
                                fontWeight = FontWeight.ExtraBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = GoldAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Live Derived Formula Banner (animates smoothly on switch!)
            Surface(
                color = NavyPrimary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(targetState = activeSlot, label = "formulaSwitch") { slot ->
                    val resultStr = when (slot) {
                        TriSlot.TOP -> "${spec.top.symbol} = ${formatSmart(displayTop)} ${spec.top.unit}".trim()
                        TriSlot.BOTTOM_LEFT -> "${spec.bottomLeft.symbol} = ${formatSmart(displayBl)} ${spec.bottomLeft.unit}".trim()
                        TriSlot.BOTTOM_RIGHT -> "${spec.bottomRight.symbol} = ${formatSmart(displayBr)} ${spec.bottomRight.unit}".trim()
                    }
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                activeFormula,
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Surface(color = Color(0x33FFFFFF), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    resultStr,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            "Единици: $activeUnits",
                            color = Color(0xFF93C5FD),
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            activeExplain,
                            color = Color(0xFFE2E8F0),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Interactive Sliders for the two KNOWN (non-constant) variables
            val knownSliders = buildList<Triple<TriangleVar, Double, (Double) -> Unit>> {
                if (activeSlot != TriSlot.TOP && !spec.top.isConstant) {
                    add(Triple(spec.top, topVal) { topVal = it })
                }
                if (activeSlot != TriSlot.BOTTOM_LEFT && !spec.bottomLeft.isConstant) {
                    add(Triple(spec.bottomLeft, blVal) { blVal = it })
                }
                if (activeSlot != TriSlot.BOTTOM_RIGHT && !spec.bottomRight.isConstant) {
                    add(Triple(spec.bottomRight, brVal) { brVal = it })
                }
            }

            if (knownSliders.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Изпробвай със стойности (плъзни, за да видиш промяната):",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    knownSliders.forEachIndexed { idx, (tVar, currentVal, onUpdate) ->
                        val sliderColor = if (idx == 0) TealSecondary else OrangeWarm
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${tVar.symbol} (${tVar.name})",
                                style = MaterialTheme.typography.labelLarge,
                                color = sliderColor
                            )
                            Text(
                                "${formatSmart(currentVal)} ${tVar.unit}".trim(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Slider(
                            value = currentVal.toFloat().coerceIn(tVar.minVal.toFloat(), tVar.maxVal.toFloat()),
                            onValueChange = { onUpdate(it.toDouble()) },
                            valueRange = tVar.minVal.toFloat()..tVar.maxVal.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = sliderColor,
                                activeTrackColor = sliderColor
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Pythagorean Right-Angle Triangle for AC Impedance (Z-R-X) and AC Power (S-P-Q).
 * Tap any of the 3 sides or buttons to switch between:
 *  - Hypotenuse = √(Adj² + Opp²)
 *  - Adjacent   = √(Hyp² − Opp²)
 *  - Opposite   = √(Hyp² − Adj²)
 * The drawn right triangle proportions and phase angle φ update live!
 */
@Composable
fun PythagoreanTriangleCard(
    spec: PythagoreanTriangleSpec,
    modifier: Modifier = Modifier
) {
    var targetIdx by remember(spec.id) { mutableIntStateOf(PythSlot.HYP.ordinal) }
    val activeSlot = PythSlot.entries[targetIdx]

    var hypVal by remember(spec.id) { mutableDoubleStateOf(spec.hyp.defaultVal) }
    var adjVal by remember(spec.id) { mutableDoubleStateOf(spec.adj.defaultVal) }
    var oppVal by remember(spec.id) { mutableDoubleStateOf(spec.opp.defaultVal) }

    val displayHyp: Double
    val displayAdj: Double
    val displayOpp: Double

    when (activeSlot) {
        PythSlot.HYP -> {
            displayAdj = adjVal
            displayOpp = oppVal
            displayHyp = hypot(displayAdj, displayOpp)
        }
        PythSlot.ADJ -> {
            val safeOpp = oppVal.coerceAtMost((hypVal * 0.96).coerceAtLeast(spec.opp.minVal))
            val safeHyp = max(hypVal, safeOpp * 1.04)
            displayHyp = safeHyp
            displayOpp = safeOpp
            displayAdj = sqrt(max(0.0, safeHyp * safeHyp - safeOpp * safeOpp))
        }
        PythSlot.OPP -> {
            val safeAdj = adjVal.coerceAtMost((hypVal * 0.96).coerceAtLeast(spec.adj.minVal))
            val safeHyp = max(hypVal, safeAdj * 1.04)
            displayHyp = safeHyp
            displayAdj = safeAdj
            displayOpp = sqrt(max(0.0, safeHyp * safeHyp - safeAdj * safeAdj))
        }
    }

    val cosPhi = if (displayHyp > 1e-6) (displayAdj / displayHyp).coerceIn(0.0, 1.0) else 1.0
    val phiDeg = Math.toDegrees(atan2(displayOpp, displayAdj))

    fun selectPyth(slot: PythSlot) {
        hypVal = displayHyp.coerceIn(spec.hyp.minVal, spec.hyp.maxVal)
        adjVal = displayAdj.coerceIn(spec.adj.minVal, spec.adj.maxVal)
        oppVal = displayOpp.coerceIn(spec.opp.minVal, spec.opp.maxVal)
        targetIdx = slot.ordinal
    }

    val formulaStr = when (activeSlot) {
        PythSlot.HYP -> "${spec.hyp.symbol} = √(${spec.adj.symbol}² + ${spec.opp.symbol}²)"
        PythSlot.ADJ -> "${spec.adj.symbol} = √(${spec.hyp.symbol}² − ${spec.opp.symbol}²)"
        PythSlot.OPP -> "${spec.opp.symbol} = √(${spec.hyp.symbol}² − ${spec.adj.symbol}²)"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                spec.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                spec.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Live Right-Angle Triangle Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .pointerInput(spec.id, displayHyp, displayAdj, displayOpp) {
                        detectTapGestures { offset ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            when {
                                offset.y > h * 0.72f -> selectPyth(PythSlot.ADJ)
                                offset.x > w * 0.66f -> selectPyth(PythSlot.OPP)
                                else -> selectPyth(PythSlot.HYP)
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                val maxW = w * 0.58f
                val maxH = h * 0.66f

                val ratioA = (displayAdj / max(displayHyp, 1e-6)).toFloat().coerceIn(0.28f, 0.94f)
                val ratioO = (displayOpp / max(displayHyp, 1e-6)).toFloat().coerceIn(0.28f, 0.94f)
                val scale = minOf(maxW / ratioA, maxH / ratioO)
                val drawW = ratioA * scale
                val drawH = ratioO * scale

                val x0 = (w - drawW) * 0.44f
                val y0 = h * 0.80f
                val pA = Offset(x0, y0)              // left vertex (angle φ)
                val pB = Offset(x0 + drawW, y0)      // right-angle vertex
                val pC = Offset(x0 + drawW, y0 - drawH) // top-right vertex

                // Soft fill
                val triFill = Path().apply {
                    moveTo(pA.x, pA.y)
                    lineTo(pB.x, pB.y)
                    lineTo(pC.x, pC.y)
                    close()
                }
                drawPath(triFill, Color(0xFFEFF6FF))

                // 90° right-angle marker at pB
                val sq = 22f
                drawLine(Color(0xFF64748B), Offset(pB.x - sq, pB.y), Offset(pB.x - sq, pB.y - sq), 3f)
                drawLine(Color(0xFF64748B), Offset(pB.x - sq, pB.y - sq), Offset(pB.x, pB.y - sq), 3f)

                // Angle arc φ at pA
                val arcR = 46f.coerceAtMost(drawW * 0.4f)
                drawArc(
                    color = OrangeWarm,
                    startAngle = -phiDeg.toFloat(),
                    sweepAngle = phiDeg.toFloat(),
                    useCenter = false,
                    topLeft = Offset(pA.x - arcR, pA.y - arcR),
                    size = Size(arcR * 2f, arcR * 2f),
                    style = Stroke(4f)
                )
                drawCenteredText("φ=${"%.0f".format(phiDeg)}°", pA.x + arcR + 34f, pA.y - 10f, OrangeWarm, 21f)

                // Draw the 3 sides with active side glowing gold/navy
                val hypCol = if (activeSlot == PythSlot.HYP) GoldAccent else NavyPrimary
                val adjCol = if (activeSlot == PythSlot.ADJ) GoldAccent else GreenSuccess
                val oppCol = if (activeSlot == PythSlot.OPP) GoldAccent else RedAlert

                drawLine(hypCol, pA, pC, strokeWidth = if (activeSlot == PythSlot.HYP) 11f else 6f, cap = StrokeCap.Round)
                drawLine(adjCol, pA, pB, strokeWidth = if (activeSlot == PythSlot.ADJ) 11f else 6f, cap = StrokeCap.Round)
                drawLine(oppCol, pB, pC, strokeWidth = if (activeSlot == PythSlot.OPP) 11f else 6f, cap = StrokeCap.Round)

                // Side labels
                val hypMid = Offset((pA.x + pC.x) / 2f - 46f, (pA.y + pC.y) / 2f - 10f)
                drawCenteredText(
                    "${spec.hyp.symbol} = ${formatSmart(displayHyp)} ${spec.hyp.unit}",
                    hypMid.x.coerceAtLeast(88f),
                    hypMid.y.coerceAtLeast(28f),
                    if (activeSlot == PythSlot.HYP) NavyPrimary else NavyLight,
                    24f
                )

                val adjMid = Offset((pA.x + pB.x) / 2f, pA.y + 30f)
                drawCenteredText(
                    "${spec.adj.symbol} = ${formatSmart(displayAdj)} ${spec.adj.unit}",
                    adjMid.x,
                    adjMid.y,
                    if (activeSlot == PythSlot.ADJ) NavyPrimary else Color(0xFF15803D),
                    24f
                )

                val oppMid = Offset((pB.x + 76f).coerceAtMost(w - 72f), (pB.y + pC.y) / 2f + 6f)
                drawCenteredText(
                    "${spec.opp.symbol} = ${formatSmart(displayOpp)} ${spec.opp.unit}",
                    oppMid.x,
                    oppMid.y,
                    if (activeSlot == PythSlot.OPP) NavyPrimary else RedAlert,
                    24f
                )
            }

            // Side selector chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Търси:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                listOf(
                    PythSlot.HYP to spec.hyp.symbol,
                    PythSlot.ADJ to spec.adj.symbol,
                    PythSlot.OPP to spec.opp.symbol
                ).forEach { (slot, sym) ->
                    FilterChip(
                        selected = activeSlot == slot,
                        onClick = { selectPyth(slot) },
                        label = { Text(sym, fontWeight = FontWeight.ExtraBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = GoldAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Derived formula + cos φ readout
            Surface(color = NavyPrimary, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        formulaStr,
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "${spec.cosFormula} = ${"%.3f".format(cosPhi)}   |   φ = ${"%.1f".format(phiDeg)}°   |   ${spec.tanFormula} = ${"%.2f".format(if (displayAdj > 1e-6) displayOpp / displayAdj else 0.0)}",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Sliders for the 2 known sides
            if (activeSlot != PythSlot.HYP) {
                val minHyp = max(spec.hyp.minVal, (if (activeSlot == PythSlot.ADJ) oppVal else adjVal) * 1.05)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${spec.hyp.symbol} (${spec.hyp.name})", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                    Text("${formatSmart(displayHyp)} ${spec.hyp.unit}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = displayHyp.toFloat().coerceIn(minHyp.toFloat(), spec.hyp.maxVal.toFloat()),
                    onValueChange = { hypVal = it.toDouble() },
                    valueRange = minHyp.toFloat()..spec.hyp.maxVal.toFloat()
                )
            }
            if (activeSlot != PythSlot.ADJ) {
                val maxAdj = if (activeSlot == PythSlot.OPP) (hypVal * 0.95).coerceAtLeast(spec.adj.minVal + 1.0) else spec.adj.maxVal
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${spec.adj.symbol} (${spec.adj.name})", style = MaterialTheme.typography.labelLarge, color = GreenSuccess)
                    Text("${formatSmart(displayAdj)} ${spec.adj.unit}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = displayAdj.toFloat().coerceIn(spec.adj.minVal.toFloat(), maxAdj.toFloat()),
                    onValueChange = { adjVal = it.toDouble() },
                    valueRange = spec.adj.minVal.toFloat()..maxAdj.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = GreenSuccess, activeTrackColor = GreenSuccess)
                )
            }
            if (activeSlot != PythSlot.OPP) {
                val maxOpp = if (activeSlot == PythSlot.ADJ) (hypVal * 0.95).coerceAtLeast(spec.opp.minVal + 1.0) else spec.opp.maxVal
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${spec.opp.symbol} (${spec.opp.name})", style = MaterialTheme.typography.labelLarge, color = RedAlert)
                    Text("${formatSmart(displayOpp)} ${spec.opp.unit}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = displayOpp.toFloat().coerceIn(spec.opp.minVal.toFloat(), maxOpp.toFloat()),
                    onValueChange = { oppVal = it.toDouble() },
                    valueRange = spec.opp.minVal.toFloat()..maxOpp.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = RedAlert, activeTrackColor = RedAlert)
                )
            }
        }
    }
}

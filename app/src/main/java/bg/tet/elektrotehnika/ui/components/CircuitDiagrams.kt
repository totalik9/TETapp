package bg.tet.elektrotehnika.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.ui.theme.NavyPrimary

private data class IecSymbolItem(
    val id: String,
    val code: String,
    val name: String,
    val description: String
)

private val iecSymbols = listOf(
    IecSymbolItem("R", "R", "Резистор", "Ограничава тока и преобразува ел. енергия в топлина (P = I²·R). По IEC е правоъгълник."),
    IecSymbolItem("C", "C", "Кондензатор", "Натрупва заряд и енергия в електрично поле (W = C·U²/2). Спира DC, пропуска AC."),
    IecSymbolItem("L", "L", "Бобина", "Натрупва енергия в магнитно поле (W = L·I²/2). Съпротивлява се на промени в тока."),
    IecSymbolItem("DC", "E", "Източник DC", "Източник на постоянно е.д.н. (батерия, акумулатор). Дългата черта е (+), късата дебела е (−)."),
    IecSymbolItem("AC", "~", "Източник AC", "Източник на променливо синусоидално напрежение (230 V / 50 Hz в България)."),
    IecSymbolItem("VD", "VD", "Диод (p–n)", "Пропуска ток само по посока на триъгълника (от анода към катода — чертата)."),
    IecSymbolItem("A", "A", "Амперметър", "Измерва тока I. Свързва се ВИНАГИ ПОСЛЕДОВАТЕЛНО в клона (има почти нулево съпротивление)."),
    IecSymbolItem("V", "V", "Волтметър", "Измерва напрежението U. Свързва се ВИНАГИ ПАРАЛЕЛНО на елемента (много голямо R)."),
    IecSymbolItem("SW", "S", "Ключ", "Прекъсва или затваря електрическата верига механично."),
    IecSymbolItem("LAMP", "HL", "Лампа", "Осветителен или сигнален товар във веригата (кръг с кръст ×)."),
    IecSymbolItem("FUSE", "F", "Предпазител", "Защитава веригата и кабелите — стопява се и прекъсва тока при късо съединение или претоварване."),
    IecSymbolItem("PE", "PE", "Заземяване", "Защитен проводник (жълто-зелен) към земята — отвежда опасния ток при пробив на изолация.")
)

@Composable
fun IecSymbolsGallery(modifier: Modifier = Modifier) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    val selected = iecSymbols[selectedIdx]

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Интерактивна галерия: Схемни символи по IEC 60617",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Докосни който и да е символ, за да видиш ролята и начина му на свързване:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 4 rows x 3 columns
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val item = iecSymbols[idx]
                        val isSel = idx == selectedIdx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedIdx = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Canvas(modifier = Modifier.size(width = 76.dp, height = 38.dp)) {
                                    drawIecSymbol(item.id)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    item.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFF0F172A),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Detail box for tapped symbol
            Surface(
                color = NavyPrimary,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "${selected.name} (${selected.code})",
                        color = Color(0xFFFACC15),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        selected.description,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawIecSymbol(id: String) {
    val w = size.width
    val h = size.height
    val cy = h / 2f
    val cx = w / 2f
    val dark = Color(0xFF0F172A)
    val blue = Color(0xFF2563EB)
    val red = Color(0xFFDC2626)
    val green = Color(0xFF16A34A)
    val sw = 4f

    when (id) {
        "R" -> {
            drawLine(dark, Offset(4f, cy), Offset(w * 0.24f, cy), sw)
            drawLine(dark, Offset(w * 0.76f, cy), Offset(w - 4f, cy), sw)
            drawRect(Color(0xFFFEF3C7), Offset(w * 0.24f, cy - 11f), Size(w * 0.52f, 22f))
            drawRect(dark, Offset(w * 0.24f, cy - 11f), Size(w * 0.52f, 22f), style = Stroke(sw))
        }
        "C" -> {
            drawLine(dark, Offset(4f, cy), Offset(cx - 7f, cy), sw)
            drawLine(dark, Offset(cx + 7f, cy), Offset(w - 4f, cy), sw)
            drawLine(blue, Offset(cx - 7f, 6f), Offset(cx - 7f, h - 6f), sw + 1f)
            drawLine(blue, Offset(cx + 7f, 6f), Offset(cx + 7f, h - 6f), sw + 1f)
        }
        "L" -> {
            drawLine(dark, Offset(4f, cy), Offset(w * 0.2f, cy), sw)
            drawLine(dark, Offset(w * 0.8f, cy), Offset(w - 4f, cy), sw)
            val arcW = (w * 0.6f) / 3f
            for (k in 0 until 3) {
                drawArc(
                    color = Color(0xFFB45309),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.2f + k * arcW, cy - arcW * 0.55f),
                    size = Size(arcW, arcW * 1.1f),
                    style = Stroke(sw)
                )
            }
        }
        "DC" -> {
            drawLine(dark, Offset(4f, cy), Offset(cx - 7f, cy), sw)
            drawLine(dark, Offset(cx + 7f, cy), Offset(w - 4f, cy), sw)
            drawLine(red, Offset(cx - 7f, 5f), Offset(cx - 7f, h - 5f), sw)
            drawLine(blue, Offset(cx + 7f, 12f), Offset(cx + 7f, h - 12f), sw + 3f)
        }
        "AC" -> {
            val r = h * 0.40f
            drawLine(dark, Offset(4f, cy), Offset(cx - r, cy), sw)
            drawLine(dark, Offset(cx + r, cy), Offset(w - 4f, cy), sw)
            drawCircle(Color(0xFFEFF6FF), r, Offset(cx, cy))
            drawCircle(blue, r, Offset(cx, cy), style = Stroke(sw))
            val p = Path().apply {
                moveTo(cx - r * 0.55f, cy)
                cubicTo(cx - r * 0.25f, cy - r * 0.65f, cx + r * 0.25f, cy + r * 0.65f, cx + r * 0.55f, cy)
            }
            drawPath(p, blue, style = Stroke(3.5f))
        }
        "VD" -> {
            drawLine(dark, Offset(4f, cy), Offset(w - 4f, cy), sw)
            val tri = Path().apply {
                moveTo(cx - 12f, 8f)
                lineTo(cx + 12f, cy)
                lineTo(cx - 12f, h - 8f)
                close()
            }
            drawPath(tri, Color(0xFFDBEAFE))
            drawPath(tri, dark, style = Stroke(sw))
            drawLine(red, Offset(cx + 12f, 7f), Offset(cx + 12f, h - 7f), sw + 1f)
        }
        "A", "V" -> {
            val r = h * 0.41f
            val col = if (id == "A") red else blue
            drawLine(dark, Offset(4f, cy), Offset(cx - r, cy), sw)
            drawLine(dark, Offset(cx + r, cy), Offset(w - 4f, cy), sw)
            drawCircle(Color.White, r, Offset(cx, cy))
            drawCircle(col, r, Offset(cx, cy), style = Stroke(sw))
            drawCanvasText(id, cx, cy + 7f, col, 22f, bold = true)
        }
        "SW" -> {
            drawLine(dark, Offset(4f, cy), Offset(w * 0.30f, cy), sw)
            drawLine(dark, Offset(w * 0.70f, cy), Offset(w - 4f, cy), sw)
            drawLine(red, Offset(w * 0.30f, cy), Offset(w * 0.68f, cy - 14f), sw)
            drawCircle(dark, 4f, Offset(w * 0.30f, cy))
            drawCircle(dark, 4f, Offset(w * 0.70f, cy))
        }
        "LAMP" -> {
            val r = h * 0.40f
            drawLine(dark, Offset(4f, cy), Offset(cx - r, cy), sw)
            drawLine(dark, Offset(cx + r, cy), Offset(w - 4f, cy), sw)
            drawCircle(Color(0xFFFEF9C3), r, Offset(cx, cy))
            drawCircle(dark, r, Offset(cx, cy), style = Stroke(sw))
            val d = r * 0.68f
            drawLine(dark, Offset(cx - d, cy - d), Offset(cx + d, cy + d), 3f)
            drawLine(dark, Offset(cx + d, cy - d), Offset(cx - d, cy + d), 3f)
        }
        "FUSE" -> {
            drawLine(dark, Offset(4f, cy), Offset(w - 4f, cy), sw)
            drawRect(Color(0xFFFEE2E2), Offset(w * 0.25f, cy - 10f), Size(w * 0.50f, 20f))
            drawRect(red, Offset(w * 0.25f, cy - 10f), Size(w * 0.50f, 20f), style = Stroke(sw))
            drawLine(red, Offset(w * 0.25f, cy), Offset(w * 0.75f, cy), 3.5f)
        }
        "PE" -> {
            drawLine(green, Offset(cx, 5f), Offset(cx, cy + 4f), sw)
            drawLine(green, Offset(cx - 18f, cy + 4f), Offset(cx + 18f, cy + 4f), sw)
            drawLine(green, Offset(cx - 12f, cy + 10f), Offset(cx + 12f, cy + 10f), sw)
            drawLine(green, Offset(cx - 6f, cy + 16f), Offset(cx + 6f, cy + 16f), sw)
        }
    }
}

private fun DrawScope.drawCanvasText(text: String, x: Float, y: Float, color: Color, textSizePx: Float, bold: Boolean = false) {
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        this.color = android.graphics.Color.argb(
            (color.alpha * 255).toInt(),
            (color.red * 255).toInt(),
            (color.green * 255).toInt(),
            (color.blue * 255).toInt()
        )
        textSize = textSizePx
        textAlign = android.graphics.Paint.Align.CENTER
        typeface = if (bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}

@Composable
fun ProblemSchematicDiagram(
    problemCode: String,
    modifier: Modifier = Modifier
) {
    val supported = setOf("1.13", "2.13", "2.14", "2.17", "2.18", "6.14")
    if (problemCode !in supported) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp)
            .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (problemCode == "2.17" || problemCode == "2.18") 155.dp else 135.dp)
        ) {
            when (problemCode) {
                "1.13" -> drawProblem113Capacitors()
                "2.13" -> drawMixedResistorProblem("R1 = 2 Ω", "R2 = 4 Ω", "R3 = 12 Ω", "U = 10 V")
                "2.14" -> drawMixedResistorProblem("R1 = 6 Ω", "R2 = 12 Ω", "R3 = 4 Ω", "U = 18 V")
                "2.17" -> drawKirchhoffProblem("18 V", "2 Ω", "R2 = 2 Ω", "12 V", "2 Ω")
                "2.18" -> drawKirchhoffProblem("12 V", "2 Ω", "R2 = 4 Ω", "6 V", "2 Ω")
                "6.14" -> drawOscilloscope614()
            }
        }
    }
}

private fun DrawScope.drawProblem113Capacitors() {
    val w = size.width
    val h = size.height
    val cy = h * 0.52f
    val dark = Color(0xFF0F172A)
    val blue = Color(0xFF2563EB)
    val sw = 4.5f

    // Input lead -> C1 -> split node
    drawLine(dark, Offset(w * 0.06f, cy), Offset(w * 0.24f, cy), sw)
    // C1 plates
    drawLine(blue, Offset(w * 0.24f, cy - 22f), Offset(w * 0.24f, cy + 22f), sw + 1.5f)
    drawLine(blue, Offset(w * 0.28f, cy - 22f), Offset(w * 0.28f, cy + 22f), sw + 1.5f)
    drawCanvasText("C1 = 6 μF", w * 0.26f, cy - 32f, NavyPrimary, 26f, bold = true)

    drawLine(dark, Offset(w * 0.28f, cy), Offset(w * 0.44f, cy), sw)
    drawCircle(dark, 6f, Offset(w * 0.44f, cy))

    // Parallel branches top (C2) and bottom (C3)
    val yTop = h * 0.24f
    val yBot = h * 0.80f
    drawLine(dark, Offset(w * 0.44f, yTop), Offset(w * 0.44f, yBot), sw)
    drawLine(dark, Offset(w * 0.84f, yTop), Offset(w * 0.84f, yBot), sw)
    drawCircle(dark, 6f, Offset(w * 0.84f, cy))
    drawLine(dark, Offset(w * 0.84f, cy), Offset(w * 0.94f, cy), sw)

    // C2 top
    drawLine(dark, Offset(w * 0.44f, yTop), Offset(w * 0.62f, yTop), sw)
    drawLine(blue, Offset(w * 0.62f, yTop - 18f), Offset(w * 0.62f, yTop + 18f), sw + 1.5f)
    drawLine(blue, Offset(w * 0.66f, yTop - 18f), Offset(w * 0.66f, yTop + 18f), sw + 1.5f)
    drawLine(dark, Offset(w * 0.66f, yTop), Offset(w * 0.84f, yTop), sw)
    drawCanvasText("C2 = 3 μF", w * 0.64f, yTop - 24f, NavyPrimary, 26f, bold = true)

    // C3 bottom
    drawLine(dark, Offset(w * 0.44f, yBot), Offset(w * 0.62f, yBot), sw)
    drawLine(blue, Offset(w * 0.62f, yBot - 18f), Offset(w * 0.62f, yBot + 18f), sw + 1.5f)
    drawLine(blue, Offset(w * 0.66f, yBot - 18f), Offset(w * 0.66f, yBot + 18f), sw + 1.5f)
    drawLine(dark, Offset(w * 0.66f, yBot), Offset(w * 0.84f, yBot), sw)
    drawCanvasText("C3 = 3 μF", w * 0.64f, yBot + 42f, NavyPrimary, 26f, bold = true)
}

private fun DrawScope.drawMixedResistorProblem(r1: String, r2: String, r3: String, uLabel: String) {
    val w = size.width
    val h = size.height
    val dark = Color(0xFF0F172A)
    val red = Color(0xFFDC2626)
    val blue = Color(0xFF2563EB)
    val sw = 4f
    val yMain = h * 0.30f
    val yBot = h * 0.84f
    val xL = w * 0.08f
    val xR = w * 0.92f

    // Outer loop
    drawLine(dark, Offset(xL, yMain), Offset(xL, yBot), sw)
    drawLine(dark, Offset(xR, yMain), Offset(xR, yBot), sw)
    drawLine(dark, Offset(xL, yBot), Offset(w * 0.46f, yBot), sw)
    drawLine(dark, Offset(w * 0.54f, yBot), Offset(xR, yBot), sw)

    // Bottom DC battery
    drawLine(red, Offset(w * 0.46f, yBot - 18f), Offset(w * 0.46f, yBot + 18f), sw + 1f)
    drawLine(blue, Offset(w * 0.54f, yBot - 10f), Offset(w * 0.54f, yBot + 10f), sw + 4f)
    drawCanvasText(uLabel, w * 0.50f, yBot - 24f, red, 28f, bold = true)

    // R1 on left of top wire
    drawLine(dark, Offset(xL, yMain), Offset(w * 0.16f, yMain), sw)
    drawRect(Color(0xFFFEF3C7), Offset(w * 0.16f, yMain - 14f), Size(w * 0.20f, 28f))
    drawRect(dark, Offset(w * 0.16f, yMain - 14f), Size(w * 0.20f, 28f), style = Stroke(sw))
    drawCanvasText(r1, w * 0.26f, yMain - 20f, NavyPrimary, 25f, bold = true)
    drawLine(dark, Offset(w * 0.36f, yMain), Offset(w * 0.48f, yMain), sw)

    // Parallel block R2 || R3
    val yP1 = h * 0.16f
    val yP2 = h * 0.46f
    drawLine(dark, Offset(w * 0.48f, yP1), Offset(w * 0.48f, yP2), sw)
    drawLine(dark, Offset(w * 0.84f, yP1), Offset(w * 0.84f, yP2), sw)
    drawLine(dark, Offset(w * 0.84f, yMain), Offset(xR, yMain), sw)
    drawCircle(dark, 5f, Offset(w * 0.48f, yMain))
    drawCircle(dark, 5f, Offset(w * 0.84f, yMain))

    // R2 top
    drawLine(dark, Offset(w * 0.48f, yP1), Offset(w * 0.56f, yP1), sw)
    drawRect(Color(0xFFDBEAFE), Offset(w * 0.56f, yP1 - 12f), Size(w * 0.20f, 24f))
    drawRect(dark, Offset(w * 0.56f, yP1 - 12f), Size(w * 0.20f, 24f), style = Stroke(sw))
    drawLine(dark, Offset(w * 0.76f, yP1), Offset(w * 0.84f, yP1), sw)
    drawCanvasText(r2, w * 0.66f, yP1 + 7f, NavyPrimary, 22f, bold = true)

    // R3 bottom
    drawLine(dark, Offset(w * 0.48f, yP2), Offset(w * 0.56f, yP2), sw)
    drawRect(Color(0xFFDCFCE7), Offset(w * 0.56f, yP2 - 12f), Size(w * 0.20f, 24f))
    drawRect(dark, Offset(w * 0.56f, yP2 - 12f), Size(w * 0.20f, 24f), style = Stroke(sw))
    drawLine(dark, Offset(w * 0.76f, yP2), Offset(w * 0.84f, yP2), sw)
    drawCanvasText(r3, w * 0.66f, yP2 + 7f, NavyPrimary, 22f, bold = true)
}

private fun DrawScope.drawKirchhoffProblem(e1: String, r1: String, r2: String, e2: String, r3: String) {
    val w = size.width
    val h = size.height
    val dark = Color(0xFF0F172A)
    val red = Color(0xFFDC2626)
    val blue = Color(0xFF2563EB)
    val sw = 4f
    val xL = w * 0.16f
    val xM = w * 0.50f
    val xR = w * 0.84f
    val yT = h * 0.18f
    val yB = h * 0.84f

    drawLine(dark, Offset(xL, yT), Offset(xR, yT), sw)
    drawLine(dark, Offset(xL, yB), Offset(xR, yB), sw)
    drawLine(dark, Offset(xL, yT), Offset(xL, yB), sw)
    drawLine(dark, Offset(xM, yT), Offset(xM, yB), sw)
    drawLine(dark, Offset(xR, yT), Offset(xR, yB), sw)

    // Nodes A and B
    drawCircle(NavyPrimary, 6f, Offset(xM, yT))
    drawCircle(NavyPrimary, 6f, Offset(xM, yB))
    drawCanvasText("Възел A", xM, yT - 12f, NavyPrimary, 26f, bold = true)
    drawCanvasText("Възел B", xM, yB + 28f, NavyPrimary, 26f, bold = true)

    // Left battery E1 & R1
    drawLine(red, Offset(xL - 18f, h * 0.34f), Offset(xL + 18f, h * 0.34f), sw + 1f)
    drawLine(blue, Offset(xL - 10f, h * 0.42f), Offset(xL + 10f, h * 0.42f), sw + 4f)
    drawCanvasText(e1, xL - 44f, h * 0.40f, red, 24f, bold = true)
    drawRect(Color(0xFFFEF3C7), Offset(xL - 12f, h * 0.55f), Size(24f, h * 0.20f))
    drawRect(dark, Offset(xL - 12f, h * 0.55f), Size(24f, h * 0.20f), style = Stroke(sw))
    drawCanvasText(r1, xL - 40f, h * 0.68f, dark, 24f, bold = true)

    // Middle R2
    drawRect(Color(0xFFFEE2E2), Offset(xM - 13f, h * 0.36f), Size(26f, h * 0.30f))
    drawRect(dark, Offset(xM - 13f, h * 0.36f), Size(26f, h * 0.30f), style = Stroke(sw))
    drawCanvasText(r2, xM + 58f, h * 0.54f, dark, 24f, bold = true)

    // Right battery E2 & R3
    drawLine(red, Offset(xR - 18f, h * 0.34f), Offset(xR + 18f, h * 0.34f), sw + 1f)
    drawLine(blue, Offset(xR - 10f, h * 0.42f), Offset(xR + 10f, h * 0.42f), sw + 4f)
    drawCanvasText(e2, xR + 46f, h * 0.40f, red, 24f, bold = true)
    drawRect(Color(0xFFDBEAFE), Offset(xR - 12f, h * 0.55f), Size(24f, h * 0.20f))
    drawRect(dark, Offset(xR - 12f, h * 0.55f), Size(24f, h * 0.20f), style = Stroke(sw))
    drawCanvasText(r3, xR + 42f, h * 0.68f, dark, 24f, bold = true)

    // Current hints I1 ->, <- I3, I2 down
    drawCanvasText("I1 →", (xL + xM) / 2f, yT - 10f, Color(0xFF16A34A), 23f, bold = true)
    drawCanvasText("← I3", (xM + xR) / 2f, yT - 10f, Color(0xFFEA580C), 23f, bold = true)
}

private fun DrawScope.drawOscilloscope614() {
    val w = size.width
    val h = size.height
    val gx = w * 0.16f
    val gw = w * 0.78f
    val gy = h * 0.50f
    val amp = h * 0.34f
    val grid = Color(0xFFCBD5E1)
    val dark = Color(0xFF0F172A)
    val blue = Color(0xFF2563EB)

    // Oscilloscope grid
    for (k in 0..4) {
        val x = gx + k * gw / 4f
        drawLine(grid, Offset(x, gy - amp - 10f), Offset(x, gy + amp + 10f), 2f)
    }
    drawLine(grid, Offset(gx, gy - amp), Offset(gx + gw, gy - amp), 2f)
    drawLine(grid, Offset(gx, gy + amp), Offset(gx + gw, gy + amp), 2f)

    // Axes
    drawLine(dark, Offset(gx, gy), Offset(gx + gw + 10f, gy), 3.5f)
    drawLine(dark, Offset(gx, gy - amp - 14f), Offset(gx, gy + amp + 14f), 3.5f)

    // Sine wave (1 full period across gw = 20 ms)
    val path = Path()
    for (s in 0..80) {
        val u = s / 80f
        val px = gx + u * gw
        val py = gy - amp * kotlin.math.sin(2.0 * kotlin.math.PI * u).toFloat()
        if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, blue, style = Stroke(width = 5f))

    // Labels matching PDF p.41
    drawCanvasText("+100 V", gx - 42f, gy - amp + 8f, Color(0xFFDC2626), 23f, bold = true)
    drawCanvasText("0", gx - 18f, gy + 8f, dark, 22f, bold = true)
    drawCanvasText("−100 V", gx - 42f, gy + amp + 8f, blue, 23f, bold = true)
    drawCanvasText("10 ms", gx + gw * 0.50f, gy + amp + 26f, dark, 23f, bold = true)
    drawCanvasText("20 ms", gx + gw * 0.96f, gy + amp + 26f, NavyPrimary, 23f, bold = true)
}

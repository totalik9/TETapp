package bg.tet.elektrotehnika.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSoft
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import bg.tet.elektrotehnika.ui.theme.RedSoft

private fun DrawScope.hwText(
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

private data class CarFuseSpec(
    val amps: String,
    val ampValue: Double,
    val colorName: String,
    val colorHex: Long,
    val textDark: Boolean,
    val wireSpec: String,
    val maxPower12V: String,
    val carUses: String
)

private val carBladeFuses = listOf(
    CarFuseSpec("5 A", 5.0, "Светлокафяв (Tan)", 0xFFD97706, false, "0,5 – 0,75 mm²", "до ~48 W", "Габарити, осветление на табло, управляваща бобина на реле (85–86), камера за заден ход."),
    CarFuseSpec("7,5 A", 7.5, "Кафяв (Brown)", 0xFF78350F, false, "0,75 – 1,0 mm²", "до ~72 W", "Ел. огледала, плафони в купето, мултимедия/радио (ACC), парктроник."),
    CarFuseSpec("10 A", 10.0, "Червен (Red)", 0xFFDC2626, false, "1,0 – 1,5 mm²", "до ~96 W", "Един фар (къси/дълги 55 W), стоп-светлини, мигачи, запалителна верига."),
    CarFuseSpec("15 A", 15.0, "Син (Blue)", 0xFF2563EB, false, "1,5 – 2,5 mm²", "до ~145 W", "Два халогенни фара (2×55 W = 110 W), клаксон, горивна помпа, запалка 12 V."),
    CarFuseSpec("20 A", 20.0, "Жълт (Yellow)", 0xFFEAB308, true, "2,5 mm²", "до ~190 W", "Моторче на чистачки, 12 V контакт в багажника, подгрев на седалки, LED бар 150 W."),
    CarFuseSpec("25 A", 25.0, "Прозрачен / Бял", 0xFFE2E8F0, true, "2,5 – 4,0 mm²", "до ~240 W", "Електрически стъкла, централно заключване, вентилатор на парното."),
    CarFuseSpec("30 A", 30.0, "Зелен (Green)", 0xFF16A34A, false, "4,0 mm²", "до ~290 W", "Подгрев на задно стъкло, перка на радиатора, ABS помпа, голям LED бар."),
    CarFuseSpec("40 A", 40.0, "Оранжев (Maxi)", 0xFFEA580C, false, "6,0 mm²", "до ~380 W", "Главен вентилатор на охлаждането, усилвател, подгревни свещи (Maxi/JCASE).")
)

/**
 * Interactive 12 V Automotive Blade Fuse Explorer + Live 12 V / 230 V Fuse & Cable Sizer.
 */
@Composable
fun FuseAndCarSizingCard(modifier: Modifier = Modifier) {
    var selectedFuseIdx by remember { mutableIntStateOf(3) } // Default 15 A Blue
    var is12VMode by remember { mutableStateOf(true) }
    var loadWatts by remember { mutableFloatStateOf(110f) } // 2x55W headlights!

    val selFuse = carBladeFuses[selectedFuseIdx]
    val voltage = if (is12VMode) 12.0 else 230.0
    val currentA = loadWatts / voltage
    val recommendedA = currentA * 1.25

    val recommendation = if (is12VMode) {
        when {
            recommendedA <= 5.0 -> Triple("5 A (Светлокафяв · Mini/ATO)", "0,75 mm² меден гъвкав", "Нискомощна верига / бобина на реле")
            recommendedA <= 7.5 -> Triple("7,5 A (Кафяв · Mini/ATO)", "1,0 mm² меден гъвкав", "Плафони, огледала, електроника")
            recommendedA <= 10.0 -> Triple("10 A (Червен · Mini/ATO)", "1,5 mm² меден гъвкав", "Един фар / светлини")
            recommendedA <= 15.0 -> Triple("15 A (Син · Mini/ATO)", "2,5 mm² меден гъвкав", "2×55 W фарове, клаксон, запалка")
            recommendedA <= 20.0 -> Triple("20 A (Жълт · Mini/ATO)", "2,5 mm² меден гъвкав", "Чистачки, подгрев седалки, LED бар")
            recommendedA <= 25.0 -> Triple("25 A (Бял · Mini/ATO)", "4,0 mm² меден гъвкав", "Ел. стъкла, парно")
            recommendedA <= 30.0 -> Triple("30 A (Зелен · ATO/Maxi)", "4,0 mm² меден гъвкав", "Подгрев задно стъкло, перка")
            recommendedA <= 40.0 -> Triple("40 A (Оранжев · Maxi)", "6,0 mm² меден гъвкав", "Мощен вентилатор / аудио усилвател")
            else -> Triple("60–80 A (Maxi / MIDI болтов)", "10 – 16 mm² меден гъвкав", "Задължително през силово реле и предпазител до 20 cm от (+) на акумулатора!")
        }
    } else {
        when {
            recommendedA <= 10.0 -> Triple("B10 (10 A · 1P MCB)", "1,5 mm² твърд мед (СВТ/ПВ-А1)", "Осветителни кръгове (до 2,3 kW)")
            recommendedA <= 16.0 -> Triple("B16 / C16 (16 A · 1P MCB)", "2,5 mm² твърд мед", "Битови контакти, бойлер 3 kW, климатик")
            recommendedA <= 25.0 -> Triple("B25 / C25 (25 A · 1P MCB)", "4,0 mm² твърд мед", "Фурна, котлони, проточен бойлер")
            recommendedA <= 32.0 -> Triple("C32 (32 A · 1P MCB)", "6,0 mm² твърд мед", "Мощна печка, главен предпазител на апартамент")
            else -> Triple("C40 / C50 (40–50 A)", "10,0 mm² мед", "Главно табло на къща / EV станция")
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Интерактивен справочник: 12 V Авто предпазители (ISO 8820)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Докосни който и да е цветен ножов предпазител, за да видиш кабела и автомобилното му приложение:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Color-coded automotive blade fuse chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                carBladeFuses.forEachIndexed { idx, fuse ->
                    val isSel = idx == selectedFuseIdx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(fuse.colorHex),
                        border = BorderStroke(
                            width = if (isSel) 3.dp else 1.dp,
                            color = if (isSel) NavyPrimary else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.clickable { selectedFuseIdx = idx }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                fuse.amps,
                                color = if (fuse.textDark) Color(0xFF0F172A) else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            // Tiny metallic legs visual
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(width = 6.dp, height = 8.dp).background(Color(0xFFCBD5E1)))
                                Box(Modifier.size(width = 6.dp, height = 8.dp).background(Color(0xFFCBD5E1)))
                            }
                        }
                    }
                }
            }

            // Selected fuse details
            Surface(color = NavyPrimary, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${selFuse.amps} · ${selFuse.colorName}",
                            color = GoldAccent,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            selFuse.maxPower12V,
                            color = Color(0xFF93C5FD),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Text(
                        "Препоръчителен меден кабел: ${selFuse.wireSpec}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Къде се среща в колата: ${selFuse.carUses}",
                        color = Color(0xFFDBEAFE),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Live Fuse & Cable Sizer (12 V Car vs 230 V Home)
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Калкулатор:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                FilterChip(
                    selected = is12VMode,
                    onClick = {
                        is12VMode = true
                        loadWatts = loadWatts.coerceIn(10f, 500f)
                    },
                    label = { Text("12 V Кола") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent)
                )
                FilterChip(
                    selected = !is12VMode,
                    onClick = {
                        is12VMode = false
                        loadWatts = 2000f
                    },
                    label = { Text("230 V Дом") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyPrimary, selectedLabelColor = GoldAccent)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Мощност на товара P: ${"%.0f".format(loadWatts)} W", style = MaterialTheme.typography.labelLarge)
                Text(
                    "Ток I = ${"%.1f".format(currentA)} A",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = OrangeWarm
                )
            }
            Slider(
                value = loadWatts,
                onValueChange = { loadWatts = it },
                valueRange = if (is12VMode) 10f..500f else 100f..7500f,
                colors = SliderDefaults.colors(thumbColor = OrangeWarm, activeTrackColor = OrangeWarm)
            )

            Surface(
                color = GreenSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GreenSuccess.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Избери предпазител (+25 % запас): ${recommendation.first}",
                        color = Color(0xFF14532D),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Кабел: ${recommendation.second}  ·  ${recommendation.third}",
                        color = Color(0xFF166534),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

private data class RelayPinInfo(
    val pin: String,
    val role: String,
    val details: String
)

private val relayPins = listOf(
    RelayPinInfo("85", "Бобина (− / Маса)", "Единият край на електромагнитната бобина. Обикновено се свързва към маса (−) на купето. (Ако релето има вграден диод, 85 ЗАДЪЛЖИТЕЛНО е минус!)"),
    RelayPinInfo("86", "Бобина (+12 V упр.)", "Управляващ вход от ключа на таблото (през 5 A предпазител). Поема едва ~0,15 A (150 mA), затова кабел 0,5 mm² е напълно достатъчен!"),
    RelayPinInfo("30", "Общ силов вход (+12 V)", "Постоянен силов плюс директно от акумулатора, ЗАДЪЛЖИТЕЛНО защитен със силов предпазител (15–30 A) на максимум 20 cm от (+) клемата!"),
    RelayPinInfo("87", "Нормално отворен (NO)", "Към мощния товар (фарове, LED бар, вентилатор, клаксон). Свързва се с пин 30 само КОГАТО бобината 85–86 е захранена!"),
    RelayPinInfo("87a", "Нормално затворен (NC)", "Наличен при 5-пиново (SPDT) реле. Свързан с 30, когато релето е ИЗКЛ; при ВКЛ се откача. Ползва се за дневни светлини (DRL), превключване или реверс на моторче.")
)

/**
 * Interactive 12 V 5-Pin Automotive Relay (ISO 7588 / DIN 72552) Live Simulator!
 * Toggle dashboard switch (0.15 A) to energize the coil (85-86), watch the armature pull from 87a -> 87,
 * powering a 110 W (9.2 A) car headlight load, plus toggle the 1N4007 flyback diode!
 */
@Composable
fun Relay12VInteractiveCard(modifier: Modifier = Modifier) {
    var switchOn by remember { mutableStateOf(false) }
    var flybackDiode by remember { mutableStateOf(true) }
    var spikeFlash by remember { mutableStateOf(false) }
    var selectedPinIdx by remember { mutableIntStateOf(3) } // Pin 87

    val selectedPin = relayPins[selectedPinIdx]

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Интерактивен симулатор: 12 V Авто реле (5-пиново)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Управлявай 9,2 A фарове (110 W) само с 0,15 A от ключа на таблото!",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(color = if (switchOn) GreenSoft else MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (switchOn) "РЕЛЕ ВКЛ" else "РЕЛЕ ИЗКЛ",
                        color = if (switchOn) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Live Animated Relay Internal Schematic Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(225.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8FAFC))
                    .border(1.5.dp, if (switchOn) GreenSuccess else Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
            ) {
                val w = size.width
                val h = size.height
                val dark = Color(0xFF0F172A)
                val red = Color(0xFFDC2626)
                val blue = Color(0xFF2563EB)
                val green = Color(0xFF16A34A)
                val gray = Color(0xFF94A3B8)

                // Relay housing dashed/rounded box in center
                drawRoundRect(
                    Color(0xFFEFF6FF),
                    Offset(w * 0.25f, h * 0.12f),
                    Size(w * 0.48f, h * 0.72f),
                    CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    NavyPrimary,
                    Offset(w * 0.25f, h * 0.12f),
                    Size(w * 0.48f, h * 0.72f),
                    CornerRadius(16f, 16f),
                    style = Stroke(3.5f)
                )
                hwText("РЕЛЕ 12V / 40A", w * 0.49f, h * 0.21f, NavyPrimary, 19f)

                // LEFT SIDE: Control circuit (Pin 86 -> Coil -> Pin 85)
                val coilX = w * 0.37f
                val coilTop = h * 0.32f
                val coilBot = h * 0.64f
                val ctrlColor = if (switchOn) OrangeWarm else gray

                // Wire from dashboard switch to 86
                drawLine(ctrlColor, Offset(w * 0.06f, coilTop), Offset(coilX, coilTop), 4f)
                hwText("Ключ", w * 0.13f, coilTop - 22f, NavyPrimary, 18f)
                hwText(if (switchOn) "0,15 A" else "0 A", w * 0.13f, coilTop + 22f, ctrlColor, 18f)
                drawCircle(if (selectedPin.pin == "86") GoldAccent else ctrlColor, 8f, Offset(w * 0.25f, coilTop))
                hwText("86", w * 0.21f, coilTop - 13f, NavyPrimary, 19f)

                // Coil box (80 Ohm)
                drawRoundRect(
                    if (switchOn) Color(0xFFFFEDD5) else Color.White,
                    Offset(coilX - 20f, coilTop),
                    Size(40f, coilBot - coilTop),
                    CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    if (switchOn) OrangeWarm else dark,
                    Offset(coilX - 20f, coilTop),
                    Size(40f, coilBot - coilTop),
                    CornerRadius(8f, 8f),
                    style = Stroke(3.5f)
                )
                drawLine(if (switchOn) OrangeWarm else dark, Offset(coilX - 20f, coilBot), Offset(coilX + 20f, coilTop), 3f)
                hwText("80 Ω", coilX, coilBot + 22f, NavyPrimary, 17f)

                // Pin 85 to Ground
                drawLine(blue, Offset(w * 0.08f, coilBot), Offset(coilX, coilBot), 4f)
                drawCircle(if (selectedPin.pin == "85") GoldAccent else blue, 8f, Offset(w * 0.25f, coilBot))
                hwText("85", w * 0.21f, coilBot + 24f, NavyPrimary, 19f)
                hwText("Маса (−)", w * 0.11f, coilBot + 24f, blue, 16f)

                // Optional Flyback Diode symbol next to coil
                if (flybackDiode) {
                    val dx = coilX - 38f
                    val dy = (coilTop + coilBot) / 2f
                    drawLine(green, Offset(dx, coilTop), Offset(coilX - 20f, coilTop), 2.5f)
                    drawLine(green, Offset(dx, coilBot), Offset(coilX - 20f, coilBot), 2.5f)
                    drawLine(green, Offset(dx, coilTop), Offset(dx, coilBot), 2.5f)
                    val tri = Path().apply {
                        moveTo(dx - 8f, dy + 8f)
                        lineTo(dx + 8f, dy + 8f)
                        lineTo(dx, dy - 8f)
                        close()
                    }
                    drawPath(tri, green)
                    drawLine(green, Offset(dx - 9f, dy - 8f), Offset(dx + 9f, dy - 8f), 3f)
                }

                // Magnetic attraction lines when ON
                if (switchOn) {
                    for (k in 0..2) {
                        val my = coilTop + 14f + k * 24f
                        drawLine(OrangeWarm, Offset(coilX + 24f, my), Offset(w * 0.56f, my), 2.5f)
                    }
                    hwText("B →", (coilX + w * 0.57f) / 2f + 8f, coilTop + 10f, OrangeWarm, 18f)
                }

                // RIGHT SIDE: Power Contacts (Pin 30 common -> 87a NC or 87 NO)
                val p30 = Offset(w * 0.62f, h * 0.69f)
                val p87a = Offset(w * 0.56f, h * 0.36f)
                val p87 = Offset(w * 0.68f, h * 0.36f)

                // Battery +12V through 15A Fuse to Pin 30
                drawLine(red, Offset(w * 0.62f, h * 0.85f), p30, 5.5f)
                drawCircle(if (selectedPin.pin == "30") GoldAccent else red, 8f, p30)
                hwText("30 (+12V · 15A F)", w * 0.56f, h * 0.94f, red, 18f)

                // Pin 87a (NC) & Pin 87 (NO) terminals
                drawCircle(if (selectedPin.pin == "87a") GoldAccent else gray, 8f, p87a)
                hwText("87a", p87a.x - 16f, p87a.y - 14f, NavyPrimary, 19f)
                drawCircle(if (selectedPin.pin == "87") GoldAccent else green, 8f, p87)
                hwText("87", p87.x + 14f, p87.y - 14f, green, 19f)

                // Moving Switch Armature
                val targetContact = if (switchOn) p87 else p87a
                drawLine(
                    if (switchOn) green else NavyPrimary,
                    p30,
                    targetContact,
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )

                // Wire from 87 to Headlight Load (110 W, 9.2 A)
                val lampPos = Offset(w * 0.87f, h * 0.42f)
                drawLine(if (switchOn) green else gray, p87, Offset(lampPos.x, p87.y), 5f)
                drawLine(if (switchOn) green else gray, Offset(lampPos.x, p87.y), lampPos, 5f)
                if (switchOn) {
                    drawCircle(Color(0x88FACC15), 34f, lampPos)
                }
                drawCircle(if (switchOn) Color(0xFFFEF08A) else Color(0xFFE2E8F0), 20f, lampPos)
                drawCircle(if (switchOn) OrangeWarm else dark, 20f, lampPos, style = Stroke(3.5f))
                hwText("110W", lampPos.x, lampPos.y + 7f, dark, 16f)
                hwText(if (switchOn) "9,2 A!" else "0 A", lampPos.x, lampPos.y + 42f, if (switchOn) green else gray, 19f)

                // Wire from 87a label
                hwText(if (!switchOn) "87a: DRL ВКЛ" else "87a: ИЗКЛ", w * 0.86f, h * 0.78f, if (!switchOn) NavyPrimary else gray, 17f)
            }

            // Live Controls: Dashboard Switch & Flyback Diode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (switchOn) "Ключ в купето: ВКЛ (бобина 0,15 A → товар 9,2 A!)"
                    else "Ключ в купето: ИЗКЛ (87a активен, 87 отворен)",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = switchOn,
                    onCheckedChange = { newState ->
                        if (switchOn && !newState && !flybackDiode) {
                            spikeFlash = true
                        } else if (newState) {
                            spikeFlash = false
                        }
                        switchOn = newState
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (flybackDiode) "Гасителен диод 1N4007 (85–86): ВКЛ (защита на ECU)"
                    else "Без гасителен диод! (изключи релето, за да видиш пика!)",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (flybackDiode) GreenSuccess else RedAlert,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = flybackDiode,
                    onCheckedChange = {
                        flybackDiode = it
                        if (it) spikeFlash = false
                    }
                )
            }

            if (spikeFlash && !flybackDiode) {
                Surface(
                    color = RedSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, RedAlert),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "ВНИМАНИЕ — ИНДУКТИВЕН ПИК (~−180 V)! При прекъсване на тока в бобината самоиндукцията e_L = −L·ΔI/Δt хвърля висок пик обратно към ECU/ключа! Включи гасителния диод 1N4007!",
                        color = Color(0xFF7F1D1D),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Interactive 5-Pin DIN 72552 Pinout Inspector
            Text("Докосни извод (DIN 72552), за да видиш точното свързване:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                relayPins.forEachIndexed { idx, p ->
                    FilterChip(
                        selected = selectedPinIdx == idx,
                        onClick = { selectedPinIdx = idx },
                        label = { Text(p.pin, fontWeight = FontWeight.ExtraBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = GoldAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Surface(color = NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "Пин ${selectedPin.pin} — ${selectedPin.role}",
                        color = GoldAccent,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        selectedPin.details,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

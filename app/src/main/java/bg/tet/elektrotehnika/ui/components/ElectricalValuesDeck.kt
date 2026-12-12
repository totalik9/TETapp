package bg.tet.elektrotehnika.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSoft
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.RedAlert
import bg.tet.elektrotehnika.ui.theme.RedSoft
import kotlinx.coroutines.launch

private data class ElectricalValueSlide(
    val symbol: String,
    val shortChip: String,
    val nameBg: String,
    val nameEn: String,
    val unitName: String,
    val unitSymbol: String,
    val accentHex: Long,
    val meaning: String,
    val analogy: String,
    val formulas: String,
    val measurement: String,
    val realWorldValues: List<String>,
    val examTrap: String
)

private val electricalValueSlides = listOf(
    ElectricalValueSlide(
        symbol = "q",
        shortChip = "q (C)",
        nameBg = "Електрически заряд",
        nameEn = "Electric Charge",
        unitName = "кулон",
        unitSymbol = "C",
        accentHex = 0xFF2563EB,
        meaning = "Количеството „електричество“ — броят излишни или липсващи електрони в дадено тяло. Всеки заряд е цяло число пъти по елементарния заряд e = 1,602·10⁻¹⁹ C.",
        analogy = "Като количеството вода в литри — показва колко „порции“ електрически частици са се натрупали или преминали.",
        formulas = "q = n · e   |   q = I · t   |   q = C · U",
        measurement = "Не се мери директно с обикновен мултицет — изчислява се от тока и времето (1 C = 1 A·s) или с електрометър.",
        realWorldValues = listOf(
            "1 електрон: e = 1,602·10⁻¹⁹ C",
            "Статичен заряд от пуловер: ~1–10 μC",
            "Батерия 1 Ah (амперчас) = 3 600 C",
            "Мълния: ~5–20 C за милисекунди!"
        ),
        examTrap = "Не бъркай единицата кулон (C) с величината капацитет (C)! Контекстът и скобите винаги показват кое е кое."
    ),
    ElectricalValueSlide(
        symbol = "I",
        shortChip = "I (A)",
        nameBg = "Електрически ток (Големина на тока)",
        nameEn = "Electric Current",
        unitName = "ампер",
        unitSymbol = "A",
        accentHex = 0xFFDC2626,
        meaning = "Скоростта, с която тече електрическият заряд през напречното сечение на проводника. Ток от 1 A означава, че през кабела минава 1 кулон (~6,24·10¹⁸ електрона) всяка секунда!",
        analogy = "Като дебита на вода в тръба (литри в секунда). Повече ампери = по-дебел кабел, за да не прегрее!",
        formulas = "I = q / t   |   I = U / R   |   I = P / U",
        measurement = "Амперметър (A) — включва се ВИНАГИ ПОСЛЕДОВАТЕЛНО в клона (има почти 0 Ω съпротивление!).",
        realWorldValues = listOf(
            "Светодиод (LED): 15–20 mA (0,02 A)",
            "Зарядно за телефон (USB): 1–3 A",
            "Праг на опасност за човека (AC): 30 mA (ДТЗ!)",
            "Битов контакт (2,5 mm²): до 16 A  |  Стартер на кола: 150–300 A"
        ),
        examTrap = "Величината ток се бележи с „I“, а мерната ѝ единица е „A“ (ампер)! Никога не свързвай амперметър паралелно — ще направи късо съединение!"
    ),
    ElectricalValueSlide(
        symbol = "U",
        shortChip = "U (V)",
        nameBg = "Електрическо напрежение",
        nameEn = "Voltage (Potential Difference)",
        unitName = "волт",
        unitSymbol = "V",
        accentHex = 0xFF1D4ED8,
        meaning = "Разликата в електрическите потенциали между две точки (U = φ₁ − φ₂). Показва колко джаула работа върши полето за пренасяне на 1 кулон заряд. Напрежението е ПРИЧИНАТА да потече ток!",
        analogy = "Като налягането на водата (разликата във височините). Без разлика във височините водата стои неподвижна — без U токът е 0.",
        formulas = "U = φ₁ − φ₂   |   U = A / q   |   U = I · R",
        measurement = "Волтметър (V) — включва се ВИНАГИ ПАРАЛЕЛНО на елемента (има много голямо вътрешно R в MΩ).",
        realWorldValues = listOf(
            "Алкална батерия AA: 1,5 V  |  USB порт: 5 V",
            "Автомобилен акумулатор: 12 V (14,4 V при зареждане)",
            "Битов контакт в България: 230 V AC (пик 325 V!)",
            "Трифазна мрежа: 400 V  |  Далекопроводи: 110–400 kV"
        ),
        examTrap = "При променлив ток „230 V“ винаги е ефективната (RMS) стойност; амплитудата е √2·230 ≈ 325 V!"
    ),
    ElectricalValueSlide(
        symbol = "E",
        shortChip = "E (V)",
        nameBg = "Електродвижещо напрежение (е.д.н.)",
        nameEn = "Electromotive Force (EMF)",
        unitName = "волт",
        unitSymbol = "V",
        accentHex = 0xFF7C3AED,
        meaning = "Пълното напрежение, което самият източник (батерия, генератор, соларен панел) създава вътрешно — равно на напрежението на клемите му при ОТВОРЕНА верига (празен ход, I = 0).",
        analogy = "Като максималното налягане на водна помпа преди загубите от триене вътре в самата помпа.",
        formulas = "E = I · (R + r)   |   U = E − I · r   |   e = −N · ΔΦ/Δt",
        measurement = "Мери се с волтметър на клемите на източника, когато няма свързан товар (I = 0).",
        realWorldValues = listOf(
            "Нова 1,5 V батерия: E ≈ 1,55 V, r ≈ 0,2 Ω",
            "12 V акумулатор: E ≈ 12,6 V, r ≈ 0,02 Ω",
            "Натоварен източник: клемното U винаги е по-малко от E!"
        ),
        examTrap = "Не бъркай е.д.н. E [V] с интензитета на електричното поле E [V/m]! Винаги гледай мерната единица."
    ),
    ElectricalValueSlide(
        symbol = "R",
        shortChip = "R (Ω)",
        nameBg = "Електрическо съпротивление",
        nameEn = "Electrical Resistance",
        unitName = "ом",
        unitSymbol = "Ω",
        accentHex = 0xFFEA580C,
        meaning = "Пречката, която материалът оказва на преминаващия ток заради сблъсъците на свободните електрони с атомите на решетката. Преобразува електрическата енергия в топлина.",
        analogy = "Като тясно място, камъни или притворен кран в тръба — колкото по-голямо е R, толкова по-трудно минава токът.",
        formulas = "R = U / I   |   R = ρ · l / S   |   R = R₀·(1 + α·ΔT)",
        measurement = "Омметър (Ω) — мери се САМО при ИЗКЛЮЧЕНО захранване и откачен поне един крак на елемента!",
        realWorldValues = listOf(
            "Меден кабел 2,5 mm² (10 m): ~0,07 Ω",
            "Нагревател на бойлер 2 kW (230 V): ~26,5 Ω",
            "Резистор за LED на 12 V: 470–560 Ω",
            "Човешко тяло (суха кожа): 1–10 kΩ (мокра: под 1 kΩ!)"
        ),
        examTrap = "При резистори: последователното СЪБИРА R, а паралелното НАМАЛЯВА R (обратно на кондензаторите!)."
    ),
    ElectricalValueSlide(
        symbol = "G",
        shortChip = "G (S)",
        nameBg = "Електрическа проводимост",
        nameEn = "Conductance",
        unitName = "сименс",
        unitSymbol = "S",
        accentHex = 0xFF0D9488,
        meaning = "Величината, обратна на съпротивлението — показва колко ЛЕСНО протича токът през елемента. По-малко съпротивление означава по-голяма проводимост.",
        analogy = "Като ширината на тръбата — колкото е по-широка (по-голямо G), толкова по-свободно тече водата.",
        formulas = "G = 1 / R   |   I = G · U   |   Паралелно: G_общ = G₁ + G₂",
        measurement = "Изчислява се от измереното съпротивление R (1 S = 1/Ω = 1 A/V).",
        realWorldValues = listOf(
            "Резистор 10 Ω → G = 0,1 S = 100 mS",
            "Резистор 1 kΩ → G = 0,001 S = 1 mS",
            "Къс дебел меден кабел (0,01 Ω) → G = 100 S"
        ),
        examTrap = "Не бъркай единицата сименс (S) с площ/сечение S [mm²] или пълна мощност S [VA]!"
    ),
    ElectricalValueSlide(
        symbol = "ρ",
        shortChip = "ρ (Ω·mm²/m)",
        nameBg = "Специфично съпротивление",
        nameEn = "Resistivity",
        unitName = "ом·mm² на метър (или Ω·m)",
        unitSymbol = "Ω·mm²/m",
        accentHex = 0xFFB45309,
        meaning = "Характеристика на самия МАТЕРИАЛ (не зависи от дължината и дебелината). Показва съпротивлението на проводник от този материал с дължина 1 m и сечение 1 mm².",
        analogy = "Като „грапавостта“ на вътрешността на тръбата — медта е гладка (малко ρ), нихромът е грапав (голямо ρ).",
        formulas = "R = ρ · l / S   |   ρ = R · S / l",
        measurement = "Взема се от справочни таблици за материалите при 20 °C.",
        realWorldValues = listOf(
            "Сребро (Ag): 0,016 Ω·mm²/m",
            "Мед (Cu): 0,0175 Ω·mm²/m (1,75·10⁻⁸ Ω·m)",
            "Алуминий (Al): 0,028 Ω·mm²/m",
            "Нихром (за реотани): 1,1 Ω·mm²/m (~63× повече от медта!)"
        ),
        examTrap = "КАПАН №1 с единиците: Ако ползваш ρ = 0,0175 Ω·mm²/m, остави сечението S в mm² (НЕ го превръщай в m²)!"
    ),
    ElectricalValueSlide(
        symbol = "P",
        shortChip = "P (W)",
        nameBg = "Активна електрическа мощност",
        nameEn = "Active Power",
        unitName = "ват",
        unitSymbol = "W",
        accentHex = 0xFF16A34A,
        meaning = "Скоростта, с която уредът преобразува електрическата енергия в полезна работа, топлина или светлина (1 W = 1 J за 1 секунда). Това е числото на етикета на всеки уред!",
        analogy = "Като мощността на автомобилен двигател — колко бързо може да свърши работа (да загрее вода, да завърти колело).",
        formulas = "DC: P = U·I = I²·R = U²/R   |   AC 1ф: P = U·I·cos φ   |   3ф: P = √3·U_л·I_л·cos φ",
        measurement = "Ватметър (W) — има едновременно токова (последователна) и напреженова (паралелна) верига.",
        realWorldValues = listOf(
            "LED крушка: 7–12 W  |  Зарядно за лаптоп: 65 W",
            "Сешоар / електрическа кана: 2 000 W (2 kW)",
            "Бойлер: 2–3 kW  |  Готварска фурна: 3–3,5 kW",
            "Трифазен промишлен двигател: 4–30 kW"
        ),
        examTrap = "Ако напрежението върху постоянен резистор се удвои, мощността НЕ се удвоява — скача 4 ПЪТИ (P = U²/R)!"
    ),
    ElectricalValueSlide(
        symbol = "A / W",
        shortChip = "A (J / kWh)",
        nameBg = "Електрическа работа и Енергия",
        nameEn = "Electrical Work & Energy",
        unitName = "джаул / киловатчас",
        unitSymbol = "J / kWh",
        accentHex = 0xFF0284C7,
        meaning = "Общото количество електрическа енергия, изразходвано или пренесено за дадено време t. За разлика от мощността P (скорост), работата A (или W) показва КОЛКО общо енергия е „изгоряла“ — именно нея плащаш на електромера!",
        analogy = "Ако мощността P е скоростта на колата (km/h), то енергията A е изминатото разстояние (km)!",
        formulas = "A = P · t = U · I · t = q · U   |   1 kWh = 3,6 · 10⁶ J",
        measurement = "Електромер (отчита директно в kWh).",
        realWorldValues = listOf(
            "1 джаул (J) = 1 W за 1 секунда",
            "Бойлер 2 kW за 2 часа = 4 kWh",
            "Зареден смартфон: ~0,015 kWh (15 Wh)",
            "Електромобил батерия: 60–80 kWh"
        ),
        examTrap = "ЗЛАТНО РАЗГРАНИЧЕНИЕ: Буквата „A“ като ВЕЛИЧИНА (A = P·t) е Работа в джаули [J], а „A“ като ЕДИНИЦА след число (5 A) е Ампер (ток I)!"
    ),
    ElectricalValueSlide(
        symbol = "Q_т",
        shortChip = "Q (J)",
        nameBg = "Количество топлина (Джаул–Ленц)",
        nameEn = "Heat Energy (Joule Heating)",
        unitName = "джаул",
        unitSymbol = "J",
        accentHex = 0xFFE11D48,
        meaning = "Топлината, отделена при преминаване на ток I през съпротивление R за време t. Полезна е в бойлери и котлони, но опасна в кабели и хлабави клеми!",
        analogy = "Като триенето на ръцете — колкото по-бързо и силно ги търкаш (I²), толкова повече топлина се отделя.",
        formulas = "Q = I² · R · t   |   За нагряване на вода: Q = c · m · ΔT",
        measurement = "Изчислява се от I, R, t или се мери калориметрично чрез покачването на температурата ΔT.",
        realWorldValues = listOf(
            "Специфичен топлинен капацитет на водата: c = 4 186 J/(kg·K)",
            "Загряване на 1 l вода от 20 °C до 100 °C: Q ≈ 335 kJ",
            "Удвоен ток в кабела = 4× повече топлина (риск от пожар!)"
        ),
        examTrap = "Не бъркай топлината Q [J] с електрическия заряд q [C] или реактивната мощност Q [var]!"
    ),
    ElectricalValueSlide(
        symbol = "E_п / φ",
        shortChip = "E_п (V/m)",
        nameBg = "Електрично поле и Потенциал",
        nameEn = "Electric Field & Potential",
        unitName = "волт/метър и волт",
        unitSymbol = "V/m, V",
        accentHex = 0xFF6366F1,
        meaning = "Около всеки заряд има невидимо силово поле с интензитет E = F/q₀ (показва колко силно дърпа или бута други заряди). Потенциалът φ е енергията на единица заряд в дадена точка.",
        analogy = "Потенциалът φ е надморската височина на даден хълм, а интензитетът E е стръмността на склона.",
        formulas = "E = F / q₀ = k·Q / r²   |   Между плочи: E = U / d   |   φ = W / q",
        measurement = "Електростатичен волтметър / полемер.",
        realWorldValues = listOf(
            "Ясно време на открито: ~100–150 V/m",
            "Пробивно поле на сухия въздух: ~3 000 kV/m (30 kV/cm)",
            "Между плочи 100 V на 2 mm: E = 50 kV/m"
        ),
        examTrap = "При удвояване на разстоянието r от точков заряд, силата на Кулон и полето E падат 4 ПЪТИ (1/r²)!"
    ),
    ElectricalValueSlide(
        symbol = "C",
        shortChip = "C (F)",
        nameBg = "Електрически капацитет",
        nameEn = "Capacitance",
        unitName = "фарад",
        unitSymbol = "F",
        accentHex = 0xFF0EA5E9,
        meaning = "Способността на кондензатора да натрупва електрически заряд q и енергия в електричното си поле при дадено напрежение U. Зависи САМО от геометрията (S, d) и диелектрика εᵣ!",
        analogy = "Като обема на гъвкав резервоар за вода — по-голям капацитет C побира повече заряд при същото налягане U.",
        formulas = "C = q / U = ε₀·εᵣ·S / d   |   W = C·U² / 2   |   τ = R·C",
        measurement = "Капацитетомер / мултицет (задължително при РАЗРЕДЕН и откачен кондензатор!).",
        realWorldValues = listOf(
            "1 Фарад е огромен! На практика ползваме pF, nF, μF:",
            "Керамични (радиотехника): 10 pF – 100 nF",
            "Електролитни (захранвания): 10 μF – 4 700 μF",
            "Суперкондензатори: 1 F – 3 000 F"
        ),
        examTrap = "При кондензаторите е ОБРАТНО на резисторите: ПАРАЛЕЛНОТО ги събира (C₁ + C₂), а последователното ги намалява!"
    ),
    ElectricalValueSlide(
        symbol = "L",
        shortChip = "L (H)",
        nameBg = "Индуктивност",
        nameEn = "Inductance",
        unitName = "хенри",
        unitSymbol = "H",
        accentHex = 0xFFD97706,
        meaning = "Способността на бобината да създава магнитно поле и да се ПРОТИВОПОСТАВЯ на рязката промяна на тока през нея (самоиндукция). Натрупва енергия в магнитното си поле.",
        analogy = "Като тежък маховик (инерция): трудно го завърташ, но веднъж завъртян, трудно спира (дава искра при рязко прекъсване!).",
        formulas = "L = N·Φ / I   |   e_L = −L·ΔI/Δt   |   W = L·I² / 2   |   τ = L / R",
        measurement = "LCR метър (измерва L, C и R с променлив тестови сигнал).",
        realWorldValues = listOf(
            "Високочестотни дросели: 1 μH – 1 mH",
            "Аудио филтри / импулсни захранвания: 1 mH – 50 mH",
            "Намотка на трансформатор или двигател: 0,1 H – 10 H"
        ),
        examTrap = "Запомни разликата във времеконстантите: при кондензатор τ = R · C, а при бобина τ = L / R!"
    ),
    ElectricalValueSlide(
        symbol = "f / T",
        shortChip = "f (Hz) · T (s)",
        nameBg = "Честота и Период",
        nameEn = "Frequency & Period",
        unitName = "херц и секунда",
        unitSymbol = "Hz, s",
        accentHex = 0xFF9333EA,
        meaning = "Честотата f показва колко пълни цикъла (трептения) прави променливият ток за 1 секунда. Периодът T е времето за точно един пълен цикъл.",
        analogy = "Честотата е като пулса (удари в секунда), а периодът — паузата между два удара.",
        formulas = "f = 1 / T   |   T = 1 / f   |   f₀ = 1 / (2π·√(L·C))",
        measurement = "Честотомер, мултицет с режим Hz или осцилоскоп (чете се директно T по хоризонталната ос).",
        realWorldValues = listOf(
            "Електрическа мрежа в Европа/България: f = 50 Hz → T = 20 ms",
            "САЩ / Япония: f = 60 Hz → T = 16,7 ms",
            "Човешки слух: 20 Hz – 20 kHz",
            "Wi-Fi / процесори: 2,4–5 GHz (милиарди цикли в секунда!)"
        ),
        examTrap = "Ако осцилоскопът показва един полупериод 10 ms, пълният период е T = 20 ms → f = 1 / 0,02 = 50 Hz!"
    ),
    ElectricalValueSlide(
        symbol = "ω",
        shortChip = "ω (rad/s)",
        nameBg = "Ъглова (кръгова) честота",
        nameEn = "Angular Frequency",
        unitName = "радиан в секунда",
        unitSymbol = "rad/s",
        accentHex = 0xFFA855F7,
        meaning = "Скоростта на въртене на фазора (вектора) на променливото напрежение или ротора на генератора в радиани за секунда. Един пълен цикъл е 2π радиана (360°).",
        analogy = "Като оборотите на колело, измерени не в „обороти/сек“, а в изминат ъгъл (радиани) за секунда.",
        formulas = "ω = 2π · f = 2π / T   |   u(t) = Uₘ · sin(ω·t + ψ)",
        measurement = "Изчислява се директно от честотата f: умножаваш f по 2π (≈ 6,2832).",
        realWorldValues = listOf(
            "При мрежова честота 50 Hz: ω ≈ 314,16 rad/s (запомни го наизуст!)",
            "При 60 Hz: ω ≈ 377 rad/s",
            "При 100 Hz: ω ≈ 628,3 rad/s"
        ),
        examTrap = "В синусоидалните формули X_L = ω·L и X_C = 1/(ω·C) винаги ползвай ω = 2πf, а НЕ само f!"
    ),
    ElectricalValueSlide(
        symbol = "B / H",
        shortChip = "B (T) · H",
        nameBg = "Магнитна индукция и Интензитет",
        nameEn = "Magnetic Flux Density & Field Strength",
        unitName = "тесла и ампер/метър",
        unitSymbol = "T, A/m",
        accentHex = 0xFF4F46E5,
        meaning = "Индукцията B [T] измерва колко силно и гъсто е магнитното поле в дадена точка (то създава силата на Ампер и Лоренц). Интензитетът H [A/m] зависи само от тока и геометрията, без да зависи от сърцевината.",
        analogy = "H е усилието (токът в намотката), а B е полученият магнитен ефект (феромагнитното желязо го усилва хиляди пъти чрез μᵣ!).",
        formulas = "B = μ₀ · μᵣ · H   |   Прав проводник: B = μ₀·I/(2πr)   |   F = B·I·l·sin α",
        measurement = "Тесламетър (сензор на Хол).",
        realWorldValues = listOf(
            "Магнитно поле на Земята: ~50 μT (0,00005 T)",
            "Хладилен магнит: ~5 mT  |  Неодимов магнит: 0,5–1,2 T",
            "Сърцевина на трансформатор / двигател: 1,0–1,7 T",
            "ЯМР (MRI) скенер в болница: 1,5–3 T"
        ),
        examTrap = "Не забравяй μ₀ = 4π·10⁻⁷ ≈ 1,257·10⁻⁶ H/m и правилото: лява ръка за силата F, дясна ръка за посоката на B!"
    ),
    ElectricalValueSlide(
        symbol = "Φ / Ψ",
        shortChip = "Φ (Wb)",
        nameBg = "Магнитен поток и Потокосцепление",
        nameEn = "Magnetic Flux & Flux Linkage",
        unitName = "вебер",
        unitSymbol = "Wb",
        accentHex = 0xFF3730A3,
        meaning = "Магнитният поток Φ е „снопът“ от магнитни силови линии, преминаващи през площ S. Потокосцеплението Ψ = N·Φ е общият поток през всички N навивки на бобина.",
        analogy = "Ако B е гъстотата на дъждовните капки, то потокът Φ е общият брой капки, които влизат през прозорец с площ S.",
        formulas = "Φ = B · S · cos α   |   Ψ = N · Φ = L · I   |   e = −N · ΔΦ / Δt",
        measurement = "Веберметър (флуксметър) или се пресмята от B·S.",
        realWorldValues = listOf(
            "Малък трансформатор (B = 1 T, S = 10 cm²): Φ = 1 mWb",
            "Само ПРОМЯНАТА на потока (ΔΦ/Δt) индуцира напрежение (Фарадей)!",
            "1 Wb = 1 T·m² = 1 V·s"
        ),
        examTrap = "Внимавай с ъгъла α в Φ = B·S·cos α: α е ъгълът между B и НОРМАЛАТА (перпендикуляра) към площта — при перпендикулярно поле α = 0° и потокът е максимален!"
    ),
    ElectricalValueSlide(
        symbol = "X / Z",
        shortChip = "X_L · X_C · Z (Ω)",
        nameBg = "Реактивни съпротивления и Импеданс",
        nameEn = "Reactance & Impedance",
        unitName = "ом",
        unitSymbol = "Ω",
        accentHex = 0xFF7E22CE,
        meaning = "При променлив ток (AC) бобината има индуктивно съпротивление X_L (расте с f), а кондензаторът — капацитивно X_C (намалява с f). Импедансът Z е ПЪЛНОТО съпротивление на веригата (геометрична сума на R и X)!",
        analogy = "R е челното съпротивление на пътя, а X е страничният вятър (на 90°) — общият отпор Z се смята по Питагор!",
        formulas = "X_L = 2πfL   |   X_C = 1/(2πfC)   |   Z = √(R² + (X_L − X_C)²)   |   I = U/Z",
        measurement = "LCR метър / импедансен анализатор или се изчислява от U / I при AC.",
        realWorldValues = listOf(
            "Тонколона (говорител): Z = 4 Ω или 8 Ω",
            "При резонанс (X_L = X_C): Z = R (минимум!)",
            "Класически изпитен триъгълник: R = 30 Ω, X = 40 Ω → Z = 50 Ω"
        ),
        examTrap = "НИКОГА не събирай просто R + X_L! Те са на 90° — винаги ползвай Питагор: Z = √(R² + (X_L − X_C)²)!"
    ),
    ElectricalValueSlide(
        symbol = "S · Q · cos φ · η",
        shortChip = "S · Q · cos φ · η",
        nameBg = "AC мощности, Фактор на мощността и КПД",
        nameEn = "Apparent/Reactive Power, Power Factor & Efficiency",
        unitName = "VA, var, безразмерни (%)",
        unitSymbol = "VA, var, %",
        accentHex = 0xFFDB2777,
        meaning = "При AC пълната мощност S [VA] се дели на полезна активна P [W] и реактивна Q [var] (поддържаща магнитните/електричните полета). cos φ = P/S показва колко ефективно ползваме мрежата, а КПД η = P_пол/P_вх — колко от енергията не се губи в топлина.",
        analogy = "Чаша бира: течността е активната мощност P (полезната), пяната е реактивната Q, а цялата чаша е пълната S!",
        formulas = "S = √(P² + Q²) = U·I   |   cos φ = P / S   |   η = P_вал / P_ел",
        measurement = "Анализатор на мрежата / косинусфиметър.",
        realWorldValues = listOf(
            "Нагревател (чисто R): cos φ = 1,00",
            "Асинхронен двигател: cos φ ≈ 0,80–0,88, η ≈ 0,85–0,94",
            "Норма за промишлени предприятия (без глоби): cos φ ≥ 0,95"
        ),
        examTrap = "Запомни ТРИТЕ различни единици: P във [W], Q във [var], S във [VA]! А при двигател винаги дели P_вал на η!"
    )
)

@Composable
fun ElectricalValuesSlideDeck(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { electricalValueSlides.size })
    val scope = rememberCoroutineScope()

    Card(
        modifier = modifier.fillMaxWidth(),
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
                Text(
                    "Слайд по слайд: Всяка величина",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = GoldAccent, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "${pagerState.currentPage + 1} / ${electricalValueSlides.size}",
                        color = NavyPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Quick-jump symbol strip for all 19 electrical quantities
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                electricalValueSlides.forEachIndexed { idx, item ->
                    val isSelected = pagerState.currentPage == idx
                    FilterChip(
                        selected = isSelected,
                        onClick = { scope.launch { pagerState.animateScrollToPage(idx) } },
                        label = {
                            Text(
                                item.shortChip,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(item.accentHex),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1).toFloat() / electricalValueSlides.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(electricalValueSlides[pagerState.currentPage].accentHex)
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val v = electricalValueSlides[page]
                val accent = Color(v.accentHex)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Hero Symbol & Unit Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(NavyPrimary, accent)))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color(0x28FFFFFF),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, GoldAccent)
                            ) {
                                Text(
                                    v.symbol,
                                    color = GoldAccent,
                                    fontSize = if (v.symbol.length <= 2) 34.sp else 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    v.nameBg,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    v.nameEn,
                                    color = Color(0xFFDBEAFE),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(Modifier.height(6.dp))
                                Surface(color = GoldAccent, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        "Единица: ${v.unitName} [${v.unitSymbol}]",
                                        color = NavyPrimary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Physical meaning
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Science, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Физичен смисъл", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                        }
                        Text(v.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    // Everyday analogy
                    Surface(
                        color = GreenSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GreenSuccess.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp)) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Аналогия от живота", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF14532D))
                                Text(v.analogy, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF14532D))
                            }
                        }
                    }

                    // Formulas
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Основни формули", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                v.formulas,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // How to measure
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Как се измерва?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text(v.measurement, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    // Real-world values
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Реални стойности от практиката:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        v.realWorldValues.forEach { rw ->
                            Row {
                                Text("• ", color = accent, fontWeight = FontWeight.Bold)
                                Text(rw, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // Exam trap warning
                    Surface(
                        color = RedSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RedAlert.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = RedAlert, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(v.examTrap, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF7F1D1D))
                        }
                    }
                }
            }

            SlidePagerNavRow(
                currentPage = pagerState.currentPage,
                pageCount = electricalValueSlides.size,
                onPrev = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
                onNext = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(electricalValueSlides.lastIndex)) } }
            )
        }
    }
}

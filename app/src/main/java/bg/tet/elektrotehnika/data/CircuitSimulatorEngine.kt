package bg.tet.elektrotehnika.data

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sqrt

enum class PowerSourceType(
    val id: String,
    val label: String,
    val voltage: Double,
    val isAc: Boolean,
    val freqHz: Double,
    val internalR: Double
) {
    USB_5V("usb5", "5 V DC (USB)", 5.0, false, 0.0, 0.2),
    BATTERY_12V("bat12", "12 V DC (Батерия)", 12.0, false, 0.0, 0.5),
    BATTERY_24V("bat24", "24 V DC (Акумулатор)", 24.0, false, 0.0, 0.5),
    MAINS_230V("ac230", "230 V AC / 50 Hz", 230.0, true, 50.0, 0.4)
}

enum class ChainPartType(
    val symbol: String,
    val nameBg: String,
    val shortDesc: String,
    val formulaHint: String,
    val requiredLessonId: String,
    val requiredLessonLabel: String,
    val defaultValue: Double,
    val unit: String,
    val minValue: Double = 0.0,
    val maxValue: Double = 0.0
) {
    SWITCH(
        symbol = "S",
        nameBg = "Ключ",
        shortDesc = "Прекъсва или затваря електрическата верига. Без затворена верига ток НЕ тече.",
        formulaHint = "Отворен → I = 0 A  |  Затворен → R ≈ 0 Ω",
        requiredLessonId = "l01c_intro_conductors",
        requiredLessonLabel = "Урок 3: Проводници и ток",
        defaultValue = 1.0, // 1.0 = closed, 0.0 = open
        unit = ""
    ),
    FUSE(
        symbol = "F",
        nameBg = "Предпазител",
        shortDesc = "Стопява се и прекъсва веригата, ако токът надвиши номинала му — пази кабелите от пожар! (230 V MCB и 12 V авто ISO 8820).",
        formulaHint = "Изгаря при I > I_ном  |  12 V: 10 A червен, 15 A син, 20 A жълт",
        requiredLessonId = "l23b_safety_fuses",
        requiredLessonLabel = "Урок 27: Предпазители и 12 V авто",
        defaultValue = 2.0,
        unit = "A",
        minValue = 0.5,
        maxValue = 30.0
    ),
    RELAY_12V(
        symbol = "K",
        nameBg = "Реле 12 V (30–87)",
        shortDesc = "Електромеханичен авто ключ: слаб ток (0,15 A) през бобината 85–86 затваря силовия контакт 30–87 за големи товари (до 40 A)!",
        formulaHint = "Бобина: 85 (−), 86 (+12 V)  |  Силова верига: 30 → 87 (NO)",
        requiredLessonId = "l23c_relays_12v",
        requiredLessonLabel = "Урок 28: 12 V релета (85–86–30–87)",
        defaultValue = 1.0, // toggleState: true = coil energized (30-87 closed), false = open
        unit = ""
    ),
    RESISTOR(
        symbol = "R",
        nameBg = "Резистор",
        shortDesc = "Ограничава тока по закона на Ом и преобразува електрическата енергия в топлина.",
        formulaHint = "I = U / R  |  U_R = I · R  |  P = I² · R",
        requiredLessonId = "l06_mod2_ohm_wire",
        requiredLessonLabel = "Урок 9: Закон на Ом",
        defaultValue = 100.0,
        unit = "Ω",
        minValue = 5.0,
        maxValue = 1000.0
    ),
    PARALLEL_RESISTORS(
        symbol = "R‖R",
        nameBg = "Паралелни R₁‖R₂",
        shortDesc = "Два еднакви резистора в паралел: общото съпротивление пада наполовина (R/2), а токът се дели!",
        formulaHint = "R_общ = R / 2  |  I_общ = I₁ + I₂",
        requiredLessonId = "l07_mod2_series_parallel",
        requiredLessonLabel = "Урок 10: Последователни и паралелни",
        defaultValue = 20.0, // each branch value
        unit = "Ω",
        minValue = 4.0,
        maxValue = 500.0
    ),
    LAMP(
        symbol = "HL",
        nameBg = "Лампа (12 V)",
        shortDesc = "Осветителен товар (номинал 12 V / 24 W, R ≈ 6 Ω). Над 18 V нишката изгаря!",
        formulaHint = "R = U² / P ≈ 6 Ω  |  P = U · I",
        requiredLessonId = "l09_mod2_power_resistors",
        requiredLessonLabel = "Урок 12: Мощност и Джаул–Ленц",
        defaultValue = 6.0,
        unit = "Ω",
        minValue = 6.0,
        maxValue = 6.0
    ),
    LED(
        symbol = "LED",
        nameBg = "Светодиод (LED)",
        shortDesc = "Светва при ~2,0 V и безопасен ток 15–20 mA. ВИНАГИ иска последователен резистор R = (U − 2)/0,02!",
        formulaHint = "R_LED = (U_захр − U_LED) / I_LED",
        requiredLessonId = "l11_mod3_gas_semiconductors",
        requiredLessonLabel = "Урок 14: Полупроводници и LED",
        defaultValue = 2.0,
        unit = "V"
    ),
    DIODE(
        symbol = "VD",
        nameBg = "Диод (p–n)",
        shortDesc = "Пропуска ток само в права посока (пад ~0,7 V). В обратна посока спира постоянния ток!",
        formulaHint = "Права посока: U_D ≈ 0,7 V  |  Обратна: I = 0",
        requiredLessonId = "l11_mod3_gas_semiconductors",
        requiredLessonLabel = "Урок 14: Полупроводници и LED",
        defaultValue = 1.0, // 1.0 = forward, 0.0 = reverse
        unit = ""
    ),
    CAPACITOR(
        symbol = "C",
        nameBg = "Кондензатор",
        shortDesc = "Натрупва заряд в ел. поле. При постоянен ток (DC) след 5·τ СПИРА тока; при AC пропуска с X_C = 1/(2πfC)!",
        formulaHint = "DC: I = 0 (отворен)  |  AC: X_C = 1 / (2π·f·C)",
        requiredLessonId = "l05_mod1_capacitors",
        requiredLessonLabel = "Урок 8: Кондензатори и RC",
        defaultValue = 100.0, // uF
        unit = "μF",
        minValue = 10.0,
        maxValue = 1000.0
    ),
    INDUCTOR(
        symbol = "L",
        nameBg = "Бобина",
        shortDesc = "Натрупва енергия в магнитно поле. При DC има почти 0 Ω, а при AC създава съпротивление X_L = 2π·f·L!",
        formulaHint = "DC: X_L = 0 Ω  |  AC: X_L = 2π · f · L",
        requiredLessonId = "l15_mod5_transformer",
        requiredLessonLabel = "Урок 18: Самоиндукция и трансформатор",
        defaultValue = 100.0, // mH
        unit = "mH",
        minValue = 10.0,
        maxValue = 500.0
    ),
    AMMETER(
        symbol = "A",
        nameBg = "Амперметър",
        shortDesc = "Измерва тока I в ампери. Включва се ВИНАГИ ПОСЛЕДОВАТЕЛНО в клона (има почти 0 Ω)!",
        formulaHint = "Последователно в клона · R_A ≈ 0,05 Ω",
        requiredLessonId = "l02_mod0_units",
        requiredLessonLabel = "Урок 5: IEC символи и уреди",
        defaultValue = 0.05,
        unit = "Ω"
    ),
    VOLTMETER_SERIES(
        symbol = "V",
        nameBg = "Волтметър (в редица!)",
        shortDesc = "Волтметърът има огромно съпротивление (10 MΩ) и се включва ПАРАЛЕЛНО на товара — НЕ последователно!",
        formulaHint = "ПАРАЛЕЛНО на елемента · R_V ≈ 10 MΩ",
        requiredLessonId = "l02_mod0_units",
        requiredLessonLabel = "Урок 5: IEC символи и уреди",
        defaultValue = 10_000_000.0,
        unit = "Ω"
    )
}

data class ChainSlot(
    val uid: String,
    val type: ChainPartType,
    val value: Double = type.defaultValue,
    val toggleState: Boolean = true // Switch: true=closed; Diode: true=forward
)

enum class HintSeverity { CRITICAL, WARNING, KNOWLEDGE }

data class RedHintBalloon(
    val id: String,
    val title: String,
    val message: String,
    val formula: String? = null,
    val severity: HintSeverity = HintSeverity.CRITICAL,
    val lessonId: String? = null,
    val lessonLabel: String? = null,
    val quickFixLabel: String? = null,
    val quickFixAction: String? = null // e.g. "ADD_LED_RESISTOR", "FLIP_DIODE", "CLOSE_SWITCH", "REMOVE_VOLTMETER", "ADD_RESISTOR"
)

enum class CircuitStatus { OK, OPEN, BLOCKED, WARNING, DANGER }

data class CircuitSimulationResult(
    val status: CircuitStatus,
    val statusLabel: String,
    val totalResistanceOhm: Double,
    val totalReactanceOhm: Double,
    val totalImpedanceOhm: Double,
    val currentAmp: Double,
    val totalPowerWatt: Double,
    val lampBrightness: Float, // 0f..1f, >1f means burned out
    val lampBurned: Boolean,
    val ledLit: Boolean,
    val ledBurned: Boolean,
    val fuseBlown: Boolean,
    val redHints: List<RedHintBalloon>
)

data class BuildChallenge(
    val id: String,
    val title: String,
    val goal: String,
    val check: (PowerSourceType, List<ChainSlot>, CircuitSimulationResult) -> Boolean
)

object CircuitSimulatorEngine {

    val challenges: List<BuildChallenge> = listOf(
        BuildChallenge(
            id = "ch_led_safe",
            title = "1. Безопасна LED верига",
            goal = "Светни светодиод (LED) безопасно (без да изгори!) с DC източник и подходящ резистор.",
            check = { src, slots, res ->
                !src.isAc && slots.any { it.type == ChainPartType.LED } && res.ledLit && !res.ledBurned && !res.fuseBlown && res.status == CircuitStatus.OK
            }
        ),
        BuildChallenge(
            id = "ch_lamp_protected",
            title = "2. Защитена лампа с уред",
            goal = "Захрани 12 V лампа през затворен Ключ (S), Предпазител (F) и Амперметър (A) без грешки.",
            check = { _, slots, res ->
                slots.any { it.type == ChainPartType.LAMP } &&
                    slots.any { it.type == ChainPartType.SWITCH && it.toggleState } &&
                    slots.any { it.type == ChainPartType.FUSE } &&
                    slots.any { it.type == ChainPartType.AMMETER } &&
                    !res.lampBurned && !res.fuseBlown && res.lampBrightness > 0.4f && res.status == CircuitStatus.OK
            }
        ),
        BuildChallenge(
            id = "ch_ac_capacitor",
            title = "3. Кондензатор на променлив ток",
            goal = "Накарай ток да протече през Кондензатор (C), като избереш AC 230 V / 50 Hz и добавиш резистор.",
            check = { src, slots, res ->
                src.isAc && slots.any { it.type == ChainPartType.CAPACITOR } && res.currentAmp > 0.05 && res.status != CircuitStatus.DANGER
            }
        ),
        BuildChallenge(
            id = "ch_target_1a",
            title = "4. Точен ток ~1 A (0,8–1,2 A)",
            goal = "Настрой източника и резисторите (или паралелен клон R‖R) така, че токът във веригата да е между 0,8 A и 1,2 A.",
            check = { _, _, res ->
                res.currentAmp in 0.8..1.2 && res.status == CircuitStatus.OK
            }
        ),
        BuildChallenge(
            id = "ch_car_relay",
            title = "5. 12 V авто реле + предпазител",
            goal = "Сглоби 12 V автомобилна схема: 12 V DC → Предпазител (F ≥ 3 A) → Реле 12 V (K ВКЛ) → Лампа (HL).",
            check = { src, slots, res ->
                src == PowerSourceType.BATTERY_12V &&
                    slots.any { it.type == ChainPartType.RELAY_12V && it.toggleState } &&
                    slots.any { it.type == ChainPartType.FUSE } &&
                    slots.any { it.type == ChainPartType.LAMP } &&
                    !res.lampBurned && !res.fuseBlown && res.status == CircuitStatus.OK
            }
        )
    )

    fun simulate(
        source: PowerSourceType,
        slots: List<ChainSlot>,
        completedLessons: Map<String, Boolean>
    ): CircuitSimulationResult {
        val hints = mutableListOf<RedHintBalloon>()

        // 1. Knowledge-gap red hint balloons for any component whose lesson isn't completed yet
        val distinctUnlearned = slots
            .map { it.type }
            .distinct()
            .filter { completedLessons[it.requiredLessonId] != true }

        distinctUnlearned.take(2).forEach { part ->
            val partLabel = if (part.nameBg.contains("(${part.symbol})")) part.nameBg else "${part.nameBg} (${part.symbol})"
            hints.add(
                RedHintBalloon(
                    id = "know_${part.name}",
                    title = "Неизучен елемент: $partLabel",
                    message = part.shortDesc,
                    formula = part.formulaHint,
                    severity = HintSeverity.KNOWLEDGE,
                    lessonId = part.requiredLessonId,
                    lessonLabel = part.requiredLessonLabel
                )
            )
        }

        // 2. Empty chain check
        if (slots.isEmpty()) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "empty_chain",
                    title = "Веригата е празна!",
                    message = "Добави поне един товар (напр. Резистор R, Лампа HL или LED + R) от лентата по-долу, за да сглобиш работеща електрическа верига.",
                    formula = "За ток трябват: Източник U + Затворена верига + Товар R",
                    severity = HintSeverity.WARNING,
                    lessonId = "l01c_intro_conductors",
                    lessonLabel = "Урок 3: Проводници и ток",
                    quickFixLabel = "Добави Резистор 10 Ω",
                    quickFixAction = "ADD_RESISTOR:10"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.OPEN,
                statusLabel = "Празна верига — добави елементи",
                totalResistanceOhm = 0.0,
                totalReactanceOhm = 0.0,
                totalImpedanceOhm = 0.0,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // 3. Open switch check
        val hasOpenSwitch = slots.any { it.type == ChainPartType.SWITCH && !it.toggleState }
        if (hasOpenSwitch) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "open_switch",
                    title = "Ключът (S) е отворен — I = 0 A!",
                    message = "Прекъснатата верига спира движението на електроните. Докосни ключа, за да го затвориш и да потече ток.",
                    formula = "Отворена верига → R = ∞ → I = 0 A",
                    severity = HintSeverity.WARNING,
                    lessonId = "l01c_intro_conductors",
                    lessonLabel = "Урок 3: Проводници и ток",
                    quickFixLabel = "Затвори ключа",
                    quickFixAction = "CLOSE_SWITCH"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.OPEN,
                statusLabel = "Отворена верига (Ключ ИЗКЛ)",
                totalResistanceOhm = Double.POSITIVE_INFINITY,
                totalReactanceOhm = 0.0,
                totalImpedanceOhm = Double.POSITIVE_INFINITY,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // 3b. 12 V Relay checks (open coil or wrong AC 230V source!)
        val hasRelay = slots.any { it.type == ChainPartType.RELAY_12V }
        if (hasRelay && source.isAc) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "relay_wrong_ac",
                    title = "Внимание: 12 V авто реле (K) на 230 V AC!",
                    message = "Стандартните автомобилни релета (DIN 72552) са проектирани за 12 V DC (до ~30 V DC)! При 230 V AC изолацията и контактите им не са безопасни. Превключи на 12 V DC!",
                    formula = "Авто реле = 12 V DC (бобина 85–86: 12 V / ~0,15 A)",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l23c_relays_12v",
                    lessonLabel = "Урок 28: 12 V релета",
                    quickFixLabel = "Смени на 12 V DC",
                    quickFixAction = "SWITCH_TO_12V"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.DANGER,
                statusLabel = "12 V реле не е за 230 V AC!",
                totalResistanceOhm = Double.POSITIVE_INFINITY,
                totalReactanceOhm = 0.0,
                totalImpedanceOhm = Double.POSITIVE_INFINITY,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }
        val hasOpenRelay = slots.any { it.type == ChainPartType.RELAY_12V && !it.toggleState }
        if (hasOpenRelay) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "relay_coil_off",
                    title = "Бобината на 12 V релето (85–86) е ИЗКЛЮЧЕНА!",
                    message = "Без управляващо напрежение 12 V на пинове 85–86, нормално отвореният контакт 30–87 стои прекъснат и силовата верига не получава ток! Включи бобината на релето!",
                    formula = "85–86 = 0 V → контакт 30–87 (NO) ОТВОРЕН → I = 0 A",
                    severity = HintSeverity.WARNING,
                    lessonId = "l23c_relays_12v",
                    lessonLabel = "Урок 28: 12 V релета",
                    quickFixLabel = "Захрани релето (ВКЛ)",
                    quickFixAction = "ENERGIZE_RELAY"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.OPEN,
                statusLabel = "Реле 12 V (30–87) отворено — бобината е ИЗКЛ",
                totalResistanceOhm = Double.POSITIVE_INFINITY,
                totalReactanceOhm = 0.0,
                totalImpedanceOhm = Double.POSITIVE_INFINITY,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // 4. Voltmeter wrongly placed in series!
        val hasSeriesVoltmeter = slots.any { it.type == ChainPartType.VOLTMETER_SERIES }
        if (hasSeriesVoltmeter) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "voltmeter_series",
                    title = "Грешка: Волтметър (V) е свързан ПОСЛЕДОВАТЕЛНО!",
                    message = "Волтметърът има огромно вътрешно съпротивление (~10 MΩ). Свързан последователно, той почти спира тока в цялата верига! Волтметърът се включва ВИНАГИ ПАРАЛЕЛНО на товара, а последователно се слага Амперметър (A).",
                    formula = "Волтметър = ПАРАЛЕЛНО  |  Амперметър = ПОСЛЕДОВАТЕЛНО",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l02_mod0_units",
                    lessonLabel = "Урок 5: IEC символи и уреди",
                    quickFixLabel = "Замени V с Амперметър A",
                    quickFixAction = "SWAP_V_TO_A"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.BLOCKED,
                statusLabel = "Токът е спрян от Волтметър (10 MΩ)!",
                totalResistanceOhm = 10_000_000.0,
                totalReactanceOhm = 0.0,
                totalImpedanceOhm = 10_000_000.0,
                currentAmp = source.voltage / 10_000_000.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // 5. Reversed diode on DC!
        val hasReversedDiode = !source.isAc && slots.any { it.type == ChainPartType.DIODE && !it.toggleState }
        if (hasReversedDiode) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "reverse_diode",
                    title = "Диодът (VD) е обърнат наобратно!",
                    message = "В обратна посока p–n преходът действа като преграда и блокира постоянния ток (I = 0 A). Обърни диода по посока на тока (+ → −)!",
                    formula = "Анод (+) → Катод (−) = пропуска  |  Обратно = спира",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l11_mod3_gas_semiconductors",
                    lessonLabel = "Урок 14: Полупроводници и диоди",
                    quickFixLabel = "Обърни диода правилно",
                    quickFixAction = "FLIP_DIODE"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.BLOCKED,
                statusLabel = "Блокиран от обратно свързан диод",
                totalResistanceOhm = Double.POSITIVE_INFINITY,
                totalReactanceOhm = 0.0,
                totalImpedanceOhm = Double.POSITIVE_INFINITY,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // 6. Capacitor in steady-state DC blocks current!
        val hasCapacitor = slots.any { it.type == ChainPartType.CAPACITOR }
        if (!source.isAc && hasCapacitor) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "cap_dc_block",
                    title = "Кондензаторът (C) спира постоянния ток (DC)!",
                    message = "В DC верига кондензаторът се зарежда за 5·τ = 5·R·C, след което действа като ОТВОРЕНА верига (I = 0 A) заради диелектрика между плочите му! Превключи на променлив ток (230 V AC), за да видиш как пропуска AC!",
                    formula = "DC: f = 0 → X_C = ∞ → I = 0 A  |  AC: X_C = 1/(2πfC)",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l05_mod1_capacitors",
                    lessonLabel = "Урок 8: Кондензатори и RC",
                    quickFixLabel = "Превключи на 230 V AC",
                    quickFixAction = "SWITCH_TO_AC"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.BLOCKED,
                statusLabel = "Кондензаторът спря DC тока (зареден)",
                totalResistanceOhm = Double.POSITIVE_INFINITY,
                totalReactanceOhm = Double.POSITIVE_INFINITY,
                totalImpedanceOhm = Double.POSITIVE_INFINITY,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // 7. Compute total R, XL, XC, forward drops (LED / Diode)
        var loadR = 0.0
        var totalXL = 0.0
        var totalXC = 0.0
        var forwardDropV = 0.0
        val omega = 2.0 * PI * source.freqHz

        val hasLed = slots.any { it.type == ChainPartType.LED }
        val hasLamp = slots.any { it.type == ChainPartType.LAMP }
        val hasDiode = slots.any { it.type == ChainPartType.DIODE }
        val minFuseRating = slots.filter { it.type == ChainPartType.FUSE }.minOfOrNull { it.value }

        slots.forEach { slot ->
            when (slot.type) {
                ChainPartType.RESISTOR -> loadR += slot.value
                ChainPartType.PARALLEL_RESISTORS -> loadR += slot.value / 2.0 // R || R = R/2
                ChainPartType.LAMP -> loadR += slot.value // ~6 Ohm
                ChainPartType.AMMETER -> loadR += 0.05
                ChainPartType.FUSE -> loadR += 0.05
                ChainPartType.SWITCH -> loadR += 0.02
                ChainPartType.RELAY_12V -> loadR += 0.03 // closed 30-87 power contact resistance
                ChainPartType.DIODE -> forwardDropV += 0.7
                ChainPartType.LED -> {
                    forwardDropV += 2.0
                    loadR += 15.0 // small dynamic resistance of LED junction
                }
                ChainPartType.CAPACITOR -> {
                    if (source.isAc && omega > 0.0) {
                        val cFarads = slot.value * 1e-6
                        totalXC += 1.0 / (omega * cFarads)
                    }
                }
                ChainPartType.INDUCTOR -> {
                    loadR += 1.0 // small winding resistance
                    if (source.isAc && omega > 0.0) {
                        val lHenry = slot.value * 1e-3
                        totalXL += omega * lHenry
                    }
                }
                ChainPartType.VOLTMETER_SERIES -> loadR += 10_000_000.0
            }
        }

        val totalR = source.internalR + loadR
        val netX = totalXL - totalXC
        val totalZ = hypot(totalR, netX).coerceAtLeast(0.05)

        // Check short circuit (no meaningful load resistance/impedance)
        val isShortCircuit = loadR < 0.5 && kotlin.math.abs(netX) < 0.5 && !hasLed && !hasLamp
        val isHalfWaveAc = source.isAc && hasDiode
        val effectiveU = when {
            isHalfWaveAc -> max(0.0, source.voltage - forwardDropV) / sqrt(2.0)
            source.isAc -> source.voltage
            else -> max(0.0, source.voltage - forwardDropV)
        }
        val rawCurrent = effectiveU / totalZ
        val rawPower = if (source.isAc) {
            val cosPhi = totalR / totalZ
            effectiveU * rawCurrent * cosPhi
        } else {
            source.voltage * rawCurrent
        }

        // LED on AC warning!
        if (source.isAc && hasLed) {
            hints.add(
                0,
                RedHintBalloon(
                    id = "led_on_ac",
                    title = "Опасност: LED директно на 230 V AC!",
                    message = "Светодиодът е полупроводников елемент за ниско DC напрежение (~2 V). Обратното пиково напрежение 325 V в мрежата ще го пробие мигновено!",
                    formula = "За LED ползвай 5 V / 12 V DC + резистор R = (U − 2)/0,02",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l11_mod3_gas_semiconductors",
                    lessonLabel = "Урок 14: Полупроводници и LED",
                    quickFixLabel = "Смени на 12 V DC",
                    quickFixAction = "SWITCH_TO_12V"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.DANGER,
                statusLabel = "LED изгоря на 230 V AC!",
                totalResistanceOhm = totalR,
                totalReactanceOhm = netX,
                totalImpedanceOhm = totalZ,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = true,
                fuseBlown = false,
                redHints = hints
            )
        }

        // Fuse blown check
        val fuseBlown = minFuseRating != null && rawCurrent > minFuseRating
        if (fuseBlown) {
            val safeTargetI = (minFuseRating!! * 0.7).coerceAtLeast(0.1)
            val neededR = ceil((effectiveU / safeTargetI) - totalR).coerceIn(10.0, 1000.0).toInt()
            hints.add(
                0,
                RedHintBalloon(
                    id = "fuse_blown",
                    title = "Предпазителят (${"%.1f".format(minFuseRating)} A) ИЗГОРЯ!",
                    message = "Токът достигна ${"%.2f".format(rawCurrent)} A, което надвиши номинала на предпазителя (${"%.1f".format(minFuseRating)} A). Предпазителят спаси веригата от пожар! Увеличи съпротивлението R или провери за късо съединение.",
                    formula = "I = U / Z = ${"%.2f".format(rawCurrent)} A > I_ном (${"%.1f".format(minFuseRating)} A)",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l23_safety_standards",
                    lessonLabel = "Урок 26: Безопасност и защити",
                    quickFixLabel = "Добави Резистор $neededR Ω",
                    quickFixAction = "ADD_RESISTOR:$neededR"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.DANGER,
                statusLabel = "Предпазителят изгоря! (I = ${"%.1f".format(rawCurrent)} A)",
                totalResistanceOhm = totalR,
                totalReactanceOhm = netX,
                totalImpedanceOhm = totalZ,
                currentAmp = 0.0,
                totalPowerWatt = 0.0,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = true,
                redHints = hints
            )
        }

        // Short circuit check (when no fuse saved it)
        if (isShortCircuit) {
            val safeR = if (source.isAc) 230 else 20
            hints.add(
                0,
                RedHintBalloon(
                    id = "short_circuit",
                    title = "КЪСО СЪЕДИНЕНИЕ! (Опасен ток ${"%.1f".format(rawCurrent)} A)",
                    message = "Във веригата няма товар (съпротивление R ≈ 0 Ω)! Токът се ограничава само от вътрешното съпротивление r на източника — кабелите ще се стопят и може да избухне пожар! Винаги слагай товар и предпазител.",
                    formula = "I_кс = E / r = ${"%.0f".format(source.voltage)} / ${"%.1f".format(source.internalR)} = ${"%.1f".format(rawCurrent)} A",
                    severity = HintSeverity.CRITICAL,
                    lessonId = "l06_mod2_ohm_wire",
                    lessonLabel = "Урок 9: Закон на Ом и късо съединение",
                    quickFixLabel = "Добави Резистор $safeR Ω",
                    quickFixAction = "ADD_RESISTOR:$safeR"
                )
            )
            return CircuitSimulationResult(
                status = CircuitStatus.DANGER,
                statusLabel = "КЪСО СЪЕДИНЕНИЕ! I = ${"%.1f".format(rawCurrent)} A",
                totalResistanceOhm = totalR,
                totalReactanceOhm = netX,
                totalImpedanceOhm = totalZ,
                currentAmp = rawCurrent,
                totalPowerWatt = rawPower,
                lampBrightness = 0f,
                lampBurned = false,
                ledLit = false,
                ledBurned = false,
                fuseBlown = false,
                redHints = hints
            )
        }

        // Half-wave rectification educational hint when Diode is used on AC
        if (isHalfWaveAc) {
            hints.add(
                RedHintBalloon(
                    id = "diode_on_ac",
                    title = "Диод на AC: Еднопътно изправяне!",
                    message = "Диодът пропуска само едната полувълна на 230 V AC (другата се спира). Ефективното напрежение пада до U/√2 ≈ ${"%.0f".format(effectiveU)} V, а мощността наполовина! За пълно DC изправяне се ползва мост на Грец (4 диода).",
                    formula = "U_еф = U_AC / √2 ≈ ${"%.0f".format(effectiveU)} V  |  P ≈ P_AC / 2",
                    severity = HintSeverity.WARNING,
                    lessonId = "l21_mod8_harmonics",
                    lessonLabel = "Урок 24: Изправители и хармоници"
                )
            )
        }

        // LED checks
        var ledLit = false
        var ledBurned = false
        if (hasLed) {
            val ledCount = slots.count { it.type == ChainPartType.LED }
            val neededV = ledCount * 2.0
            when {
                source.voltage < neededV -> {
                    hints.add(
                        0,
                        RedHintBalloon(
                            id = "led_low_v",
                            title = "Твърде ниско напрежение за LED!",
                            message = "Всеки светодиод изисква ~2,0 V прагово напрежение. Твоите $ledCount LED искат поне ${"%.0f".format(neededV)} V.",
                            formula = "U_захр ≥ ${"%.0f".format(neededV)} V",
                            severity = HintSeverity.WARNING,
                            lessonId = "l11_mod3_gas_semiconductors",
                            lessonLabel = "Урок 14: Полупроводници и LED"
                        )
                    )
                }
                rawCurrent > 0.032 -> {
                    ledBurned = true
                    val recR = ((source.voltage - neededV) / 0.020).coerceAtLeast(100.0)
                    hints.add(
                        0,
                        RedHintBalloon(
                            id = "led_burned",
                            title = "Светодиодът ИЗГОРЯ! (Ток ${"%.0f".format(rawCurrent * 1000)} mA > 30 mA)",
                            message = "Никога не включвай LED без достатъчно голям токоограничаващ резистор! Безопасният ток е 15–20 mA. За ${"%.0f".format(source.voltage)} V ти трябва резистор около ${"%.0f".format(recR)} Ω.",
                            formula = "R_LED = (U − U_LED) / 0,02 A ≈ ${"%.0f".format(recR)} Ω",
                            severity = HintSeverity.CRITICAL,
                            lessonId = "l11_mod3_gas_semiconductors",
                            lessonLabel = "Урок 14: Полупроводници и LED",
                            quickFixLabel = "Добави резистор ${"%.0f".format(recR)} Ω",
                            quickFixAction = "ADD_LED_RESISTOR"
                        )
                    )
                }
                rawCurrent < 0.003 -> {
                    hints.add(
                        0,
                        RedHintBalloon(
                            id = "led_dim",
                            title = "LED почти не свети (${"%.1f".format(rawCurrent * 1000)} mA)",
                            message = "Съпротивлението е твърде голямо — намали R, за да получиш 10–20 mA и ясна светлина.",
                            formula = "I = (U − 2 V) / R",
                            severity = HintSeverity.WARNING,
                            lessonId = "l11_mod3_gas_semiconductors",
                            lessonLabel = "Урок 14: Полупроводници и LED"
                        )
                    )
                }
                else -> {
                    ledLit = true
                }
            }
        }

        // Lamp checks (12 V / 24 W nominal, R = 6 Ohm -> nominal I = 2 A, U_lamp = I * 6)
        var lampBrightness = 0f
        var lampBurned = false
        if (hasLamp) {
            val uLamp = rawCurrent * 6.0
            if (uLamp > 18.0) {
                lampBurned = true
                hints.add(
                    0,
                    RedHintBalloon(
                        id = "lamp_burned",
                        title = "Лампата (12 V) ИЗГОРЯ! (Върху нея попаднаха ${"%.0f".format(uLamp)} V)",
                        message = "Напрежението върху 12-волтовата лампа е прекалено високо! Смени източника на 12 V DC или добави по-голям последователен резистор, който да поеме излишното напрежение.",
                        formula = "U_лампа = I · R_лампа = ${"%.1f".format(uLamp)} V > 18 V",
                        severity = HintSeverity.CRITICAL,
                        lessonId = "l09_mod2_power_resistors",
                        lessonLabel = "Урок 12: Мощност и Джаул–Ленц",
                        quickFixLabel = "Смени на 12 V DC",
                        quickFixAction = "SWITCH_TO_12V"
                    )
                )
            } else {
                lampBrightness = (uLamp / 12.0).toFloat().coerceIn(0f, 1.15f)
                if (uLamp < 3.5 && !hasLed) {
                    hints.add(
                        RedHintBalloon(
                            id = "lamp_dim",
                            title = "Лампата свети слабо (U_лампа ≈ ${"%.1f".format(uLamp)} V)",
                            message = "Твърде голяма част от напрежението пада върху другите елементи. Намали последователното R или вдигни напрежението до 12 V.",
                            formula = "Делител: U_лампа = U · R_лампа / R_общ",
                            severity = HintSeverity.WARNING,
                            lessonId = "l07_mod2_series_parallel",
                            lessonLabel = "Урок 10: Делител на напрежение"
                        )
                    )
                }
            }
        }

        val finalStatus = when {
            ledBurned || lampBurned -> CircuitStatus.DANGER
            hints.any { it.severity == HintSeverity.CRITICAL } -> CircuitStatus.DANGER
            hints.any { it.severity == HintSeverity.WARNING } -> CircuitStatus.WARNING
            else -> CircuitStatus.OK
        }

        val finalStatusLabel = when {
            ledBurned -> "Светодиодът изгоря — виж червената подсказка!"
            lampBurned -> "Лампата изгоря от високо напрежение!"
            finalStatus == CircuitStatus.OK && hasLed && ledLit -> "Отлично! LED свети безопасно (${"%.1f".format(rawCurrent * 1000)} mA)"
            finalStatus == CircuitStatus.OK && hasLamp -> "Отлично! Веригата работи нормално (${"%.2f".format(rawCurrent)} A)"
            finalStatus == CircuitStatus.OK -> "Веригата работи правилно! I = ${"%.2f".format(rawCurrent)} A"
            else -> "Работи с предупреждение — виж подсказките"
        }

        return CircuitSimulationResult(
            status = finalStatus,
            statusLabel = finalStatusLabel,
            totalResistanceOhm = totalR,
            totalReactanceOhm = netX,
            totalImpedanceOhm = totalZ,
            currentAmp = if (ledBurned || lampBurned) 0.0 else rawCurrent,
            totalPowerWatt = if (ledBurned || lampBurned) 0.0 else rawPower,
            lampBrightness = lampBrightness,
            lampBurned = lampBurned,
            ledLit = ledLit,
            ledBurned = ledBurned,
            fuseBlown = false,
            redHints = hints
        )
    }
}

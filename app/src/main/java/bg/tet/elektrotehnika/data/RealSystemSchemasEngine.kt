package bg.tet.elektrotehnika.data

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

enum class FullSystemSchemaKind(val label: String, val shortLabel: String) {
    APARTMENT("Цял апартамент (230 V)", "Апартамент"),
    GASOLINE_CAR("Бензинов автомобил (12 V)", "Бенз. кола"),
    ELECTRIC_CAR("Електромобил EV (400/800 V)", "Електромобил"),
    BULGARIA_GRID("Ел. мрежа България (ЕСО 400 kV)", "Ел. мрежа БГ")
}

data class SchemaSubsystemNote(
    val id: String,
    val title: String,
    val summary: String,
    val details: String
)

// ============================================================================
// 1. ENTIRE APARTMENT WIRING SCHEMA ENGINE (БДС HD 60364 / TN-S / 230 V AC)
// ============================================================================

enum class ApartmentBranch(
    val code: String,
    val title: String,
    val shortName: String,
    val nominalKw: Double,
    val mcbLabel: String,
    val cableSpec: String,
    val rcdProtected: Boolean,
    val isWetZone: Boolean
) {
    LIGHTING("К1", "Осветление (всички стаи + баня)", "Осветл.", 0.35, "MCB B10 (10 A)", "3 × 1,5 mm² СВТ/ПВ-А1", false, false),
    LIVING_SOCKETS("К2", "Контакти Хол и Спалня", "Хол/Спалня", 1.40, "MCB B16 + ДТЗ 1 (30 mA)", "3 × 2,5 mm² СВТ/ПВ-А1", true, false),
    KITCHEN_SOCKETS("К3", "Контакти Кухня (уреди + хладилник)", "Кухня", 2.20, "MCB B16 + ДТЗ 1 (30 mA)", "3 × 2,5 mm² СВТ/ПВ-А1", true, false),
    OVEN_HOB("К4", "Фурна и котлони (твърда връзка)", "Печка", 3.60, "MCB C25 / C32", "3 × 6,0 mm² (или 5×2,5 триф.)", false, false),
    BOILER("К5", "Бойлер 80 L + 2P ключ 20 A (Баня)", "Бойлер", 2.00, "RCBO B16 / 30 mA (Тип A)", "3 × 2,5 mm² СВТ/ПВ-А1", true, true),
    AIR_COND("К6", "Инверторен климатик (директен)", "Климатик", 1.15, "MCB C16 + ДТЗ 1 (Тип A)", "3 × 2,5 mm² СВТ/ПВ-А1", true, false),
    WASHER_BATH("К7", "Пералня / Сушилня (Мокро пом.)", "Пералня", 2.00, "MCB B16 + ДТЗ 2 (30 mA)", "3 × 2,5 mm² СВТ/ПВ-А1", true, true)
}

data class ApartmentSimResult(
    val activeBranches: Set<ApartmentBranch>,
    val branchCurrentsA: Map<ApartmentBranch, Double>,
    val totalPowerKw: Double,
    val totalCurrentAmp: Double,
    val mainBreakerAmp: Int,
    val mainBreakerTripped: Boolean,
    val wetRcdTripped: Boolean,
    val feederDropVolt: Double,
    val feederDropPct: Double,
    val cableTable: List<CableSpecLine>,
    val statusText: String,
    val isAlert: Boolean
)

// ============================================================================
// 2. ENTIRE GASOLINE (ICE) CAR ELECTRICAL SCHEMA ENGINE (12 V / 14.4 V DC)
// ============================================================================

enum class IceKeyPosition(val label: String, val shortLabel: String, val dinTerminal: String) {
    OFF("ИЗКЛ (0)", "ИЗКЛ", "Само Клема 30"),
    IGNITION_ON("Контакт (ACC + IGN)", "Контакт", "Клеми 30 + 15"),
    CRANKING("СТАРТЕР (Въртене)", "Стартер", "Клеми 30 + 15 + 50"),
    ENGINE_RUNNING("Работещ двигател", "Работи", "Алтернатор 14,2 V")
}

data class GasolineCarSimResult(
    val keyPos: IceKeyPosition,
    val systemVoltageV: Double,
    val batteryCurrentAmp: Double, // >0 = charging, <0 = discharging
    val alternatorCurrentAmp: Double,
    val starterCurrentAmp: Double,
    val ecuAndIgnitionAmp: Double,
    val accessoriesAmp: Double,
    val totalLoadAmp: Double,
    val ignitionSparkKv: Double,
    val alternatorFaultWarning: Boolean,
    val batteryRuntimeMin: Double?, // non-null when discharging on battery alone
    val canBusResistanceOhm: Double,
    val cableTable: List<CableSpecLine>,
    val statusText: String,
    val isAlert: Boolean
)

// ============================================================================
// 3. ENTIRE ELECTRIC CAR (EV) SCHEMA ENGINE (400 V / 800 V HV + 12 V LV)
// ============================================================================

enum class EvDriveMode(val label: String, val shortLabel: String) {
    DRIVE_ACCEL("Ускорение (Drive)", "Ускорение"),
    CRUISE("Круиз 90 km/h", "Круиз"),
    REGEN_BRAKE("Регенерация (Спиране)", "Реген."),
    AC_CHARGE("AC Зареждане (OBC 11 kW)", "AC 11 kW"),
    DC_FAST_CHARGE("DC Бързо (CCS2 150 kW)", "DC 150 kW")
}

data class ElectricCarSimResult(
    val hvVoltageNomV: Double,       // 400 V or 800 V
    val hvBusLiveVoltageV: Double,   // 0 V when HVIL/IMD fault opens contactors
    val hvBatteryPowerKw: Double,    // >0 = discharging to motor/HVAC, <0 = charging (regen/AC/DC)
    val hvBatteryCurrentAmp: Double, // signed (+ discharging, - charging)
    val motorMechPowerKw: Double,    // >0 drive, <0 regen, 0 parked/charging
    val inverterAcPhaseAmp: Double,  // 3-phase motor RMS phase current
    val obcPowerKw: Double,
    val dcChargerPowerKw: Double,
    val hvacHvPowerKw: Double,
    val dcDc12vPowerKw: Double,
    val lv12vCurrentAmp: Double,
    val hvCableLossWatt: Double,
    val contactorsClosed: Boolean,
    val hvilOrImdFault: Boolean,
    val chargeTime10to80Min: Double?,
    val cableTable: List<CableSpecLine>,
    val statusText: String,
    val isAlert: Boolean
)

// ============================================================================
// 4. ENTIRE BULGARIA NATIONAL POWER GRID ENGINE (ЕСО 400/220/110/20/0.4 kV)
// ============================================================================

enum class GridStorageState { CHARGING, DISCHARGING, IDLE }
enum class GridCrossBorderState { EXPORTING, IMPORTING, BALANCED, ISOLATED }

data class BulgariaGridSimResult(
    val nuclearMw: Double,
    val thermalMw: Double,
    val hydroMw: Double,
    val solarMw: Double,
    val windMw: Double,
    val totalGenerationMw: Double,
    val renewableSharePct: Double,
    val nationalLoadMw: Double,
    val gridLossesMw: Double,
    val storageMw: Double, // >0 = discharging into grid, <0 = charging BESS + PSHPP Chaira
    val storageState: GridStorageState,
    val netCrossBorderMw: Double, // >0 = EXPORT to neighbors, <0 = IMPORT from neighbors
    val crossBorderState: GridCrossBorderState,
    val frequencyHz: Double,
    val lineCurrent400kVAmp: Double, // equivalent 3-phase current for 1 000 MW at 400 kV vs 20 kV
    val substationStepCurrent20kVAmp: Double, // current for 20 MW city substation at 20 kV
    val residualImbalanceMw: Double,
    val cableTable: List<CableSpecLine>,
    val statusText: String,
    val isAlert: Boolean
)

object RealSystemSchemasEngine {
    private const val RHO_CU = 0.0175 // Ohm * mm^2 / m

    // ---------- 1. APARTMENT ----------

    val apartmentSubsystems: List<SchemaSubsystemNote> = listOf(
        SchemaSubsystemNote(
            "apt_panel",
            "Главно табло (АТ) и Защити",
            "Вход 3×10 mm² → Главен C40/C50 → SPD Тип 2 → Реле U → Шини N и PE",
            "От електромерното табло (ЕТ) влиза меден кабел 3×10 mm² (TN-S с отделни N и PE). В апартаментното табло първо стоят главният прекъсвач, катодният отводител SPD Тип 2 (срещу мълнии/пренапрежения) и реле за напрежение (изключва при < 190 V или > 255 V, напр. при прекъсната нула!)."
        ),
        SchemaSubsystemNote(
            "apt_rcd",
            "Селективност с 2 ДТЗ / RCBO",
            "Всяка ДТЗ има СОБСТВЕНА нулева шина N — никога не ги обединявай!",
            "Разделянето на таблото на отделни ДТЗ 30 mA (Тип A) или комбинирани RCBO за мокрите помещения (бойлер, пералня) гарантира, че при утечка в банята осветлението и хладилникът НЕ гаснат. Важно: след ДТЗ нулата N отива на отделна шина само за нейните кръгове; PE шината е обща."
        ),
        SchemaSubsystemNote(
            "apt_light",
            "Осветление и Девиаторен ключ",
            "3×1,5 mm² · B10 · Ключът ВИНАГИ прекъсва фазата L (кафяв)!",
            "При осветлението фазата L (кафяв) влиза в ключа и се връща като комутирана фаза (черен/кафяв) към лампата, а синята нула N и жълто-зеленият PE отиват директно на осветителното тяло. За управление от 2 места (коридор/спалня) се ползват два девиаторни ключа с 2 прехвърлящи жила между тях."
        ),
        SchemaSubsystemNote(
            "apt_bath",
            "Баня: Зони 0–1–2 и ДСУП",
            "ДТЗ 30 mA задължително · 2P ключ извън банята · IPX4/IP44",
            "По БДС HD 60364-7-701: Зона 0 (вътре във вана/душ — само SELV ≤ 12 V IPX7), Зона 1 (над душа до 2,25 m — само IPX4/IPX5 бойлер/вентилатор 12 V), Зона 2 (0,6 m около ваната — IPX4 без 230 V контакти). Всички метални тръби и ваната се свързват с жълто-зелен проводник 4 mm² към шината за изравняване на потенциалите (ДСУП)."
        )
    )

    fun simulateApartment(
        enabledBranches: Set<ApartmentBranch>,
        mainBreakerAmp: Int, // 32, 40, or 50
        bathroomLeakageFault: Boolean
    ): ApartmentSimResult {
        val u = 230.0
        val effectiveBranches = enabledBranches.filterNot { branch ->
            bathroomLeakageFault && branch.isWetZone
        }.toSet()

        val rawBranchCurrents = ApartmentBranch.entries.associateWith { branch ->
            if (branch in effectiveBranches) (branch.nominalKw * 1000.0) / u else 0.0
        }
        val rawTotalKw = effectiveBranches.sumOf { it.nominalKw }
        val rawTotalA = rawBranchCurrents.values.sum()
        val mainTripped = rawTotalA > mainBreakerAmp.toDouble()

        val liveCurrents = if (mainTripped) {
            ApartmentBranch.entries.associateWith { 0.0 }
        } else {
            rawBranchCurrents
        }
        val liveTotalA = if (mainTripped) 0.0 else rawTotalA
        val liveTotalKw = if (mainTripped) 0.0 else rawTotalKw

        // Main riser feeder: 20 m one-way (40 m two-wire) of 10 mm^2 copper from meter board
        val rFeeder = RHO_CU * 40.0 / 10.0
        val dropV = liveTotalA * rFeeder
        val dropPct = (dropV / u) * 100.0

        val status = when {
            mainTripped -> "ГЛАВНИЯТ ПРЕКЪСВАЧ C$mainBreakerAmp ИЗКЛЮЧИ! Сумарният ток достигна ${"%.1f".format(rawTotalA)} A (${"%.1f".format(rawTotalKw)} kW) > $mainBreakerAmp A — изключи част от мощните уреди или качи главния предпазител!"
            bathroomLeakageFault -> "ДТЗ 2 (30 mA Баня/Мокри) ИЗКЛЮЧИ за < 40 ms! Бойлерът и пералнята са обезопасени, а осветлението и кухнята ПРОДЪЛЖАВАТ да работят (селективност)!"
            liveTotalKw <= 0.01 -> "Всички кръгове в апартамента са изключени (0,0 kW · 0,0 A)."
            else -> "Апартаментът работи нормално: ${"%.2f".format(liveTotalKw)} kW · I_общ = ${"%.1f".format(liveTotalA)} A / $mainBreakerAmp A (пад в 10 mm²: ${"%.1f".format(dropV)} V)"
        }

        val table = listOf(
            CableSpecLine(
                "Главно захранване (ЕТ на етажа → Апартаментно табло)",
                "3 × 10,0 mm² твърд мед СВТ (или 5 × 6/10 mm² трифазно)",
                "L кафяв · N син · PE жълто-зелен (TN-S)",
                "Главен C$mainBreakerAmp + SPD Тип 2 + Реле за напрежение (190–255 V)"
            ),
            CableSpecLine(
                "К1: Осветление (всички стаи, коридор, баня)",
                "3 × 1,5 mm² СВТ / ПВ-А1 (до ключ 2×1,5 / девиатор 3×1,5)",
                "L кафяв (през ключа!) · N син · PE жълто-зелен",
                "MCB B10 (10 A · до 2,3 kW) — отделно от мокрите ДТЗ"
            ),
            CableSpecLine(
                "К2 & К3: Контакти Хол/Спалня и Кухня (Шуко 16 A)",
                "3 × 2,5 mm² СВТ / ПВ-А1 (макс. 6–8 контакта на кръг)",
                "L кафяв · N син · PE жълто-зелен",
                "MCB B16 (16 A) + обща ДТЗ 1 (40 A / 30 mA Тип A)"
            ),
            CableSpecLine(
                "К4: Ел. фурна и керамични котлони (твърда връзка)",
                "3 × 6,0 mm² (за пълна печка) или 3 × 4,0 mm² (до 5,5 kW)",
                "L кафяв · N син · PE жълто-зелен (клеморед, БЕЗ Шуко!)",
                "MCB C32 (за 6 mm²) или B25 (за 4 mm²) + ДТЗ 30 mA"
            ),
            CableSpecLine(
                "К5 & К7: Бойлер 80 L и Пералня (Баня / Мокри зони)",
                "3 × 2,5 mm² СВТ + ДСУП 4,0 mm² (изравняване потенциали)",
                "L кафяв · N син · PE жълто-зелен",
                "Отделна ДТЗ 2 (30 mA Тип A) или RCBO B16/30 mA + 2P ключ 20 A"
            ),
            CableSpecLine(
                "К6: Инверторен климатик (самостоятелен кръг)",
                "3 × 2,5 mm² (захранване) + 4 × 1,5 mm² гъвкав (комуникация)",
                "L кафяв · N син · S сигнал · PE жълто-зелен",
                "MCB C16 (крива C за компресор!) + ДТЗ 30 mA Тип A"
            )
        )

        return ApartmentSimResult(
            activeBranches = if (mainTripped) emptySet() else effectiveBranches,
            branchCurrentsA = liveCurrents,
            totalPowerKw = liveTotalKw,
            totalCurrentAmp = liveTotalA,
            mainBreakerAmp = mainBreakerAmp,
            mainBreakerTripped = mainTripped,
            wetRcdTripped = bathroomLeakageFault,
            feederDropVolt = dropV,
            feederDropPct = dropPct,
            cableTable = table,
            statusText = status,
            isAlert = mainTripped || bathroomLeakageFault
        )
    }

    // ---------- 2. GASOLINE (ICE) CAR ----------

    val gasolineCarSubsystems: List<SchemaSubsystemNote> = listOf(
        SchemaSubsystemNote(
            "ice_start",
            "Стартерна верига (Клема 50 · 150–250 A)",
            "Акумулатор 12 V → 35 mm² кабел → Шалтер → Стартер 1,4–2,0 kW",
            "При завъртане на ключа на позиция СТАРТ (Клема 50) малък ток (~15 A през реле) задейства електромагнитния шалтер на стартера. Той избутва зъбното колело (бендикса) към маховика и затваря масивен меден контакт, през който директно по 35 mm² кабел протичат 180–250 A!"
        ),
        SchemaSubsystemNote(
            "ice_alt",
            "Алтернатор + 6-диоден мост (14,2 V)",
            "3-фазен AC генератор → Изправител Грец → Регулатор на напрежението",
            "Двигателят върти 3-фазен синхронен генератор (алтернатор). Шест силови диода изправят променливия ток в постоянен, а електронният регулатор мени възбудителния ток в ротора така, че напрежението да е стабилно 14,0–14,4 V независимо дали двигателят е на 800 или 5 000 об/мин."
        ),
        SchemaSubsystemNote(
            "ice_ecu",
            "ECU, Запалване (30 kV) и Инжектори",
            "12 V → Бобини COP (25–35 kV искра) · Инжектори (упр. по маса) · Горивна помпа",
            "Компютърът ECU чете датчика на коляновия вал (CKP), дебитомера (MAF) и ламбда сондата. В точния милисекунден момент прекъсва тока в първичната намотка на запалителната бобина (COP) — по закона на Фарадей e = −L·ΔI/Δt във вторичната се индуцират ~30 000 V за искра на свещта!"
        ),
        SchemaSubsystemNote(
            "ice_can",
            "Бушонни табла (PDC/BCM) и CAN-Bus",
            "CAN-H + CAN-L усукана двойка · Два 120 Ω терминатора → общо 60 Ω!",
            "Вместо стотици отделни жици, ECU, ABS/ESP, Airbag, таблото и BCM обменят данни по 2 усукани проводника (CAN-High и CAN-Low, 500 kbps). В двата края на шината има резистори по 120 Ω в паралел — при изгасена кола мултицетът между пинове 6 и 14 на OBD-II буксата трябва да показва точно 60 Ω!"
        )
    )

    fun simulateGasolineCar(
        keyPos: IceKeyPosition,
        headlightsOn: Boolean,   // 110 W
        radiatorFanOn: Boolean,  // 240 W
        rearDefrostOn: Boolean,  // 320 W (defrost + cabin blower)
        audioOn: Boolean,        // 120 W
        alternatorFault: Boolean
    ): GasolineCarSimResult {
        val uBase = when {
            keyPos == IceKeyPosition.ENGINE_RUNNING && !alternatorFault -> 14.2
            keyPos == IceKeyPosition.CRANKING -> 10.4
            else -> 12.4
        }

        // Standby parasitic draw ~0.04 A when OFF (clock, alarm, ECU keep-alive)
        val ecuIgnA = when (keyPos) {
            IceKeyPosition.OFF -> 0.04
            IceKeyPosition.IGNITION_ON -> 6.5  // ECU + fuel pump priming + dash
            IceKeyPosition.CRANKING -> 10.0    // ECU + injectors + ignition coils + fuel pump
            IceKeyPosition.ENGINE_RUNNING -> 12.0 // ECU + 4x COP coils + injectors + fuel pump
        }
        val starterA = if (keyPos == IceKeyPosition.CRANKING) 185.0 else 0.0

        // During cranking, automotive X-relief relay drops heavy comfort loads (defrost/fan/headlights)
        val reliefCut = keyPos == IceKeyPosition.CRANKING
        val accWatts = buildList {
            if (headlightsOn && !reliefCut) add(110.0)
            if (radiatorFanOn && keyPos != IceKeyPosition.OFF && !reliefCut) add(240.0)
            if (rearDefrostOn && keyPos != IceKeyPosition.OFF && !reliefCut) add(320.0)
            if (audioOn && keyPos != IceKeyPosition.OFF) add(120.0)
        }.sum()
        val accA = accWatts / max(10.0, uBase)

        val totalLoadA = ecuIgnA + starterA + accA
        val altMaxA = 120.0
        val altWorking = keyPos == IceKeyPosition.ENGINE_RUNNING && !alternatorFault

        val altOutputA: Double
        val batCurrentA: Double // + charging, - discharging
        val liveVoltage: Double

        if (altWorking) {
            val chargeDemandA = 12.0 // recharging 12V battery after start
            altOutputA = (totalLoadA + chargeDemandA).coerceAtMost(altMaxA)
            batCurrentA = altOutputA - totalLoadA
            liveVoltage = if (batCurrentA >= 0.0) 14.2 else 12.8
        } else {
            altOutputA = 0.0
            batCurrentA = -totalLoadA
            // Battery voltage sags slightly under load
            liveVoltage = (uBase - (totalLoadA * 0.008)).coerceIn(9.8, 12.6)
        }

        val sparkKv = when (keyPos) {
            IceKeyPosition.CRANKING -> 26.0
            IceKeyPosition.ENGINE_RUNNING -> 30.0
            else -> 0.0
        }

        val altWarn = (keyPos == IceKeyPosition.IGNITION_ON) || (keyPos == IceKeyPosition.ENGINE_RUNNING && alternatorFault)
        // Estimate remaining runtime on 60 Ah battery (50% usable = 30 Ah) when discharging > 1 A
        val runtimeMin = if (batCurrentA < -1.0) (30.0 / abs(batCurrentA)) * 60.0 else null

        val status = when {
            keyPos == IceKeyPosition.ENGINE_RUNNING && alternatorFault ->
                "АВАРИЯ АЛТЕРНАТОР! Червената лампа свети — колата кара само на акумулатор (${"%.1f".format(liveVoltage)} V, ${"%.1f".format(-batCurrentA)} A, остават ~${"%.0f".format(runtimeMin ?: 0.0)} мин)!"
            keyPos == IceKeyPosition.CRANKING ->
                "СТАРТЕР ВЪРТИ (Клема 50): Пиков ток ${"%.0f".format(totalLoadA)} A по 35 mm² кабел! Релето X временно изключва консуматорите, U пада до ${"%.1f".format(liveVoltage)} V."
            keyPos == IceKeyPosition.ENGINE_RUNNING ->
                "Двигателят работи: Алтернаторът подава ${"%.1f".format(altOutputA)} A при ${"%.1f".format(liveVoltage)} V (зарежда батерията с +${"%.1f".format(batCurrentA)} A · искра 30 kV)!"
            keyPos == IceKeyPosition.IGNITION_ON ->
                "Контакт (Клема 15): ECU и горивната помпа са будни (${"%.1f".format(totalLoadA)} A от акумулатора) — завърти на СТАРТ!"
            else ->
                "Ключ ИЗКЛ (0): Активна е само Клема 30 (аларма/памет ECU: 40 mA). Батерия в покой: ${"%.1f".format(liveVoltage)} V."
        }

        val table = listOf(
            CableSpecLine(
                "Акумулатор (+) → Стартер & Маса (−) към двигател/купе",
                "25 – 35 mm² многожилен меден кабел (гъвкав)",
                "Червен (+30) · Черен/Кафяв (−31 маса купе)",
                "Директно (или пиро/MEGA 300 A) — пиков ток 150–300 A!"
            ),
            CableSpecLine(
                "Алтернатор (B+) → Акумулатор (+) · Зарядна линия",
                "16 – 25 mm² многожилен меден кабел (105 °C)",
                "Червен (силов B+) · Син/Зелен (възбуждане/LIN)",
                "MEGA / MIDI предпазител 125–150 A до акумулатора"
            ),
            CableSpecLine(
                "ECU, Запалителни бобини (COP) и Горивна помпа",
                "1,0 – 2,5 mm² авто кабел FLRY-B (тънка изолация)",
                "Клема 15 (+контакт) · Упр. по маса от ECU",
                "Главно реле + Реле помпа (15 A син) + Бушон бобини (15–20 A)"
            ),
            CableSpecLine(
                "Фарове, Перка радиатор (30 A) и Подгрев стъкло (30 A)",
                "2,5 – 4,0 mm² силови + 0,5 mm² управление към релета",
                "Клема 30→Реле→Товар (30–87) · Бобина (85–86)",
                "Ножови ISO 8820: 15 A син (фарове), 30 A зелен (перка/подгрев)"
            ),
            CableSpecLine(
                "CAN-Bus мрежа (ECU ↔ ABS/ESP ↔ Airbag ↔ BCM ↔ OBD-II)",
                "2 × 0,35 – 0,5 mm² усукана двойка (Twisted Pair)",
                "CAN-H (оранж/черен) · CAN-L (оранж/кафяв)",
                "Два крайни терминатора 120 Ω ‖ 120 Ω = 60 Ω (защита от смущения)"
            )
        )

        return GasolineCarSimResult(
            keyPos = keyPos,
            systemVoltageV = liveVoltage,
            batteryCurrentAmp = batCurrentA,
            alternatorCurrentAmp = altOutputA,
            starterCurrentAmp = starterA,
            ecuAndIgnitionAmp = ecuIgnA,
            accessoriesAmp = accA,
            totalLoadAmp = totalLoadA,
            ignitionSparkKv = sparkKv,
            alternatorFaultWarning = altWarn,
            batteryRuntimeMin = runtimeMin,
            canBusResistanceOhm = 60.0,
            cableTable = table,
            statusText = status,
            isAlert = (keyPos == IceKeyPosition.ENGINE_RUNNING && alternatorFault)
        )
    }

    // ---------- 3. ELECTRIC CAR (EV) ----------

    val electricCarSubsystems: List<SchemaSubsystemNote> = listOf(
        SchemaSubsystemNote(
            "ev_hv_pack",
            "HV Батерия, BMS, Pre-Charge и Пиропредпазител",
            "400 V / 800 V DC (IT изолирана) · 75 kWh · Главни контактори + Pre-Charge",
            "HV батерията е галванично ОТДЕЛЕНА от купето (IT система — нито (+) нито (−) е на маса!). При старт първо се затваря Pre-Charge релето през ~50 Ω резистор за ~0,5 s, за да зареди плавно големите кондензатори в инвертора; после затварят главните HV контактори. При катастрофа пиропредпазителят (Pyrofuse) разкъсва шината за < 2 ms!"
        ),
        SchemaSubsystemNote(
            "ev_inverter",
            "SiC Инвертор (DC ↔ 3-фазен AC) и Мотор",
            "Двупосочен: Ускорение (DC→3ф AC) и Регенерация (3ф AC→DC)",
            "Инверторът с 6 IGBT или SiC MOSFET транзистора превръща постоянния HV ток в 3-фазен променлив с променлива честота (0–800 Hz) за синхронния тягов двигател (PMSM). При отпускане на педала моторът става 3-фазен генератор и връща 20–70 kW обратно през инвертора в батерията!"
        ),
        SchemaSubsystemNote(
            "ev_charge",
            "Зареждане: AC (OBC 11 kW) vs DC (CCS2 150+ kW)",
            "Type 2 AC минава през бордовия OBC · CCS2 DC влиза директно в батерията!",
            "У дома (Wallbox 11 kW, 3×16 A) променливият ток минава през бордовото зарядно OBC (AC→DC). На бърза станция (CCS2 DC 150–350 kW) станцията сама изправя тока и комуникира с BMS по PLC/CAN — DC контакторите пращат тока директно в батерията (10→80 % за ~20–30 мин)!"
        ),
        SchemaSubsystemNote(
            "ev_safety",
            "800 V предимство, 12 V DC–DC и HVIL/IMD",
            "Оранжеви HV кабели (ISO 6469) · HVIL защитна верига · DC–DC 400V→14,2V",
            "При еднаква мощност 200 kW, 800 V системата носи ПОЛОВИН ток (250 A вместо 500 A) и има 4× по-малки кабелни загуби (P = I²·R)! Всички кабели над 60 V DC са ярко ОРАНЖЕВИ и екранирани. HVIL е тънка контролна жица през всеки оранжев куплунг — разкачиш ли куплунг, BMS отваря контакторите веднага. DC–DC преобразувателят замества алтернатора и захранва 12 V мрежата."
        )
    )

    fun simulateElectricCar(
        is800V: Boolean,
        mode: EvDriveMode,
        driveOrChargePowerKw: Double, // slider: 10..200 kW (used for Drive/Regen/DC)
        hvacKw: Double,               // 0..5 kW (Heat pump / PTC heater)
        hvilOrImdFault: Boolean
    ): ElectricCarSimResult {
        val vNom = if (is800V) 800.0 else 400.0
        val dcDcKw = 0.65 // 12V electronics, BMS, screens, lights, pumps (~46 A @ 14.2 V)
        val lv12vA = (dcDcKw * 1000.0) / 14.2

        if (hvilOrImdFault) {
            return ElectricCarSimResult(
                hvVoltageNomV = vNom,
                hvBusLiveVoltageV = 0.0,
                hvBatteryPowerKw = 0.0,
                hvBatteryCurrentAmp = 0.0,
                motorMechPowerKw = 0.0,
                inverterAcPhaseAmp = 0.0,
                obcPowerKw = 0.0,
                dcChargerPowerKw = 0.0,
                hvacHvPowerKw = 0.0,
                dcDc12vPowerKw = 0.0,
                lv12vCurrentAmp = lv12vA, // 12V aux battery keeps BMS/hazards alive!
                hvCableLossWatt = 0.0,
                contactorsClosed = false,
                hvilOrImdFault = true,
                chargeTime10to80Min = null,
                cableTable = buildEvCableTable(is800V),
                statusText = "HV ЗАЩИТА ЗАДЕЙСТВАНА (HVIL / IMD)! BMS отвори главните контактори — оранжевата шина е на 0 V (безопасно!). Само 12 V акумулаторът захранва аварийните светлини и диагностиката.",
                isAlert = true
            )
        }

        val invEff = 0.95
        val motorMechKw: Double
        val obcKw: Double
        val dcChgKw: Double
        val hvBatKw: Double // + discharging, - charging
        val chargeTimeMin: Double?

        when (mode) {
            EvDriveMode.DRIVE_ACCEL -> {
                motorMechKw = driveOrChargePowerKw.coerceIn(10.0, 220.0)
                obcKw = 0.0
                dcChgKw = 0.0
                hvBatKw = (motorMechKw / invEff) + hvacKw + dcDcKw
                chargeTimeMin = null
            }
            EvDriveMode.CRUISE -> {
                motorMechKw = 18.0
                obcKw = 0.0
                dcChgKw = 0.0
                hvBatKw = (motorMechKw / invEff) + hvacKw + dcDcKw
                chargeTimeMin = null
            }
            EvDriveMode.REGEN_BRAKE -> {
                val regenMech = driveOrChargePowerKw.coerceIn(10.0, 75.0)
                motorMechKw = -regenMech
                obcKw = 0.0
                dcChgKw = 0.0
                hvBatKw = -(regenMech * 0.88) + hvacKw + dcDcKw
                chargeTimeMin = null
            }
            EvDriveMode.AC_CHARGE -> {
                motorMechKw = 0.0
                obcKw = 11.0 // 3-phase 400V / 16A AC Type 2
                dcChgKw = 0.0
                hvBatKw = -(obcKw * 0.93) + hvacKw + dcDcKw
                val netChargeKw = max(0.5, -hvBatKw)
                // 75 kWh pack: 10% -> 80% = 52.5 kWh
                chargeTimeMin = (52.5 / netChargeKw) * 60.0
            }
            EvDriveMode.DC_FAST_CHARGE -> {
                motorMechKw = 0.0
                obcKw = 0.0
                dcChgKw = driveOrChargePowerKw.coerceIn(50.0, if (is800V) 250.0 else 150.0)
                hvBatKw = -(dcChgKw * 0.97) + hvacKw + dcDcKw
                val netChargeKw = max(1.0, -hvBatKw)
                chargeTimeMin = (52.5 / netChargeKw) * 60.0
            }
        }

        val hvCurrentA = (hvBatKw * 1000.0) / vNom
        // 3-phase PMSM approximate RMS phase current: P_el = sqrt(3) * U_ll_ac * I_ph * cosPhi (U_ll_ac ~ 0.65 * Vdc)
        val uMotorLl = vNom * 0.65
        val motorAcA = if (abs(motorMechKw) > 0.1) {
            (abs(motorMechKw) * 1000.0) / (sqrt(3.0) * uMotorLl * 0.92)
        } else 0.0

        // HV orange cable loss (6 m total +/- path: 50 mm^2 for 400V, 35 mm^2 for 800V -> still much lower loss at 800V!)
        val hvCableMm2 = if (is800V) 35.0 else 50.0
        val rHvCable = RHO_CU * 6.0 / hvCableMm2
        val hvLossW = hvCurrentA * hvCurrentA * rHvCable

        val status = when (mode) {
            EvDriveMode.DRIVE_ACCEL -> "УСКОРЕНИЕ (${vNom.toInt()} V): Батерията отдава ${"%.1f".format(hvBatKw)} kW (${"%.0f".format(hvCurrentA)} A DC) → SiC Инвертор → 3-фазен мотор (${"%.0f".format(motorAcA)} A/фаза)!"
            EvDriveMode.CRUISE -> "КРУИЗ 90 km/h (${vNom.toInt()} V): Икономичен ход ${"%.1f".format(hvBatKw)} kW (${"%.1f".format(hvCurrentA)} A DC · КПД на инвертора 95 %)."
            EvDriveMode.REGEN_BRAKE -> "РЕГЕНЕРАЦИЯ: Моторът работи като генератор и ВРЪЩА ${"%.1f".format(-hvBatKw)} kW (${"%.0f".format(abs(hvCurrentA))} A DC) обратно в HV батерията!"
            EvDriveMode.AC_CHARGE -> "AC ЗАРЕЖДАНЕ (Type 2 → OBC 11 kW): Бордовото зарядно изправя 3×16 A AC в ${vNom.toInt()} V DC (${"%.1f".format(abs(hvCurrentA))} A) · 10→80 % ≈ ${"%.1f".format((chargeTimeMin ?: 0.0) / 60.0)} ч."
            EvDriveMode.DC_FAST_CHARGE -> "DC БЪРЗО ЗАРЕЖДАНЕ (CCS2 → директно в HV): ${"%.0f".format(dcChgKw)} kW (${"%.0f".format(abs(hvCurrentA))} A DC при ${vNom.toInt()} V · загуби кабел ${"%.0f".format(hvLossW)} W · 10→80 % ≈ ${"%.0f".format(chargeTimeMin ?: 0.0)} мин)!"
        }

        return ElectricCarSimResult(
            hvVoltageNomV = vNom,
            hvBusLiveVoltageV = vNom,
            hvBatteryPowerKw = hvBatKw,
            hvBatteryCurrentAmp = hvCurrentA,
            motorMechPowerKw = motorMechKw,
            inverterAcPhaseAmp = motorAcA,
            obcPowerKw = obcKw,
            dcChargerPowerKw = dcChgKw,
            hvacHvPowerKw = hvacKw,
            dcDc12vPowerKw = dcDcKw,
            lv12vCurrentAmp = lv12vA,
            hvCableLossWatt = hvLossW,
            contactorsClosed = true,
            hvilOrImdFault = false,
            chargeTime10to80Min = chargeTimeMin,
            cableTable = buildEvCableTable(is800V),
            statusText = status,
            isAlert = false
        )
    }

    private fun buildEvCableTable(is800V: Boolean): List<CableSpecLine> {
        val mainSize = if (is800V) "2 × 35 mm² (екраниран HV)" else "2 × 50 – 70 mm² (екраниран HV)"
        val motorSize = if (is800V) "3 × 25 mm² (U–V–W 3-фазен)" else "3 × 35 – 50 mm² (U–V–W 3-фазен)"
        val dcSize = if (is800V) "2 × 35 – 50 mm² (до 350 A)" else "2 × 70 mm² (до 500 A)"
        return listOf(
            CableSpecLine(
                "HV Батерия (${if (is800V) "800 V" else "400 V"}) → SiC Инвертор (DC шина)",
                mainSize,
                "ЯРКО ОРАНЖЕВ (ISO 6469) + плетен меден екран към шаси",
                "Пиропредпазител (Pyrofuse < 2 ms) + HV предпазител 400–500 A + Pre-Charge"
            ),
            CableSpecLine(
                "SiC Инвертор → 3-фазен тягов мотор (PMSM)",
                motorSize,
                "ЯРКО ОРАНЖЕВ (фази U, V, W) + резолвер за позиция на ротора",
                "Електронна защита в инвертора (desaturation < 5 μs) + HVIL"
            ),
            CableSpecLine(
                "CCS2 Порт → HV Батерия (DC бързо) & OBC (AC 11 kW)",
                "$dcSize (DC) · 5 × 2,5 mm² (AC Type 2)",
                "ОРАНЖЕВ (DC+/DC−) · CP/PP пилотни сигнали (IEC 61851)",
                "Отделни DC контактори + термични сензори в порта + IMD изолация"
            ),
            CableSpecLine(
                "HV Шина → Термопомпа / PTC нагревател & DC–DC (14,2 V)",
                "2 × 4,0 – 6,0 mm² екраниран HV кабел",
                "ЯРКО ОРАНЖЕВ (HV) → 16 mm² ЧЕРВЕН (12 V изход от DC–DC)",
                "HV предпазители 30–40 A (HRC 500–1000 V DC) + 12 V MIDI 150 A"
            ),
            CableSpecLine(
                "12 V LV система (BMS, Контактори, ABS, Светлини, Екрани)",
                "0,5 – 4,0 mm² авто кабели + CAN-FD / Automotive Ethernet",
                "Червен (+12 V) · Маса шаси (−) · Усукани двойки CAN",
                "12 V ножови бушони (ISO 8820) — без 12 V HV системата НЕ пали!"
            )
        )
    }

    // ---------- 4. BULGARIA NATIONAL POWER GRID (ЕСО / ЕРП / ENTSO-E) ----------

    val bulgariaGridSubsystems: List<SchemaSubsystemNote> = listOf(
        SchemaSubsystemNote(
            "bg_gen",
            "Електроцентрали (АЕЦ · ТЕЦ · ВЕЦ · ФЕЦ · ВяЕЦ)",
            "АЕЦ 2 000 MW (база) · ТЕЦ (регулируема) · ФЕЦ (ден) · ВяЕЦ (Добруджа) · ВЕЦ (резерв)",
            "АЕЦ „Козлодуй“ (2×1 000 MW) дава стабилна базова енергия 24/7 (24 kV → 400 kV). ТЕЦ (Марица Изток и др.) и ВЕЦ поемат вечерните и зимните пикове. Соларните централи (ФЕЦ, над 3 500 MW инсталирани) произвеждат бурно по обяд, а вятърните (ВяЕЦ в Североизточна БГ, ~700 MW) допълват при ветровито време."
        ),
        SchemaSubsystemNote(
            "bg_substations",
            "Подстанции (400 → 110 → 20 → 0,4 kV)",
            "Повишаване за пренос (400 kV) → 3 стъпала на понижаване до 230 V в контакта!",
            "За да не изгори енергията в кабелите (P_заг = 3·I²·R), блоковите трансформатори при централите ВДИГАТ напрежението до 400 kV! После 3 нива подстанции го понижават: (1) Системна подстанция ЕСО 400→110 kV (автотрансформатори 250 MVA); (2) Разпределителна подстанция ЕРП 110→20 kV; (3) Квартален трафопост 20 kV → 400/230 V за дома!"
        ),
        SchemaSubsystemNote(
            "bg_storage",
            "Съхранение: Батерии BESS + ПАВЕЦ „Чаира“",
            "Поглъщат евтин обеден соларен излишък → отдават вечерния пик + 50,00 Hz контрол!",
            "Електричеството трябва да се ползва в секундата, в която е произведено — освен ако не се съхрани! Мегаватовите LiFePO₄ батерийни паркове (BESS, 100–500+ MW) реагират за под 1 секунда за стабилизиране на 50,00 Hz и прехвърлят обедното слънце към 19:00 ч. ПАВЕЦ „Чаира“ (~864 MW) е гигантска водна батерия: при излишък помпи вода нагоре, а в пика пуска турбините!"
        ),
        SchemaSubsystemNote(
            "bg_border",
            "Внос и Износ (ENTSO-E 400 kV връзки)",
            "Синхронни 400 kV коридори с Румъния, Гърция, Турция, Сърбия и С. Македония",
            "България е част от общата европейска синхронна зона ENTSO-E (всички генератори от Лисабон до София и Истанбул се въртят в синхрон на 50,00 Hz!). По 400 kV далекопроводи (Козлодуй–Цънцърени RO, Марица Изток–Неа Санта GR, Марица Изток–Хамитабат TR, София Запад–Ниш RS, Червена могила–Щип MK) изнасяме излишъка (особено по обяд/лятото) и внасяме при зимен пик или ремонт на блок!"
        ),
        SchemaSubsystemNote(
            "bg_freq",
            "Честота 50,00 Hz и диспечиране (ЕСО ЦДУ)",
            "Производство = Потребление ВСЯКА СЕКУНДА · Под 49,0 Hz сработва АЧР!",
            "Централното диспечерско управление (ЦДУ) на ЕСО следи честотата 50,00 Hz на живо. При недостиг турбините се забавят и честотата пада (< 49,95 Hz → пускат се BESS/ВЕЦ/внос); при излишък се ускоряват (> 50,05 Hz → зареждат се BESS/ПАВЕЦ/износ или се ограничават ФЕЦ). При срив под 49,0 Hz автоматиката АЧР изключва сектори, за да спаси страната от пълен блекaут!"
        )
    )

    fun simulateBulgariaGrid(
        nuclearMw: Double,             // АЕЦ Козлодуй: 0..2000 MW
        thermalMw: Double,             // ТЕЦ Марица Изток / др.: 0..2600 MW
        hydroMw: Double,               // ВЕЦ: 0..1200 MW
        solarMw: Double,               // ФЕЦ: 0..3800 MW
        windMw: Double,                // ВяЕЦ: 0..700 MW
        nationalLoadMw: Double,        // Потребление България: 2800..7200 MW
        storageEnabled: Boolean,       // BESS LiFePO4 + ПАВЕЦ Чаира (~1200 MW макс)
        interconnectorsEnabled: Boolean // 400 kV ENTSO-E Внос/Износ (RO/GR/TR/RS/MK, ~2200 MW)
    ): BulgariaGridSimResult {
        val totalGen = nuclearMw + thermalMw + hydroMw + solarMw + windMw
        val renewableGen = hydroMw + solarMw + windMw
        val renShare = if (totalGen > 1.0) (renewableGen / totalGen) * 100.0 else 0.0

        // National transmission & distribution technical losses (~6.5% of national load)
        val lossesMw = nationalLoadMw * 0.065
        val totalDemandWithLosses = nationalLoadMw + lossesMw

        // Raw power balance before storage & cross-border (>0 = surplus, <0 = deficit)
        val rawBalance = totalGen - totalDemandWithLosses

        // 1. Storage (BESS + PSHPP Chaira) responds first (up to 1000 MW charge / 1200 MW discharge)
        var storageMw = 0.0 // >0 discharging into grid, <0 charging from grid
        var remaining = rawBalance
        if (storageEnabled) {
            if (remaining > 40.0) {
                val chargeMw = remaining.coerceAtMost(1000.0)
                storageMw = -chargeMw
                remaining -= chargeMw
            } else if (remaining < -40.0) {
                val dischargeMw = (-remaining).coerceAtMost(1200.0)
                storageMw = dischargeMw
                remaining += dischargeMw
            }
        }
        val storageState = when {
            storageMw < -10.0 -> GridStorageState.CHARGING
            storageMw > 10.0 -> GridStorageState.DISCHARGING
            else -> GridStorageState.IDLE
        }

        // 2. ENTSO-E Cross-border 400 kV interconnectors (export surplus / import deficit up to 2200 MW)
        var crossBorderMw = 0.0 // >0 export, <0 import
        if (interconnectorsEnabled) {
            crossBorderMw = remaining.coerceIn(-2200.0, 2200.0)
            remaining -= crossBorderMw
        }
        val borderState = when {
            !interconnectorsEnabled -> GridCrossBorderState.ISOLATED
            crossBorderMw > 25.0 -> GridCrossBorderState.EXPORTING
            crossBorderMw < -25.0 -> GridCrossBorderState.IMPORTING
            else -> GridCrossBorderState.BALANCED
        }

        // 3. Grid Frequency 50.00 Hz (stiff when synchronized to ENTSO-E, sensitive in island mode!)
        val freqHz = if (interconnectorsEnabled && abs(remaining) < 5.0) {
            (50.00 + (rawBalance / 150_000.0)).coerceIn(49.95, 50.05)
        } else {
            // Island mode or saturated interconnectors: strong frequency swing!
            (50.00 + (remaining / 1200.0)).coerceIn(47.50, 52.00)
        }

        val isAlert = freqHz < 49.50 || freqHz > 50.50 || abs(remaining) > 150.0

        // Real 3-phase current comparison: national load on 400 kV backbone vs 20 MW city feeder at 20 kV
        val i400kV = (nationalLoadMw * 1_000_000.0) / (sqrt(3.0) * 400_000.0 * 0.95)
        val i20kVCity = (20_000_000.0) / (sqrt(3.0) * 20_000.0 * 0.95)

        val status = when {
            freqHz < 49.00 -> "КРИТИЧНО — ЧЕСТОТА ${"%.2f".format(freqHz)} Hz! Огромен недостиг (${"%.0f".format(-remaining)} MW) в островен режим → задейства се АЧР (принудително изключване на товари против блекaут)!"
            freqHz > 50.50 -> "ПРЕНАТОВАРЕНА ЧЕСТОТА ${"%.2f".format(freqHz)} Hz! Огромен излишък (${"%.0f".format(remaining)} MW) без износ/батерии → ЕСО принудително ограничава ФЕЦ/ВяЕЦ!"
            isAlert -> "ДИСБАЛАНС ${"%.0f".format(remaining)} MW (${"%.2f".format(freqHz)} Hz)! Включи BESS/ПАВЕЦ или ENTSO-E междусистемните линии!"
            borderState == GridCrossBorderState.EXPORTING -> "България ИЗНАСЯ ${"%.0f".format(crossBorderMw)} MW по 400 kV към съседите (GR/TR/RS/RO/MK) · ВЕИ дял ${"%.0f".format(renShare)} % · f = ${"%.2f".format(freqHz)} Hz!"
            borderState == GridCrossBorderState.IMPORTING -> "България ВНАСЯ ${"%.0f".format(-crossBorderMw)} MW от ENTSO-E, за да покрие товара (${"%.0f".format(nationalLoadMw)} MW) · f = ${"%.2f".format(freqHz)} Hz!"
            else -> "Перфектен национален баланс (${"%.0f".format(nationalLoadMw)} MW · f = ${"%.2f".format(freqHz)} Hz) · ВЕИ дял ${"%.0f".format(renShare)} %!"
        }

        val table = listOf(
            CableSpecLine(
                "Ниво 1: Преносна мрежа 400 kV (ЕСО ЕАД + Внос/Износ ENTSO-E)",
                "Въздушни далекопроводи 2× или 3× АС-400/500 mm² на фаза",
                "Високи стоманорешетъчни стълбове · фази L1–L2–L3 + мълниезащитни въжета",
                "SF₆ прекъсвачи 400 kV, дистанционна и диференциална релейна защита"
            ),
            CableSpecLine(
                "Ниво 2: Регионална ВН мрежа 220 kV / 110 kV (ЕСО)",
                "Алуминиево-стоманени проводници АС-185 / 240 / 300 mm²",
                "Системни подстанции 400→110 kV (автотрансформатори 250 MVA)",
                "Прекъсвачи 110 kV, катодни отводители, АПВ (автоматично повторно включване)"
            ),
            CableSpecLine(
                "Ниво 3: Разпределителна СрН мрежа 20 kV (ЕРП: Електрохолд / ЕВН / Енерго-Про)",
                "Градски XLPE кабели 3×185/240 mm² (под земя) или въздушни АС-70/95",
                "Подстанции 110→20 kV (трансформатори 25–40 MVA) до кварталите",
                "Вакуумни прекъсвачи 20 kV, земна защита, разединители"
            ),
            CableSpecLine(
                "Ниво 4: Квартален трафопост 20 kV → 0,4 kV (400 V / 230 V НН)",
                "Трансформатор 250–1 000 kVA (Δ/Yn) → кабели НН 4×150/240 mm² до блоковете",
                "L1 кафяв · L2 черен · L3 сив · PEN/N син · PE заземяване ≤ 4 Ω",
                "Стопяеми NH предпазители 250–630 A в ГРТ → 3×10 mm² към апартамента!"
            ),
            CableSpecLine(
                "Съхранение на енергия: BESS (Батерии LiFePO₄) и ПАВЕЦ „Чаира“",
                "Контейнерни батерии 1 500 V DC → инвертори PCS → трафо 20/110 kV",
                "Двупосочен поток: Зареждане при соларен пик ↔ Отдаване вечерта",
                "BMS + FCR честотна реакция (< 1 s) + пожарогасене и HV разединители"
            )
        )

        return BulgariaGridSimResult(
            nuclearMw = nuclearMw,
            thermalMw = thermalMw,
            hydroMw = hydroMw,
            solarMw = solarMw,
            windMw = windMw,
            totalGenerationMw = totalGen,
            renewableSharePct = renShare,
            nationalLoadMw = nationalLoadMw,
            gridLossesMw = lossesMw,
            storageMw = storageMw,
            storageState = storageState,
            netCrossBorderMw = crossBorderMw,
            crossBorderState = borderState,
            frequencyHz = freqHz,
            lineCurrent400kVAmp = i400kV,
            substationStepCurrent20kVAmp = i20kVCity,
            residualImbalanceMw = remaining,
            cableTable = table,
            statusText = status,
            isAlert = isAlert
        )
    }
}

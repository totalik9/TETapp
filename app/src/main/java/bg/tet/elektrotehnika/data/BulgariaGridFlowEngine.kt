package bg.tet.elektrotehnika.data

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

enum class GridNodeCategory(val label: String, val colorHex: Long) {
    NUCLEAR("АЕЦ", 0xFF7C3AED),
    THERMAL("ТЕЦ", 0xFF9A3412),
    HYDRO_PUMP("ВЕЦ / ПАВЕЦ", 0xFF0284C7),
    SOLAR("ФЕЦ Солар", 0xFFD97706),
    WIND("ВяЕЦ Вятър", 0xFF0F766E),
    BATTERY("BESS Батерии", 0xFF16A34A),
    SUBSTATION("Подст. 400 kV", 0xFF1E3A8A)
}

data class BulgariaGridMapNode(
    val id: String,
    val shortName: String,
    val fullName: String,
    val region: String,
    val lat: Double,
    val lon: Double,
    val category: GridNodeCategory,
    val baseGenMw: Double,      // nominal generation capacity at 100% (0 for pure substations)
    val baseLoadMw: Double,     // regional demand served at this bus
    val capacityLabel: String,
    val voltageLevel: String,
    val description: String
)

data class BulgariaGridLine(
    val id: String,
    val fromId: String,
    val toId: String,
    val label: String,
    val voltageKv: Double,      // 400.0 or 110.0
    val reactancePu: Double,    // relative inductive reactance X for DC power flow
    val resistanceOhm: Double,  // approximate per-phase line resistance R for I^2*R losses
    val maxThroughputMw: Double // thermal throughput limit (MVA/MW) before cable overheat/sag!
)

data class CrossBorderLink(
    val id: String,
    val fromNodeId: String,
    val targetLat: Double,
    val targetLon: Double,
    val neighborCode: String,
    val corridorName: String,
    val maxThroughputMw: Double
)

enum class LineLoadStatus { NORMAL, HIGH, OVERLOADED, TRIPPED }

data class LineFlowResult(
    val line: BulgariaGridLine,
    val flowMw: Double,          // >0 means fromId -> toId, <0 means toId -> fromId
    val currentAmp: Double,
    val maxCurrentAmp: Double,
    val loadPercent: Double,
    val lossMw: Double,
    val status: LineLoadStatus
)

data class CrossBorderFlowResult(
    val link: CrossBorderLink,
    val flowMw: Double, // >0 = export out of BG, <0 = import into BG
    val loadPercent: Double,
    val overloaded: Boolean
)

data class GridFlowAnalysisResult(
    val lineFlows: List<LineFlowResult>,
    val crossBorderFlows: List<CrossBorderFlowResult>,
    val nodeLiveGenMw: Map<String, Double>,
    val nodeTripped: Set<String>,
    val totalGenMw: Double,
    val totalLoadMw: Double,
    val totalLineLossesMw: Double,
    val storageDispatchMw: Double, // >0 discharging, <0 charging
    val netExportMw: Double,       // >0 export, <0 import
    val frequencyHz: Double,
    val overloadedLines: List<LineFlowResult>,
    val highLoadLines: List<LineFlowResult>,
    val n1StatusTitle: String,
    val diagnosticMessage: String,
    val isEmergency: Boolean
)

object BulgariaGridFlowEngine {

    val famousNodes: List<BulgariaGridMapNode> = listOf(
        BulgariaGridMapNode(
            id = "kozloduy",
            shortName = "АЕЦ Козлодуй",
            fullName = "АЕЦ „Козлодуй“ (Блокове 5 и 6)",
            region = "Враца · р. Дунав",
            lat = 43.746,
            lon = 23.770,
            category = GridNodeCategory.NUCLEAR,
            baseGenMw = 2000.0,
            baseLoadMw = 180.0,
            capacityLabel = "2 000 MW (база 24/7)",
            voltageLevel = "24 kV → 400 kV",
            description = "Гръбнакът на българската енергетика — два реактора ВВЕР-1000 дават ~35–40 % от тока. Пробвай да го изключиш (N-1 авария −2 000 MW) или да симулираш нови Блокове 7+8 (150 % = 3 000 MW) и гледай как се натоварват 400 kV линиите!"
        ),
        BulgariaGridMapNode(
            id = "maritsa",
            shortName = "ТЕЦ Марица Изток",
            fullName = "Комплекс ТЕЦ „Марица Изток 2“ (и 1/3)",
            region = "Стара Загора · Раднево",
            lat = 42.253,
            lon = 26.134,
            category = GridNodeCategory.THERMAL,
            baseGenMw = 1400.0,
            baseLoadMw = 320.0,
            capacityLabel = "~1 400–2 600 MW комплекс",
            voltageLevel = "20 kV → 400 kV / 220 kV",
            description = "Най-големият енергиен възел на Югоизточна България. Регулира мощността в пикове и държи 400 kV експортните коридори към Гърция (Неа Санта) и Турция (Хамитабат)!"
        ),
        BulgariaGridMapNode(
            id = "chaira",
            shortName = "ПАВЕЦ Чаира",
            fullName = "ПАВЕЦ „Чаира“ & Каскада „Белмекен“",
            region = "Рила · Пазарджик",
            lat = 42.159,
            lon = 23.868,
            category = GridNodeCategory.HYDRO_PUMP,
            baseGenMw = 350.0,
            baseLoadMw = 60.0,
            capacityLabel = "864 MW турб. / 788 MW помпа",
            voltageLevel = "15,75 kV → 400 kV",
            description = "Най-голямата „водна батерия“ на Балканите! Автоматично поглъща излишъка в помпен режим или впръсква до 864 MW при авария в друг голям блок, разтоварвайки преносните линии!"
        ),
        BulgariaGridMapNode(
            id = "vacha",
            shortName = "ВЕЦ Въча",
            fullName = "Хидрокаскада „Доспат–Въча“ и „Цанков камък“",
            region = "Родопи · Девин / Кричим",
            lat = 41.800,
            lon = 24.420,
            category = GridNodeCategory.HYDRO_PUMP,
            baseGenMw = 260.0,
            baseLoadMw = 90.0,
            capacityLabel = "~360 MW (бърз резерв)",
            voltageLevel = "110 kV / 220 kV",
            description = "Ключова родопска хидрокаскада — реагира за 1–3 минути при скок на товара или авария в Южна България."
        ),
        BulgariaGridMapNode(
            id = "sv_nikola",
            shortName = "ВяЕЦ Св. Никола",
            fullName = "Вятърен парк „Свети Никола“ (Каварна)",
            region = "Добруджа · Черноморие",
            lat = 43.465,
            lon = 28.410,
            category = GridNodeCategory.WIND,
            baseGenMw = 320.0,
            baseLoadMw = 70.0,
            capacityLabel = "156 MW парк (~550 MW Добруджа)",
            voltageLevel = "690 V → 33 kV → 110 kV",
            description = "Вятърният център на Североизточна България край нос Калиакра. При силен вятър (150–200 %) изходящата 110/400 kV линия към Варна може да достигне термичния си лимит!"
        ),
        BulgariaGridMapNode(
            id = "verila",
            shortName = "ФЕЦ Верила",
            fullName = "Соларен парк „Верила“ (Западна БГ)",
            region = "Кюстендил · пл. Верила",
            lat = 42.345,
            lon = 23.225,
            category = GridNodeCategory.SOLAR,
            baseGenMw = 220.0,
            baseLoadMw = 80.0,
            capacityLabel = "123 MWp (+ регионални ФЕЦ)",
            voltageLevel = "1 500 V DC → 33 kV → 110 kV",
            description = "Мощен соларен парк близо до София. Локалното производство близо до големия консуматор РАЗТОВАРВА 400 kV магистралите Козлодуй–София!"
        ),
        BulgariaGridMapNode(
            id = "karadzhalovo",
            shortName = "ФЕЦ Тракия",
            fullName = "Соларен клъстер „Караджалово / Априлци“",
            region = "Пловдив · Пазарджик (Тракия)",
            lat = 42.095,
            lon = 25.310,
            category = GridNodeCategory.SOLAR,
            baseGenMw = 520.0,
            baseLoadMw = 110.0,
            capacityLabel = "500+ MWp соларен пояс",
            voltageLevel = "1 500 V DC → 110 kV",
            description = "Тракийският соларен пояс! Пробвай да го усилиш на 200 % (слънчев бум > 1 000 MW) — веднага ще видиш как изходящата 110 kV линия се претоварва (тясно място / congestion) и иска BESS батерия на място!"
        ),
        BulgariaGridMapNode(
            id = "bess_lovech",
            shortName = "BESS Ловеч",
            fullName = "Батериен парк BESS „Ловеч“ (LiFePO₄)",
            region = "Ловеч · Централна Северна БГ",
            lat = 43.135,
            lon = 24.715,
            category = GridNodeCategory.BATTERY,
            baseGenMw = 250.0, // max fast dispatch capability
            baseLoadMw = 90.0,
            capacityLabel = "124 MW / 496 MWh (+ разширения)",
            voltageLevel = "1 500 V DC → 20 kV → 110 kV",
            description = "Индустриален LiFePO₄ батериен парк! Реагира за < 1 s: поглъща излишък при соларен пик (пази линиите от претоварване) и отдава мощност при авария на блок!"
        ),
        BulgariaGridMapNode(
            id = "sofia_west",
            shortName = "Подст. София Запад",
            fullName = "Системна подстанция „София Запад“ (ЕСО)",
            region = "София · Западна България",
            lat = 42.735,
            lon = 23.165,
            category = GridNodeCategory.SUBSTATION,
            baseGenMw = 0.0,
            baseLoadMw = 1450.0,
            capacityLabel = "400 / 110 kV · Главен столичен възел",
            voltageLevel = "400 kV → 110 kV → 20 kV → 230 V",
            description = "Най-големият потребителски възел в страната (~1 450 MW София + област). Ако прекъснеш линията Козлодуй–София, токът за София веднага се пренасочва през Царевец, Марица и Пловдив!"
        ),
        BulgariaGridMapNode(
            id = "tsarevets",
            shortName = "Подст. Царевец",
            fullName = "Системна подстанция „Царевец“ (ЕСО)",
            region = "Велико Търново · Северна БГ",
            lat = 43.115,
            lon = 25.635,
            category = GridNodeCategory.SUBSTATION,
            baseGenMw = 0.0,
            baseLoadMw = 420.0,
            capacityLabel = "400 / 110 kV · Северен възел",
            voltageLevel = "400 kV → 110 kV",
            description = "Критичен 400 kV кръстопът на Северна България — разпределя тока от АЕЦ „Козлодуй“ към Варна и през Стара планина към Марица Изток. Изключи го, за да видиш N-1 претоварване по останалите коридори!"
        ),
        BulgariaGridMapNode(
            id = "varna_sub",
            shortName = "Подст. Варна",
            fullName = "Системна подстанция „Варна / Добруджа“",
            region = "Варна · Североизточна БГ",
            lat = 43.255,
            lon = 27.675,
            category = GridNodeCategory.SUBSTATION,
            baseGenMw = 0.0,
            baseLoadMw = 560.0,
            capacityLabel = "400 / 220 / 110 kV · Източен възел",
            voltageLevel = "400 kV → 110 kV",
            description = "Поема вятърната енергия от Добруджа, захранва Варна и Североизтока и държи 400 kV междусистемните връзки с Румъния."
        ),
        BulgariaGridMapNode(
            id = "burgas_sub",
            shortName = "Подст. Бургас",
            fullName = "Системна подстанция „Бургас“ (ЕСО)",
            region = "Бургас · Южно Черноморие",
            lat = 42.515,
            lon = 27.340,
            category = GridNodeCategory.SUBSTATION,
            baseGenMw = 0.0,
            baseLoadMw = 480.0,
            capacityLabel = "400 / 110 kV · Черноморски пръстен",
            voltageLevel = "400 kV → 110 kV",
            description = "Затваря източния 400 kV пръстен между Варна и Марица Изток и носи тежкия летен товар по Южното Черноморие."
        ),
        BulgariaGridMapNode(
            id = "plovdiv_sub",
            shortName = "Подст. Пловдив",
            fullName = "Системна подстанция „Пловдив“ (ЕСО)",
            region = "Пловдив · Южна Централна БГ",
            lat = 42.165,
            lon = 24.745,
            category = GridNodeCategory.SUBSTATION,
            baseGenMw = 0.0,
            baseLoadMw = 720.0,
            capacityLabel = "400 / 110 kV · Южен център",
            voltageLevel = "400 kV → 110 kV → 20 kV",
            description = "Вторият най-голям център на потребление — обединява потоците от Марица Изток, ФЕЦ Тракия, ПАВЕЦ Чаира, ВЕЦ Въча и София."
        ),
        BulgariaGridMapNode(
            id = "blagoevgrad_sub",
            shortName = "Подст. Благоевград",
            fullName = "Подстанция „Благоевград / Червена могила“",
            region = "Благоевград · Югозападна БГ",
            lat = 42.020,
            lon = 23.095,
            category = GridNodeCategory.SUBSTATION,
            baseGenMw = 0.0,
            baseLoadMw = 270.0,
            capacityLabel = "400 / 110 kV · Югозападен износ",
            voltageLevel = "400 kV (GR & MK връзки)",
            description = "Югозападен 400 kV възел за транзит и износ/внос с Гърция (Тесалоники) и Северна Македония (Щип)."
        )
    )

    val transmissionLines: List<BulgariaGridLine> = listOf(
        BulgariaGridLine("l_koz_sof", "kozloduy", "sofia_west", "400 kV Козлодуй – София Запад", 400.0, 0.14, 3.2, 1350.0),
        BulgariaGridLine("l_koz_tsa", "kozloduy", "tsarevets", "400 kV Козлодуй – Царевец", 400.0, 0.16, 3.8, 1300.0),
        BulgariaGridLine("l_tsa_lov", "tsarevets", "bess_lovech", "110 kV Царевец – BESS Ловеч", 110.0, 0.24, 5.2, 420.0),
        BulgariaGridLine("l_tsa_var", "tsarevets", "varna_sub", "400 kV Царевец – Варна/Добруджа", 400.0, 0.19, 4.5, 1200.0),
        BulgariaGridLine("l_tsa_mar", "tsarevets", "maritsa", "400 kV Царевец – Марица (Стара пл.)", 400.0, 0.15, 3.6, 1250.0),
        BulgariaGridLine("l_var_nik", "varna_sub", "sv_nikola", "110 kV Варна – ВяЕЦ Св. Никола", 110.0, 0.22, 4.8, 450.0),
        BulgariaGridLine("l_var_bur", "varna_sub", "burgas_sub", "400 kV Варна – Бургас", 400.0, 0.15, 3.4, 1150.0),
        BulgariaGridLine("l_bur_mar", "burgas_sub", "maritsa", "400 kV Бургас – Марица Изток", 400.0, 0.14, 3.2, 1250.0),
        BulgariaGridLine("l_mar_plo", "maritsa", "plovdiv_sub", "400 kV Марица Изток – Пловдив", 400.0, 0.13, 2.9, 1350.0),
        BulgariaGridLine("l_mar_kar", "maritsa", "karadzhalovo", "110 kV Марица – ФЕЦ Тракия", 110.0, 0.18, 4.0, 520.0),
        BulgariaGridLine("l_plo_kar", "plovdiv_sub", "karadzhalovo", "110 kV Пловдив – ФЕЦ Тракия", 110.0, 0.16, 3.5, 480.0),
        BulgariaGridLine("l_plo_vac", "plovdiv_sub", "vacha", "110 kV Пловдив – ВЕЦ Въча", 110.0, 0.20, 4.2, 420.0),
        BulgariaGridLine("l_plo_cha", "plovdiv_sub", "chaira", "400 kV Пловдив – ПАВЕЦ Чаира", 400.0, 0.14, 3.0, 1100.0),
        BulgariaGridLine("l_plo_sof", "plovdiv_sub", "sofia_west", "400 kV Пловдив – София Запад", 400.0, 0.15, 3.4, 1300.0),
        BulgariaGridLine("l_sof_ver", "sofia_west", "verila", "110 kV София Запад – ФЕЦ Верила", 110.0, 0.18, 3.8, 420.0),
        BulgariaGridLine("l_sof_bla", "sofia_west", "blagoevgrad_sub", "400 kV София Запад – Благоевград", 400.0, 0.13, 2.8, 1200.0),
        BulgariaGridLine("l_cha_bla", "chaira", "blagoevgrad_sub", "400 kV ПАВЕЦ Чаира – Благоевград", 400.0, 0.16, 3.5, 1050.0)
    )

    val crossBorderLinks: List<CrossBorderLink> = listOf(
        CrossBorderLink("cb_ro_koz", "kozloduy", 44.32, 23.70, "RO", "Козлодуй ↔ Цънцърени (400 kV)", 900.0),
        CrossBorderLink("cb_ro_var", "varna_sub", 44.10, 28.05, "RO", "Добруджа ↔ Рахман (400 kV)", 800.0),
        CrossBorderLink("cb_rs_sof", "sofia_west", 43.08, 22.12, "RS", "София Запад ↔ Ниш (400 kV)", 700.0),
        CrossBorderLink("cb_mk_bla", "blagoevgrad_sub", 41.88, 22.35, "MK", "Червена могила ↔ Щип (400 kV)", 500.0),
        CrossBorderLink("cb_gr_bla", "blagoevgrad_sub", 41.06, 23.18, "GR", "Благоевград ↔ Тесалоники (400 kV)", 750.0),
        CrossBorderLink("cb_gr_mar", "maritsa", 41.15, 26.05, "GR", "Марица Изток ↔ Неа Санта (400 kV)", 1100.0),
        CrossBorderLink("cb_tr_mar", "maritsa", 41.58, 27.18, "TR", "Марица Изток ↔ Хамитабат (400 kV)", 1000.0)
    )

    /**
     * Solves real 14-node DC Power Flow (B * theta = P_inj) across Bulgaria's transmission graph!
     * Supports:
     * - Tripping any power plant or substation (nodeMultipliers[id] == 0.0 or id in trippedNodes)
     * - Boosting any plant's output (nodeMultipliers[id] = 1.5 or 2.0, e.g. new reactors or solar boom!)
     * - Tripping any 400 kV / 110 kV transmission corridor (N-1 line outage -> live rerouting & thermal overload!)
     * - Live synchronization with the global BulgariaGridSimResult sliders!
     */
    fun solveBulgariaPowerFlow(
        sim: BulgariaGridSimResult,
        nodeMultipliers: Map<String, Double> = emptyMap(),
        trippedNodes: Set<String> = emptySet(),
        trippedLines: Set<String> = emptySet()
    ): GridFlowAnalysisResult {
        val n = famousNodes.size
        val idxOf = famousNodes.mapIndexed { i, node -> node.id to i }.toMap()

        // Scale regional loads proportionally to the simulator's nationalLoadMw
        val baseTotalLoad = famousNodes.sumOf { it.baseLoadMw }
        val loadScale = if (baseTotalLoad > 1.0) sim.nationalLoadMw / baseTotalLoad else 1.0

        // 1. Compute live generation at each node (synced with global simulator sliders + per-node override!)
        val nodeGen = mutableMapOf<String, Double>()
        famousNodes.forEach { node ->
            val mult = nodeMultipliers[node.id] ?: 1.0
            val isOff = node.id in trippedNodes || mult <= 0.001
            val rawMw = when (node.id) {
                "kozloduy" -> sim.nuclearMw * mult
                "maritsa" -> sim.thermalMw * mult
                "vacha" -> sim.hydroMw * 0.55 * mult
                "chaira" -> sim.hydroMw * 0.45 * mult
                "verila" -> sim.solarMw * 0.25 * mult
                "karadzhalovo" -> sim.solarMw * 0.75 * mult
                "sv_nikola" -> sim.windMw * mult
                "bess_lovech" -> 0.0 // handled dynamically in storage step below
                else -> 0.0
            }
            nodeGen[node.id] = if (isOff) 0.0 else rawMw
        }

        // Compute base demand at each bus (tripped substation sheds its local demand or transfers via neighbors)
        val nodeLoad = mutableMapOf<String, Double>()
        famousNodes.forEach { node ->
            nodeLoad[node.id] = node.baseLoadMw * loadScale
        }

        val totalGenBeforeStorage = nodeGen.values.sum()
        val totalLoad = nodeLoad.values.sum()
        val rawImbalance = totalGenBeforeStorage - totalLoad

        // 2. Automatic BESS Ловеч + ПАВЕЦ Чаира storage dispatch to help balance sudden outages/surpluses!
        val bessAvailable = "bess_lovech" !in trippedNodes && (nodeMultipliers["bess_lovech"] ?: 1.0) > 0.01
        val chairaAvailable = "chaira" !in trippedNodes && (nodeMultipliers["chaira"] ?: 1.0) > 0.01
        val bessCap = if (bessAvailable) 400.0 * (nodeMultipliers["bess_lovech"] ?: 1.0) else 0.0
        val chairaCap = if (chairaAvailable) 700.0 * (nodeMultipliers["chaira"] ?: 1.0) else 0.0
        val totalStorageCap = bessCap + chairaCap

        var storageDispatch = 0.0 // >0 discharging, <0 charging
        if (totalStorageCap > 1.0) {
            storageDispatch = when {
                rawImbalance < -30.0 -> (-rawImbalance).coerceAtMost(totalStorageCap)
                rawImbalance > 30.0 -> -rawImbalance.coerceAtMost(totalStorageCap)
                else -> 0.0
            }
            if (bessCap > 0.0) {
                val share = storageDispatch * (bessCap / totalStorageCap)
                nodeGen["bess_lovech"] = (nodeGen["bess_lovech"] ?: 0.0) + share
            }
            if (chairaCap > 0.0) {
                val share = storageDispatch * (chairaCap / totalStorageCap)
                nodeGen["chaira"] = (nodeGen["chaira"] ?: 0.0) + share
            }
        }

        // 3. Cross-border ENTSO-E 400 kV balancing across active border nodes
        val netAfterStorage = (totalGenBeforeStorage + storageDispatch) - totalLoad
        val borderAllowed = sim.crossBorderState != GridCrossBorderState.ISOLATED
        val activeCbLinks = crossBorderLinks.filter { it.fromNodeId !in trippedNodes }
        val totalCbCap = activeCbLinks.sumOf { it.maxThroughputMw }
        val netExport = if (borderAllowed && totalCbCap > 1.0) {
            netAfterStorage.coerceIn(-totalCbCap, totalCbCap)
        } else 0.0

        val cbFlows = crossBorderLinks.map { link ->
            val flow = if (borderAllowed && link.fromNodeId !in trippedNodes && totalCbCap > 1.0) {
                netExport * (link.maxThroughputMw / totalCbCap)
            } else 0.0
            val pct = (abs(flow) / link.maxThroughputMw) * 100.0
            CrossBorderFlowResult(link = link, flowMw = flow, loadPercent = pct, overloaded = pct > 98.0)
        }

        // 4. Net power injection P_i at every node (Generation - Load - CrossBorderExport)
        val pInj = DoubleArray(n) { 0.0 }
        famousNodes.forEachIndexed { idx, node ->
            val cbOut = cbFlows.filter { it.link.fromNodeId == node.id }.sumOf { it.flowMw }
            pInj[idx] = (nodeGen[node.id] ?: 0.0) - (nodeLoad[node.id] ?: 0.0) - cbOut
        }
        // Distribute any residual island imbalance evenly across active buses so linear system sums to 0
        val residualImbalance = pInj.sum()
        val activeIndices = famousNodes.indices.filter { famousNodes[it].id !in trippedNodes }
        if (activeIndices.isNotEmpty() && abs(residualImbalance) > 1e-6) {
            val adj = residualImbalance / activeIndices.size
            activeIndices.forEach { pInj[it] -= adj }
        }

        // 5. Build DC Power Flow susceptance matrix B (B_ii = sum(1/X_ij), B_ij = -1/X_ij)
        val activeLines = transmissionLines.filter { line ->
            line.id !in trippedLines && line.fromId !in trippedNodes && line.toId !in trippedNodes
        }
        val bMat = Array(n) { DoubleArray(n) { 0.0 } }
        activeLines.forEach { line ->
            val u = idxOf[line.fromId] ?: return@forEach
            val v = idxOf[line.toId] ?: return@forEach
            val b = 1.0 / line.reactancePu
            bMat[u][u] += b
            bMat[v][v] += b
            bMat[u][v] -= b
            bMat[v][u] -= b
        }

        // Reference (slack) bus angle theta[ref] = 0; also add tiny Tikhonov regularization for isolated components!
        val refIdx = activeIndices.firstOrNull { famousNodes[it].id == "plovdiv_sub" }
            ?: activeIndices.firstOrNull() ?: 0
        val mat = Array(n) { r -> DoubleArray(n) { c -> bMat[r][c] } }
        val rhs = DoubleArray(n) { pInj[it] }
        for (i in 0 until n) {
            if (i == refIdx || bMat[i][i] < 1e-9) {
                for (j in 0 until n) mat[i][j] = 0.0
                mat[i][i] = 1.0
                rhs[i] = 0.0
            } else {
                mat[i][i] += 1e-6 // guarantees nonsingular if tripping splits graph into 2 islands!
            }
        }
        val theta = solveLinearSystem(mat, rhs)

        // 6. Compute exact line power flow, 3-phase current (A), thermal load % and Joule-Lenz loss!
        val lineFlows = transmissionLines.map { line ->
            val isTripped = line.id in trippedLines || line.fromId in trippedNodes || line.toId in trippedNodes
            if (isTripped) {
                val maxA = (line.maxThroughputMw * 1_000_000.0) / (sqrt(3.0) * line.voltageKv * 1000.0)
                LineFlowResult(
                    line = line,
                    flowMw = 0.0,
                    currentAmp = 0.0,
                    maxCurrentAmp = maxA,
                    loadPercent = 0.0,
                    lossMw = 0.0,
                    status = LineLoadStatus.TRIPPED
                )
            } else {
                val u = idxOf[line.fromId] ?: 0
                val v = idxOf[line.toId] ?: 0
                val flowMw = (theta[u] - theta[v]) / line.reactancePu
                val curA = (abs(flowMw) * 1_000_000.0) / (sqrt(3.0) * line.voltageKv * 1000.0)
                val maxA = (line.maxThroughputMw * 1_000_000.0) / (sqrt(3.0) * line.voltageKv * 1000.0)
                val loadPct = (abs(flowMw) / line.maxThroughputMw) * 100.0
                val lossMw = (3.0 * curA * curA * line.resistanceOhm) / 1_000_000.0
                val status = when {
                    loadPct >= 98.0 -> LineLoadStatus.OVERLOADED
                    loadPct >= 72.0 -> LineLoadStatus.HIGH
                    else -> LineLoadStatus.NORMAL
                }
                LineFlowResult(
                    line = line,
                    flowMw = flowMw,
                    currentAmp = curA,
                    maxCurrentAmp = maxA,
                    loadPercent = loadPct,
                    lossMw = lossMw,
                    status = status
                )
            }
        }

        val overloaded = lineFlows.filter { it.status == LineLoadStatus.OVERLOADED }.sortedByDescending { it.loadPercent }
        val highLoad = lineFlows.filter { it.status == LineLoadStatus.HIGH }.sortedByDescending { it.loadPercent }
        val totalLossesMw = lineFlows.sumOf { it.lossMw }

        val freqHz = if (borderAllowed && abs(residualImbalance) < 10.0) {
            (50.00 + (rawImbalance / 150_000.0)).coerceIn(49.94, 50.06)
        } else {
            (50.00 + (residualImbalance / 1200.0)).coerceIn(47.50, 52.00)
        }

        val isEmergency = overloaded.isNotEmpty() || freqHz < 49.50 || freqHz > 50.50
        val worst = overloaded.firstOrNull()

        val n1Title = when {
            overloaded.isNotEmpty() -> "ПРЕТОВАРЕН ДАЛЕКОПРОВОД (${overloaded.size} линии > 100 %!)"
            freqHz < 49.50 || freqHz > 50.50 -> "ЧЕСТОТНА АВАРИЯ (${"%.2f".format(freqHz)} Hz)!"
            trippedNodes.isNotEmpty() || trippedLines.isNotEmpty() -> "N-1 АВАРИЯ ОВЛАДЯНА (потокът се пренасочи!)"
            highLoad.isNotEmpty() -> "ВИСОКО НАТОВАРВАНЕ (${highLoad.size} коридора > 72 %)"
            else -> "НОРМАЛЕН РЕЖИМ (N) — Всички кабели в норма"
        }

        val diagMsg = when {
            worst != null -> {
                "ТЕСНО МЯСТО! ${worst.line.label} носи ${"%.0f".format(abs(worst.flowMw))} MW / макс ${"%.0f".format(worst.line.maxThroughputMw)} MW (${"%.0f".format(worst.loadPercent)} % · ${"%.0f".format(worst.currentAmp)} A)! " +
                    "По закона на Джаул–Ленц (P = 3·I²·R) проводникът прегрява и провисва — релейната защита ще го изключи, ако ЕСО не ограничи производството (curtailment) или не включи локални батерии BESS!"
            }
            freqHz < 49.50 -> {
                "НЕДОСТИГ ${"%.0f".format(-residualImbalance)} MW! Честотата падна на ${"%.2f".format(freqHz)} Hz — пусни резервни централи, BESS/ПАВЕЦ или ENTSO-E внос!"
            }
            trippedNodes.contains("kozloduy") -> {
                "АЕЦ „Козлодуй“ е ИЗКЛЮЧЕН! BESS + ПАВЕЦ отдават ${"%.0f".format(max(0.0, storageDispatch))} MW, а ENTSO-E внася ${"%.0f".format(max(0.0, -netExport))} MW — виж как стрелките към София се обърнаха от юг и запад!"
            }
            trippedLines.isNotEmpty() || trippedNodes.isNotEmpty() -> {
                val maxLine = lineFlows.maxByOrNull { it.loadPercent }
                "Критерий N-1 ИЗПЪЛНЕН: след изключването токът автоматично се пренасочи по паралелните 400 kV линии на пръстена (най-натоварена: ${maxLine?.line?.label ?: "—"} на ${"%.0f".format(maxLine?.loadPercent ?: 0.0)} %)."
            }
            else -> {
                val maxLine = lineFlows.maxByOrNull { it.loadPercent }
                "Всички 17 преносни линии са под термичния си лимит (макс. ${"%.0f".format(maxLine?.loadPercent ?: 0.0)} % по ${maxLine?.line?.label ?: "—"} · загуби ${"%.1f".format(totalLossesMw)} MW). Докосни обект или сценарий, за да тестваш авария (N-1) или скок на мощността!"
            }
        }

        return GridFlowAnalysisResult(
            lineFlows = lineFlows,
            crossBorderFlows = cbFlows,
            nodeLiveGenMw = nodeGen,
            nodeTripped = trippedNodes,
            totalGenMw = totalGenBeforeStorage,
            totalLoadMw = totalLoad,
            totalLineLossesMw = totalLossesMw,
            storageDispatchMw = storageDispatch,
            netExportMw = netExport,
            frequencyHz = freqHz,
            overloadedLines = overloaded,
            highLoadLines = highLoad,
            n1StatusTitle = n1Title,
            diagnosticMessage = diagMsg,
            isEmergency = isEmergency
        )
    }

    private fun solveLinearSystem(a: Array<DoubleArray>, b: DoubleArray): DoubleArray {
        val n = b.size
        val m = Array(n) { r -> DoubleArray(n + 1) { c -> if (c < n) a[r][c] else b[r] } }
        for (col in 0 until n) {
            var pivotRow = col
            var maxVal = abs(m[col][col])
            for (r in col + 1 until n) {
                val v = abs(m[r][col])
                if (v > maxVal) {
                    maxVal = v
                    pivotRow = r
                }
            }
            if (maxVal < 1e-12) continue
            if (pivotRow != col) {
                val tmp = m[col]; m[col] = m[pivotRow]; m[pivotRow] = tmp
            }
            val pivot = m[col][col]
            for (c in col..n) m[col][c] /= pivot
            for (r in 0 until n) {
                if (r != col && abs(m[r][col]) > 1e-12) {
                    val factor = m[r][col]
                    for (c in col..n) m[r][c] -= factor * m[col][c]
                }
            }
        }
        return DoubleArray(n) { m[it][n] }
    }
}

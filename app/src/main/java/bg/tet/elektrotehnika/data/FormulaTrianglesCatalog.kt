package bg.tet.elektrotehnika.data

object FormulaTrianglesCatalog {

    // 1. Charge & elementary electrons: q = n * e (scaled in 10^13 electrons & uC -> 1.602 uC per 10^13 e-)
    val chargeElectrons = FormulaTriangleSpec(
        id = "tri_q_n_e",
        title = "Заряд и брой електрони (q – n – e)",
        subtitle = "Всеки заряд е цяло число пъти по елементарния заряд e = 1,602·10⁻¹⁹ C",
        top = TriangleVar("q", "Заряд (μC)", "μC", 3.20, 0.5, 50.0),
        bottomLeft = TriangleVar("n", "Брой (×10¹³)", "×10¹³ e⁻", 2.0, 0.5, 30.0),
        bottomRight = TriangleVar("e", "10¹³·e", "μC", 1.602, 1.602, 1.602, isConstant = true),
        formulaTop = "q = n · e",
        formulaBottomLeft = "n = q / e",
        formulaBottomRight = "e = q / n  (= 1,602·10⁻¹⁹ C)",
        unitCheckTop = "[C] = [брой] · [C]",
        unitCheckBottomLeft = "[брой] = [C] / [C]",
        unitCheckBottomRight = "[C] = [C] / [брой]",
        explainTop = "Умножи броя електрони n по елементарния заряд e, за да получиш общия заряд q.",
        explainBottomLeft = "Раздели общия заряд q на заряда на един електрон e, за да намериш колко електрона са преминали.",
        explainBottomRight = "Елементарният заряд e = 1,602·10⁻¹⁹ C е природна константа — най-малкият свободен заряд."
    )

    // 2. Electric current definition: q = I * t
    val currentChargeTime = FormulaTriangleSpec(
        id = "tri_q_i_t",
        title = "Определение за ток (q – I – t)",
        subtitle = "Колко заряд q преминава през проводника при ток I за време t",
        top = TriangleVar("q", "Заряд", "C", 20.0, 1.0, 200.0),
        bottomLeft = TriangleVar("I", "Ток", "A", 2.0, 0.5, 20.0),
        bottomRight = TriangleVar("t", "Време", "s", 10.0, 1.0, 60.0),
        formulaTop = "q = I · t",
        formulaBottomLeft = "I = q / t",
        formulaBottomRight = "t = q / I",
        unitCheckTop = "[C] = [A] · [s]",
        unitCheckBottomLeft = "[A] = [C] / [s]",
        unitCheckBottomRight = "[s] = [C] / [A]",
        explainTop = "Пренесеният заряд е произведение от тока и времето (1 C = 1 A·s).",
        explainBottomLeft = "Токът е скоростта, с която тече зарядът — колко кулона минават за 1 секунда.",
        explainBottomRight = "Времето за пренасяне на заряд q при постоянен ток I е t = q / I."
    )

    // 3. Ohm's Law: U = I * R
    val ohmLaw = FormulaTriangleSpec(
        id = "tri_u_i_r",
        title = "Закон на Ом (U – I – R)",
        subtitle = "Най-важният триъгълник в електротехниката — докосни величината, която търсиш!",
        top = TriangleVar("U", "Напрежение", "V", 12.0, 1.0, 230.0),
        bottomLeft = TriangleVar("I", "Ток", "A", 2.0, 0.2, 20.0),
        bottomRight = TriangleVar("R", "Съпротивление", "Ω", 6.0, 1.0, 100.0),
        formulaTop = "U = I · R",
        formulaBottomLeft = "I = U / R",
        formulaBottomRight = "R = U / I",
        unitCheckTop = "[V] = [A] · [Ω]",
        unitCheckBottomLeft = "[A] = [V] / [Ω]",
        unitCheckBottomRight = "[Ω] = [V] / [A]",
        explainTop = "Падът на напрежение върху резистор расте пропорционално на тока и съпротивлението.",
        explainBottomLeft = "По-високото напрежение усилва тока, а по-голямото съпротивление го ограничава.",
        explainBottomRight = "Съпротивлението показва колко волта са нужни, за да потече ток от 1 ампер."
    )

    // 4. Electric Power: P = U * I
    val powerUI = FormulaTriangleSpec(
        id = "tri_p_u_i",
        title = "Електрическа мощност (P – U – I)",
        subtitle = "Връзка между мощност P, напрежение U и ток I за DC и активни AC товари",
        top = TriangleVar("P", "Мощност", "W", 460.0, 10.0, 3500.0),
        bottomLeft = TriangleVar("U", "Напрежение", "V", 230.0, 5.0, 400.0),
        bottomRight = TriangleVar("I", "Ток", "A", 2.0, 0.2, 20.0),
        formulaTop = "P = U · I",
        formulaBottomLeft = "U = P / I",
        formulaBottomRight = "I = P / U",
        unitCheckTop = "[W] = [V] · [A]",
        unitCheckBottomLeft = "[V] = [W] / [A]",
        unitCheckBottomRight = "[A] = [W] / [V]",
        explainTop = "Мощността е произведение от напрежението и тока (1 W = 1 V·A за активен товар).",
        explainBottomLeft = "Необходимото напрежение при дадена мощност и ток е U = P / I.",
        explainBottomRight = "Така намираш тока на всеки уред по етикета му: напр. 2300 W / 230 V = 10 A!"
    )

    // 5. Work & Power: A = P * t
    val workPowerTime = FormulaTriangleSpec(
        id = "tri_a_p_t",
        title = "Работа / Енергия и мощност (A – P – t)",
        subtitle = "Количеството изразходвана енергия A (или W) зависи от мощността и времето",
        top = TriangleVar("A", "Работа / Енергия", "J", 1200.0, 10.0, 10000.0),
        bottomLeft = TriangleVar("P", "Мощност", "W", 100.0, 5.0, 1000.0),
        bottomRight = TriangleVar("t", "Време", "s", 12.0, 1.0, 120.0),
        formulaTop = "A = P · t",
        formulaBottomLeft = "P = A / t",
        formulaBottomRight = "t = A / P",
        unitCheckTop = "[J] = [W] · [s]  (или [kWh] = [kW]·[h])",
        unitCheckBottomLeft = "[W] = [J] / [s]",
        unitCheckBottomRight = "[s] = [J] / [W]",
        explainTop = "Енергията е мощността по времето — така електромерът смята kWh.",
        explainBottomLeft = "Мощността е скоростта, с която се извършва работа (джаули в секунда).",
        explainBottomRight = "Времето, за което уред с мощност P ще изразходи енергия A, е t = A / P."
    )

    // 6. Conductance & Resistance: 1 = G * R
    val conductanceResistance = FormulaTriangleSpec(
        id = "tri_1_g_r",
        title = "Проводимост и съпротивление (1 – G – R)",
        subtitle = "Проводимостта G [S] и съпротивлението R [Ω] са реципрочни величини",
        top = TriangleVar("1", "Единица", "", 1.0, 1.0, 1.0, isConstant = true),
        bottomLeft = TriangleVar("G", "Проводимост", "S", 0.2, 0.02, 2.0),
        bottomRight = TriangleVar("R", "Съпротивление", "Ω", 5.0, 0.5, 50.0),
        formulaTop = "G · R = 1",
        formulaBottomLeft = "G = 1 / R",
        formulaBottomRight = "R = 1 / G",
        unitCheckTop = "[S] · [Ω] = 1",
        unitCheckBottomLeft = "[S] = 1 / [Ω]",
        unitCheckBottomRight = "[Ω] = 1 / [S]",
        explainTop = "Произведението на проводимостта и съпротивлението винаги е равно на 1.",
        explainBottomLeft = "Колкото по-малко е съпротивлението R, толкова по-добре провежда елементът (по-голямо G).",
        explainBottomRight = "Съпротивлението е обратно пропорционално на проводимостта: R = 1 / G."
    )

    // 7. Period & Frequency: 1 = f * T
    val frequencyPeriod = FormulaTriangleSpec(
        id = "tri_1_f_t",
        title = "Честота и период (1 – f – T)",
        subtitle = "Честотата f [Hz] е броят пълни цикли за 1 секунда, а периодът T [s] — времето за 1 цикъл",
        top = TriangleVar("1", "Единица", "", 1.0, 1.0, 1.0, isConstant = true),
        bottomLeft = TriangleVar("f", "Честота", "Hz", 50.0, 1.0, 400.0),
        bottomRight = TriangleVar("T", "Период", "s", 0.02, 0.002, 1.0),
        formulaTop = "f · T = 1",
        formulaBottomLeft = "f = 1 / T",
        formulaBottomRight = "T = 1 / f",
        unitCheckTop = "[Hz] · [s] = 1",
        unitCheckBottomLeft = "[Hz] = 1 / [s]",
        unitCheckBottomRight = "[s] = 1 / [Hz]",
        explainTop = "Честотата и периодът са взаимно обратни величини (50 Hz × 0,02 s = 1).",
        explainBottomLeft = "По-къс период T означава по-висока честота f (повече трептения за секунда).",
        explainBottomRight = "При мрежова честота 50 Hz един период трае точно T = 1/50 = 0,02 s = 20 ms."
    )

    // 8. Angular frequency: ω = 2π * f
    val angularFrequency = FormulaTriangleSpec(
        id = "tri_w_2pi_f",
        title = "Ъглова честота (ω – 2π – f)",
        subtitle = "Връзка между ъгловата честота ω [rad/s] и линейната честота f [Hz]",
        top = TriangleVar("ω", "Ъглова чест.", "rad/s", 314.16, 6.28, 2500.0),
        bottomLeft = TriangleVar("2π", "2π (≈6,283)", "rad", 6.2832, 6.2832, 6.2832, isConstant = true),
        bottomRight = TriangleVar("f", "Честота", "Hz", 50.0, 1.0, 400.0),
        formulaTop = "ω = 2π · f",
        formulaBottomLeft = "2π = ω / f  (≈ 6,283)",
        formulaBottomRight = "f = ω / (2π)",
        unitCheckTop = "[rad/s] = [rad] · [Hz]",
        unitCheckBottomLeft = "[rad] = [rad/s] / [Hz]",
        unitCheckBottomRight = "[Hz] = [rad/s] / [rad]",
        explainTop = "За 50 Hz запомни наизуст: ω = 2π · 50 ≈ 314,16 rad/s!",
        explainBottomLeft = "Един пълен оборот на вектора е точно 2π радиана (360°).",
        explainBottomRight = "Дели ω на 2π (≈ 6,283), за да получиш честотата в херцове."
    )

    // 9. Electric field force: F = q0 * E
    val electricFieldForce = FormulaTriangleSpec(
        id = "tri_f_q_e",
        title = "Сила в електрично поле (F – q₀ – E)",
        subtitle = "Силата върху пробен заряд q₀ в електрично поле с интензитет E",
        top = TriangleVar("F", "Сила", "mN", 20.0, 1.0, 200.0),
        bottomLeft = TriangleVar("q₀", "Заряд (μC)", "μC", 4.0, 0.5, 20.0),
        bottomRight = TriangleVar("E", "Поле (kV/m)", "kV/m", 5.0, 0.5, 50.0),
        formulaTop = "F = q₀ · E",
        formulaBottomLeft = "q₀ = F / E",
        formulaBottomRight = "E = F / q₀",
        unitCheckTop = "[N] = [C] · [N/C]  (или [mN] = [μC]·[kV/m])",
        unitCheckBottomLeft = "[C] = [N] / [N/C]",
        unitCheckBottomRight = "[N/C] = [N] / [C]",
        explainTop = "По-силно поле или по-голям заряд води до пропорционално по-голяма електрична сила.",
        explainBottomLeft = "От измерената сила F и известното поле E намираме заряда q₀ = F / E.",
        explainBottomRight = "Интензитетът E е силата, действаща на единица положителен заряд."
    )

    // 10. Uniform field between plates: U = E * d
    val uniformFieldPlates = FormulaTriangleSpec(
        id = "tri_u_e_d",
        title = "Еднородно поле между плочи (U – E – d)",
        subtitle = "Връзка между напрежение U, интензитет E и разстояние d между плочите",
        top = TriangleVar("U", "Напрежение", "V", 100.0, 5.0, 500.0),
        bottomLeft = TriangleVar("E", "Поле (kV/m)", "kV/m", 50.0, 1.0, 250.0),
        bottomRight = TriangleVar("d", "Разстояние (mm)", "mm", 2.0, 0.5, 20.0),
        formulaTop = "U = E · d",
        formulaBottomLeft = "E = U / d",
        formulaBottomRight = "d = U / E",
        unitCheckTop = "[V] = [kV/m] · [mm]  (= [V/m]·[m])",
        unitCheckBottomLeft = "[V/m] = [V] / [m]",
        unitCheckBottomRight = "[m] = [V] / [V/m]",
        explainTop = "По-голямото разстояние d при същото поле E изисква по-високо напрежение U.",
        explainBottomLeft = "Малко разстояние d и високо U създават огромно поле E (риск от диелектричен пробив!).",
        explainBottomRight = "Разстоянието между плочите е d = U / E."
    )

    // 11. Electrostatic work: A = q * U
    val electrostaticWork = FormulaTriangleSpec(
        id = "tri_a_q_u",
        title = "Работа за пренасяне на заряд (A – q – U)",
        subtitle = "Електрическата работа при преместване на заряд q през потенциална разлика U",
        top = TriangleVar("A", "Работа (mJ)", "mJ", 36.0, 1.0, 500.0),
        bottomLeft = TriangleVar("q", "Заряд (mC)", "mC", 3.0, 0.5, 25.0),
        bottomRight = TriangleVar("U", "Напрежение", "V", 12.0, 1.0, 100.0),
        formulaTop = "A = q · U",
        formulaBottomLeft = "q = A / U",
        formulaBottomRight = "U = A / q",
        unitCheckTop = "[J] = [C] · [V]  (или [mJ] = [mC]·[V])",
        unitCheckBottomLeft = "[C] = [J] / [V]",
        unitCheckBottomRight = "[V] = [J] / [C]",
        explainTop = "Работата на полето е произведението от пренесения заряд и напрежението.",
        explainBottomLeft = "Пренесеният заряд е равен на извършената работа, разделена на напрежението.",
        explainBottomRight = "1 волт означава, че полето върши 1 джаул работа за пренасяне на 1 кулон заряд."
    )

    // 12. Capacitor charge: q = C * U
    val capacitorCharge = FormulaTriangleSpec(
        id = "tri_q_c_u",
        title = "Заряд и капацитет на кондензатор (q – C – U)",
        subtitle = "Запомни: капацитетът C зависи от геометрията, а зарядът q расте с U!",
        top = TriangleVar("q", "Заряд (μC)", "μC", 500.0, 10.0, 5000.0),
        bottomLeft = TriangleVar("C", "Капацитет (μF)", "μF", 10.0, 1.0, 100.0),
        bottomRight = TriangleVar("U", "Напрежение", "V", 50.0, 5.0, 200.0),
        formulaTop = "q = C · U",
        formulaBottomLeft = "C = q / U",
        formulaBottomRight = "U = q / C",
        unitCheckTop = "[C] = [F] · [V]  (или [μC] = [μF]·[V])",
        unitCheckBottomLeft = "[F] = [C] / [V]",
        unitCheckBottomRight = "[V] = [C] / [F]",
        explainTop = "По-голям капацитет или по-високо напрежение натрупва повече електрически заряд върху плочите.",
        explainBottomLeft = "Капацитетът е отношението на натрупания заряд към напрежението (1 F = 1 C/V).",
        explainBottomRight = "Напрежението върху зареден кондензатор е U = q / C."
    )

    // 13. RC Time Constant: τ = R * C
    val rcTimeConstant = FormulaTriangleSpec(
        id = "tri_tau_r_c",
        title = "RC времеконстанта (τ – R – C)",
        subtitle = "За време 1·τ кондензаторът се зарежда до 63,2 %, а за 5·τ — напълно (99,3 %)",
        top = TriangleVar("τ", "Времеконстанта", "ms", 47.0, 1.0, 500.0),
        bottomLeft = TriangleVar("R", "Съпротивление", "kΩ", 1.0, 0.2, 20.0),
        bottomRight = TriangleVar("C", "Капацитет", "μF", 47.0, 1.0, 220.0),
        formulaTop = "τ = R · C",
        formulaBottomLeft = "R = τ / C",
        formulaBottomRight = "C = τ / R",
        unitCheckTop = "[s] = [Ω] · [F]  (или [ms] = [kΩ]·[μF])",
        unitCheckBottomLeft = "[Ω] = [s] / [F]",
        unitCheckBottomRight = "[F] = [s] / [Ω]",
        explainTop = "По-голямо R или по-голям C забавя зареждането и разреждането на кондензатора.",
        explainBottomLeft = "За да получиш желаното време τ с даден кондензатор C, избери R = τ / C.",
        explainBottomRight = "Необходимият капацитет за времеконстанта τ при резистор R е C = τ / R."
    )

    // 14. Full circuit Ohm's law: E = I * (R + r)
    val ohmFullCircuit = FormulaTriangleSpec(
        id = "tri_e_i_rr",
        title = "Закон на Ом за цяла верига (E – I – R+r)",
        subtitle = "Отчита вътрешното съпротивление r на батерията или генератора",
        top = TriangleVar("E", "Е.д.н.", "V", 12.0, 1.5, 48.0),
        bottomLeft = TriangleVar("I", "Ток", "A", 2.0, 0.2, 15.0),
        bottomRight = TriangleVar("R+r", "Пълно съпр.", "Ω", 6.0, 0.5, 50.0),
        formulaTop = "E = I · (R + r)",
        formulaBottomLeft = "I = E / (R + r)",
        formulaBottomRight = "R + r = E / I",
        unitCheckTop = "[V] = [A] · [Ω]",
        unitCheckBottomLeft = "[A] = [V] / [Ω]",
        unitCheckBottomRight = "[Ω] = [V] / [A]",
        explainTop = "Електродвижещото напрежение E преодолява едновременно товара R и вътрешното r.",
        explainBottomLeft = "При късо съединение (R = 0) токът става огромен: I_кс = E / r!",
        explainBottomRight = "От E / I намираш сумата R + r, след което можеш да извадиш r или R."
    )

    // 15. Source efficiency: U = η * E
    val sourceEfficiency = FormulaTriangleSpec(
        id = "tri_u_eta_e",
        title = "КПД на източник (U – η – E)",
        subtitle = "Частта от е.д.н. E, която достига до товара като клемно напрежение U",
        top = TriangleVar("U", "Клемно U", "V", 10.8, 1.0, 48.0),
        bottomLeft = TriangleVar("η", "КПД (0..1)", "", 0.90, 0.10, 0.99),
        bottomRight = TriangleVar("E", "Е.д.н.", "V", 12.0, 1.5, 48.0),
        formulaTop = "U = η · E",
        formulaBottomLeft = "η = U / E  (= R / (R + r))",
        formulaBottomRight = "E = U / η",
        unitCheckTop = "[V] = [безразм.] · [V]",
        unitCheckBottomLeft = "[безразм.] = [V] / [V]  (×100 %)",
        unitCheckBottomRight = "[V] = [V] / [безразм.]",
        explainTop = "Клемното напрежение е е.д.н., умножено по КПД (остатъкът се губи в r).",
        explainBottomLeft = "Колкото по-малко е вътрешното съпротивление r спрямо R, толкова по-висок е КПД.",
        explainBottomRight = "Ако знаеш напрежението на товара U и КПД η, е.д.н. е E = U / η."
    )

    // 16. Wire resistance: ρ·l = R * S
    val wireResistance = FormulaTriangleSpec(
        id = "tri_rhol_r_s",
        title = "Съпротивление на проводник (ρ·l – R – S)",
        subtitle = "Внимавай за единиците: ρ в Ω·mm²/m ↔ l в m ↔ S в mm²!",
        top = TriangleVar("ρ·l", "ρ · дължина", "Ω·mm²", 1.75, 0.1, 20.0),
        bottomLeft = TriangleVar("R", "Съпротивление", "Ω", 0.70, 0.05, 10.0),
        bottomRight = TriangleVar("S", "Сечение", "mm²", 2.5, 0.5, 16.0),
        formulaTop = "ρ · l = R · S",
        formulaBottomLeft = "R = (ρ · l) / S",
        formulaBottomRight = "S = (ρ · l) / R",
        unitCheckTop = "[Ω·mm²] = [Ω] · [mm²]",
        unitCheckBottomLeft = "[Ω] = [Ω·mm²] / [mm²]",
        unitCheckBottomRight = "[mm²] = [Ω·mm²] / [Ω]",
        explainTop = "Произведението ρ·l (за мед 0,0175·l) е равно на R·S.",
        explainBottomLeft = "По-дебел кабел (по-голямо S) → по-малко съпротивление R и по-малко загряване!",
        explainBottomRight = "Така се оразмерява минималното сечение S [mm²] за дадена дължина и допустимо R."
    )

    // 17. Power from I² and R: P = I² * R
    val powerI2R = FormulaTriangleSpec(
        id = "tri_p_i2_r",
        title = "Мощност чрез ток и съпротивление (P – I² – R)",
        subtitle = "Използва се при последователни вериги и загуби в кабели (Джаул–Ленц)!",
        top = TriangleVar("P", "Мощност", "W", 100.0, 1.0, 2000.0),
        bottomLeft = TriangleVar("I²", "Ток I (на кв.)", "A", 2.0, 0.5, 15.0),
        bottomRight = TriangleVar("R", "Съпротивление", "Ω", 25.0, 1.0, 100.0),
        formulaTop = "P = I² · R",
        formulaBottomLeft = "I = √(P / R)",
        formulaBottomRight = "R = P / I²",
        unitCheckTop = "[W] = [A²] · [Ω]",
        unitCheckBottomLeft = "[A] = √([W] / [Ω])",
        unitCheckBottomRight = "[Ω] = [W] / [A²]",
        explainTop = "Удвояването на тока увеличава топлинната мощност (загубите) 4 пъти!",
        explainBottomLeft = "За да намериш тока I от P и R, не забравяй квадратния корен: I = √(P / R)!",
        explainBottomRight = "Съпротивлението при известни мощност и ток е R = P / I².",
        squareBottomLeft = true
    )

    // 18. Power from U² and R: U² = P * R
    val powerU2R = FormulaTriangleSpec(
        id = "tri_u2_p_r",
        title = "Мощност чрез напрежение и съпротивление (U² – P – R)",
        subtitle = "Идеален за уреди, включени към постоянно напрежение (напр. 230 V в контакта)!",
        top = TriangleVar("U²", "Напрежение U (на кв.)", "V", 230.0, 5.0, 250.0),
        bottomLeft = TriangleVar("P", "Мощност", "W", 1000.0, 10.0, 3500.0),
        bottomRight = TriangleVar("R", "Съпротивление", "Ω", 52.9, 5.0, 500.0),
        formulaTop = "U = √(P · R)",
        formulaBottomLeft = "P = U² / R",
        formulaBottomRight = "R = U² / P",
        unitCheckTop = "[V] = √([W] · [Ω])",
        unitCheckBottomLeft = "[W] = [V²] / [Ω]",
        unitCheckBottomRight = "[Ω] = [V²] / [W]",
        explainTop = "Максимално допустимото напрежение за резистор с мощност P и съпротивление R е √(P·R).",
        explainBottomLeft = "При двойно напрежение мощността скача 4 пъти! По-малко R = по-мощен нагревател.",
        explainBottomRight = "Така се намира съпротивлението на бойлер/котлон от етикета: R = 230² / P.",
        squareTop = true
    )

    // 19. Faraday Electrolysis: m = k * Q (Q = I*t)
    val electrolysisMass = FormulaTriangleSpec(
        id = "tri_m_k_q",
        title = "I закон на Фарадей за електролизата (m – k – Q)",
        subtitle = "Отделената маса метал m зависи от електрохимичния еквивалент k и заряда Q = I·t",
        top = TriangleVar("m", "Маса (g)", "g", 3.3, 0.1, 50.0),
        bottomLeft = TriangleVar("k", "Еквивалент (mg/C)", "mg/C", 0.33, 0.1, 1.5),
        bottomRight = TriangleVar("Q", "Заряд (kC)", "kC", 10.0, 0.5, 50.0),
        formulaTop = "m = k · Q   (= k · I · t)",
        formulaBottomLeft = "k = m / Q",
        formulaBottomRight = "Q = m / k   (I·t = m/k)",
        unitCheckTop = "[g] = [mg/C] · [kC]  (= [g/C]·[C])",
        unitCheckBottomLeft = "[g/C] = [g] / [C]",
        unitCheckBottomRight = "[C] = [g] / [g/C]",
        explainTop = "По-голям ток или по-дълго време отлага пропорционално повече метал върху катода.",
        explainBottomLeft = "Електрохимичният еквивалент k е масата, отделена при преминаване на 1 C заряд.",
        explainBottomRight = "От нужния заряд Q = m / k намираш времето t = Q / I."
    )

    // 20. Battery capacity: C_Ah = I * t
    val batteryCapacity = FormulaTriangleSpec(
        id = "tri_cah_i_t",
        title = "Капацитет и време на батерия (C_Ah – I – t)",
        subtitle = "Колко часа ще издържи акумулатор с капацитет C [Ah] при разряден ток I [A]",
        top = TriangleVar("C_Ah", "Капацитет", "Ah", 50.0, 2.0, 200.0),
        bottomLeft = TriangleVar("I", "Ток", "A", 5.0, 0.5, 40.0),
        bottomRight = TriangleVar("t", "Време", "h", 10.0, 0.5, 48.0),
        formulaTop = "C_Ah = I · t",
        formulaBottomLeft = "I = C_Ah / t",
        formulaBottomRight = "t = C_Ah / I",
        unitCheckTop = "[Ah] = [A] · [h]",
        unitCheckBottomLeft = "[A] = [Ah] / [h]",
        unitCheckBottomRight = "[h] = [Ah] / [A]",
        explainTop = "Батерия 50 Ah може теоретично да отдава 5 A в продължение на 10 часа (1 Ah = 3 600 C).",
        explainBottomLeft = "Токът на разреждане за дадено време t е I = C_Ah / t.",
        explainBottomRight = "Времето на автономна работа е капацитетът, разделен на тока на товара."
    )

    // 21. Battery energy: A_Wh = U * C_Ah
    val batteryEnergy = FormulaTriangleSpec(
        id = "tri_awh_u_cah",
        title = "Енергия на акумулатор (A_Wh – U – C_Ah)",
        subtitle = "Пълната запасена енергия във ватчасове (Wh) зависи и от напрежението, и от Ah!",
        top = TriangleVar("A", "Енергия", "Wh", 600.0, 10.0, 5000.0),
        bottomLeft = TriangleVar("U", "Напрежение", "V", 12.0, 3.2, 48.0),
        bottomRight = TriangleVar("C_Ah", "Капацитет", "Ah", 50.0, 2.0, 200.0),
        formulaTop = "A = U · C_Ah",
        formulaBottomLeft = "U = A / C_Ah",
        formulaBottomRight = "C_Ah = A / U",
        unitCheckTop = "[Wh] = [V] · [Ah]",
        unitCheckBottomLeft = "[V] = [Wh] / [Ah]",
        unitCheckBottomRight = "[Ah] = [Wh] / [V]",
        explainTop = "12 V / 50 Ah батерия съхранява 600 Wh = 0,6 kWh енергия.",
        explainBottomLeft = "Номиналното напрежение на батерийния пакет е U = A / C_Ah.",
        explainBottomRight = "За да съхраниш 4 800 Wh при 48 V, ти трябва пакет от 100 Ah."
    )

    // 22. LED resistor: U_R = I_LED * R_LED
    val ledResistor = FormulaTriangleSpec(
        id = "tri_ur_iled_rled",
        title = "Резистор за светодиод (U_R – I_LED – R_LED)",
        subtitle = "Където U_R = U_захр − U_LED е излишното напрежение, което резисторът трябва да „поеме“",
        top = TriangleVar("U_R", "Пад U_захр−U_LED", "V", 10.0, 1.0, 24.0),
        bottomLeft = TriangleVar("I_LED", "Ток (mA)", "mA", 20.0, 5.0, 30.0),
        bottomRight = TriangleVar("R_LED", "Резистор (kΩ)", "kΩ", 0.50, 0.1, 2.2),
        formulaTop = "U_R = I_LED · R_LED",
        formulaBottomLeft = "I_LED = U_R / R_LED",
        formulaBottomRight = "R_LED = (U_захр − U_LED) / I_LED",
        unitCheckTop = "[V] = [mA] · [kΩ]  (= [A]·[Ω])",
        unitCheckBottomLeft = "[mA] = [V] / [kΩ]",
        unitCheckBottomRight = "[kΩ] = [V] / [mA]",
        explainTop = "Падът върху резистора е U_R = U_захр − U_LED (напр. 12 V − 2 V = 10 V).",
        explainBottomLeft = "Ако сложиш твърде малък резистор, I_LED надвишава 20 mA и светодиодът изгаря!",
        explainBottomRight = "За 12 V и червен LED (2 V, 20 mA): R = 10 V / 0,02 A = 500 Ω (избираш 510 Ω или 560 Ω)."
    )

    // 23. Magnetic flux: Φ = B * S
    val magneticFlux = FormulaTriangleSpec(
        id = "tri_phi_b_s",
        title = "Магнитен поток (Φ – B – S)",
        subtitle = "При перпендикулярно поле (α = 0°, cos α = 1): потокът Φ през площ S",
        top = TriangleVar("Φ", "Поток (mWb)", "mWb", 8.0, 0.5, 100.0),
        bottomLeft = TriangleVar("B", "Индукция", "T", 0.8, 0.1, 2.0),
        bottomRight = TriangleVar("S", "Площ (×10⁻³ m²)", "×10⁻³ m²", 10.0, 1.0, 50.0),
        formulaTop = "Φ = B · S   (· cos α)",
        formulaBottomLeft = "B = Φ / S",
        formulaBottomRight = "S = Φ / B",
        unitCheckTop = "[Wb] = [T] · [m²]",
        unitCheckBottomLeft = "[T] = [Wb] / [m²]",
        unitCheckBottomRight = "[m²] = [Wb] / [T]",
        explainTop = "Магнитният поток е броят силови линии, преминаващи през площта S.",
        explainBottomLeft = "Индукцията B [T] показва колко гъсти са силовите линии (вебери на квадратен метър).",
        explainBottomRight = "Нужното сечение на магнитопровода за поток Φ при индукция B е S = Φ / B."
    )

    // 24. Flux linkage: Ψ = N * Φ
    val fluxLinkage = FormulaTriangleSpec(
        id = "tri_psi_n_phi",
        title = "Потокосцепление на бобина (Ψ – N – Φ)",
        subtitle = "Общият магнитен поток, обхванат от всички N навивки на бобината",
        top = TriangleVar("Ψ", "Потокосц. (mWb)", "mWb", 600.0, 20.0, 5000.0),
        bottomLeft = TriangleVar("N", "Навивки", "нав.", 200.0, 10.0, 1000.0),
        bottomRight = TriangleVar("Φ", "Поток (mWb)", "mWb", 3.0, 0.2, 20.0),
        formulaTop = "Ψ = N · Φ",
        formulaBottomLeft = "N = Ψ / Φ",
        formulaBottomRight = "Φ = Ψ / N",
        unitCheckTop = "[Wb] = [брой] · [Wb]",
        unitCheckBottomLeft = "[брой] = [Wb] / [Wb]",
        unitCheckBottomRight = "[Wb] = [Wb] / [брой]",
        explainTop = "Всяка навивка улавя поток Φ → общото потокосцепление на N навивки е N·Φ.",
        explainBottomLeft = "Броят навивки е отношението на пълното потокосцепление към потока през една навивка.",
        explainBottomRight = "Потокът през една навивка е Φ = Ψ / N."
    )

    // 25. Magnetic Ohm's Law: Fm = Φ * Rm
    val magneticOhm = FormulaTriangleSpec(
        id = "tri_fm_phi_rm",
        title = "Закон на Ом за магнитна верига (Fₘ – Φ – Rₘ)",
        subtitle = "Точна аналогия на U = I · R: МДС (Fₘ = N·I) създава поток Φ през магнитно съпротивление Rₘ",
        top = TriangleVar("Fₘ", "МДС (N·I)", "A", 400.0, 20.0, 2000.0),
        bottomLeft = TriangleVar("Φ", "Поток (mWb)", "mWb", 2.0, 0.1, 20.0),
        bottomRight = TriangleVar("Rₘ", "Магн. съпр. (kA/Wb)", "kA/Wb", 200.0, 20.0, 1000.0),
        formulaTop = "Fₘ = Φ · Rₘ",
        formulaBottomLeft = "Φ = Fₘ / Rₘ",
        formulaBottomRight = "Rₘ = Fₘ / Φ",
        unitCheckTop = "[A] = [mWb] · [kA/Wb]  (= [Wb]·[A/Wb])",
        unitCheckBottomLeft = "[Wb] = [A] / [A/Wb]",
        unitCheckBottomRight = "[A/Wb] = [A] / [Wb]",
        explainTop = "Магнитодвижещата сила Fₘ = N·I играе ролята на напрежението U в магнитната верига.",
        explainBottomLeft = "Потокът Φ играе ролята на тока I — феромагнитната сърцевина намалява Rₘ и усилва Φ!",
        explainBottomRight = "Въздушната междина силно увеличава магнитното съпротивление Rₘ."
    )

    // 26. Magnetomotive force: Fm = N * I
    val magnetomotiveForce = FormulaTriangleSpec(
        id = "tri_fm_n_i",
        title = "Магнитодвижеща сила (Fₘ – N – I)",
        subtitle = "Ампернавивките на бобината — източникът на магнитното поле",
        top = TriangleVar("Fₘ", "МДС", "A", 500.0, 10.0, 3000.0),
        bottomLeft = TriangleVar("N", "Навивки", "нав.", 250.0, 10.0, 1000.0),
        bottomRight = TriangleVar("I", "Ток", "A", 2.0, 0.2, 20.0),
        formulaTop = "Fₘ = N · I",
        formulaBottomLeft = "N = Fₘ / I",
        formulaBottomRight = "I = Fₘ / N",
        unitCheckTop = "[A] = [брой] · [A]",
        unitCheckBottomLeft = "[брой] = [A] / [A]",
        unitCheckBottomRight = "[A] = [A] / [брой]",
        explainTop = "Повече навивки или по-силен ток създават по-силна магнитодвижеща сила.",
        explainBottomLeft = "Броят навивки за желана МДС при ток I е N = Fₘ / I.",
        explainBottomRight = "Необходимият ток през намотка с N навивки е I = Fₘ / N."
    )

    // 27. Ampere force (90°): F = (B·l) * I
    val ampereForce = FormulaTriangleSpec(
        id = "tri_f_bl_i",
        title = "Сила на Ампер при 90° (F – B·l – I)",
        subtitle = "Максималната сила върху проводник с дължина l, перпендикулярен на поле B (sin 90° = 1)",
        top = TriangleVar("F", "Сила на Ампер", "N", 2.0, 0.1, 20.0),
        bottomLeft = TriangleVar("B·l", "Индукция × дълж.", "T·m", 0.4, 0.05, 2.0),
        bottomRight = TriangleVar("I", "Ток", "A", 5.0, 0.5, 20.0),
        formulaTop = "F = B · l · I  (· sin α)",
        formulaBottomLeft = "B · l = F / I",
        formulaBottomRight = "I = F / (B · l)",
        unitCheckTop = "[N] = [T·m] · [A]",
        unitCheckBottomLeft = "[T·m] = [N] / [A]",
        unitCheckBottomRight = "[A] = [N] / [T·m]",
        explainTop = "Това е силата, която върти всеки електродвигател (посока: правило на лявата ръка).",
        explainBottomLeft = "От измерената сила и тока можеш да определиш индукцията B = F / (I·l).",
        explainBottomRight = "По-голям ток дава по-голям въртящ момент на двигателя: I = F / (B·l)."
    )

    // 28. Faraday Induction: N·ΔΦ = |e| * Δt
    val faradayInduction = FormulaTriangleSpec(
        id = "tri_ndphi_e_dt",
        title = "Закон на Фарадей (N·ΔΦ – |e| – Δt)",
        subtitle = "Колкото по-бързо се променя магнитният поток (по-малко Δt), толкова по-високо е е.д.н. |e|!",
        top = TriangleVar("N·ΔΦ", "Промяна N·ΔΦ", "Wb", 1.0, 0.1, 10.0),
        bottomLeft = TriangleVar("|e|", "Индуц. е.д.н.", "V", 5.0, 0.5, 100.0),
        bottomRight = TriangleVar("Δt", "Време Δt", "s", 0.2, 0.02, 2.0),
        formulaTop = "N · ΔΦ = |e| · Δt",
        formulaBottomLeft = "|e| = N · ΔΦ / Δt",
        formulaBottomRight = "Δt = N · ΔΦ / |e|",
        unitCheckTop = "[Wb] = [V] · [s]",
        unitCheckBottomLeft = "[V] = [Wb] / [s]",
        unitCheckBottomRight = "[s] = [Wb] / [V]",
        explainTop = "Знакът „−“ (правило на Ленц) показва само посоката; големината се смята от този триъгълник.",
        explainBottomLeft = "Ако няма промяна на потока (ΔΦ = 0), индуцираното е.д.н. е нула!",
        explainBottomRight = "Времето за промяна на потока при постоянно е.д.н. |e| е Δt = N·ΔΦ / |e|."
    )

    // 29. Self-inductance: Ψ = L * I
    val selfInductance = FormulaTriangleSpec(
        id = "tri_psi_l_i",
        title = "Индуктивност на бобина (Ψ – L – I)",
        subtitle = "Връзка между потокосцепление Ψ = N·Φ, индуктивност L [H] и ток I [A]",
        top = TriangleVar("Ψ", "Потокосц. (N·Φ)", "Wb", 0.8, 0.05, 5.0),
        bottomLeft = TriangleVar("L", "Индуктивност", "H", 0.2, 0.02, 2.0),
        bottomRight = TriangleVar("I", "Ток", "A", 4.0, 0.5, 20.0),
        formulaTop = "Ψ = L · I",
        formulaBottomLeft = "L = Ψ / I  (= N·Φ / I)",
        formulaBottomRight = "I = Ψ / L",
        unitCheckTop = "[Wb] = [H] · [A]",
        unitCheckBottomLeft = "[H] = [Wb] / [A]",
        unitCheckBottomRight = "[A] = [Wb] / [H]",
        explainTop = "Потокосцеплението на бобина без насищане е пропорционално на тока I.",
        explainBottomLeft = "1 хенри означава, че ток 1 A създава потокосцепление 1 Wb (или 1 V при 1 A/s).",
        explainBottomRight = "Токът през бобината е I = Ψ / L."
    )

    // 30. RL Time Constant: L = τ * R
    val rlTimeConstant = FormulaTriangleSpec(
        id = "tri_l_tau_r",
        title = "RL времеконстанта (L – τ – R)",
        subtitle = "При бобина с индуктивност L и съпротивление R токът се установява за ≈ 5·τ",
        top = TriangleVar("L", "Индуктивност (mH)", "mH", 200.0, 10.0, 1000.0),
        bottomLeft = TriangleVar("τ", "Времеконст. (ms)", "ms", 10.0, 1.0, 100.0),
        bottomRight = TriangleVar("R", "Съпротивление", "Ω", 20.0, 2.0, 100.0),
        formulaTop = "L = τ · R",
        formulaBottomLeft = "τ = L / R",
        formulaBottomRight = "R = L / τ",
        unitCheckTop = "[H] = [s] · [Ω]  (или [mH] = [ms]·[Ω])",
        unitCheckBottomLeft = "[s] = [H] / [Ω]",
        unitCheckBottomRight = "[Ω] = [H] / [s]",
        explainTop = "Индуктивността е равна на произведението от времеконстантата и съпротивлението.",
        explainBottomLeft = "Внимание! За разлика от RC (R·C), при RL времеконстантата е L / R (деление на R)!",
        explainBottomRight = "По-голямото R кара преходния процес в бобината да завърши по-бързо."
    )

    // 31. Transformer ratio: U1 = k * U2
    val transformerRatio = FormulaTriangleSpec(
        id = "tri_u1_k_u2",
        title = "Трансформатор (U₁ – k – U₂)",
        subtitle = "Коефициентът на трансформация k = N₁/N₂ = U₁/U₂ = I₂/I₁ (понижаващ при k > 1)",
        top = TriangleVar("U₁", "Първично U₁", "V", 230.0, 12.0, 400.0),
        bottomLeft = TriangleVar("k", "Коеф. N₁/N₂", "", 10.0, 0.5, 25.0),
        bottomRight = TriangleVar("U₂", "Вторично U₂", "V", 23.0, 3.0, 230.0),
        formulaTop = "U₁ = k · U₂",
        formulaBottomLeft = "k = U₁ / U₂  (= N₁/N₂ = I₂/I₁)",
        formulaBottomRight = "U₂ = U₁ / k",
        unitCheckTop = "[V] = [безразм.] · [V]",
        unitCheckBottomLeft = "[безразм.] = [V] / [V]",
        unitCheckBottomRight = "[V] = [V] / [безразм.]",
        explainTop = "Първичното напрежение е k пъти вторичното (при k = 10: 230 V → 23 V).",
        explainBottomLeft = "Запомни: колкото пъти падне напрежението, толкова пъти РАСТЕ токът I₂ = k·I₁!",
        explainBottomRight = "Вторичното напрежение при понижаващ трансформатор е U₂ = U₁ / k."
    )

    // 32. RMS vs Peak: Um = U * √2
    val acRmsPeak = FormulaTriangleSpec(
        id = "tri_um_u_sqrt2",
        title = "Амплитуда и ефективна стойност (Uₘ – U – √2)",
        subtitle = "В контакта пише 230 V (ефективна/RMS), но пикът Uₘ стига ~325 V!",
        top = TriangleVar("Uₘ", "Амплитуда (пик)", "V", 325.3, 10.0, 600.0),
        bottomLeft = TriangleVar("U", "Ефективна (RMS)", "V", 230.0, 5.0, 400.0),
        bottomRight = TriangleVar("√2", "√2 (≈1,414)", "", 1.4142, 1.4142, 1.4142, isConstant = true),
        formulaTop = "Uₘ = √2 · U",
        formulaBottomLeft = "U = Uₘ / √2  (≈ 0,707·Uₘ)",
        formulaBottomRight = "Uₘ / U = √2  (≈ 1,414)",
        unitCheckTop = "[V] = [безразм.] · [V]",
        unitCheckBottomLeft = "[V] = [V] / [безразм.]",
        unitCheckBottomRight = "Съотношение за чиста синусоида",
        explainTop = "Изолацията и диодите трябва да издържат амплитудата Uₘ = √2·U, а не само RMS!",
        explainBottomLeft = "Мултицетът и формулите за мощност винаги ползват ефективната стойност U = Uₘ/√2.",
        explainBottomRight = "Коефициентът √2 ≈ 1,414 важи за чист синусоидален сигнал (и за тока: Iₘ = √2·I)."
    )

    // 33. Inductive reactance: XL = ω * L
    val inductiveReactance = FormulaTriangleSpec(
        id = "tri_xl_w_l",
        title = "Индуктивно съпротивление (X_L – ω – L)",
        subtitle = "Бобината спъва високите честоти (при DC: ω = 0 → X_L = 0 Ω)",
        top = TriangleVar("X_L", "Инд. съпр.", "Ω", 31.4, 1.0, 500.0),
        bottomLeft = TriangleVar("ω", "2πf (50Hz≈314)", "rad/s", 314.16, 62.8, 1256.0),
        bottomRight = TriangleVar("L", "Индуктивност", "H", 0.10, 0.01, 1.0),
        formulaTop = "X_L = ω · L  (= 2π·f·L)",
        formulaBottomLeft = "ω = X_L / L  (f = X_L/(2πL))",
        formulaBottomRight = "L = X_L / ω  (= X_L/(2πf))",
        unitCheckTop = "[Ω] = [rad/s] · [H]",
        unitCheckBottomLeft = "[rad/s] = [Ω] / [H]",
        unitCheckBottomRight = "[H] = [Ω] / [rad/s]",
        explainTop = "Колкото по-висока е честотата f или индуктивността L, толкова по-голямо е X_L.",
        explainBottomLeft = "Честотата, при която бобината има съпротивление X_L, е f = X_L / (2π·L).",
        explainBottomRight = "При 50 Hz (ω ≈ 314,16): L = X_L / 314,16."
    )

    // 34. Capacitive reactance: 1 = XC * (ωC)
    val capacitiveReactance = FormulaTriangleSpec(
        id = "tri_1_xc_wc",
        title = "Капацитивно съпротивление (1 – X_C – ω·C)",
        subtitle = "Кондензаторът спира DC (X_C → ∞) и пропуска все по-лесно високите честоти!",
        top = TriangleVar("1", "Единица", "", 1.0, 1.0, 1.0, isConstant = true),
        bottomLeft = TriangleVar("X_C", "Кап. съпр.", "Ω", 31.8, 2.0, 500.0),
        bottomRight = TriangleVar("ω·C", "2πf·C (S)", "S", 0.0314, 0.002, 0.2),
        formulaTop = "X_C · (2π·f·C) = 1",
        formulaBottomLeft = "X_C = 1 / (2π·f·C)",
        formulaBottomRight = "ω·C = 1 / X_C  →  C = 1/(2πf·X_C)",
        unitCheckTop = "[Ω] · [S] = 1",
        unitCheckBottomLeft = "[Ω] = 1 / ([rad/s] · [F])",
        unitCheckBottomRight = "[F] = 1 / ([rad/s] · [Ω])",
        explainTop = "X_C е обратно пропорционално и на честотата f, и на капацитета C!",
        explainBottomLeft = "При 50 Hz и C = 100 μF: X_C = 1 / (314,16 · 100·10⁻⁶) ≈ 31,8 Ω.",
        explainBottomRight = "За да получиш желаното X_C при 50 Hz, сметни C = 1 / (314,16 · X_C)."
    )

    // 35. AC Ohm's Law: U = I * Z
    val acOhmLaw = FormulaTriangleSpec(
        id = "tri_u_i_z",
        title = "Закон на Ом за AC верига (U – I – Z)",
        subtitle = "В променливотокови вериги пълното съпротивление (импеданс) Z замества R!",
        top = TriangleVar("U", "Напрежение (RMS)", "V", 200.0, 10.0, 400.0),
        bottomLeft = TriangleVar("I", "Ток (RMS)", "A", 2.0, 0.2, 20.0),
        bottomRight = TriangleVar("Z", "Импеданс", "Ω", 100.0, 5.0, 200.0),
        formulaTop = "U = I · Z",
        formulaBottomLeft = "I = U / Z",
        formulaBottomRight = "Z = U / I",
        unitCheckTop = "[V] = [A] · [Ω]",
        unitCheckBottomLeft = "[A] = [V] / [Ω]",
        unitCheckBottomRight = "[Ω] = [V] / [A]",
        explainTop = "Общото напрежение на RLC веригата е I·Z (а НЕ I·R + I·X!).",
        explainBottomLeft = "При резонанс Z спада до минимума Z = R и токът I достига максимума си!",
        explainBottomRight = "Импедансът Z = √(R² + (X_L − X_C)²) се мери в омове (Ω), също като R."
    )

    // 36. Impedance cos φ: R = Z * cos φ
    val impedanceCosPhi = FormulaTriangleSpec(
        id = "tri_r_z_cos",
        title = "Фактор на мощността от импеданса (R – Z – cos φ)",
        subtitle = "От триъгълника на съпротивленията: cos φ показва каква част от Z е активна",
        top = TriangleVar("R", "Активно R", "Ω", 60.0, 5.0, 200.0),
        bottomLeft = TriangleVar("Z", "Импеданс", "Ω", 100.0, 10.0, 250.0),
        bottomRight = TriangleVar("cos φ", "Фактор мощн.", "", 0.60, 0.10, 1.00),
        formulaTop = "R = Z · cos φ",
        formulaBottomLeft = "Z = R / cos φ",
        formulaBottomRight = "cos φ = R / Z",
        unitCheckTop = "[Ω] = [Ω] · [безразм.]",
        unitCheckBottomLeft = "[Ω] = [Ω] / [безразм.]",
        unitCheckBottomRight = "[безразм.] = [Ω] / [Ω]",
        explainTop = "Активното съпротивление е проекцията на импеданса: R = Z · cos φ.",
        explainBottomLeft = "Импедансът винаги е по-голям или равен на R (Z = R при cos φ = 1).",
        explainBottomRight = "За триъгълника 60–80–100: cos φ = 60 / 100 = 0,60 (φ ≈ 53,1°)."
    )

    // 37. Apparent power: S = U * I
    val apparentPower = FormulaTriangleSpec(
        id = "tri_s_u_i",
        title = "Пълна мощност при AC (S – U – I)",
        subtitle = "Трансформаторите, кабелите и генераторите се оразмеряват по пълна мощност S [VA]!",
        top = TriangleVar("S", "Пълна мощност", "VA", 2300.0, 50.0, 10000.0),
        bottomLeft = TriangleVar("U", "Напрежение", "V", 230.0, 12.0, 400.0),
        bottomRight = TriangleVar("I", "Ток", "A", 10.0, 0.5, 40.0),
        formulaTop = "S = U · I",
        formulaBottomLeft = "U = S / I",
        formulaBottomRight = "I = S / U",
        unitCheckTop = "[VA] = [V] · [A]",
        unitCheckBottomLeft = "[V] = [VA] / [A]",
        unitCheckBottomRight = "[A] = [VA] / [V]",
        explainTop = "Произведението U·I при променлив ток дава пълната мощност S във волтампери (VA)!",
        explainBottomLeft = "Напрежението е пълната мощност, разделена на тока.",
        explainBottomRight = "Токът в кабела зависи от S, а не само от P — затова ниският cos φ претоварва кабелите!"
    )

    // 38. Active power & cos φ: P = S * cos φ
    val activePowerCos = FormulaTriangleSpec(
        id = "tri_p_s_cos",
        title = "Активна мощност и cos φ (P – S – cos φ)",
        subtitle = "Каква част от пълната мощност S върши полезна работа P [W]",
        top = TriangleVar("P", "Активна мощност", "W", 1840.0, 50.0, 10000.0),
        bottomLeft = TriangleVar("S", "Пълна мощност", "VA", 2300.0, 100.0, 10000.0),
        bottomRight = TriangleVar("cos φ", "Фактор мощн.", "", 0.80, 0.20, 1.00),
        formulaTop = "P = S · cos φ  (= U·I·cos φ)",
        formulaBottomLeft = "S = P / cos φ",
        formulaBottomRight = "cos φ = P / S",
        unitCheckTop = "[W] = [VA] · [безразм.]",
        unitCheckBottomLeft = "[VA] = [W] / [безразм.]",
        unitCheckBottomRight = "[безразм.] = [W] / [VA]",
        explainTop = "Активната мощност P е частта от S, която се превръща в механична работа, топлина или светлина.",
        explainBottomLeft = "Колкото по-нисък е cos φ, толкова по-голяма пълна мощност S (и по-голям ток!) трябва за същата P.",
        explainBottomRight = "Идеалната цел при компенсация с кондензатори е cos φ ≥ 0,95."
    )

    // 39. Three-phase Star voltage: U_л = √3 * U_ф
    val threePhaseStar = FormulaTriangleSpec(
        id = "tri_ul_sqrt3_uf",
        title = "Трифазна Звезда (Y): U_л – √3 – U_ф",
        subtitle = "В Звезда токовете са равни (I_л = I_ф), а линейното напрежение е √3 пъти по-голямо!",
        top = TriangleVar("U_л", "Линейно U_л", "V", 398.4, 50.0, 690.0),
        bottomLeft = TriangleVar("√3", "√3 (≈1,732)", "", 1.7321, 1.7321, 1.7321, isConstant = true),
        bottomRight = TriangleVar("U_ф", "Фазно U_ф", "V", 230.0, 24.0, 400.0),
        formulaTop = "U_л = √3 · U_ф",
        formulaBottomLeft = "U_л / U_ф = √3  (≈ 1,732)",
        formulaBottomRight = "U_ф = U_л / √3",
        unitCheckTop = "[V] = 1,732 · [V]  (→ 400 V / 230 V)",
        unitCheckBottomLeft = "Звезда (Y): I_л = I_ф",
        unitCheckBottomRight = "[V] = [V] / 1,732",
        explainTop = "Между две фази има 400 V (√3 × 230 V), а между фаза и нула — 230 V!",
        explainBottomLeft = "Коефициентът √3 идва от векторната разлика на две фази под ъгъл 120°.",
        explainBottomRight = "За да намериш фазното напрежение в Звезда, раздели линейното на 1,732."
    )

    // 40. Three-phase Delta current: I_л = √3 * I_ф
    val threePhaseDelta = FormulaTriangleSpec(
        id = "tri_il_sqrt3_if",
        title = "Трифазен Триъгълник (Δ): I_л – √3 – I_ф",
        subtitle = "В Триъгълник напреженията са равни (U_л = U_ф), а линейният ток е √3 пъти по-голям!",
        top = TriangleVar("I_л", "Линеен ток I_л", "A", 17.32, 1.0, 100.0),
        bottomLeft = TriangleVar("√3", "√3 (≈1,732)", "", 1.7321, 1.7321, 1.7321, isConstant = true),
        bottomRight = TriangleVar("I_ф", "Фазен ток I_ф", "A", 10.0, 0.5, 60.0),
        formulaTop = "I_л = √3 · I_ф",
        formulaBottomLeft = "I_л / I_ф = √3  (≈ 1,732)",
        formulaBottomRight = "I_ф = I_л / √3",
        unitCheckTop = "[A] = 1,732 · [A]",
        unitCheckBottomLeft = "Триъгълник (Δ): U_л = U_ф",
        unitCheckBottomRight = "[A] = [A] / 1,732",
        explainTop = "Всеки линеен кабел захранва два клона под 120°, затова I_л = √3 · I_ф.",
        explainBottomLeft = "При Δ няма нулев проводник, а всяка фаза получава пълните 400 V!",
        explainBottomRight = "Токът през една намотка в Δ е I_ф = I_л / 1,732."
    )

    // 41. Motor efficiency: P_вал = η * P_ел
    val motorEfficiency = FormulaTriangleSpec(
        id = "tri_pval_eta_pel",
        title = "КПД на електродвигател (P_вал – η – P_ел)",
        subtitle = "На табелката на двигателя пише полезната мощност P_вал — за тока винаги дели на η!",
        top = TriangleVar("P_вал", "Мех. мощност", "kW", 5.5, 0.5, 30.0),
        bottomLeft = TriangleVar("η", "КПД (0..1)", "", 0.88, 0.50, 0.98),
        bottomRight = TriangleVar("P_ел", "Консум. P_ел", "kW", 6.25, 0.6, 35.0),
        formulaTop = "P_вал = η · P_ел",
        formulaBottomLeft = "η = P_вал / P_ел",
        formulaBottomRight = "P_ел = P_вал / η",
        unitCheckTop = "[kW] = [безразм.] · [kW]",
        unitCheckBottomLeft = "[безразм.] = [kW] / [kW]  (×100 %)",
        unitCheckBottomRight = "[kW] = [kW] / [безразм.]",
        explainTop = "Полезната мощност на вала винаги е по-малка от консумираната от мрежата.",
        explainBottomLeft = "Разликата P_ел − P_вал се губи като топлина в намотките, желязото и лагерите.",
        explainBottomRight = "КАПАН НА ИЗПИТ: Винаги първо намери P_ел = P_вал / η, и чак после смятай тока!"
    )

    // 42. Synchronous motor speed: 60·f = n1 * p
    val motorSyncSpeed = FormulaTriangleSpec(
        id = "tri_60f_n1_p",
        title = "Синхронна скорост на двигател (60·f – n₁ – p)",
        subtitle = "Скоростта на въртящото се магнитно поле при честота f и p двойки полюси",
        top = TriangleVar("60·f", "60 × честота", "об/min", 3000.0, 600.0, 6000.0),
        bottomLeft = TriangleVar("n₁", "Скорост n₁", "об/min", 1500.0, 500.0, 3000.0),
        bottomRight = TriangleVar("p", "Двойки полюси", "дв.", 2.0, 1.0, 6.0),
        formulaTop = "60 · f = n₁ · p",
        formulaBottomLeft = "n₁ = 60 · f / p",
        formulaBottomRight = "p = 60 · f / n₁",
        unitCheckTop = "[об/min] = [об/min] · [двойки]",
        unitCheckBottomLeft = "При 50 Hz: 3000 / p (3000, 1500, 1000, 750)",
        unitCheckBottomRight = "Цели числа p = 1, 2, 3, 4...",
        explainTop = "При 50 Hz числителят е точно 60 × 50 = 3 000 об/min.",
        explainBottomLeft = "Двигател с 4 полюса (p = 2 двойки) има синхронна скорост 1500 об/min (ротор ~1450).",
        explainBottomRight = "По оборотите на табелката веднага познаваш броя двойки полюси p."
    )

    // 43. Full-wave Rectifier (Graetz): 2·Um = U_ср * π
    val rectifierGraetz = FormulaTriangleSpec(
        id = "tri_2um_usr_pi",
        title = "Изправител на Грец (2·Uₘ – U_ср – π)",
        subtitle = "Средно (DC) напрежение след двуполупериоден мостов изправител без филтър",
        top = TriangleVar("2·Uₘ", "2 × амплитуда", "V", 200.0, 10.0, 650.0),
        bottomLeft = TriangleVar("U_ср", "Средно DC U_ср", "V", 63.66, 3.0, 220.0),
        bottomRight = TriangleVar("π", "π (≈3,1416)", "", 3.1416, 3.1416, 3.1416, isConstant = true),
        formulaTop = "2 · Uₘ = U_ср · π  →  Uₘ = π·U_ср/2",
        formulaBottomLeft = "U_ср = 2 · Uₘ / π  (≈ 0,637·Uₘ)",
        formulaBottomRight = "2·Uₘ / U_ср = π  (≈ 3,1416)",
        unitCheckTop = "[V] = [V] · [безразм.]",
        unitCheckBottomLeft = "Двуполупериодно: 2× повече от 1/2 период!",
        unitCheckBottomRight = "Константата π ≈ 3,1416",
        explainTop = "При еднополупериодно изправяне формулата е без двойката: U_ср = Uₘ / π.",
        explainBottomLeft = "При амплитуда Uₘ = 100 V (2·Uₘ = 200 V) мостът на Грец дава U_ср ≈ 63,7 V.",
        explainBottomRight = "Когато добавиш изглаждащ кондензатор на изхода, DC напрежението се качва близо до Uₘ!"
    )

    // PYTHAGOREAN RIGHT-ANGLE TRIANGLES (AC Impedance & AC Power)
    val pythagoreanImpedance = PythagoreanTriangleSpec(
        id = "pyth_z_r_x",
        title = "Питагоров триъгълник на съпротивленията (Z – R – X)",
        subtitle = "Докосни коя да е страна (Z, R или X), за да превключиш формулата и да видиш ъгъла φ!",
        hyp = TriangleVar("Z", "Импеданс", "Ω", 50.0, 10.0, 200.0),
        adj = TriangleVar("R", "Активно R", "Ω", 30.0, 5.0, 150.0),
        opp = TriangleVar("X", "Реактивно |X_L−X_C|", "Ω", 40.0, 5.0, 150.0),
        cosFormula = "cos φ = R / Z",
        tanFormula = "tg φ = X / R"
    )

    val pythagoreanPower = PythagoreanTriangleSpec(
        id = "pyth_s_p_q",
        title = "Питагоров триъгълник на мощностите (S – P – Q)",
        subtitle = "Докосни S, P или Q — пълната мощност S [VA] е хипотенузата!",
        hyp = TriangleVar("S", "Пълна S", "VA", 1000.0, 100.0, 5000.0),
        adj = TriangleVar("P", "Активна P", "W", 800.0, 50.0, 4000.0),
        opp = TriangleVar("Q", "Реактивна Q", "var", 600.0, 50.0, 4000.0),
        cosFormula = "cos φ = P / S",
        tanFormula = "tg φ = Q / P"
    )

    /** Master list of the most important triangles for the Tools hub. */
    val allCoreTriangles: List<FormulaTriangleSpec> = listOf(
        ohmLaw,
        powerUI,
        workPowerTime,
        currentChargeTime,
        powerI2R,
        powerU2R,
        ohmFullCircuit,
        wireResistance,
        capacitorCharge,
        rcTimeConstant,
        uniformFieldPlates,
        electrostaticWork,
        batteryCapacity,
        batteryEnergy,
        ledResistor,
        magneticFlux,
        magneticOhm,
        ampereForce,
        faradayInduction,
        selfInductance,
        rlTimeConstant,
        transformerRatio,
        acRmsPeak,
        frequencyPeriod,
        angularFrequency,
        inductiveReactance,
        capacitiveReactance,
        acOhmLaw,
        impedanceCosPhi,
        apparentPower,
        activePowerCos,
        threePhaseStar,
        threePhaseDelta,
        motorEfficiency,
        motorSyncSpeed,
        rectifierGraetz
    )
}

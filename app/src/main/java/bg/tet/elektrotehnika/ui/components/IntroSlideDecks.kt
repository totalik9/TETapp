package bg.tet.elektrotehnika.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSoft
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.slideText(
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizePx: Float = 22f,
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

private data class IntroSlideContent(
    val badge: String,
    val title: String,
    val body: String,
    val bulletPoints: List<String>,
    val takeaway: String
)

private val atomsSlides = listOf(
    IntroSlideContent(
        badge = "СЛАЙД 1 · НАЧАЛО",
        title = "Какво всъщност е електричеството?",
        body = "Светкавицата в небето, искрата от пуловера, контактът 230 V и процесорът в телефона ти имат едно и също общо начало — движението на невидими заредени частици, наречени електрони.",
        bulletPoints = listOf(
            "Всичко около нас (медта в кабела, въздухът, водата, самите ние) е изградено от атоми.",
            "Вътре във всеки атом има положителни и отрицателни заряди.",
            "Когато успеем да накараме електроните да се движат организирано в една посока, получаваме електрически ток!"
        ),
        takeaway = "Електричеството не е „магическа течност“ — то е поведението на зарядите вътре в атомите."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 2 · ЙЕРАРХИЯ",
        title = "От вещество към молекули и атоми",
        body = "Ако увеличиш милиард пъти един предмет — например капка вода или медна жица — ще видиш подредени градивни частици:",
        bulletPoints = listOf(
            "Вещество (материя): например вода, мед, пластмаса, кислород.",
            "Молекула: група от 2 или повече свързани атома — напр. водата H₂O (2 водородни + 1 кислороден атом) или кислородът O₂.",
            "Кристална решетка (при металите): милиарди атоми, подредени правилно един до друг като в 3D мрежа.",
            "Атом: най-малката частица на химичния елемент, която запазва свойствата му (размер ~0,1 нанометра = 10⁻¹⁰ m)."
        ),
        takeaway = "Вещество → Молекули / Кристална решетка → Атоми → Протони, Неутрони и Електрони."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 3 · СТРОЕЖ НА АТОМА",
        title = "Ядро (p⁺, n⁰) и електронна обвивка (e⁻)",
        body = "Всеки атом има тежко, плътно ядро в центъра и леки електрони, които обикалят около него с огромна скорост. Изпробвай различните елементи по-долу!",
        bulletPoints = listOf(
            "Протон (p⁺): намира се в ядрото, има ПОЛОЖИТЕЛЕН заряд (+e) и е ~1 836 пъти по-тежък от електрона.",
            "Неутрон (n⁰): също е в ядрото, има НУЛЕВ заряд (неутрален) и „слепва“ протоните заедно.",
            "Електрон (e⁻): обикаля около ядрото, има ОТРИЦАТЕЛЕН заряд (−e = −1,602·10⁻¹⁹ C) и е изключително лек — затова именно електроните се движат!"
        ),
        takeaway = "В нормален (неутрален) атом броят на протоните (+) е равен на броя на електроните (−)."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 4 · ЕЛЕКТРОННИ СЛОЕВЕ",
        title = "Слоеве и валентни електрони — тайната на медта!",
        body = "Електроните не обикалят безразборно — те са подредени в слоеве (K, L, M, N) като обвивки на лук. Най-важен за електротехниката е най-външният слой — валентният.",
        bulletPoints = listOf(
            "Вътрешните електрони са здраво привлечени от ядрото и не могат да го напуснат.",
            "Най-външните (валентни) електрони са най-далече от ядрото и връзката им е най-слаба.",
            "Медта (Cu) има 29 електрона: 2 + 8 + 18 + 1! Само ЕДИН самотен електрон в последния слой — той се откъсва почти без усилие и става „свободен електрон“!"
        ),
        takeaway = "Елементите с 1–3 валентни електрона са метали (проводници); тези с 8 са стабилни изолатори."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 5 · МОЛЕКУЛИ И ВРЪЗКИ",
        title = "Как атомите правят молекули и метали?",
        body = "Атомите се стремят да запълнят външния си слой. Начинът, по който си обменят или споделят електрони, определя дали материалът провежда ток:",
        bulletPoints = listOf(
            "Ковалентна връзка (напр. H₂O, пластмаса PVC): атомите споделят двойки електрони — няма свободни електрони → отличен изолатор!",
            "Йонна връзка (напр. готварска сол Na⁺Cl⁻): единият атом отдава електрон, другият го приема. В твърдо състояние не провежда, но разтворена във вода йоните се движат свободно (електролит!).",
            "Метална връзка (Cu, Al, Ag): атомите пускат валентните си електрони в общо „море от свободни електрони“, което тече лесно през целия кабел!"
        ),
        takeaway = "Пластмасата изолира кабела заради ковалентните си връзки, а медта вътре провежда заради металната връзка."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 6 · ЙОНИЗАЦИЯ",
        title = "Йони: какво става, когато атом загуби или спечели електрон?",
        body = "Ядрото (протоните) НЕ се променя при електрически процеси — променя се само броят на електроните! Изпробвай с бутоните по-долу:",
        bulletPoints = listOf(
            "Неутрален атом: брой p⁺ = брой e⁻ → общ заряд 0.",
            "Положителен йон (катион, +): атомът е ЗАГУБИЛ електрон → има излишък от протони (+).",
            "Отрицателен йон (анион, −): атомът е ПРИЕЛ допълнителен електрон → има излишък от електрони (−)."
        ),
        takeaway = "Внимание: Положително заредено тяло има НЕДОСТИГ на електрони (а не добавени протони!)."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 7 · СТАТИЧНО ЕЛЕКТРИЧЕСТВО",
        title = "Закон за запазване на заряда",
        body = "Когато натъркаш балон във вълнен пуловер, не „създаваш“ нов заряд от нищото — просто преместваш електрони от вълната върху балона!",
        bulletPoints = listOf(
            "Балонът събира излишни електрони → зарежда се отрицателно (−).",
            "Пуловерът губи точно толкова електрони → зарежда се положително (+).",
            "Общият заряд на системата остава същият: q₁ + q₂ = const (Закон за запазване на заряда).",
            "Едноименните заряди (+/+ и −/−) се отблъскват, а разноименните (+/−) се привличат!"
        ),
        takeaway = "Електрическият заряд нито се създава, нито се унищожава — само се пренася от едно тяло на друго."
    )
)

@Composable
fun AtomsMoleculesSlideDeck(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { atomsSlides.size })
    val scope = rememberCoroutineScope()

    // Interactive state for slide 3 (element selector) & slide 6 (ionization charge)
    var selectedElement by remember { mutableIntStateOf(2) } // 0=H, 1=C, 2=Cu
    var ionCharge by remember { mutableIntStateOf(0) } // -1, 0, +1

    val inf = rememberInfiniteTransition(label = "atomsAnim")
    val orbitAngle by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )
    val rubPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "rub"
    )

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Интерактивни слайдове: Атоми и молекули",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = GoldAccent, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "${pagerState.currentPage + 1} / ${atomsSlides.size}",
                        color = NavyPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1).toFloat() / atomsSlides.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val slide = atomsSlides[page]
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            slide.badge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        slide.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Animated Illustration Canvas per slide
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    ) {
                        when (page) {
                            0 -> drawSlideElectricityOverview(orbitAngle)
                            1 -> drawSlideMatterHierarchy(orbitAngle)
                            2 -> drawSlideBohrAtom(selectedElement, orbitAngle)
                            3 -> drawSlideCopperShells(orbitAngle)
                            4 -> drawSlideBondsComparison(orbitAngle)
                            5 -> drawSlideIonization(ionCharge, orbitAngle)
                            else -> drawSlideStaticTransfer(rubPhase)
                        }
                    }

                    // Slide-specific interactive controls
                    if (page == 2) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Водород (H · 1e⁻)", "Въглерод (C · 6e⁻)", "Мед (Cu · 29e⁻)").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = selectedElement == idx,
                                    onClick = { selectedElement = idx },
                                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else if (page == 5) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { ionCharge = 1 },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Махни e⁻ (+)", style = MaterialTheme.typography.labelMedium) }
                            OutlinedButton(
                                onClick = { ionCharge = 0 },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Неутрален (0)", style = MaterialTheme.typography.labelMedium) }
                            OutlinedButton(
                                onClick = { ionCharge = -1 },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Добави e⁻ (−)", style = MaterialTheme.typography.labelMedium) }
                        }
                    }

                    Text(slide.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        slide.bulletPoints.forEach { b ->
                            Row {
                                Text("▸ ", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Text(b, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Surface(
                        color = GreenSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GreenSuccess.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Запомни: ${slide.takeaway}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF14532D),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Slide Navigation Controls
            SlidePagerNavRow(
                currentPage = pagerState.currentPage,
                pageCount = atomsSlides.size,
                onPrev = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
                onNext = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(atomsSlides.lastIndex)) } }
            )
        }
    }
}

private val conductorsSlides = listOf(
    IntroSlideContent(
        badge = "СЛАЙД 1 · ПРОВОДНИЦИ",
        title = "Проводници — „магистрала“ за свободни електрони",
        body = "В металите (сребро Ag, мед Cu, злато Au, алуминий Al) атомите образуват кристална решетка от положителни йони, а валентните им електрони се движат свободно из целия метал.",
        bulletPoints = listOf(
            "Мед (Cu): най-доброто съотношение проводимост / цена — стандарт за кабели в дома и индустрията.",
            "Алуминий (Al): по-лек и по-евтин — използва се за въздушни далекопроводи високо напрежение.",
            "Сребро (Ag): най-добрият проводник при стайна температура, но скъп — за специални контакти."
        ),
        takeaway = "Много свободни електрони = ниско съпротивление = отличен проводник!"
    ),
    IntroSlideContent(
        badge = "СЛАЙД 2 · ИЗОЛАТОРИ",
        title = "Изолатори (Диелектрици) — електроните са „заключени“",
        body = "В PVC изолацията, гумата, стъклото, порцелана и сухия въздух всички електрони са здраво свързани към своите атоми и молекули.",
        bulletPoints = listOf(
            "При нормално напрежение електроните само трептят около атомите си — ток НЕ тече.",
            "Затова кабелът има мед отвътре (да води тока) и PVC изолация отвън (да пази теб!).",
            "Внимание: при екстремно високо напрежение полето откъсва електрони и настъпва ПРОБИВ (напр. мълния през въздуха при ~30 kV/cm!)."
        ),
        takeaway = "Няма свободни електрони = огромно съпротивление = безопасна изолация (до пробивното напрежение)."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 3 · ПОЛУПРОВОДНИЦИ",
        title = "Полупроводници — умните материали на електрониката",
        body = "Силицият (Si) и германият (Ge) имат точно 4 валентни електрона. При много ниска температура са изолатори, но при нагряване, осветяване или добавяне на примеси (легиране) започват да провеждат!",
        bulletPoints = listOf(
            "Когато електрон се освободи от връзката, на мястото му остава празно място — „дупка“ (действа като положителен заряд +).",
            "С добавяне на примеси правим N-тип (излишък на електрони) и P-тип (излишък на дупки).",
            "От тях се правят диоди, LED, соларни панели, транзистори и процесорите в компютрите!"
        ),
        takeaway = "Проводниците винаги провеждат, изолаторите спират тока, а полупроводниците се УПРАВЛЯВАТ!"
    ),
    IntroSlideContent(
        badge = "СЛАЙД 4 · РАЖДАНЕ НА ТОКА",
        title = "Как напрежението превръща хаоса в електрически ток",
        body = "Превключи ключа по-долу! Дори без батерия, свободните електрони в медта подскачат хаотично във всички посоки заради топлината — общият поток е 0 A.",
        bulletPoints = listOf(
            "Ключ ИЗКЛ (U = 0 V): хаотично топлинно движение — толкова електрони отиват наляво, колкото и надясно → I = 0 A.",
            "Ключ ВКЛ (U > 0 V): батерията създава електрично поле по целия проводник — всички свободни електрони започват да се придвижват насочено от (−) към (+)!",
            "За да тече постоянен ток, са нужни 3 неща: свободни заряди + източник на напрежение + ЗАТВОРЕНА верига."
        ),
        takeaway = "Електрическият ток е НАСОЧЕНО движение на свободни заредени частици под действие на електрично поле."
    ),
    IntroSlideContent(
        badge = "СЛАЙД 5 · ВОДНА АНАЛОГИЯ",
        title = "Най-лесната аналогия: Вода в тръба vs Електрическа верига",
        body = "Ако някога се объркаш кое е напрежение, кое ток и кое съпротивление, представи си резервоар с вода и тръба:",
        bulletPoints = listOf(
            "Напрежение U [V] = Налягането (височината на водата) — това е „тласъкът“, който кара зарядите да текат.",
            "Ток I [A] = Дебитът (колко литра вода минават в секунда) — колко кулона заряд минават за 1 s.",
            "Съпротивление R [Ω] = Стеснението в тръбата — колкото е по-тясна тръбата (по-голямо R), толкова по-слаб е дебитът (токът I)!"
        ),
        takeaway = "Повече налягане (U) → по-силен поток (I). По-тясна тръба (R) → по-слаб поток (I). Точно I = U / R!"
    ),
    IntroSlideContent(
        badge = "СЛАЙД 6 · ПОСОКА И СКОРОСТ",
        title = "Техническа посока (+ → −) и защо лампата светва мигновено?",
        body = "Два факта, които изненадват почти всеки начинаещ в 9. клас:",
        bulletPoints = listOf(
            "Техническа посока на тока I: исторически е прието токът да тече от (+) към (−) извън източника — това е стандарт във всички схеми по света, макар електроните в металите да се движат от (−) към (+).",
            "Скорост на дрейфа на електроните: само ~0,1 до 1 mm в секунда (по-бавно от охлюв!).",
            "Скорост на електричния сигнал (полето): близо до скоростта на светлината (~200 000–300 000 km/s)! Като пълен маркуч с вода — щом пуснеш крана, водата тръгва веднага от другия край!"
        ),
        takeaway = "Електроните пълзят бавно, но електричното поле ги „бутва“ почти мигновено по целия кабел."
    )
)

@Composable
fun ConductorsCurrentSlideDeck(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { conductorsSlides.size })
    val scope = rememberCoroutineScope()

    var semiHeated by remember { mutableStateOf(false) }
    var batteryOn by remember { mutableStateOf(true) }

    val inf = rememberInfiniteTransition(label = "condAnim")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "condPhase"
    )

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
                Text(
                    "Интерактивни слайдове: Проводници и ток",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = GoldAccent, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "${pagerState.currentPage + 1} / ${conductorsSlides.size}",
                        color = NavyPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1).toFloat() / conductorsSlides.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val slide = conductorsSlides[page]
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            slide.badge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        slide.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp))
                    ) {
                        when (page) {
                            0 -> drawSlideConductor(phase)
                            1 -> drawSlideInsulator(phase)
                            2 -> drawSlideSemiconductor(semiHeated, phase)
                            3 -> drawSlideChaosVsDrift(batteryOn, phase)
                            4 -> drawSlideWaterAnalogy(phase)
                            else -> drawSlideDirectionAndSpeed(phase)
                        }
                    }

                    if (page == 2) {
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
                                if (semiHeated) "Нагрят / Осветeн Si → свободни e⁻ и дупки!" else "Студен Si (0 K) → държи се като изолатор",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(checked = semiHeated, onCheckedChange = { semiHeated = it })
                        }
                    } else if (page == 3) {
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
                                if (batteryOn) "Батерия ВКЛ (U = 12 V) → насочен ток I!" else "Батерия ИЗКЛ (U = 0 V) → хаос, I = 0 A",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (batteryOn) GreenSuccess else RedAlert,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(checked = batteryOn, onCheckedChange = { batteryOn = it })
                        }
                    }

                    Text(slide.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        slide.bulletPoints.forEach { b ->
                            Row {
                                Text("▸ ", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Text(b, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Surface(
                        color = GreenSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GreenSuccess.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Запомни: ${slide.takeaway}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF14532D),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            SlidePagerNavRow(
                currentPage = pagerState.currentPage,
                pageCount = conductorsSlides.size,
                onPrev = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } },
                onNext = { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(conductorsSlides.lastIndex)) } }
            )
        }
    }
}

@Composable
internal fun SlidePagerNavRow(
    currentPage: Int,
    pageCount: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedButton(
            onClick = onPrev,
            enabled = currentPage > 0,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Назад")
        }

        // Dot indicators (compact if many pages)
        if (pageCount <= 9) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until pageCount) {
                    Box(
                        modifier = Modifier
                            .size(if (i == currentPage) 9.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            )
                    )
                }
            }
        } else {
            Text(
                "Слайд ${currentPage + 1} от $pageCount",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Button(
            onClick = onNext,
            enabled = currentPage < pageCount - 1,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
        ) {
            Text("Напред")
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = GoldAccent)
        }
    }
}

// ---------- Canvas Illustrations for Atoms & Molecules Slides ----------

private fun DrawScope.drawSlideElectricityOverview(angle: Float) {
    val w = size.width
    val h = size.height
    val cy = h * 0.50f
    // Left: Atom -> Middle: Flowing electrons in wire -> Right: Glowing bulb
    val ax = w * 0.20f
    drawCircle(Color(0xFFDBEAFE), 42f, Offset(ax, cy), style = Stroke(3f))
    drawCircle(RedAlert, 12f, Offset(ax, cy))
    slideText("+", ax, cy + 7f, Color.White, 22f)
    val ex = ax + 42f * cos(angle)
    val ey = cy + 42f * sin(angle)
    drawCircle(Color(0xFF2563EB), 8f, Offset(ex, ey))
    slideText("Атом", ax, h * 0.88f, NavyPrimary, 20f)

    // Wire with moving electrons
    drawLine(Color(0xFF334155), Offset(w * 0.34f, cy), Offset(w * 0.68f, cy), 12f)
    val frac = (angle / (2f * PI.toFloat())) % 1f
    for (k in 0 until 4) {
        val u = (frac + k / 4f) % 1f
        val px = w * 0.36f + u * (w * 0.30f)
        drawCircle(Color(0xFF60A5FA), 7f, Offset(px, cy))
    }
    slideText("Движение на e⁻", w * 0.51f, h * 0.88f, Color(0xFF2563EB), 20f)

    // Glowing lamp
    val lx = w * 0.82f
    drawCircle(Color(0x66FACC15), 42f, Offset(lx, cy - 6f))
    drawCircle(Color(0xFFFEF08A), 26f, Offset(lx, cy - 6f))
    drawCircle(OrangeWarm, 26f, Offset(lx, cy - 6f), style = Stroke(3.5f))
    drawRect(Color(0xFF64748B), Offset(lx - 12f, cy + 20f), Size(24f, 16f))
    slideText("Енергия!", lx, h * 0.88f, OrangeWarm, 20f)
}

private fun DrawScope.drawSlideMatterHierarchy(angle: Float) {
    val w = size.width
    val h = size.height
    val cy = h * 0.46f

    // Box 1: Copper wire (Matter)
    drawRoundRect(Color(0xFFFFEDD5), Offset(w * 0.04f, cy - 26f), Size(w * 0.24f, 52f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFB45309), Offset(w * 0.04f, cy - 26f), Size(w * 0.24f, 52f), CornerRadius(12f, 12f), style = Stroke(3f))
    slideText("Мед / Вода", w * 0.16f, cy + 7f, Color(0xFF78350F), 19f)
    slideText("1. Вещество", w * 0.16f, h * 0.86f, NavyPrimary, 19f)

    slideText("→", w * 0.325f, cy + 8f, Color(0xFF64748B), 28f)

    // Box 2: H2O Molecule
    val mx = w * 0.50f
    drawLine(Color(0xFF64748B), Offset(mx, cy - 10f), Offset(mx - 28f, cy + 16f), 5f)
    drawLine(Color(0xFF64748B), Offset(mx, cy - 10f), Offset(mx + 28f, cy + 16f), 5f)
    drawCircle(RedAlert, 18f, Offset(mx, cy - 10f))
    slideText("O", mx, cy - 3f, Color.White, 21f)
    drawCircle(Color(0xFF2563EB), 13f, Offset(mx - 28f, cy + 16f))
    slideText("H", mx - 28f, cy + 22f, Color.White, 17f)
    drawCircle(Color(0xFF2563EB), 13f, Offset(mx + 28f, cy + 16f))
    slideText("H", mx + 28f, cy + 22f, Color.White, 17f)
    slideText("2. Молекула (H₂O)", mx, h * 0.86f, NavyPrimary, 19f)

    slideText("→", w * 0.675f, cy + 8f, Color(0xFF64748B), 28f)

    // Box 3: Single Atom
    val ax = w * 0.84f
    drawCircle(Color(0xFF93C5FD), 36f, Offset(ax, cy), style = Stroke(2.5f))
    drawCircle(RedAlert, 11f, Offset(ax, cy))
    slideText("+", ax, cy + 7f, Color.White, 20f)
    drawCircle(Color(0xFF2563EB), 7f, Offset(ax + 36f * cos(angle), cy + 36f * sin(angle)))
    drawCircle(Color(0xFF2563EB), 7f, Offset(ax + 36f * cos(angle + PI.toFloat()), cy + 36f * sin(angle + PI.toFloat())))
    slideText("3. Атом", ax, h * 0.86f, NavyPrimary, 19f)
}

private fun DrawScope.drawSlideBohrAtom(elementIdx: Int, angle: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.38f
    val cy = h * 0.50f

    val shells = when (elementIdx) {
        0 -> listOf(1)           // H: 1
        1 -> listOf(2, 4)        // C: 2, 4
        else -> listOf(2, 8, 18, 1) // Cu: 2, 8, 18, 1
    }
    val radii = when (shells.size) {
        1 -> listOf(52f)
        2 -> listOf(34f, 64f)
        else -> listOf(24f, 40f, 56f, 72f)
    }

    // Nucleus
    drawCircle(RedAlert, 14f, Offset(cx, cy))
    val nucLabel = when (elementIdx) {
        0 -> "+1"
        1 -> "+6"
        else -> "+29"
    }
    slideText(nucLabel, cx, cy + 6f, Color.White, 16f)

    shells.forEachIndexed { sIdx, count ->
        val r = radii[sIdx]
        val isValence = sIdx == shells.lastIndex
        drawCircle(
            color = if (isValence) OrangeWarm.copy(alpha = 0.7f) else Color(0xFF94A3B8),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(if (isValence) 3f else 2f)
        )
        val dir = if (sIdx % 2 == 0) 1f else -1f
        val speed = if (isValence) 1.0f else 0.7f
        for (k in 0 until count) {
            val a = angle * dir * speed + (2.0 * PI * k / count).toFloat()
            val px = cx + r * cos(a)
            val py = cy + r * sin(a)
            drawCircle(
                color = if (isValence) OrangeWarm else Color(0xFF2563EB),
                radius = if (isValence) 7f else 4.5f,
                center = Offset(px, py)
            )
        }
    }

    // Right side legend
    val lx = w * 0.76f
    val title = when (elementIdx) {
        0 -> "Водород (H)"
        1 -> "Въглерод (C)"
        else -> "Мед (Cu)"
    }
    val detail1 = when (elementIdx) {
        0 -> "1 протон (+), 1 e⁻"
        1 -> "6p⁺, 6n⁰, 6e⁻ (2+4)"
        else -> "29p⁺, 35n⁰, 29e⁻"
    }
    val detail2 = when (elementIdx) {
        0 -> "Най-простият атом"
        1 -> "4 валентни e⁻"
        else -> "Слоеве: 2·8·18·1"
    }
    val detail3 = when (elementIdx) {
        0 -> "Заряд: неутрален (0)"
        1 -> "Гради молекули"
        else -> "1 свободен валентен!"
    }
    slideText(title, lx, h * 0.28f, NavyPrimary, 24f)
    slideText(detail1, lx, h * 0.46f, Color(0xFF334155), 19f, bold = false)
    slideText(detail2, lx, h * 0.62f, Color(0xFF334155), 19f, bold = false)
    slideText(detail3, lx, h * 0.78f, OrangeWarm, 19f, bold = true)
}

private fun DrawScope.drawSlideCopperShells(angle: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.34f
    val cy = h * 0.52f
    val radii = listOf(22f, 38f, 54f, 70f)
    val labels = listOf("K(2)", "L(8)", "M(18)", "N(1)")

    drawCircle(RedAlert, 13f, Offset(cx, cy))
    slideText("Cu", cx, cy + 6f, Color.White, 16f)

    radii.forEachIndexed { idx, r ->
        val outer = idx == 3
        drawCircle(
            color = if (outer) OrangeWarm else Color(0xFF94A3B8),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(if (outer) 3.5f else 2f)
        )
    }

    // Highlight the single jumping valence electron!
    val ex = cx + 70f * cos(angle)
    val ey = cy + 70f * sin(angle)
    drawCircle(Color(0x55F97316), 15f, Offset(ex, ey))
    drawCircle(OrangeWarm, 8f, Offset(ex, ey))

    val lx = w * 0.73f
    slideText("Слоеве на Мед (Cu):", lx, h * 0.22f, NavyPrimary, 21f)
    labels.forEachIndexed { i, lbl ->
        val col = if (i == 3) OrangeWarm else Color(0xFF334155)
        slideText(lbl + if (i == 3) " ← лесно бяга!" else "", lx, h * (0.40f + i * 0.16f), col, 19f, bold = i == 3)
    }
}

private fun DrawScope.drawSlideBondsComparison(angle: Float) {
    val w = size.width
    val h = size.height
    val cy = h * 0.45f

    // 1. Covalent (shared pair)
    val x1 = w * 0.17f
    drawCircle(Color(0xFFDBEAFE), 24f, Offset(x1 - 16f, cy))
    drawCircle(Color(0xFFDBEAFE), 24f, Offset(x1 + 16f, cy))
    drawCircle(NavyPrimary, 24f, Offset(x1 - 16f, cy), style = Stroke(2.5f))
    drawCircle(NavyPrimary, 24f, Offset(x1 + 16f, cy), style = Stroke(2.5f))
    drawCircle(Color(0xFF2563EB), 5f, Offset(x1, cy - 6f))
    drawCircle(Color(0xFF2563EB), 5f, Offset(x1, cy + 6f))
    slideText("Ковалентна", x1, h * 0.78f, NavyPrimary, 18f)
    slideText("(PVC — изолатор)", x1, h * 0.92f, Color(0xFF64748B), 16f, bold = false)

    // 2. Ionic (Na+ Cl-)
    val x2 = w * 0.50f
    drawCircle(Color(0xFFFEE2E2), 20f, Offset(x2 - 22f, cy))
    drawCircle(RedAlert, 20f, Offset(x2 - 22f, cy), style = Stroke(2.5f))
    slideText("Na⁺", x2 - 22f, cy + 6f, RedAlert, 18f)
    drawCircle(Color(0xFFDBEAFE), 24f, Offset(x2 + 24f, cy))
    drawCircle(Color(0xFF2563EB), 24f, Offset(x2 + 24f, cy), style = Stroke(2.5f))
    slideText("Cl⁻", x2 + 24f, cy + 6f, Color(0xFF2563EB), 18f)
    slideText("Йонна", x2, h * 0.78f, NavyPrimary, 18f)
    slideText("(Електролит във вода)", x2, h * 0.92f, Color(0xFF64748B), 16f, bold = false)

    // 3. Metallic (sea of free e-)
    val x3 = w * 0.83f
    for (r in -1..1 step 2) {
        for (c in -1..1 step 2) {
            drawCircle(Color(0xFFFFEDD5), 12f, Offset(x3 + c * 22f, cy + r * 16f))
            drawCircle(OrangeWarm, 12f, Offset(x3 + c * 22f, cy + r * 16f), style = Stroke(2f))
            slideText("+", x3 + c * 22f, cy + r * 16f + 6f, OrangeWarm, 17f)
        }
    }
    val drift = ((angle / (2f * PI.toFloat())) % 1f) * 60f - 30f
    drawCircle(Color(0xFF2563EB), 6f, Offset(x3 + drift, cy))
    drawCircle(Color(0xFF2563EB), 6f, Offset(x3 - drift * 0.7f, cy - 24f))
    slideText("Метална", x3, h * 0.78f, GreenSuccess, 18f)
    slideText("(Свободни e⁻ — Cu!)", x3, h * 0.92f, GreenSuccess, 16f, bold = false)
}

private fun DrawScope.drawSlideIonization(ionCharge: Int, angle: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.36f
    val cy = h * 0.50f
    val protons = 3
    val electrons = protons - ionCharge // +1 -> 2e, 0 -> 3e, -1 -> 4e

    val ringColor = when (ionCharge) {
        1 -> RedAlert
        -1 -> Color(0xFF2563EB)
        else -> GreenSuccess
    }
    drawCircle(ringColor.copy(alpha = 0.12f), 64f, Offset(cx, cy))
    drawCircle(ringColor, 58f, Offset(cx, cy), style = Stroke(3f))
    drawCircle(RedAlert, 16f, Offset(cx, cy))
    slideText("+3", cx, cy + 6f, Color.White, 18f)

    for (k in 0 until electrons) {
        val a = angle + (2.0 * PI * k / electrons).toFloat()
        drawCircle(Color(0xFF2563EB), 8f, Offset(cx + 58f * cos(a), cy + 58f * sin(a)))
    }

    val lx = w * 0.75f
    val stateName = when (ionCharge) {
        1 -> "КАТИОН (+1)"
        -1 -> "АНИОН (−1)"
        else -> "НЕУТРАЛЕН (0)"
    }
    slideText(stateName, lx, h * 0.32f, ringColor, 23f)
    slideText("Протони: 3 (+)", lx, h * 0.52f, RedAlert, 19f, bold = false)
    slideText("Електрони: $electrons (−)", lx, h * 0.68f, Color(0xFF2563EB), 19f, bold = false)
    val sumStr = when (ionCharge) {
        1 -> "Заряд: +3 − 2 = +1"
        -1 -> "Заряд: +3 − 4 = −1"
        else -> "Заряд: +3 − 3 = 0"
    }
    slideText(sumStr, lx, h * 0.84f, NavyPrimary, 19f, bold = true)
}

private fun DrawScope.drawSlideStaticTransfer(phase: Float) {
    val w = size.width
    val h = size.height
    val cy = h * 0.48f

    // Left: Wool sweater (+)
    drawRoundRect(Color(0xFFFEE2E2), Offset(w * 0.08f, cy - 40f), Size(w * 0.28f, 80f), CornerRadius(14f, 14f))
    drawRoundRect(RedAlert, Offset(w * 0.08f, cy - 40f), Size(w * 0.28f, 80f), CornerRadius(14f, 14f), style = Stroke(3f))
    slideText("Вълна (+)", w * 0.22f, cy - 10f, RedAlert, 20f)
    slideText("+  +  +", w * 0.22f, cy + 20f, RedAlert, 24f)

    // Right: Balloon (−)
    drawOval(Color(0xFFDBEAFE), Offset(w * 0.64f, cy - 42f), Size(w * 0.28f, 84f))
    drawOval(Color(0xFF2563EB), Offset(w * 0.64f, cy - 42f), Size(w * 0.28f, 84f), style = Stroke(3f))
    slideText("Балон (−)", w * 0.78f, cy - 10f, Color(0xFF2563EB), 20f)
    slideText("−  −  −", w * 0.78f, cy + 20f, Color(0xFF2563EB), 24f)

    // Jumping electrons from wool to balloon
    for (k in 0 until 3) {
        val u = (phase + k / 3f) % 1f
        val px = w * 0.36f + u * (w * 0.28f)
        val py = cy - 16f * sin(u * PI).toFloat()
        drawCircle(Color(0xFF2563EB), 7f, Offset(px, py))
        slideText("e⁻", px, py - 12f, Color(0xFF2563EB), 16f)
    }
    slideText("Електроните само се преместват: Σq = const", w * 0.50f, h * 0.90f, NavyPrimary, 18f)
}

// ---------- Canvas Illustrations for Conductors & Current Slides ----------

private fun DrawScope.drawSlideConductor(phase: Float) {
    val w = size.width
    val h = size.height
    drawRoundRect(Color(0xFFFFF7ED), Offset(w * 0.06f, h * 0.16f), Size(w * 0.88f, h * 0.58f), CornerRadius(16f, 16f))
    drawRoundRect(Color(0xFFB45309), Offset(w * 0.06f, h * 0.16f), Size(w * 0.88f, h * 0.58f), CornerRadius(16f, 16f), style = Stroke(3.5f))

    // Fixed positive copper ions
    for (row in 0..1) {
        for (col in 0..4) {
            val ix = w * 0.16f + col * (w * 0.17f)
            val iy = h * (0.33f + row * 0.24f)
            drawCircle(Color(0xFFFED7AA), 14f, Offset(ix, iy))
            drawCircle(OrangeWarm, 14f, Offset(ix, iy), style = Stroke(2.5f))
            slideText("+", ix, iy + 6f, OrangeWarm, 20f)
        }
    }
    // Freely drifting blue electrons
    for (k in 0 until 8) {
        val u = (phase + k / 8f) % 1f
        val ex = w * 0.09f + u * (w * 0.82f)
        val ey = h * (0.24f + ((k * 37) % 5) * 0.10f)
        drawCircle(Color(0xFF2563EB), 6.5f, Offset(ex, ey))
    }
    slideText("Мед (Cu): свободни електрони текат лесно между йоните (+)", w * 0.50f, h * 0.89f, NavyPrimary, 18f)
}

private fun DrawScope.drawSlideInsulator(phase: Float) {
    val w = size.width
    val h = size.height
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.06f, h * 0.16f), Size(w * 0.88f, h * 0.58f), CornerRadius(16f, 16f))
    drawRoundRect(Color(0xFF475569), Offset(w * 0.06f, h * 0.16f), Size(w * 0.88f, h * 0.58f), CornerRadius(16f, 16f), style = Stroke(3.5f))

    for (col in 0..3) {
        val cx = w * 0.20f + col * (w * 0.20f)
        val cy = h * 0.45f
        drawCircle(Color(0xFFCBD5E1), 24f, Offset(cx, cy), style = Stroke(2.5f))
        drawCircle(Color(0xFF475569), 10f, Offset(cx, cy))
        val ang = phase * 2f * PI.toFloat() + col
        drawCircle(Color(0xFF2563EB), 6f, Offset(cx + 24f * cos(ang), cy + 24f * sin(ang)))
        drawCircle(Color(0xFF2563EB), 6f, Offset(cx - 24f * cos(ang), cy - 24f * sin(ang)))
    }
    slideText("Изолатор (PVC / стъкло): електроните са „заключени“ в атомите", w * 0.50f, h * 0.89f, Color(0xFF334155), 18f)
}

private fun DrawScope.drawSlideSemiconductor(heated: Boolean, phase: Float) {
    val w = size.width
    val h = size.height
    val bg = if (heated) Color(0xFFFEF3C7) else Color(0xFFEFF6FF)
    drawRoundRect(bg, Offset(w * 0.06f, h * 0.14f), Size(w * 0.88f, h * 0.62f), CornerRadius(16f, 16f))
    drawRoundRect(NavyPrimary, Offset(w * 0.06f, h * 0.14f), Size(w * 0.88f, h * 0.62f), CornerRadius(16f, 16f), style = Stroke(3f))

    for (col in 0..3) {
        val x = w * 0.20f + col * (w * 0.20f)
        drawCircle(Color(0xFFE2E8F0), 16f, Offset(x, h * 0.45f))
        drawCircle(NavyPrimary, 16f, Offset(x, h * 0.45f), style = Stroke(2.5f))
        slideText("Si", x, h * 0.45f + 6f, NavyPrimary, 18f)
        if (col < 3) {
            drawLine(Color(0xFF64748B), Offset(x + 16f, h * 0.42f), Offset(x + w * 0.20f - 16f, h * 0.42f), 3f)
            drawLine(Color(0xFF64748B), Offset(x + 16f, h * 0.48f), Offset(x + w * 0.20f - 16f, h * 0.48f), 3f)
        }
    }

    if (heated) {
        // Free electrons drifting right & positive holes drifting left!
        for (k in 0..2) {
            val u = (phase + k / 3f) % 1f
            val ex = w * 0.12f + u * (w * 0.76f)
            drawCircle(Color(0xFF2563EB), 7f, Offset(ex, h * 0.26f))
            val hx = w * 0.88f - u * (w * 0.76f)
            drawCircle(RedAlert, 7f, Offset(hx, h * 0.64f), style = Stroke(3f))
        }
        slideText("Освободени e⁻ (сини) и дупки (+) → проводимост!", w * 0.50f, h * 0.90f, OrangeWarm, 18f)
    } else {
        slideText("Всички 4 валентни връзки на Si са пълни → няма свободни заряди", w * 0.50f, h * 0.90f, NavyPrimary, 18f)
    }
}

private fun DrawScope.drawSlideChaosVsDrift(batteryOn: Boolean, phase: Float) {
    val w = size.width
    val h = size.height
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.08f, h * 0.22f), Size(w * 0.84f, h * 0.48f), CornerRadius(14f, 14f))
    drawRoundRect(NavyPrimary, Offset(w * 0.08f, h * 0.22f), Size(w * 0.84f, h * 0.48f), CornerRadius(14f, 14f), style = Stroke(3f))

    if (batteryOn) {
        slideText("−", w * 0.04f, h * 0.50f, Color(0xFF2563EB), 28f)
        slideText("+", w * 0.96f, h * 0.50f, RedAlert, 28f)
        for (k in 0 until 9) {
            val u = (phase + k / 9f) % 1f
            val px = w * 0.12f + u * (w * 0.76f)
            val py = h * (0.32f + (k % 3) * 0.14f)
            drawCircle(Color(0xFF2563EB), 7f, Offset(px, py))
        }
        slideText("Насочен поток e⁻ (− → +)  |  Ток I (+ → −)", w * 0.50f, h * 0.88f, GreenSuccess, 18f)
    } else {
        for (k in 0 until 9) {
            val baseX = w * (0.16f + k * 0.085f)
            val baseY = h * (0.34f + (k % 3) * 0.13f)
            val a = phase * 2f * PI.toFloat() * (if (k % 2 == 0) 1f else -1f) + k
            drawCircle(Color(0xFF64748B), 7f, Offset(baseX + 12f * cos(a), baseY + 10f * sin(a * 1.5f)))
        }
        slideText("Хаотично топлинно трептене → общ ток I = 0 A", w * 0.50f, h * 0.88f, RedAlert, 18f)
    }
}

private fun DrawScope.drawSlideWaterAnalogy(phase: Float) {
    val w = size.width
    val h = size.height
    // Left tall tank (Voltage U = pressure height)
    drawRect(Color(0xFFBAE6FD), Offset(w * 0.07f, h * 0.20f), Size(w * 0.18f, h * 0.56f))
    drawRect(NavyPrimary, Offset(w * 0.07f, h * 0.16f), Size(w * 0.18f, h * 0.60f), style = Stroke(3.5f))
    slideText("U", w * 0.16f, h * 0.48f, NavyPrimary, 26f)
    slideText("Налягане", w * 0.16f, h * 0.89f, NavyPrimary, 17f)

    // Pipe with narrow constriction in middle (Resistance R)
    val pipePath = Path().apply {
        moveTo(w * 0.25f, h * 0.44f)
        lineTo(w * 0.46f, h * 0.44f)
        lineTo(w * 0.52f, h * 0.52f)
        lineTo(w * 0.64f, h * 0.52f)
        lineTo(w * 0.70f, h * 0.44f)
        lineTo(w * 0.90f, h * 0.44f)
        lineTo(w * 0.90f, h * 0.70f)
        lineTo(w * 0.70f, h * 0.70f)
        lineTo(w * 0.64f, h * 0.62f)
        lineTo(w * 0.52f, h * 0.62f)
        lineTo(w * 0.46f, h * 0.70f)
        lineTo(w * 0.25f, h * 0.70f)
        close()
    }
    drawPath(pipePath, Color(0xFFE0F2FE))
    drawPath(pipePath, Color(0xFF0284C7), style = Stroke(3.5f))

    // Flowing water droplets (Current I)
    for (k in 0 until 6) {
        val u = (phase + k / 6f) % 1f
        val px = w * 0.28f + u * (w * 0.59f)
        drawCircle(Color(0xFF0284C7), 6f, Offset(px, h * 0.57f))
    }

    slideText("Стеснение R", w * 0.58f, h * 0.34f, OrangeWarm, 20f)
    slideText("Дебит = Ток I →", w * 0.58f, h * 0.89f, Color(0xFF0284C7), 19f)
}

private fun DrawScope.drawSlideDirectionAndSpeed(phase: Float) {
    val w = size.width
    val h = size.height

    // Top bar: Electric field wave (almost speed of light)
    drawLine(Color(0xFFEAB308), Offset(w * 0.10f, h * 0.28f), Offset(w * 0.90f, h * 0.28f), 6f)
    val fastX = w * 0.12f + ((phase * 3f) % 1f) * (w * 0.76f)
    drawCircle(OrangeWarm, 10f, Offset(fastX, h * 0.28f))
    slideText("Сигнал / Поле (~300 000 km/s) → мигновено!", w * 0.50f, h * 0.16f, OrangeWarm, 18f)

    // Middle bar: Conventional current I (+ -> -)
    drawLine(RedAlert, Offset(w * 0.10f, h * 0.54f), Offset(w * 0.90f, h * 0.54f), 6f)
    slideText("Ток I (техническа посока: + → −)", w * 0.50f, h * 0.45f, RedAlert, 18f)

    // Bottom bar: Actual slow electron drift (- -> +)
    drawLine(Color(0xFF2563EB), Offset(w * 0.10f, h * 0.78f), Offset(w * 0.90f, h * 0.78f), 6f)
    val slowX = w * 0.88f - phase * (w * 0.24f)
    drawCircle(Color(0xFF2563EB), 9f, Offset(slowX, h * 0.78f))
    slideText("← Дрейф на електрони e⁻ (~0,1 mm/s: − → +)", w * 0.50f, h * 0.93f, Color(0xFF2563EB), 18f)
}

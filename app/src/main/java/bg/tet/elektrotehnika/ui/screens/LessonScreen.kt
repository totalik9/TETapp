package bg.tet.elektrotehnika.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.data.CurriculumRepository
import bg.tet.elektrotehnika.data.FormulaItem
import bg.tet.elektrotehnika.data.InstallationKind
import bg.tet.elektrotehnika.data.Lesson
import bg.tet.elektrotehnika.data.LessonSection
import bg.tet.elektrotehnika.data.PracticeProblem
import bg.tet.elektrotehnika.data.QuizQuestion
import bg.tet.elektrotehnika.data.StudyProgressStore
import bg.tet.elektrotehnika.data.WorkedExample
import bg.tet.elektrotehnika.ui.components.AirConditionerSimulatorCard
import bg.tet.elektrotehnika.ui.components.AmpereForceSandboxCard
import bg.tet.elektrotehnika.ui.components.AnimatedGifCard
import bg.tet.elektrotehnika.ui.components.ApartmentWiringSimulatorCard
import bg.tet.elektrotehnika.ui.components.AtomsMoleculesSlideDeck
import bg.tet.elektrotehnika.ui.components.BulgariaPowerGridSimulatorCard
import bg.tet.elektrotehnika.ui.components.ConductorsCurrentSlideDeck
import bg.tet.elektrotehnika.ui.components.ElectricCarWiringSimulatorCard
import bg.tet.elektrotehnika.ui.components.ElectricalValuesSlideDeck
import bg.tet.elektrotehnika.ui.components.FuseAndCarSizingCard
import bg.tet.elektrotehnika.ui.components.GasolineCarWiringSimulatorCard
import bg.tet.elektrotehnika.ui.components.IecSymbolsGallery
import bg.tet.elektrotehnika.ui.components.InteractiveFormulaTrianglesSection
import bg.tet.elektrotehnika.ui.components.OhmPowerSandboxCard
import bg.tet.elektrotehnika.ui.components.ProblemSchematicDiagram
import bg.tet.elektrotehnika.ui.components.RealWorldInstallationsHubCard
import bg.tet.elektrotehnika.ui.components.Relay12VInteractiveCard
import bg.tet.elektrotehnika.ui.components.RlcResonanceSandboxCard
import bg.tet.elektrotehnika.ui.components.SolarBatterySimulatorCard
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSoft
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyLight
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import bg.tet.elektrotehnika.ui.theme.RedSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    lessonId: String,
    store: StudyProgressStore,
    onBack: () -> Unit,
    onNavigateToLesson: (String) -> Unit,
    onOpenExam: (String) -> Unit
) {
    val lesson = CurriculumRepository.lessonById(lessonId) ?: return
    val nextLesson = CurriculumRepository.nextLesson(lessonId)
    val prevLesson = CurriculumRepository.previousLesson(lessonId)
    val isCompleted = store.completedLessons[lesson.id] == true
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(lessonId) {
        store.markLessonVisited(lessonId)
        listState.scrollToItem(0)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Урок ${lesson.index} от ${CurriculumRepository.lessons.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            lesson.moduleBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { store.markLessonCompleted(lesson.id, !isCompleted) }) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Отбележи като завършен",
                            tint = if (isCompleted) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        // REQUIRED BY USER: Every single lesson has a prominent "Next Lesson" button at the bottom of the screen!
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (prevLesson != null) {
                        OutlinedButton(
                            onClick = { onNavigateToLesson(prevLesson.id) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Предишен урок", modifier = Modifier.size(20.dp))
                        }
                    }

                    if (nextLesson != null) {
                        Button(
                            onClick = {
                                store.markLessonCompleted(lesson.id, true)
                                onNavigateToLesson(nextLesson.id)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    "Следващ урок →",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldAccent
                                )
                                Text(
                                    "Урок ${nextLesson.index}: ${nextLesson.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GoldAccent)
                        }
                    } else {
                        // Last lesson: button takes student directly to the Final Exam!
                        Button(
                            onClick = {
                                store.markLessonCompleted(lesson.id, true)
                                onOpenExam("exam_v1")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GreenSuccess,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Следващ етап: Изходен изпит (Вариант 1) →",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Lesson Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(NavyPrimary, NavyLight)), RoundedCornerShape(20.dp))
                        .padding(18.dp)
                ) {
                    Column {
                        Surface(color = GoldAccent, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "${lesson.moduleBadge}  ·  ⏱ ${lesson.durationMin} мин",
                                color = NavyPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(lesson.title, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(lesson.subtitle, color = Color(0xFFDBEAFE), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Learning Goals
            if (lesson.learningGoals.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "След този урок ще можеш:",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            lesson.learningGoals.forEach { goal ->
                                Text(
                                    "✓  $goal",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Keywords BG <-> EN
            if (lesson.keywordsBgEn.isNotEmpty()) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        lesson.keywordsBgEn.forEach { (bg, en) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    "$bg — $en",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Slide Decks for the new Introduction Lessons (Atoms/Molecules, Conductors/Current, Every Value)
            when (lesson.id) {
                "l01b_intro_atoms" -> {
                    item(key = "deck_atoms_molecules") { AtomsMoleculesSlideDeck() }
                }
                "l01c_intro_conductors" -> {
                    item(key = "deck_conductors_current") { ConductorsCurrentSlideDeck() }
                }
                "l01d_intro_values" -> {
                    item(key = "deck_electrical_values") { ElectricalValuesSlideDeck() }
                }
            }

            // Animated Colored GIF Diagrams!
            items(lesson.visuals, key = { "${lesson.id}_${it.assetFile}_${it.title}" }) { visual ->
                AnimatedGifCard(visual = visual)
            }

            // Interactive IEC 60617 Symbol Gallery in Lesson 2
            if (lesson.id == "l02_mod0_units") {
                item(key = "iec_gallery") {
                    IecSymbolsGallery()
                }
            }

            // Live Interactive Physics Sandboxes inside key lessons
            when (lesson.id) {
                "l03_mod0_math", "l06_mod2_ohm_wire" -> {
                    item(key = "sandbox_ohm") { OhmPowerSandboxCard() }
                }
                "l09_mod2_power_resistors" -> {
                    item(key = "sandbox_boiler_oven_hub") {
                        RealWorldInstallationsHubCard(initialKind = InstallationKind.BOILER)
                    }
                }
                "l10_mod3_electrolysis" -> {
                    item(key = "sandbox_solar_battery") { SolarBatterySimulatorCard() }
                }
                "l13_mod4_ampere_lorentz" -> {
                    item(key = "sandbox_ampere") { AmpereForceSandboxCard() }
                }
                "l17_mod6_rlc_circuits" -> {
                    item(key = "sandbox_rlc") { RlcResonanceSandboxCard() }
                }
                "l18_mod6_power_resonance" -> {
                    item(key = "sandbox_rlc") { RlcResonanceSandboxCard() }
                    item(key = "sandbox_ac_inverter") { AirConditionerSimulatorCard() }
                }
                "l22_mod9_synthesis" -> {
                    item(key = "sandbox_all_installations") {
                        RealWorldInstallationsHubCard(initialKind = InstallationKind.SOLAR_BATTERY)
                    }
                }
                "l23b_safety_fuses" -> {
                    item(key = "sandbox_car_fuses") { FuseAndCarSizingCard() }
                }
                "l23c_relays_12v" -> {
                    item(key = "sandbox_relay_12v") { Relay12VInteractiveCard() }
                }
                "l25_apartment_schema" -> {
                    item(key = "schema_apartment") { ApartmentWiringSimulatorCard() }
                }
                "l26_gasoline_car_schema" -> {
                    item(key = "schema_gasoline_car") { GasolineCarWiringSimulatorCard() }
                }
                "l27_electric_car_schema" -> {
                    item(key = "schema_electric_car") { ElectricCarWiringSimulatorCard() }
                }
                "l28_bulgaria_grid_schema" -> {
                    item(key = "schema_bulgaria_grid") { BulgariaPowerGridSimulatorCard() }
                }
            }

            // Theory Sections
            items(lesson.sections, key = { "${lesson.id}_${it.heading}" }) { sec ->
                SectionCard(sec)
            }

            // Interactive Formula Triangles (appear in every formula lesson!)
            if (lesson.formulaTriangles.isNotEmpty() || lesson.pythagoreanTriangles.isNotEmpty()) {
                item(key = "formula_triangles_${lesson.id}") {
                    InteractiveFormulaTrianglesSection(
                        triangles = lesson.formulaTriangles,
                        pythagoreanTriangles = lesson.pythagoreanTriangles
                    )
                }
            }

            // Formula Cards
            if (lesson.formulas.isNotEmpty()) {
                item {
                    Text(
                        "Ключови формули",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(lesson.formulas, key = { "${lesson.id}_${it.formula}" }) { f ->
                    FormulaCardView(f)
                }
            }

            // Worked Examples
            if (lesson.examples.isNotEmpty()) {
                item {
                    Text(
                        "Решени примери стъпка по стъпка",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(lesson.examples, key = { it.code }) { ex ->
                    WorkedExampleCard(ex)
                }
            }

            // Key Takeaways
            if (lesson.keyTakeaways.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9C3)),
                        border = BorderStroke(1.dp, GoldAccent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = OrangeWarm)
                                Spacer(Modifier.width(6.dp))
                                Text("Какво да запомниш", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                            }
                            Spacer(Modifier.height(6.dp))
                            lesson.keyTakeaways.forEach { t ->
                                Text("• $t", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            // Interactive Practice Problems
            if (lesson.problems.isNotEmpty()) {
                item {
                    Text(
                        "Задачи за самостоятелна работа (${lesson.problems.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(lesson.problems, key = { it.code }) { problem ->
                    PracticeProblemCard(
                        problem = problem,
                        isSolved = store.solvedProblems[problem.code] == true,
                        onToggleSolved = { store.toggleProblemSolved(problem.code) },
                        onAddToJournal = {
                            store.addErrorEntry(
                                taskRef = "Задача ${problem.code} [${problem.level}]",
                                mistake = problem.statement.take(90),
                                correction = problem.solution
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("Добавено в Дневника на грешките!")
                            }
                        }
                    )
                }
            }

            // Interactive Self-Check Quiz
            if (lesson.selfCheck.isNotEmpty()) {
                item {
                    SelfCheckBlock(
                        lessonId = lesson.id,
                        questions = lesson.selfCheck,
                        store = store
                    )
                }
            }

            // Extra action on final lesson to launch either exam variant
            if (lesson.id == "l24_mod10_exam_prep") {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenExam("exam_v1") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Изпит · Вариант 1")
                        }
                        OutlinedButton(
                            onClick = { onOpenExam("exam_v2") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Изпит · Вариант 2")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionCard(section: LessonSection) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    section.heading,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (section.isOnlineUpgrade) {
                    Spacer(Modifier.width(6.dp))
                    Surface(color = GreenSoft, shape = RoundedCornerShape(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Обновено", color = GreenSuccess, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            section.paragraphs.forEach { p ->
                Spacer(Modifier.height(8.dp))
                Text(p, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            }

            if (section.bullets.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                section.bullets.forEach { b ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text("▸ ", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        Text(b, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            if (section.tip != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = GreenSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GreenSuccess.copy(alpha = 0.4f))
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(section.tip, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF14532D))
                    }
                }
            }

            if (section.warning != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = RedSoft,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RedAlert.copy(alpha = 0.4f))
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = RedAlert, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(section.warning, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF7F1D1D))
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaCardView(item: FormulaItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        item.units,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                item.formula,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (item.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(item.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun WorkedExampleCard(ex: WorkedExample) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyPrimary)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = GoldAccent, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        "ПРИМЕР ${ex.code}",
                        color = NavyPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(ex.title, color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Дадено: ${ex.given}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("Търси се: ${ex.find}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                ex.steps.forEachIndexed { i, step ->
                    Text("Стъпка ${i + 1}: $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = GreenSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Отговор: ${ex.answer}",
                        color = Color(0xFF14532D),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("Проверка: ${ex.check}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PracticeProblemCard(
    problem: PracticeProblem,
    isSolved: Boolean,
    onToggleSolved: () -> Unit,
    onAddToJournal: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val levelColor = when (problem.level) {
        "A" -> GreenSuccess
        "B" -> OrangeWarm
        else -> RedAlert
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Checkbox(checked = isSolved, onCheckedChange = { onToggleSolved() })
                Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Задача ${problem.code}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(6.dp))
                        Surface(color = levelColor.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "[${problem.level}]",
                                color = levelColor,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(problem.statement, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Embedded circuit / oscilloscope schematic for visual PDF problems (1.13, 2.13, 2.14, 2.17, 2.18, 6.14)
            ProblemSchematicDiagram(problemCode = problem.code)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { expanded = !expanded }) {
                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (expanded) "Скрий решението" else "Покажи решение")
                }
                TextButton(onClick = onAddToJournal) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("В Дневник")
                }
            }

            if (expanded) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Решение: ${problem.solution}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelfCheckBlock(
    lessonId: String,
    questions: List<QuizQuestion>,
    store: StudyProgressStore
) {
    val selected = remember(lessonId) { mutableStateMapOf<String, Int>() }
    val letters = listOf("а)", "б)", "в)", "г)")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Самопроверка (${questions.size} въпроса)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            questions.forEachIndexed { idx, q ->
                val chosen = selected[q.id]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleMedium)
                    q.options.forEachIndexed { optIdx, opt ->
                        val isCorrect = optIdx == q.correctIndex
                        val bg = when {
                            chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                            chosen == optIdx && isCorrect -> GreenSoft
                            chosen == optIdx && !isCorrect -> RedSoft
                            isCorrect -> GreenSoft.copy(alpha = 0.6f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        val txtColor = when {
                            chosen != null && isCorrect -> Color(0xFF14532D)
                            chosen == optIdx && !isCorrect -> Color(0xFF7F1D1D)
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Surface(
                            onClick = {
                                if (chosen == null) {
                                    selected[q.id] = optIdx
                                    if (selected.size == questions.size) {
                                        val correctCount = questions.count { selected[it.id] == it.correctIndex }
                                        store.recordQuizScore("self_$lessonId", (correctCount * 100) / questions.size)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "${letters.getOrElse(optIdx) { "" }} $opt",
                                color = txtColor,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    if (chosen != null) {
                        Text(
                            text = if (chosen == q.correctIndex) "✓ Вярно! ${q.explanation}" else "✗ ${q.explanation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (chosen == q.correctIndex) GreenSuccess else RedAlert
                        )
                    }
                }
            }

            if (selected.size == questions.size) {
                val score = questions.count { selected[it.id] == it.correctIndex }
                Surface(color = NavyPrimary, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Резултат: $score / ${questions.size} (${(score * 100) / questions.size} %)",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { selected.clear() }) {
                            Text("Повтори", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

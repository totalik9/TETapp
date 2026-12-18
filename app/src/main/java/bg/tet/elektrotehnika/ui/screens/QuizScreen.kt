package bg.tet.elektrotehnika.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bg.tet.elektrotehnika.data.CurriculumRepository
import bg.tet.elektrotehnika.data.ExamVariant
import bg.tet.elektrotehnika.data.StudyProgressStore
import bg.tet.elektrotehnika.ui.theme.GoldAccent
import bg.tet.elektrotehnika.ui.theme.GreenSoft
import bg.tet.elektrotehnika.ui.theme.GreenSuccess
import bg.tet.elektrotehnika.ui.theme.NavyPrimary
import bg.tet.elektrotehnika.ui.theme.OrangeWarm
import bg.tet.elektrotehnika.ui.theme.RedAlert
import bg.tet.elektrotehnika.ui.theme.RedSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TestsHubScreen(
    store: StudyProgressStore,
    onStartExam: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lessonsWithQuiz = remember { CurriculumRepository.lessons.filter { it.selfCheck.isNotEmpty() } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Тестове и Изходен изпит", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Провери знанията си с таймер и подробни обяснения на всяка задача", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(CurriculumRepository.allExams, key = { it.id }) { exam ->
            val best = store.quizBestScores[exam.id]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartExam(exam.id) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, if (exam.id == "exam_diagnostic") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(exam.title, style = MaterialTheme.typography.titleLarge)
                        }
                        if (best != null) {
                            Surface(color = if (best >= 80) GreenSoft else Color(0xFFFEF9C3), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    "$best %",
                                    color = if (best >= 80) GreenSuccess else OrangeWarm,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(exam.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("⏱ ${exam.durationMin} мин · ${exam.questions.size} въпроса", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Започни", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Самопроверки по модули (по 5 въпроса)", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }

        items(lessonsWithQuiz, key = { it.id }) { lesson ->
            val best = store.quizBestScores["self_${lesson.id}"]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLesson(lesson.id) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lesson.moduleBadge, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                    }
                    if (best != null) {
                        Text("$best %", color = GreenSuccess, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamSimulatorScreen(
    examId: String,
    store: StudyProgressStore,
    onBack: () -> Unit
) {
    val exam: ExamVariant = CurriculumRepository.allExams.firstOrNull { it.id == examId } ?: return
    val answersSaver = remember {
        listSaver<SnapshotStateMap<String, Int>, String>(
            save = { map -> map.entries.map { "${it.key}=${it.value}" } },
            restore = { list ->
                mutableStateMapOf<String, Int>().apply {
                    list.forEach { item ->
                        val parts = item.split("=")
                        if (parts.size == 2) {
                            parts[1].toIntOrNull()?.let { put(parts[0], it) }
                        }
                    }
                }
            }
        )
    }
    val answers = rememberSaveable(examId, saver = answersSaver) { mutableStateMapOf<String, Int>() }
    var submitted by rememberSaveable(examId) { mutableStateOf(false) }
    var remainingSec by rememberSaveable(examId) { mutableIntStateOf(exam.durationMin * 60) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val letters = listOf("а)", "б)", "в)", "г)")

    LaunchedEffect(examId, submitted) {
        while (!submitted && remainingSec > 0) {
            delay(1000L)
            remainingSec--
        }
        if (!submitted && remainingSec == 0) {
            submitted = true
            val scorePct = (exam.questions.count { answers[it.id] == it.correctIndex } * 100) / exam.questions.size
            store.recordQuizScore(exam.id, scorePct)
        }
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val correctCount = exam.questions.count { answers[it.id] == it.correctIndex }
    val pct = (correctCount * 100) / exam.questions.size

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (!submitted) {
                        Surface(
                            color = if (remainingSec < 180) RedSoft else MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (remainingSec < 180) RedAlert else MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "%02d:%02d".format(mins, secs),
                                    fontWeight = FontWeight.Bold,
                                    color = if (remainingSec < 180) RedAlert else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 8.dp, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!submitted) {
                        Button(
                            onClick = {
                                submitted = true
                                store.recordQuizScore(exam.id, pct)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Text(
                                "Предай теста (${answers.size}/${exam.questions.size} отговорени)",
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                answers.clear()
                                remainingSec = exam.durationMin * 60
                                submitted = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Опитай пак")
                        }
                        Button(
                            onClick = onBack,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Готово")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (submitted) {
                item {
                    val recommendation = when {
                        exam.id == "exam_diagnostic" && correctCount >= 8 -> "Отлична базова подготовка! Можеш да преминеш направо към Модул 1 или Модул 2."
                        exam.id == "exam_diagnostic" && correctCount >= 5 -> "Прегледай набързо Модул 0 (особено калкулатор и системи 2×2), после мини към Модул 1."
                        exam.id == "exam_diagnostic" -> "Започни спокойно от Модул 0 — той ще изгради здравата ти основа!"
                        pct >= 90 -> "Отлично (90–100 %)! Готов си за отличен 6 на контролни и изпит в ТЕТ!"
                        pct >= 75 -> "Много добро (75–89 %)! Прегледай сгрешените въпроси и реши задачи [C] от съответния модул."
                        pct >= 55 -> "Добро (55–74 %)! Преговори слабите модули и задачите [B]."
                        else -> "Под 55 % — върни се към примерите и задачите [A], особено Модули 0, 2 и 6."
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (pct >= 75) GreenSoft else Color(0xFFFEF9C3)),
                        border = BorderStroke(1.5.dp, if (pct >= 75) GreenSuccess else OrangeWarm)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (pct >= 75) GreenSuccess else OrangeWarm)
                                Spacer(Modifier.width(8.dp))
                                Text("Резултат: $correctCount / ${exam.questions.size} ($pct %)", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF0F172A))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(recommendation, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF1E293B))
                        }
                    }
                }
            } else {
                item {
                    LinearProgressIndicator(
                        progress = { answers.size.toFloat() / exam.questions.size.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
            }

            items(exam.questions.indices.toList(), key = { exam.questions[it].id }) { idx ->
                val q = exam.questions[idx]
                val chosen = answers[q.id]
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleMedium)
                        q.options.forEachIndexed { optIdx, opt ->
                            val isSelected = chosen == optIdx
                            val isCorrect = optIdx == q.correctIndex
                            val bg = when {
                                !submitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
                                !submitted -> MaterialTheme.colorScheme.surfaceVariant
                                isCorrect -> GreenSoft
                                isSelected && !isCorrect -> RedSoft
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                            val fg = when {
                                submitted && isCorrect -> Color(0xFF14532D)
                                submitted && isSelected && !isCorrect -> Color(0xFF7F1D1D)
                                !submitted && isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Surface(
                                onClick = { if (!submitted) answers[q.id] = optIdx },
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = if (!submitted && isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${letters.getOrElse(optIdx) { "" }} $opt",
                                    color = fg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                        if (submitted) {
                            val ok = chosen == q.correctIndex
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (ok) "✓ Вярно! ${q.explanation}" else "✗ ${q.explanation}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (ok) GreenSuccess else RedAlert,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!ok) {
                                    TextButton(onClick = {
                                        store.addErrorEntry("${exam.title} · В.${idx + 1}", q.question.take(80), q.explanation)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Добавено в Дневника на грешките!")
                                        }
                                    }) {
                                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Дневник")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

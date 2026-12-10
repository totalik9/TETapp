package bg.tet.elektrotehnika.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf

class StudyProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("tet_elektrotehnika_prefs", Context.MODE_PRIVATE)

    val completedLessons = mutableStateMapOf<String, Boolean>()
    val solvedProblems = mutableStateMapOf<String, Boolean>()
    val quizBestScores = mutableStateMapOf<String, Int>()
    val completedWeeks = mutableStateMapOf<Int, Boolean>()
    val errorJournal = mutableStateListOf<ErrorJournalEntry>()
    val lastLessonId = mutableStateOf<String?>(null)
    val darkThemeEnabled = mutableStateOf(false)

    init {
        load()
    }

    private fun load() {
        prefs.getStringSet("completed_lessons", emptySet())?.forEach { completedLessons[it] = true }
        prefs.getStringSet("solved_problems", emptySet())?.forEach { solvedProblems[it] = true }
        prefs.getStringSet("completed_weeks", emptySet())?.forEach {
            it.toIntOrNull()?.let { w -> completedWeeks[w] = true }
        }
        prefs.getStringSet("quiz_scores", emptySet())?.forEach { entry ->
            val parts = entry.split("::")
            if (parts.size == 2) {
                parts[1].toIntOrNull()?.let { score -> quizBestScores[parts[0]] = score }
            }
        }
        val journalRaw = prefs.getString("error_journal", "") ?: ""
        if (journalRaw.isNotBlank()) {
            journalRaw.split("\n---\n").forEach { item ->
                val p = item.split("|||")
                if (p.size == 4) {
                    errorJournal.add(ErrorJournalEntry(p[0], p[1], p[2], p[3]))
                }
            }
        }
        lastLessonId.value = prefs.getString("last_lesson_id", null)
        darkThemeEnabled.value = prefs.getBoolean("dark_theme", false)
    }

    private fun save() {
        val editor = prefs.edit()
        editor.putStringSet("completed_lessons", completedLessons.filterValues { it }.keys.toSet())
        editor.putStringSet("solved_problems", solvedProblems.filterValues { it }.keys.toSet())
        editor.putStringSet("completed_weeks", completedWeeks.filterValues { it }.keys.map { it.toString() }.toSet())
        editor.putStringSet("quiz_scores", quizBestScores.map { "${it.key}::${it.value}" }.toSet())
        val journalStr = errorJournal.joinToString("\n---\n") {
            listOf(it.id, it.taskRef, it.mistake, it.correction).joinToString("|||")
        }
        editor.putString("error_journal", journalStr)
        editor.putString("last_lesson_id", lastLessonId.value)
        editor.putBoolean("dark_theme", darkThemeEnabled.value)
        editor.apply()
    }

    fun markLessonVisited(lessonId: String) {
        lastLessonId.value = lessonId
        save()
    }

    fun markLessonCompleted(lessonId: String, done: Boolean = true) {
        completedLessons[lessonId] = done
        save()
    }

    fun toggleProblemSolved(code: String) {
        solvedProblems[code] = !(solvedProblems[code] ?: false)
        save()
    }

    fun recordQuizScore(quizId: String, scorePercent: Int) {
        val prev = quizBestScores[quizId] ?: 0
        if (scorePercent >= prev) {
            quizBestScores[quizId] = scorePercent
            save()
        }
    }

    fun toggleWeekDone(week: Int) {
        completedWeeks[week] = !(completedWeeks[week] ?: false)
        save()
    }

    fun addErrorEntry(taskRef: String, mistake: String, correction: String) {
        val cleanTask = taskRef.replace("|||", " ").trim()
        val cleanMistake = mistake.replace("|||", " ").trim()
        val cleanCorrection = correction.replace("|||", " ").trim()
        if (cleanTask.isBlank() && cleanMistake.isBlank()) return
        errorJournal.add(
            0,
            ErrorJournalEntry(
                id = System.currentTimeMillis().toString(),
                taskRef = cleanTask.ifBlank { "Обща бележка" },
                mistake = cleanMistake,
                correction = cleanCorrection
            )
        )
        save()
    }

    fun removeErrorEntry(id: String) {
        errorJournal.removeAll { it.id == id }
        save()
    }

    fun toggleDarkTheme() {
        darkThemeEnabled.value = !darkThemeEnabled.value
        save()
    }

    fun overallProgressPercent(totalLessons: Int): Int {
        if (totalLessons == 0) return 0
        val done = completedLessons.count { it.value }
        return ((done.toFloat() / totalLessons.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }
}

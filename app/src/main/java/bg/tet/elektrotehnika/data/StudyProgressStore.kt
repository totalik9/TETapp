package bg.tet.elektrotehnika.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import java.util.UUID

internal object ErrorJournalCodec {
    private const val V2_PREFIX = "v2:"

    private fun escape(s: String): String = buildString(s.length) {
        for (ch in s) {
            when (ch) {
                '\\' -> append("\\\\")
                '|' -> append("\\p")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(ch)
            }
        }
    }

    private fun unescape(s: String): String = buildString(s.length) {
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\' && i + 1 < s.length) {
                when (s[i + 1]) {
                    '\\' -> append('\\')
                    'p' -> append('|')
                    'n' -> append('\n')
                    'r' -> append('\r')
                    else -> append(s[i + 1])
                }
                i += 2
            } else {
                append(ch)
                i++
            }
        }
    }

    fun encode(entries: List<ErrorJournalEntry>): String {
        if (entries.isEmpty()) return ""
        return V2_PREFIX + entries.joinToString("\n") { e ->
            listOf(e.id, e.taskRef, e.mistake, e.correction).joinToString("|") { escape(it) }
        }
    }

    fun decode(raw: String): List<ErrorJournalEntry> {
        if (raw.isBlank()) return emptyList()
        if (raw.startsWith(V2_PREFIX)) {
            val body = raw.removePrefix(V2_PREFIX)
            if (body.isBlank()) return emptyList()
            return body.split("\n").mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size == 4) {
                    ErrorJournalEntry(
                        id = unescape(parts[0]),
                        taskRef = unescape(parts[1]),
                        mistake = unescape(parts[2]),
                        correction = unescape(parts[3])
                    )
                } else null
            }
        }
        // Legacy v1 fallback
        return raw.split("\n---\n").mapNotNull { item ->
            val p = item.split("|||")
            if (p.size == 4) ErrorJournalEntry(p[0], p[1], p[2], p[3]) else null
        }
    }
}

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
        errorJournal.addAll(ErrorJournalCodec.decode(journalRaw))
        lastLessonId.value = prefs.getString("last_lesson_id", null)
        darkThemeEnabled.value = prefs.getBoolean("dark_theme", false)
    }

    private fun save() {
        val editor = prefs.edit()
        editor.putStringSet("completed_lessons", completedLessons.filterValues { it }.keys.toSet())
        editor.putStringSet("solved_problems", solvedProblems.filterValues { it }.keys.toSet())
        editor.putStringSet("completed_weeks", completedWeeks.filterValues { it }.keys.map { it.toString() }.toSet())
        editor.putStringSet("quiz_scores", quizBestScores.map { "${it.key}::${it.value}" }.toSet())
        editor.putString("error_journal", ErrorJournalCodec.encode(errorJournal))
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
        val cleanTask = taskRef.trim()
        val cleanMistake = mistake.trim()
        val cleanCorrection = correction.trim()
        if (cleanTask.isBlank() && cleanMistake.isBlank()) return
        errorJournal.add(
            0,
            ErrorJournalEntry(
                id = UUID.randomUUID().toString(),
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

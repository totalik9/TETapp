package bg.tet.elektrotehnika.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max

class CurriculumIntegrityTest {

    @Test
    fun lessonsAreSequentialWithUniqueIds() {
        val lessons = CurriculumRepository.lessons
        assertEquals(32, lessons.size)
        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
        lessons.forEachIndexed { idx, lesson ->
            assertEquals("Lesson ${lesson.id} index mismatch", idx + 1, lesson.index)
        }
    }

    @Test
    fun allSimulatorRequiredLessonsExist() {
        val lessonIds = CurriculumRepository.lessons.map { it.id }.toSet()
        ChainPartType.entries.forEach { part ->
            assertTrue(
                "Missing lesson ${part.requiredLessonId} for ${part.name}",
                part.requiredLessonId in lessonIds
            )
        }
    }

    @Test
    fun allQuizQuestionsHaveValidCorrectIndex() {
        val allQuestions = CurriculumRepository.lessons.flatMap { it.selfCheck } +
            CurriculumRepository.allExams.flatMap { it.questions }
        assertTrue(allQuestions.isNotEmpty())
        allQuestions.forEach { q ->
            assertTrue(
                "Question ${q.id} correctIndex=${q.correctIndex} out of bounds (${q.options.size})",
                q.correctIndex in q.options.indices
            )
        }
    }

    @Test
    fun allFormulaTrianglesHaveValidRangesAndSolvableSlots() {
        val allTriangles = (FormulaTrianglesCatalog.allCoreTriangles +
            CurriculumRepository.lessons.flatMap { it.formulaTriangles }).distinctBy { it.id }
        assertTrue(allTriangles.size >= 43)

        allTriangles.forEach { t ->
            listOf(t.top, t.bottomLeft, t.bottomRight).forEach { v ->
                assertTrue("${t.id}:${v.symbol} min > max", v.minVal <= v.maxVal)
                assertTrue(
                    "${t.id}:${v.symbol} default=${v.defaultVal} not in [${v.minVal}, ${v.maxVal}]",
                    v.defaultVal in v.minVal..v.maxVal
                )
            }
            val solvableCount = listOf(t.top, t.bottomLeft, t.bottomRight).count { !it.isConstant }
            assertTrue("${t.id} should have at least 2 solvable variables", solvableCount >= 2)

            val lhs = if (t.squareTop) t.top.defaultVal * t.top.defaultVal else t.top.defaultVal
            val bl = if (t.squareBottomLeft) t.bottomLeft.defaultVal * t.bottomLeft.defaultVal else t.bottomLeft.defaultVal
            val rhs = bl * t.bottomRight.defaultVal
            val relErr = abs(lhs - rhs) / max(abs(lhs), 1e-9)
            assertTrue("${t.id} default math mismatch: lhs=$lhs rhs=$rhs", relErr < 0.05)
        }
    }
}

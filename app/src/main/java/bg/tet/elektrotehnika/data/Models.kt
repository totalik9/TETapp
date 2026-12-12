package bg.tet.elektrotehnika.data

data class ModuleInfo(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val accentColor: Long
)

data class GifVisual(
    val assetFile: String,
    val title: String,
    val caption: String
)

data class LessonSection(
    val heading: String,
    val paragraphs: List<String> = emptyList(),
    val bullets: List<String> = emptyList(),
    val tip: String? = null,
    val warning: String? = null,
    val isOnlineUpgrade: Boolean = false
)

data class FormulaItem(
    val formula: String,
    val title: String,
    val units: String,
    val note: String = ""
)

data class WorkedExample(
    val code: String,
    val title: String,
    val given: String,
    val find: String,
    val steps: List<String>,
    val answer: String,
    val check: String
)

data class PracticeProblem(
    val code: String,
    val level: String, // "A", "B", "C"
    val statement: String,
    val solution: String
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TriangleVar(
    val symbol: String,
    val name: String,
    val unit: String,
    val defaultVal: Double,
    val minVal: Double = 0.5,
    val maxVal: Double = 100.0,
    val isConstant: Boolean = false
)

data class FormulaTriangleSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val top: TriangleVar,
    val bottomLeft: TriangleVar,
    val bottomRight: TriangleVar,
    val formulaTop: String,
    val formulaBottomLeft: String,
    val formulaBottomRight: String,
    val unitCheckTop: String,
    val unitCheckBottomLeft: String,
    val unitCheckBottomRight: String,
    val explainTop: String,
    val explainBottomLeft: String,
    val explainBottomRight: String,
    val squareTop: Boolean = false,
    val squareBottomLeft: Boolean = false
)

data class PythagoreanTriangleSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val hyp: TriangleVar,
    val adj: TriangleVar,
    val opp: TriangleVar,
    val cosFormula: String,
    val tanFormula: String
)

data class Lesson(
    val id: String,
    val index: Int, // 1-based global order
    val moduleId: String,
    val moduleBadge: String,
    val title: String,
    val subtitle: String,
    val durationMin: Int,
    val learningGoals: List<String>,
    val keywordsBgEn: List<Pair<String, String>> = emptyList(),
    val visuals: List<GifVisual> = emptyList(),
    val sections: List<LessonSection>,
    val formulas: List<FormulaItem> = emptyList(),
    val formulaTriangles: List<FormulaTriangleSpec> = emptyList(),
    val pythagoreanTriangles: List<PythagoreanTriangleSpec> = emptyList(),
    val examples: List<WorkedExample> = emptyList(),
    val keyTakeaways: List<String> = emptyList(),
    val problems: List<PracticeProblem> = emptyList(),
    val selfCheck: List<QuizQuestion> = emptyList()
)

data class ExamVariant(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMin: Int,
    val questions: List<QuizQuestion>
)

data class ErrorJournalEntry(
    val id: String,
    val taskRef: String,
    val mistake: String,
    val correction: String
)

data class StudyWeekPlan(
    val week: Int,
    val moduleFocus: String,
    val topics: String
)

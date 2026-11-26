package com.bassemfetsi.jgrade.domain

import java.math.BigDecimal
import java.math.RoundingMode

enum class Status { EMPTY, PROVISIONAL, FINAL }

data class SubjectResult(val subject: Subject, val grade: Double?, val missing: List<Component>) {
    val complete: Boolean get() = grade != null
}

/**
 * [value] is computed from completed work only (missing grades are never zero).
 * It is a confirmed result only when [status] is FINAL.
 */
data class Average(val value: Double?, val status: Status, val completed: Int, val total: Int) {
    val remaining: Int get() = total - completed
    val progress: Float get() = if (total == 0) 0f else completed.toFloat() / total
}

data class SemesterResult(val semester: Semester, val subjects: List<SubjectResult>, val average: Average)

sealed interface Required {
    /** The target is reached even with 0 in what remains. */
    data object AlreadyReached : Required
    data class Mark(val value: Double) : Required
    /** Would need more than 20. [value] is the theoretical mark. */
    data class Impossible(val value: Double) : Required
    /** Some other information is needed first, or nothing remains to be entered. */
    data object Unavailable : Required
}

object GradeEngine {
    const val MAX = 20.0
    private const val EPS = 1e-9

    fun isValidGrade(g: Double) = g in 0.0..MAX

    /** Parses "12,5" or "12.5". Returns null for blank, malformed or out-of-range input. */
    fun parse(text: String): Double? {
        val t = text.trim().replace(',', '.')
        if (!Regex("""\d{1,2}(\.\d*)?""").matches(t)) return null
        return t.toDoubleOrNull()?.takeIf(::isValidGrade)
    }

    /** Whether a text field may contain [text] while the user is typing. */
    fun isAcceptableInput(text: String): Boolean {
        if (text.isEmpty()) return true
        if (!Regex("""\d{1,2}([.,]\d{0,2})?""").matches(text)) return false
        return parse(text) != null
    }

    fun format(value: Double?): String = if (value == null) "—" else
        BigDecimal.valueOf(value).setScale(9, RoundingMode.HALF_UP)
            .setScale(2, RoundingMode.HALF_UP).toPlainString()

    fun passes(value: Double, threshold: Double) = value >= threshold - EPS

    fun subject(subject: Subject, grades: Grades): SubjectResult {
        val needed = subject.assessment.components
        val missing = needed.filter { grades[it]?.let(::isValidGrade) != true }
        val grade = if (missing.isEmpty())
            needed.sumOf { grades.getValue(it) * subject.assessment.weight(it) } else null
        return SubjectResult(subject, grade, missing)
    }

    fun semester(semester: Semester, grades: Map<String, Grades>): SemesterResult {
        val results = semester.subjects.map { subject(it, grades[it.id].orEmpty()) }
        val done = results.filter { it.complete }
        val coefficients = done.sumOf { it.subject.coefficient }
        val value = if (coefficients == 0) null else
            done.sumOf { it.grade!! * it.subject.coefficient } / coefficients
        // An elective that was not filled in never blocks the provisional value,
        // but the average is only FINAL once every coefficient is covered.
        val status = when {
            value == null -> Status.EMPTY
            done.size == results.size -> Status.FINAL
            else -> Status.PROVISIONAL
        }
        return SemesterResult(semester, results, Average(value, status, done.size, results.size))
    }

    /** Annual / overall average: parts weighted by their total coefficient (18, 36, ...). */
    fun combine(parts: List<Pair<Average, Int>>): Average {
        val known = parts.filter { it.first.value != null }
        val weight = known.sumOf { it.second }
        val value = if (weight == 0) null else known.sumOf { it.first.value!! * it.second } / weight
        val status = when {
            value == null -> Status.EMPTY
            parts.all { it.first.status == Status.FINAL } -> Status.FINAL
            else -> Status.PROVISIONAL
        }
        return Average(value, status, parts.sumOf { it.first.completed }, parts.sumOf { it.first.total })
    }

    fun year(spec: Specialization, year: Int, grades: Map<String, Grades>): Average =
        combine(spec.year(year).map { semester(it, grades).average to it.totalCoefficient })

    fun overall(spec: Specialization, grades: Map<String, Grades>): Average =
        combine(spec.years.map { y -> year(spec, y, grades) to spec.year(y).sumOf { it.totalCoefficient } })

    private fun classify(mark: Double): Required = when {
        mark <= EPS -> Required.AlreadyReached
        mark > MAX + EPS -> Required.Impossible(mark)
        else -> Required.Mark(mark.coerceAtMost(MAX))
    }

    /** Exam mark needed to obtain [desired]; all non-exam components must be entered. */
    fun requiredExam(subject: Subject, grades: Grades, desired: Double): Required {
        val examWeight = subject.assessment.weight(Component.EXAM)
        if (examWeight == 0.0 || !isValidGrade(desired)) return Required.Unavailable
        val others = subject.assessment.components.filter { it != Component.EXAM }
        if (others.any { grades[it] == null }) return Required.Unavailable
        val earned = others.sumOf { grades.getValue(it) * subject.assessment.weight(it) }
        return classify((desired - earned) / examWeight)
    }

    /**
     * The single mark which, obtained in every component not yet entered,
     * gives a semester average of [target]. Entered marks are kept as they are.
     */
    fun requiredForTarget(semester: Semester, grades: Map<String, Grades>, target: Double): Required {
        if (!isValidGrade(target)) return Required.Unavailable
        var earned = 0.0
        var open = 0.0
        semester.subjects.forEach { s ->
            val g = grades[s.id].orEmpty()
            s.assessment.components.forEach { c ->
                val w = s.assessment.weight(c) * s.coefficient
                val mark = g[c]
                if (mark == null) open += w else earned += mark * w
            }
        }
        if (open <= EPS) return Required.Unavailable
        return classify((target * semester.totalCoefficient - earned) / open)
    }
}

package com.bassemfetsi.jgrade.domain

enum class Component { TD, TP, CC, EXAM }

enum class TeachingUnit { UEF, UEM, UED, UET }

/** Weights in percent. A component exists only if its weight is > 0. */
data class Assessment(val weights: Map<Component, Int>) {
    init {
        require(isValid(weights)) { "Weights must be within 0..100 and sum to 100: $weights" }
    }

    /** Active components in display order. */
    val components: List<Component> get() = Component.entries.filter { (weights[it] ?: 0) > 0 }
    fun weight(c: Component): Double = (weights[c] ?: 0) / 100.0

    companion object {
        fun isValid(w: Map<Component, Int>) = w.values.all { it in 0..100 } && w.values.sum() == 100
        val TD_TP_EXAM = of(td = 20, tp = 20, exam = 60)
        val TD_EXAM = of(td = 40, exam = 60)
        val TP_EXAM = of(tp = 40, exam = 60)
        val CC_EXAM = of(cc = 40, exam = 60)
        val EXAM_ONLY = of(exam = 100)

        fun of(td: Int = 0, tp: Int = 0, cc: Int = 0, exam: Int = 0) = Assessment(
            mapOf(Component.TD to td, Component.TP to tp, Component.CC to cc, Component.EXAM to exam)
                .filterValues { it != 0 }
        )
    }
}

data class Subject(
    /** Stable identifier used by the database. NEVER change or reuse an id. */
    val id: String,
    val name: String,
    val coefficient: Int,
    val credits: Int,
    val assessment: Assessment = Assessment.CC_EXAM,
    val unit: TeachingUnit? = null,
    val elective: Boolean = false,
)

data class Semester(val id: String, val number: Int, val subjects: List<Subject>) {
    val totalCoefficient: Int get() = subjects.sumOf { it.coefficient }
}

data class Specialization(val id: String, val name: String, val semesters: List<Semester>) {
    fun year(year: Int): List<Semester> = semesters.filter { (it.number + 1) / 2 == year }
    val years: List<Int> get() = semesters.map { (it.number + 1) / 2 }.distinct()
}

/** User customisation of a subject; null means "use the curriculum value". */
data class SubjectOverride(
    val customName: String? = null,
    val unit: TeachingUnit? = null,
    val assessment: Assessment? = null,
)

fun Subject.with(o: SubjectOverride?): Subject = if (o == null) this else copy(
    name = o.customName?.takeIf { elective && it.isNotBlank() } ?: name,
    unit = o.unit ?: unit,
    assessment = o.assessment ?: assessment,
)

typealias Grades = Map<Component, Double>

fun Specialization.with(overrides: Map<String, SubjectOverride>): Specialization = copy(
    semesters = semesters.map { s -> s.copy(subjects = s.subjects.map { it.with(overrides[it.id]) }) }
)

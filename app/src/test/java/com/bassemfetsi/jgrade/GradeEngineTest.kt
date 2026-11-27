package com.bassemfetsi.jgrade

import com.bassemfetsi.jgrade.domain.*
import com.bassemfetsi.jgrade.domain.Component.*
import org.junit.Assert.*
import org.junit.Test

class GradeEngineTest {
    private val si = Curriculum.specialization("si")!!
    private val s1 = si.semesters[0]
    private fun subject(a: Assessment, coef: Int = 3) = Subject("x", "x", coef, 5, a)
    private fun all(spec: Specialization, mark: (Semester) -> Double) = spec.semesters.flatMap { sem ->
        sem.subjects.map { s -> s.id to s.assessment.components.associateWith { mark(sem) } }
    }.toMap()
    private fun grade(a: Assessment, g: Grades) = GradeEngine.subject(subject(a), g).grade

    @Test fun regular4060() {
        assertEquals(13.2, grade(Assessment.CC_EXAM, mapOf(CC to 15.0, EXAM to 12.0))!!, 1e-9)
        assertEquals(13.2, grade(Assessment.TD_EXAM, mapOf(TD to 15.0, EXAM to 12.0))!!, 1e-9)
        assertEquals(13.2, grade(Assessment.TP_EXAM, mapOf(TP to 15.0, EXAM to 12.0))!!, 1e-9)
    }
    @Test fun tdTpExam() =
        assertEquals(12.6, grade(Assessment.TD_TP_EXAM, mapOf(TD to 10.0, TP to 17.0, EXAM to 12.0))!!, 1e-9)
    @Test fun examOnlyIgnoresOtherMarks() =
        assertEquals(7.0, grade(Assessment.EXAM_ONLY, mapOf(CC to 20.0, EXAM to 7.0))!!, 1e-9)
    @Test fun weightedSemester() {
        val g = s1.subjects.associate { s ->
            s.id to s.assessment.components.associateWith { if (s.coefficient == 3) 14.0 else 8.0 }
        }
        val avg = GradeEngine.semester(s1, g).average
        assertEquals((14.0 * 12 + 8.0 * 6) / 18, avg.value!!, 1e-9)
        assertEquals(Status.FINAL, avg.status)
    }
    @Test fun annualAndOverall() {
        val g = all(si) { 9.0 + it.number }
        assertEquals(10.5, GradeEngine.year(si, 1, g).value!!, 1e-9)
        assertEquals(12.5, GradeEngine.year(si, 2, g).value!!, 1e-9)
        assertEquals(11.5, GradeEngine.overall(si, g).value!!, 1e-9)
        assertEquals(Status.FINAL, GradeEngine.overall(si, g).status)
    }
    @Test fun s4IsThePfeGrade() {
        val s4 = si.semesters[3]
        assertEquals(16.75, GradeEngine.semester(s4, mapOf(s4.subjects[0].id to mapOf(EXAM to 16.75))).average.value!!, 1e-9)
    }
    @Test fun annualIsTheMeanOfBothSemesters() {
        val g = all(si) { if (it.number == 1) 8.0 else 13.0 }
        assertEquals((8.0 + 13.0) / 2, GradeEngine.year(si, 1, g).value!!, 1e-9)
    }
    @Test fun missingIsNeverZero() {
        val first = s1.subjects[0]
        val r = GradeEngine.semester(s1, mapOf(first.id to mapOf(TD to 12.0, TP to 12.0, EXAM to 12.0)))
        assertEquals(12.0, r.average.value!!, 1e-9)
        assertEquals(Status.PROVISIONAL, r.average.status)
        assertEquals(7, r.average.remaining)
        assertNull(grade(Assessment.CC_EXAM, mapOf(CC to 12.0)))
        assertEquals(Status.EMPTY, GradeEngine.semester(s1, emptyMap()).average.status)
        assertNull(GradeEngine.overall(si, emptyMap()).value)
    }
    @Test fun unfilledElectiveDoesNotBlockButIsNotFinal() {
        val g = all(si) { 13.0 }.filterKeys { !it.endsWith("elective") }
        val avg = GradeEngine.semester(s1, g).average
        assertEquals(13.0, avg.value!!, 1e-9)
        assertEquals(Status.PROVISIONAL, avg.status)
    }
    @Test fun incompleteSemesterKeepsYearProvisional() {
        val g = all(si) { 12.0 }.filterKeys { it.startsWith("si.s1.") }
        assertEquals(Status.PROVISIONAL, GradeEngine.year(si, 1, g).status)
    }
    @Test fun decimalZeroAndMaximum() {
        assertEquals(12.5, GradeEngine.parse("12,5")!!, 0.0)
        assertEquals(12.5, GradeEngine.parse("12.5")!!, 0.0)
        assertEquals(0.0, grade(Assessment.CC_EXAM, mapOf(CC to 0.0, EXAM to 0.0))!!, 0.0)
        assertEquals(20.0, grade(Assessment.CC_EXAM, mapOf(CC to 20.0, EXAM to 20.0))!!, 1e-9)
    }
    @Test fun invalidGrades() {
        listOf("", "-1", "20.01", "21", "abc", "1..2", "NaN", ",5").forEach { assertNull(it, GradeEngine.parse(it)) }
        assertFalse(GradeEngine.isAcceptableInput("12.345"))
        assertTrue(GradeEngine.isAcceptableInput("12,"))
        assertNull(grade(Assessment.EXAM_ONLY, mapOf(EXAM to 25.0)))
    }
    @Test(expected = IllegalArgumentException::class) fun weightsMustSumTo100() { Assessment.of(td = 40, exam = 50) }
    @Test fun roundingAndThreshold() {
        assertEquals("13.33", GradeEngine.format(40.0 / 3))
        assertEquals("10.00", GradeEngine.format(9.995))
        assertFalse(GradeEngine.passes(9.995, 10.0))
        assertTrue(GradeEngine.passes(9.999999999999998, 10.0))
    }
    @Test fun requiredExam() {
        val s = subject(Assessment.CC_EXAM)
        assertEquals((10 - 8 * 0.4) / 0.6, (GradeEngine.requiredExam(s, mapOf(CC to 8.0), 10.0) as Required.Mark).value, 1e-9)
        assertTrue(GradeEngine.requiredExam(s, mapOf(CC to 0.0), 15.0) is Required.Impossible)
        assertEquals(Required.AlreadyReached, GradeEngine.requiredExam(s, mapOf(CC to 20.0), 8.0))
        assertEquals(Required.Unavailable, GradeEngine.requiredExam(s, emptyMap(), 10.0))
        assertEquals(Required.Mark(14.0), GradeEngine.requiredExam(subject(Assessment.EXAM_ONLY), emptyMap(), 14.0))
    }
    @Test fun semesterTarget() {
        assertEquals(12.0, (GradeEngine.requiredForTarget(s1, emptyMap(), 12.0) as Required.Mark).value, 1e-9)
        val g = mapOf(s1.subjects[0].id to mapOf(TD to 5.0))
        val mark = (GradeEngine.requiredForTarget(s1, g, 11.0) as Required.Mark).value
        val filled = s1.subjects.associate { s ->
            s.id to s.assessment.components.associateWith { g[s.id]?.get(it) ?: mark }
        }
        assertEquals(11.0, GradeEngine.semester(s1, filled).average.value!!, 1e-9)
        assertTrue(GradeEngine.requiredForTarget(s1, all(si) { 0.0 }.minus(s1.subjects[7].id), 15.0) is Required.Impossible)
        assertEquals(Required.Unavailable, GradeEngine.requiredForTarget(s1, all(si) { 10.0 }, 12.0))
    }
}

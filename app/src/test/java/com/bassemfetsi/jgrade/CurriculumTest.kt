package com.bassemfetsi.jgrade

import com.bassemfetsi.jgrade.domain.*
import org.junit.Assert.*
import org.junit.Test

class CurriculumTest {
    @Test fun fourSpecializationsWithFourSemesters() {
        assertEquals(listOf("si", "ia", "sd", "rsd"), Curriculum.specializations.map { it.id })
        Curriculum.specializations.forEach { assertEquals(listOf(1, 2, 3, 4), it.semesters.map { s -> s.number }) }
    }
    @Test fun totals() = Curriculum.semesters.forEach { s ->
        assertEquals(s.id, 18, s.totalCoefficient)
        assertEquals(s.id, 30, s.subjects.sumOf { it.credits })
        assertEquals(s.id, if (s.number == 4) 1 else 8, s.subjects.size)
    }
    @Test fun coefficientPattern() = Curriculum.semesters.filter { it.number < 4 }.forEach {
        assertEquals(it.id, listOf(3, 3, 3, 3, 2, 2, 1, 1), it.subjects.map { s -> s.coefficient })
    }
    @Test fun idsAreUnique() = assertEquals(
        Curriculum.semesters.sumOf { it.subjects.size }, Curriculum.subjects.size)
    /** B = TD+TP+exam, D = TD+exam, P = TP+exam, E = exam only (official canevas 2025-2026). */
    @Test fun evaluationMatchesCanevas() {
        val expected = mapOf(
            "si.s1" to "BBBPDPPE",
            "si.s2" to "BPBPPPPE",
            "si.s3" to "BPBPPBEE",
            "ia.s1" to "BBPPDDPE",
            "ia.s2" to "BPBDBPPE",
            "ia.s3" to "BBBPBDEE",
            "sd.s1" to "BBDPPDPE",
            "sd.s2" to "PPPBBPPE",
            "sd.s3" to "BPBBBPEE",
            "rsd.s1" to "BBBBPPEE",
            "rsd.s2" to "BBDPPBPE",
            "rsd.s3" to "BPPBPPEE",
        )
        val codes = mapOf(
            Assessment.TD_TP_EXAM to 'B', Assessment.TD_EXAM to 'D',
            Assessment.TP_EXAM to 'P', Assessment.EXAM_ONLY to 'E',
        )
        expected.forEach { (id, pattern) ->
            val actual = Curriculum.semester(id)!!.subjects.map { codes.getValue(it.assessment) }.joinToString("")
            assertEquals(id, pattern, actual)
        }
    }
    @Test fun pfeIsExamOnly() = Curriculum.semesters.filter { it.number == 4 }
        .forEach { assertEquals(Assessment.EXAM_ONLY, it.subjects.single().assessment) }
}

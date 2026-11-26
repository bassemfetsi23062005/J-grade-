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
    @Test fun electivesAndPfeAreExamOnly() = Curriculum.subjects.values
        .filter { it.elective || it.id.endsWith(".pfe") || it.id.endsWith(".research") }
        .forEach { assertEquals(Assessment.EXAM_ONLY, it.assessment) }
}

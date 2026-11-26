package com.bassemfetsi.jgrade.data

import com.bassemfetsi.jgrade.domain.AppSettings
import com.bassemfetsi.jgrade.domain.Assessment
import com.bassemfetsi.jgrade.domain.BackupData
import com.bassemfetsi.jgrade.domain.Component
import com.bassemfetsi.jgrade.domain.Grades
import com.bassemfetsi.jgrade.domain.SubjectOverride
import com.bassemfetsi.jgrade.domain.TeachingUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private fun gradeMap(list: List<GradeEntity>) = list.associate { it.subjectId to it.toGrades() }

private fun OverrideEntity.toDomain(): SubjectOverride {
    val weights = mapOf(
        Component.TD to (weightTd ?: 0), Component.TP to (weightTp ?: 0),
        Component.CC to (weightCc ?: 0), Component.EXAM to (weightExam ?: 0),
    ).filterValues { it != 0 }
    return SubjectOverride(
        customName,
        TeachingUnit.entries.firstOrNull { it.name == unit },
        if (Assessment.isValid(weights)) Assessment(weights) else null,
    )
}

private fun SubjectOverride.toEntity(id: String): OverrideEntity {
    fun w(c: Component) = assessment?.let { it.weights[c] ?: 0 }
    return OverrideEntity(
        id, customName, unit?.name,
        w(Component.TD), w(Component.TP), w(Component.CC), w(Component.EXAM),
    )
}

@Singleton
class GradeRepository @Inject constructor(
    private val dao: GradeDao,
    private val store: SettingsStore,
) {
    // Writes outlive the screen that started them. Dispatching immediately on Main and
    // using a fair mutex keeps them in the order the user typed.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lock = Mutex()
    private fun write(block: suspend () -> Unit) {
        scope.launch { lock.withLock { block() } }
    }

    val grades: Flow<Map<String, Grades>> = dao.observeGrades().map(::gradeMap)
    val overrides: Flow<Map<String, SubjectOverride>> =
        dao.observeOverrides().map { list -> list.associate { it.subjectId to it.toDomain() } }
    val settings: Flow<AppSettings> = store.settings

    fun setMark(subjectId: String, component: Component, value: Double?) =
        write { dao.setMark(subjectId, component, value) }

    fun setOverride(subjectId: String, o: SubjectOverride?) = write {
        if (o == null || o == SubjectOverride()) dao.deleteOverride(subjectId)
        else dao.upsert(o.toEntity(subjectId))
    }

    /** Deletes grades only; names and evaluation settings are kept. */
    fun resetGrades(subjectIds: List<String>) = write { dao.deleteGrades(subjectIds) }

    fun resetEverything() = write {
        dao.replaceAll(emptyList(), emptyList())
        store.clear()
    }

    suspend fun snapshot(language: String): BackupData = lock.withLock {
        BackupData(
            gradeMap(dao.grades()),
            dao.overrides().associate { it.subjectId to it.toDomain() },
            store.settings.first(),
            language,
        )
    }

    /** [data] must already be validated by BackupCodec. The database swap is atomic. */
    suspend fun restore(data: BackupData) = lock.withLock {
        dao.replaceAll(
            data.grades.map { (id, g) -> GradeEntity.from(id, g) },
            data.overrides.map { (id, o) -> o.toEntity(id) },
        )
        store.replace(data.settings)
    }

    suspend fun setTheme(mode: com.bassemfetsi.jgrade.domain.ThemeMode) = store.setTheme(mode)
    suspend fun setPassingGrade(value: Double) = store.setPassingGrade(value)
    suspend fun setLastSemester(id: String) = store.setLastSemester(id)
}

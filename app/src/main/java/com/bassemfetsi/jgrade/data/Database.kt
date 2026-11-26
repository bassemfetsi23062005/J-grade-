package com.bassemfetsi.jgrade.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import com.bassemfetsi.jgrade.domain.Component
import com.bassemfetsi.jgrade.domain.Grades
import kotlinx.coroutines.flow.Flow

/** One row per subject, keyed by the stable curriculum id. */
@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey val subjectId: String,
    val td: Double? = null,
    val tp: Double? = null,
    val cc: Double? = null,
    val exam: Double? = null,
) {
    fun toGrades(): Grades = buildMap {
        td?.let { put(Component.TD, it) }
        tp?.let { put(Component.TP, it) }
        cc?.let { put(Component.CC, it) }
        exam?.let { put(Component.EXAM, it) }
    }

    fun set(c: Component, v: Double?) = when (c) {
        Component.TD -> copy(td = v)
        Component.TP -> copy(tp = v)
        Component.CC -> copy(cc = v)
        Component.EXAM -> copy(exam = v)
    }

    val isEmpty get() = td == null && tp == null && cc == null && exam == null

    companion object {
        fun from(id: String, g: Grades) =
            GradeEntity(id, g[Component.TD], g[Component.TP], g[Component.CC], g[Component.EXAM])
    }
}

/** Weight columns are all null when the curriculum configuration applies. */
@Entity(tableName = "subject_overrides")
data class OverrideEntity(
    @PrimaryKey val subjectId: String,
    val customName: String?,
    val unit: String?,
    val weightTd: Int?,
    val weightTp: Int?,
    val weightCc: Int?,
    val weightExam: Int?,
)

@Dao
abstract class GradeDao {
    @Query("SELECT * FROM grades") abstract fun observeGrades(): Flow<List<GradeEntity>>
    @Query("SELECT * FROM subject_overrides") abstract fun observeOverrides(): Flow<List<OverrideEntity>>
    @Query("SELECT * FROM grades") abstract suspend fun grades(): List<GradeEntity>
    @Query("SELECT * FROM subject_overrides") abstract suspend fun overrides(): List<OverrideEntity>
    @Query("SELECT * FROM grades WHERE subjectId = :id") abstract suspend fun grade(id: String): GradeEntity?
    @Upsert abstract suspend fun upsert(g: GradeEntity)
    @Upsert abstract suspend fun upsert(o: OverrideEntity)
    @Upsert abstract suspend fun upsertGrades(g: List<GradeEntity>)
    @Upsert abstract suspend fun upsertOverrides(o: List<OverrideEntity>)
    @Query("DELETE FROM grades WHERE subjectId = :id") abstract suspend fun delete(id: String)
    @Query("DELETE FROM subject_overrides WHERE subjectId = :id") abstract suspend fun deleteOverride(id: String)
    @Query("DELETE FROM grades WHERE subjectId IN (:ids)") abstract suspend fun deleteGrades(ids: List<String>)
    @Query("DELETE FROM grades") abstract suspend fun clearGrades()
    @Query("DELETE FROM subject_overrides") abstract suspend fun clearOverrides()

    @Transaction
    open suspend fun setMark(id: String, component: Component, value: Double?) {
        val row = (grade(id) ?: GradeEntity(id)).set(component, value)
        if (row.isEmpty) delete(id) else upsert(row)
    }

    @Transaction
    open suspend fun replaceAll(g: List<GradeEntity>, o: List<OverrideEntity>) {
        clearGrades()
        clearOverrides()
        upsertGrades(g)
        upsertOverrides(o)
    }
}

/*
 * Updating the app must never lose grades: when the schema changes, raise [version]
 * and add a Migration. Never use fallbackToDestructiveMigration.
 */
@Database(entities = [GradeEntity::class, OverrideEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gradeDao(): GradeDao
}

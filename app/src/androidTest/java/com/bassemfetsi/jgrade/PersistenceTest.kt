package com.bassemfetsi.jgrade

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bassemfetsi.jgrade.data.AppDatabase
import com.bassemfetsi.jgrade.data.OverrideEntity
import com.bassemfetsi.jgrade.domain.Component
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val name = "test.db"
    private fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()

    @Before fun clean() { context.deleteDatabase(name) }
    @After fun remove() { context.deleteDatabase(name) }

    @Test fun gradesSurviveReopeningTheDatabase() = runBlocking {
        var db = open()
        db.gradeDao().setMark("si.s1.algo", Component.CC, 12.5)
        db.gradeDao().setMark("si.s1.algo", Component.EXAM, 0.0)
        db.gradeDao().setMark("ia.s1.algo", Component.EXAM, 20.0)
        db.gradeDao().upsert(OverrideEntity("si.s1.elective", "Anglais", null, null, null, null, null))
        db.close()
        db = open()
        assertEquals(12.5, db.gradeDao().grade("si.s1.algo")!!.cc!!, 0.0)
        assertEquals(0.0, db.gradeDao().grade("si.s1.algo")!!.exam!!, 0.0)
        assertEquals(20.0, db.gradeDao().grade("ia.s1.algo")!!.exam!!, 0.0)
        assertEquals("Anglais", db.gradeDao().overrides().single().customName)
        db.close()
    }

    @Test fun clearingEveryMarkRemovesTheRow() = runBlocking {
        val db = open()
        db.gradeDao().setMark("si.s1.algo", Component.CC, 9.0)
        db.gradeDao().setMark("si.s1.algo", Component.CC, null)
        assertNull(db.gradeDao().grade("si.s1.algo"))
        db.close()
    }

    @Test fun resetOnlyTouchesTheRequestedSubjects() = runBlocking {
        val db = open()
        db.gradeDao().setMark("si.s1.algo", Component.CC, 9.0)
        db.gradeDao().setMark("si.s2.crypto", Component.CC, 11.0)
        db.gradeDao().deleteGrades(listOf("si.s1.algo"))
        assertEquals(listOf("si.s2.crypto"), db.gradeDao().grades().map { it.subjectId })
        db.close()
    }
}

package com.bassemfetsi.jgrade.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bassemfetsi.jgrade.domain.AppSettings
import com.bassemfetsi.jgrade.domain.Curriculum
import com.bassemfetsi.jgrade.domain.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("settings")

@Singleton
class SettingsStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val theme = stringPreferencesKey("theme")
    private val passing = doublePreferencesKey("passing_grade")
    private val last = stringPreferencesKey("last_semester")

    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            val d = AppSettings()
            AppSettings(
                theme = ThemeMode.entries.firstOrNull { it.name == p[theme] } ?: d.theme,
                passingGrade = p[passing] ?: d.passingGrade,
                lastSemesterId = p[last]?.takeIf { Curriculum.semester(it) != null } ?: d.lastSemesterId,
            )
        }

    suspend fun setTheme(value: ThemeMode) = edit { it[theme] = value.name }
    suspend fun setPassingGrade(value: Double) = edit { it[passing] = value }
    suspend fun setLastSemester(id: String) = edit { it[last] = id }

    suspend fun replace(s: AppSettings) = edit {
        it[theme] = s.theme.name
        it[passing] = s.passingGrade
        it[last] = s.lastSemesterId
    }

    suspend fun clear() = edit { it.clear() }

    private suspend fun edit(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit { block(it) }
    }
}

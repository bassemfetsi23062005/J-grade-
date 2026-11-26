package com.bassemfetsi.jgrade.ui

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.data.GradeRepository
import com.bassemfetsi.jgrade.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class AppState(
    val grades: Map<String, Grades>,
    val overrides: Map<String, SubjectOverride>,
    val settings: AppSettings,
) {
    val specializations: List<Specialization> = Curriculum.specializations.map { it.with(overrides) }
    fun specialization(id: String) = specializations.firstOrNull { it.id == id }
    fun semester(id: String) = specializations.flatMap { it.semesters }.firstOrNull { it.id == id }
    fun hasGrades(semester: Semester) = semester.subjects.any { it.id in grades }
}

fun currentLanguage(): String =
    if (AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("ar")) "ar" else "fr"

fun setLanguage(tag: String) =
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))

@HiltViewModel
class AppViewModel @Inject constructor(
    private val repository: GradeRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    /** null while the saved data is loading. */
    val state: StateFlow<AppState?> =
        combine(repository.grades, repository.overrides, repository.settings, ::AppState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _message = MutableStateFlow<Int?>(null)
    val message: StateFlow<Int?> = _message
    fun show(@StringRes text: Int) { _message.value = text }
    fun messageShown() { _message.value = null }

    /** A validated backup waiting for the user's confirmation. */
    private val _pendingImport = MutableStateFlow<BackupData?>(null)
    val pendingImport: StateFlow<BackupData?> = _pendingImport

    fun setMark(id: String, c: Component, v: Double?) = repository.setMark(id, c, v)
    fun setOverride(id: String, o: SubjectOverride?) = repository.setOverride(id, o)
    fun resetGrades(ids: List<String>) = repository.resetGrades(ids)
    fun resetEverything() = repository.resetEverything()
    fun setTheme(mode: ThemeMode) { viewModelScope.launch { repository.setTheme(mode) } }
    fun setPassingGrade(v: Double) { viewModelScope.launch { repository.setPassingGrade(v) } }
    fun setLastSemester(id: String) { viewModelScope.launch { repository.setLastSemester(id) } }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val result = runCatching {
                val text = BackupCodec.encode(repository.snapshot(currentLanguage()))
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
                }
            }
            show(if (result.isSuccess) R.string.backup_saved else R.string.backup_failed)
        }
    }

    fun readBackup(uri: Uri) {
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val bytes = context.contentResolver.openInputStream(uri)!!.use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            out.write(buffer, 0, n)
                            require(out.size() <= MAX_BACKUP_BYTES) { "file too large" }
                        }
                        out.toByteArray()
                    }
                    BackupCodec.decode(bytes.decodeToString())
                }
            }
            result.onSuccess { _pendingImport.value = it }.onFailure { show(R.string.backup_invalid) }
        }
    }

    fun cancelImport() { _pendingImport.value = null }

    fun confirmImport() {
        val data = _pendingImport.value ?: return
        _pendingImport.value = null
        viewModelScope.launch {
            runCatching { repository.restore(data) }
                .onSuccess {
                    show(R.string.backup_restored)
                    setLanguage(data.language)
                }
                .onFailure { show(R.string.backup_failed) }
        }
    }

    private companion object { const val MAX_BACKUP_BYTES = 1_000_000 }
}

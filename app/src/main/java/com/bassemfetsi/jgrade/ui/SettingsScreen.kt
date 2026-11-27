package com.bassemfetsi.jgrade.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bassemfetsi.jgrade.BuildConfig
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.ThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(state: AppState, vm: AppViewModel, onBack: () -> Unit) {
    val pending by vm.pendingImport.collectAsStateWithLifecycle()
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
        if (it != null) vm.exportBackup(it)
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) vm.readBackup(it)
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.nav_settings), onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppCard {
                SectionTitle(stringResource(R.string.language))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val language = currentLanguage()
                    listOf("fr" to "Français", "ar" to "العربية").forEach { (tag, label) ->
                        FilterChip(language == tag, { setLanguage(tag) }, { Text(label) })
                    }
                }
                SectionTitle(stringResource(R.string.theme))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.LIGHT to R.string.theme_light,
                        ThemeMode.DARK to R.string.theme_dark,
                        ThemeMode.SYSTEM to R.string.theme_system,
                    ).forEach { (mode, label) ->
                        FilterChip(state.settings.theme == mode, { vm.setTheme(mode) }, { Text(stringResource(label)) })
                    }
                }
                MarkField(
                    stringResource(R.string.passing_grade), state.settings.passingGrade,
                    { if (it != null) vm.setPassingGrade(it) }, Modifier.fillMaxWidth(),
                )
            }
            AppCard {
                SectionTitle(stringResource(R.string.backup))
                Text(stringResource(R.string.backup_info))
                Button(onClick = { export.launch("jgrade-backup.json") }) { Text(stringResource(R.string.backup_export)) }
                // Some file managers do not label .json files correctly, so every type is listed.
                OutlinedButton(onClick = { import.launch(arrayOf("*/*")) }) { Text(stringResource(R.string.backup_import)) }
            }
            AppCard {
                SectionTitle(stringResource(R.string.reset_all))
                Text(stringResource(R.string.reset_info))
                OutlinedButton(
                    onClick = { confirmReset = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalResultColors.current.fail),
                ) { Text(stringResource(R.string.reset_all)) }
            }
            AppCard {
                SectionTitle(stringResource(R.string.privacy))
                Text(stringResource(R.string.privacy_text))
            }
            AppCard {
                SectionTitle(stringResource(R.string.about))
                Text("J-GRADE", fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.tagline))
                Text(stringResource(R.string.about_text))
                Text(stringResource(R.string.developed_by), style = MaterialTheme.typography.bodySmall)
                Text(
                    stringResource(R.string.version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
    if (pending != null) ConfirmDialog(
        stringResource(R.string.backup_import),
        stringResource(R.string.backup_replace, pending!!.grades.size),
        onConfirm = vm::confirmImport, onDismiss = vm::cancelImport,
    )
    if (confirmReset) ConfirmDialog(
        stringResource(R.string.reset_all), stringResource(R.string.reset_all_confirm),
        onConfirm = vm::resetEverything, onDismiss = { confirmReset = false },
    )
}

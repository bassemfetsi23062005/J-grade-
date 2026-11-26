package com.bassemfetsi.jgrade.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*
import com.bassemfetsi.jgrade.export.ReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultsScreen(state: AppState, vm: AppViewModel) {
    val lastId = state.settings.lastSemesterId
    var specId by rememberSaveable { mutableStateOf(lastId.substringBefore('.')) }
    val spec = state.specialization(specId) ?: state.specializations.first()
    var number by rememberSaveable { mutableIntStateOf(state.semester(lastId)?.number ?: 1) }
    val semester = spec.semesters.firstOrNull { it.number == number } ?: spec.semesters.first()
    val threshold = state.settings.passingGrade
    val results = spec.semesters.map { GradeEngine.semester(it, state.grades) }
    val subjects = results.flatMap { it.subjects }
    val completed = subjects.mapNotNull { it.grade }
    val passed = completed.count { GradeEngine.passes(it, threshold) }
    val selected = results.first { it.semester.id == semester.id }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) scope.launch {
            val ok = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")!!.use {
                        ReportExporter.write(context, spec, state.grades, threshold, it)
                    }
                }
            }.isSuccess
            vm.show(if (ok) R.string.report_saved else R.string.report_failed)
        }
    }
    fun share() {
        scope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
                    File(dir, "J-Grade-${spec.id}.pdf").also { f ->
                        f.outputStream().use { ReportExporter.write(context, spec, state.grades, threshold, it) }
                    }
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
                val send = Intent(Intent.ACTION_SEND)
                    .setType("application/pdf")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                send.clipData = android.content.ClipData.newRawUri(null, uri)
                context.startActivity(Intent.createChooser(send, null))
            }.onFailure { vm.show(R.string.report_failed) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.nav_results))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.specializations.forEach {
                        FilterChip(it.id == spec.id, { specId = it.id }, { Text(it.name) })
                    }
                }
            }
            item {
                AppCard {
                    AverageRow(stringResource(R.string.overall_average), GradeEngine.overall(spec, state.grades), threshold)
                    spec.years.forEach { y ->
                        HorizontalDivider()
                        AverageRow(stringResource(R.string.annual_average, y), GradeEngine.year(spec, y, state.grades), threshold)
                    }
                }
            }
            item {
                AppCard {
                    val percent = if (subjects.isEmpty()) 0 else completed.size * 100 / subjects.size
                    Stat(stringResource(R.string.stat_completed), "${completed.size}")
                    Stat(stringResource(R.string.stat_remaining), "${subjects.size - completed.size}")
                    Stat(stringResource(R.string.stat_progress), "$percent%")
                    Stat(stringResource(R.string.stat_passed), "$passed")
                    Stat(stringResource(R.string.stat_failed), "${completed.size - passed}")
                }
            }
            item { AppCard { SectionTitle(stringResource(R.string.chart_title)); Chart(results, threshold) } }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    spec.semesters.forEach {
                        FilterChip(it.id == semester.id, { number = it.number }, { Text("S${it.number}") })
                    }
                }
            }
            item {
                AppCard {
                    AverageRow(stringResource(R.string.semester_n, semester.number), selected.average, threshold)
                }
            }
            items(selected.subjects, key = { it.subject.id }) { r ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(r.subject.name)
                        Text(
                            stringResource(R.string.coefficient_short, r.subject.coefficient),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(GradeEngine.format(r.grade), fontWeight = FontWeight.Bold, color = markColor(r.grade, threshold))
                }
            }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { save.launch("J-Grade-${spec.id}.pdf") }) { Text(stringResource(R.string.save_pdf)) }
                    OutlinedButton(onClick = ::share) { Text(stringResource(R.string.share)) }
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold)
    }
}

/** Four bars out of 20. Provisional values are drawn faded and marked with an asterisk. */
@Composable
private fun Chart(results: List<SemesterResult>, threshold: Double) {
    Row(Modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        results.forEach { r ->
            val value = r.average.value
            val final = r.average.status == Status.FINAL
            Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    GradeEngine.format(value) + if (value != null && !final) "*" else "",
                    style = MaterialTheme.typography.labelMedium,
                )
                Box(Modifier.weight(1f).width(32.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxWidth()
                            .fillMaxHeight(((value ?: 0.4) / GradeEngine.MAX).toFloat().coerceIn(0.02f, 1f))
                            .background(
                                markColor(value, threshold).copy(alpha = if (final) 1f else 0.45f),
                                RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                            )
                    )
                }
                Text("S${r.semester.number}", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    Text(stringResource(R.string.chart_note), style = MaterialTheme.typography.bodySmall)
}

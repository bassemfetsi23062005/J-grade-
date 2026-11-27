package com.bassemfetsi.jgrade.ui

import android.content.ClipData
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*
import com.bassemfetsi.jgrade.export.ReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val columns = listOf(Component.TD, Component.TP, Component.EXAM)
private val resultWidth = 60.dp

/**
 * Step 3: one page per year with a table for each semester and the annual average
 * always visible at the bottom. Weights are applied in the background.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun YearScreen(state: AppState, spec: Specialization, year: Int, vm: AppViewModel, onBack: () -> Unit) {
    val semesters = spec.year(year)
    val results = semesters.map { GradeEngine.semester(it, state.grades) }
    val threshold = state.settings.passingGrade
    var menu by remember { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var calculating by rememberSaveable { mutableStateOf<String?>(null) }
    var target by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    // A configuration that still uses the generic "CC" component gets its own column.
    val allSubjects = semesters.flatMap { it.subjects }
    val shown = if (allSubjects.any { Component.CC in it.assessment.components })
        listOf(Component.TD, Component.TP, Component.CC, Component.EXAM) else columns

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
                send.clipData = ClipData.newRawUri(null, uri)
                context.startActivity(Intent.createChooser(send, null))
            }.onFailure { vm.show(R.string.report_failed) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("${spec.name} · Master $year", onBack) {
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(Icons.Filled.MoreVert, stringResource(R.string.more))
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    fun close(action: () -> Unit): () -> Unit = { menu = false; action() }
                    semesters.forEach { s ->
                        DropdownMenuItem(
                            text = { Text("${stringResource(R.string.target)} S${s.number}") },
                            onClick = close { target = s.id },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.save_pdf)) },
                        onClick = close { save.launch("J-Grade-${spec.id}.pdf") },
                    )
                    DropdownMenuItem(text = { Text(stringResource(R.string.share)) }, onClick = close { share() })
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.reset_year)) },
                        onClick = close { confirmReset = true },
                    )
                }
            }
        }
        LazyColumn(Modifier.weight(1f)) {
            results.forEach { result ->
                val number = result.semester.number
                stickyHeader(key = "header$number") { TableHeader(number, shown) }
                items(result.subjects, key = { it.subject.id }) { r ->
                    SubjectRow(
                        r, shown, state.grades[r.subject.id].orEmpty(), threshold,
                        onMark = { c, v -> vm.setMark(r.subject.id, c, v) },
                        onName = { selected = r.subject.id },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                item(key = "average$number") {
                    AppCard(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        AverageRow(
                            stringResource(R.string.average_of_semester, number), result.average, threshold,
                        )
                    }
                }
            }
            item {
                Text(
                    stringResource(R.string.tap_hint), Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 8.dp) {
            AverageRow(
                stringResource(R.string.annual_average, year),
                GradeEngine.year(spec, year, state.grades), threshold,
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }

    allSubjects.firstOrNull { it.id == selected }?.let { subject ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(subject.name) },
            text = {
                Column {
                    Text(
                        listOfNotNull(
                            subject.unit?.name,
                            stringResource(R.string.coefficient_short, subject.coefficient),
                            stringResource(R.string.credits_short, subject.credits),
                        ).joinToString(" · ")
                    )
                    subject.assessment.components.forEach {
                        Text("${componentLabel(it)} : ${subject.assessment.weights[it]}%")
                    }
                    TextButton(onClick = { calculating = subject.id; selected = null }) {
                        Text(stringResource(R.string.required_exam))
                    }
                    TextButton(onClick = { editing = subject.id; selected = null }) {
                        Text(stringResource(R.string.configure))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text(stringResource(R.string.close)) } },
        )
    }
    allSubjects.firstOrNull { it.id == editing }?.let { subject ->
        SubjectDialog(
            subject, Curriculum.subjects.getValue(subject.id),
            onSave = { vm.setOverride(subject.id, it) }, onDismiss = { editing = null },
        )
    }
    allSubjects.firstOrNull { it.id == calculating }?.let { subject ->
        ExamDialog(subject, state.grades[subject.id].orEmpty(), threshold) { calculating = null }
    }
    semesters.firstOrNull { it.id == target }?.let { s ->
        TargetDialog(s, state.grades, threshold) { target = null }
    }
    if (confirmReset) ConfirmDialog(
        stringResource(R.string.reset_year),
        stringResource(R.string.reset_confirm, "${spec.name} · Master $year"),
        onConfirm = { vm.resetGrades(allSubjects.map { it.id }) },
        onDismiss = { confirmReset = false },
    )
}

@Composable
private fun TableHeader(semester: Int, shown: List<Component>) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        SectionTitle(stringResource(R.string.semester_n, semester))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            shown.forEach { HeaderCell(componentLabel(it), Modifier.weight(1f)) }
            HeaderCell(stringResource(R.string.mark_column), Modifier.width(resultWidth))
        }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier) = Text(
    text, modifier, textAlign = TextAlign.Center, maxLines = 1,
    style = MaterialTheme.typography.labelLarge,
)

@Composable
private fun SubjectRow(
    result: SubjectResult, shown: List<Component>, grades: Grades, threshold: Double,
    onMark: (Component, Double?) -> Unit, onName: () -> Unit,
) {
    val s = result.subject
    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onName).padding(bottom = 4.dp)) {
            Text(s.name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
            Text(
                "  " + stringResource(R.string.coefficient_short, s.coefficient),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            shown.forEach { c ->
                key(c) {
                    if (c in s.assessment.components) MarkField(
                        "${s.name} ${componentLabel(c)}", grades[c], { onMark(c, it) },
                        Modifier.weight(1f), compact = true,
                    ) else Text(
                        "—", Modifier.weight(1f), textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
            Text(
                GradeEngine.format(result.grade), Modifier.width(resultWidth),
                textAlign = TextAlign.Center, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = markColor(result.grade, threshold),
            )
        }
    }
}

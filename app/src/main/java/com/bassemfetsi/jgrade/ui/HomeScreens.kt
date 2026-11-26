package com.bassemfetsi.jgrade.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*

fun specDescription(id: String) = when (id) {
    "si" -> R.string.desc_si
    "ia" -> R.string.desc_ia
    "sd" -> R.string.desc_sd
    else -> R.string.desc_rsd
}

private val listPadding = PaddingValues(16.dp)

@Composable
fun HomeScreen(state: AppState, openSpec: (String) -> Unit, openSemester: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = listPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painterResource(R.drawable.ic_logo_foreground), null,
                    Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Navy),
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("J-GRADE", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.welcome), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        val last = state.semester(state.settings.lastSemesterId)
        if (last != null && state.hasGrades(last)) item {
            val spec = state.specializations.first { last in it.semesters }
            AppCard(Modifier.clickable { openSemester(last.id) }) {
                Text(stringResource(R.string.resume), color = MaterialTheme.colorScheme.primary)
                AverageRow(
                    "${spec.name} · S${last.number}",
                    GradeEngine.semester(last, state.grades).average, state.settings.passingGrade,
                )
            }
        }
        item { SectionTitle(stringResource(R.string.choose_specialization)) }
        items(state.specializations, key = { it.id }) { spec ->
            AppCard(Modifier.clickable { openSpec(spec.id) }) {
                Text(spec.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(specDescription(spec.id)), style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.semester_count, spec.semesters.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                val overall = GradeEngine.overall(spec, state.grades)
                if (spec.semesters.any(state::hasGrades)) spec.years.forEach { year ->
                    val a = GradeEngine.year(spec, year, state.grades)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("M$year", Modifier.width(36.dp), style = MaterialTheme.typography.labelMedium)
                        LinearProgressIndicator(progress = { a.progress }, Modifier.weight(1f))
                        Text(
                            "  ${a.completed}/${a.total}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                if (overall.value != null) AverageRow(
                    stringResource(R.string.overall_average), overall, state.settings.passingGrade,
                )
            }
        }
        item {
            Text(
                stringResource(R.string.developed_by), Modifier.fillMaxWidth().padding(8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SemesterRow(state: AppState, semester: Semester, title: String, open: (String) -> Unit) {
    AppCard(Modifier.clickable { open(semester.id) }) {
        AverageRow(title, GradeEngine.semester(semester, state.grades).average, state.settings.passingGrade)
    }
}

@Composable
fun SpecializationScreen(
    state: AppState, spec: Specialization, vm: AppViewModel,
    openSemester: (String) -> Unit, onBack: () -> Unit,
) {
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    val threshold = state.settings.passingGrade
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(spec.name, onBack) {
            IconButton(onClick = { confirmReset = true }) {
                Icon(Icons.Filled.Delete, stringResource(R.string.reset_specialization))
            }
        }
        LazyColumn(contentPadding = listPadding, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            spec.years.forEach { year ->
                item { SectionTitle("Master $year") }
                items(spec.year(year), key = { it.id }) { s ->
                    SemesterRow(state, s, stringResource(R.string.semester_n, s.number), openSemester)
                }
                item {
                    AppCard {
                        AverageRow(
                            stringResource(R.string.annual_average, year),
                            GradeEngine.year(spec, year, state.grades), threshold,
                        )
                    }
                }
            }
            item {
                val overall = GradeEngine.overall(spec, state.grades)
                AppCard {
                    AverageRow(stringResource(R.string.overall_average), overall, threshold)
                    Text(stringResource(R.string.progress_percent, (overall.progress * 100).toInt()))
                    LinearProgressIndicator(progress = { overall.progress }, Modifier.fillMaxWidth())
                }
            }
        }
    }
    if (confirmReset) ConfirmDialog(
        stringResource(R.string.reset_specialization),
        stringResource(R.string.reset_confirm, spec.name),
        onConfirm = { vm.resetGrades(spec.semesters.flatMap { it.subjects }.map { it.id }) },
        onDismiss = { confirmReset = false },
    )
}

@Composable
fun MyGradesScreen(state: AppState, openSemester: (String) -> Unit, goHome: () -> Unit) {
    val saved = state.specializations.flatMap { spec ->
        spec.semesters.filter(state::hasGrades).map { spec to it }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.nav_grades))
        LazyColumn(contentPadding = listPadding, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (saved.isEmpty()) item {
                AppCard {
                    Text(stringResource(R.string.no_grades))
                    Button(onClick = goHome) { Text(stringResource(R.string.choose_specialization)) }
                }
            }
            items(saved, key = { it.second.id }) { (spec, s) ->
                SemesterRow(state, s, "${spec.name} · S${s.number}", openSemester)
            }
        }
    }
}

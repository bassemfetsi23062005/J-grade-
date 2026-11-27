package com.bassemfetsi.jgrade.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SubjectDialog(
    subject: Subject, base: Subject, onSave: (SubjectOverride?) -> Unit, onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(subject.name) }
    var unit by rememberSaveable { mutableStateOf(subject.unit) }
    var weights by rememberSaveable {
        mutableStateOf(Component.entries.map { (subject.assessment.weights[it] ?: 0).toString() })
    }
    val parsed = Component.entries.zip(weights.map { it.toIntOrNull() ?: 0 }).toMap()
    val valid = Assessment.isValid(parsed)
    fun apply(a: Assessment) { weights = Component.entries.map { (a.weights[it] ?: 0).toString() } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.configure)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (base.elective) OutlinedTextField(
                    name, { if (it.length <= 80) name = it },
                    label = { Text(stringResource(R.string.subject_name)) },
                )
                Text(stringResource(R.string.teaching_unit))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TeachingUnit.entries.forEach { u ->
                        FilterChip(unit == u, { unit = if (unit == u) null else u }, { Text(u.name) })
                    }
                }
                Text(stringResource(R.string.evaluation))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "TD+TP+Ex" to Assessment.TD_TP_EXAM, "TD+Ex" to Assessment.TD_EXAM,
                        "TP+Ex" to Assessment.TP_EXAM,
                        "Ex 100%" to Assessment.EXAM_ONLY,
                    ).forEach { (label, a) ->
                        FilterChip(valid && Assessment(parsed.filterValues { it != 0 }) == a, { apply(a) }, { Text(label) })
                    }
                }
                Component.entries.forEachIndexed { i, c ->
                    if (c != Component.CC) OutlinedTextField(
                        weights[i],
                        { v -> if (v.length <= 3 && v.all(Char::isDigit)) weights = weights.toMutableList().also { it[i] = v } },
                        label = { Text("${componentLabel(c)} %") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                Text(
                    stringResource(R.string.weight_total, parsed.values.sum()),
                    color = if (valid) LocalResultColors.current.pass else LocalResultColors.current.fail,
                )
                Text(stringResource(R.string.marks_kept), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { name = base.name; unit = base.unit; apply(base.assessment) }) {
                    Text(stringResource(R.string.restore_defaults))
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                val a = Assessment(parsed.filterValues { it != 0 })
                onSave(
                    SubjectOverride(
                        name.trim().takeIf { base.elective && it.isNotEmpty() && it != base.name },
                        unit.takeIf { it != base.unit },
                        a.takeIf { it != base.assessment },
                    )
                )
                onDismiss()
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
internal fun ExamDialog(subject: Subject, grades: Grades, threshold: Double, onDismiss: () -> Unit) {
    var desired by rememberSaveable { mutableStateOf<Double?>(threshold) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.required_exam)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(subject.name)
                MarkField(stringResource(R.string.desired_grade), desired, { desired = it })
                val d = desired
                if (d != null) Text(
                    requiredText(GradeEngine.requiredExam(subject, grades, d)), fontWeight = FontWeight.Bold,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

@Composable
internal fun TargetDialog(semester: Semester, grades: Map<String, Grades>, threshold: Double, onDismiss: () -> Unit) {
    var desired by rememberSaveable { mutableStateOf<Double?>(threshold) }
    val remaining = GradeEngine.semester(semester, grades).subjects.filterNot { it.complete }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.target_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MarkField(stringResource(R.string.target_average), desired, { desired = it })
                val d = desired
                if (remaining.isEmpty()) Text(stringResource(R.string.nothing_remaining))
                else if (d != null) {
                    Text(requiredText(GradeEngine.requiredForTarget(semester, grades, d)), fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.target_explanation), style = MaterialTheme.typography.bodySmall)
                    remaining.forEach { r ->
                        val names = r.missing.map { componentLabel(it) }.joinToString(", ")
                        Text("• ${r.subject.name} : $names", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

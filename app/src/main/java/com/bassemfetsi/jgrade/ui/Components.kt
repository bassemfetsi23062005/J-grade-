package com.bassemfetsi.jgrade.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*
import java.math.BigDecimal

@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, maxLines = 2, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
            }
        },
        actions = actions,
        windowInsets = WindowInsets(0),
    )
}

@Composable
fun SectionTitle(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

@Composable
fun markColor(value: Double?, threshold: Double): Color {
    val c = LocalResultColors.current
    return when {
        value == null -> c.missing
        GradeEngine.passes(value, threshold) -> c.pass
        else -> c.fail
    }
}

@Composable
fun statusLabel(status: Status) = stringResource(
    when (status) {
        Status.EMPTY -> R.string.status_empty
        Status.PROVISIONAL -> R.string.status_provisional
        Status.FINAL -> R.string.status_final
    }
)

/** An average with its status, so a provisional value is never mistaken for a result. */
@Composable
fun AverageRow(title: String, average: Average, threshold: Double, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(
                statusLabel(average.status) + " · " +
                    stringResource(R.string.completed_of, average.completed, average.total),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val achieved = average.status == Status.FINAL && GradeEngine.passes(average.value!!, threshold)
        if (achieved) Icon(Icons.Filled.Star, null, Modifier.padding(end = 6.dp).size(18.dp), tint = Gold)
        Text(
            GradeEngine.format(average.value),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = if (average.status == Status.FINAL) FontWeight.Bold else FontWeight.Normal,
            color = markColor(average.value, threshold),
        )
    }
}

fun plainMark(v: Double?): String =
    if (v == null) "" else BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()

/** Decimal field limited to 0..20, accepting comma or dot. Reports every change at once. */
@Composable
fun MarkField(
    label: String, value: Double?, onValue: (Double?) -> Unit,
    modifier: Modifier = Modifier, compact: Boolean = false,
) {
    var text by rememberSaveable { mutableStateOf(plainMark(value)) }
    var focused by remember { mutableStateOf(false) }
    var invalid by remember { mutableStateOf(false) }
    // Follow external changes (reset, restore) without fighting the user's typing.
    LaunchedEffect(value, focused) {
        if (!focused) {
            invalid = false
            if (GradeEngine.parse(text) != value) text = plainMark(value)
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = {
            invalid = !GradeEngine.isAcceptableInput(it)
            if (!invalid) {
                text = it
                onValue(GradeEngine.parse(it))
            }
        },
        // In a table cell the column header names the field; screen readers still get the label.
        modifier = modifier.onFocusChanged { focused = it.isFocused }.semantics { contentDescription = label },
        label = if (compact) null else ({ Text(label, maxLines = 1) }),
        isError = invalid,
        supportingText = if (invalid && !compact) ({ Text(stringResource(R.string.range_hint)) }) else null,
        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
    )
}

@Composable
fun componentLabel(c: Component) = stringResource(
    when (c) {
        Component.TD -> R.string.td
        Component.TP -> R.string.tp
        Component.CC -> R.string.cc
        Component.EXAM -> R.string.exam
    }
)

@Composable
fun ConfirmDialog(title: String, text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) { Text(stringResource(R.string.confirm)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun requiredText(r: Required): String = when (r) {
    Required.AlreadyReached -> stringResource(R.string.required_reached)
    is Required.Mark -> stringResource(R.string.required_mark, ceilMark(r.value))
    is Required.Impossible -> stringResource(R.string.required_impossible, ceilMark(r.value))
    Required.Unavailable -> stringResource(R.string.required_unavailable)
}

/** Required marks are rounded up so that obtaining the shown value always suffices. */
fun ceilMark(v: Double): String =
    BigDecimal.valueOf(v).setScale(9, java.math.RoundingMode.HALF_UP)
        .setScale(2, java.math.RoundingMode.CEILING).toPlainString()

package com.bassemfetsi.jgrade.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*

private fun specDescription(id: String) = when (id) {
    "si" -> R.string.desc_si
    "ia" -> R.string.desc_ia
    "sd" -> R.string.desc_sd
    else -> R.string.desc_rsd
}

/** Step 1: choose the specialization. */
@Composable
fun HomeScreen(state: AppState, openSpec: (String) -> Unit, openSettings: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("J-GRADE") {
            IconButton(onClick = openSettings) {
                Icon(Icons.Filled.Settings, stringResource(R.string.nav_settings))
            }
        }
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painterResource(R.drawable.ic_logo_foreground), null,
                    Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Navy),
                )
                Spacer(Modifier.width(12.dp))
                SectionTitle(stringResource(R.string.choose_specialization))
            }
            state.specializations.forEach { spec ->
                AppCard(Modifier.clickable { openSpec(spec.id) }) {
                    Text(spec.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(specDescription(spec.id)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                stringResource(R.string.developed_by),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Step 2: choose Master 1 or Master 2. */
@Composable
fun SpecializationScreen(
    state: AppState, spec: Specialization, openYear: (Int) -> Unit, onBack: () -> Unit,
) {
    val threshold = state.settings.passingGrade
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(spec.name, onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle(stringResource(R.string.choose_year))
            spec.years.forEach { year ->
                AppCard(Modifier.clickable { openYear(year) }) {
                    AverageRow(
                        "Master $year", GradeEngine.year(spec, year, state.grades), threshold,
                        Modifier.padding(vertical = 12.dp),
                    )
                }
            }
            val overall = GradeEngine.overall(spec, state.grades)
            if (overall.value != null) AppCard {
                AverageRow(stringResource(R.string.overall_average), overall, threshold)
            }
        }
    }
}

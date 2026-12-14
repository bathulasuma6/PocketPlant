package uk.ac.tees.mad.s3633826.pocketplant.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import uk.ac.tees.mad.s3633826.pocketplant.R
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    plant: Plant?,
    onBack: () -> Unit,
    onMeasureLight: (Plant) -> Unit,
    onRename: (Plant, String) -> Unit,
) {
    var renaming by rememberSaveable { mutableStateOf(false) }
    val landscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plant?.nickname.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.detail_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { renaming = true }, enabled = plant != null) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.detail_rename_cd),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (plant == null) return@Scaffold

        if (landscape) {
            // Sideways: photo on the left, info on the right.
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                PlantPhoto(
                    url = plant.imageUrl,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    PlantInfo(plant = plant, onMeasureLight = onMeasureLight)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            ) {
                PlantPhoto(
                    url = plant.imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
                PlantInfo(plant = plant, onMeasureLight = onMeasureLight)
            }
        }
    }

    if (renaming && plant != null) {
        RenameDialog(
            currentName = plant.nickname,
            onDismiss = { renaming = false },
            onSave = { newName ->
                onRename(plant, newName)
                renaming = false
            },
        )
    }
}

@Composable
private fun PlantInfo(plant: Plant, onMeasureLight: (Plant) -> Unit) {
    Text(
        text = plant.commonName,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
    )
    if (plant.scientificName.isNotBlank()) {
        Text(text = plant.scientificName, fontStyle = FontStyle.Italic)
    }
    Spacer(modifier = Modifier.height(16.dp))
    if (plant.perenualId == 0) {
        Text(stringResource(R.string.detail_no_info))
    } else {
        CareLine(label = stringResource(R.string.detail_watering), value = plant.watering)
        CareLine(label = stringResource(R.string.detail_sunlight), value = plant.sunlight)
        CareLine(label = stringResource(R.string.detail_care_level), value = plant.careLevel)
    }
    CareLine(label = stringResource(R.string.detail_light), value = lightSummary(plant))
    Spacer(modifier = Modifier.height(8.dp))
    Button(onClick = { onMeasureLight(plant) }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.detail_measure_light))
    }
}

@Composable
private fun RenameDialog(currentName: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_title)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.add_plant_nickname_label)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.rename_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.rename_cancel))
            }
        },
    )
}

@Composable
private fun lightSummary(plant: Plant): String {
    if (plant.lightLux < 0) return stringResource(R.string.detail_light_none)
    val reading = stringResource(R.string.light_lux, plant.lightLux)
    val level = lightLevelText(plant.lightLux)
    val advice = lightAdviceText(plant.sunlight, plant.lightLux)
    return listOfNotNull("$reading, $level", advice).joinToString("\n")
}

@Composable
private fun CareLine(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Text(
            text = value.ifBlank { stringResource(R.string.detail_unknown) },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

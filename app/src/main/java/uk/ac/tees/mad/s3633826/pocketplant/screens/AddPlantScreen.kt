package uk.ac.tees.mad.s3633826.pocketplant.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import uk.ac.tees.mad.s3633826.pocketplant.R
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant
import uk.ac.tees.mad.s3633826.pocketplant.viewmodel.SearchUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(
    search: SearchUiState,
    onSearch: (String) -> Unit,
    onPick: (Plant) -> Unit,
    onClearPick: () -> Unit,
    onBack: () -> Unit,
    onSave: (Plant) -> Unit,
) {
    var commonName by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    fun runSearch() {
        focusManager.clearFocus()
        onSearch(commonName)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_plant_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.add_plant_back_cd),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
        ) {
            OutlinedTextField(
                value = commonName,
                onValueChange = {
                    commonName = it
                    if (search.picked != null) onClearPick()
                },
                label = { Text(stringResource(R.string.add_plant_common_name_label)) },
                placeholder = { Text(stringResource(R.string.add_plant_common_name_placeholder)) },
                trailingIcon = {
                    IconButton(onClick = { runSearch() }, enabled = commonName.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.add_plant_search_cd),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text(stringResource(R.string.add_plant_nickname_label)) },
                placeholder = { Text(stringResource(R.string.add_plant_nickname_placeholder)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val plant = search.picked ?: Plant(commonName = "", nickname = "")
                    onSave(plant.copy(commonName = commonName, nickname = nickname))
                },
                enabled = commonName.isNotBlank() && nickname.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.add_plant_save))
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (search.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (search.message != null) {
                Text(stringResource(search.message))
            }
            if (search.picked != null) {
                Text(
                    text = stringResource(R.string.search_picked),
                    style = MaterialTheme.typography.labelLarge,
                )
                SearchResultRow(plant = search.picked, onClick = {})
            }
            if (!search.loading && search.message == null && search.picked == null &&
                search.results.isEmpty()
            ) {
                Text(stringResource(R.string.add_plant_hint))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(search.results, key = { it.perenualId }) { result ->
                    SearchResultRow(
                        plant = result,
                        onClick = {
                            commonName = result.commonName
                            onPick(result)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(plant: Plant, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlantPhoto(url = plant.imageUrl, modifier = Modifier.size(56.dp))
            Column {
                Text(text = plant.commonName, style = MaterialTheme.typography.titleMedium)
                if (plant.scientificName.isNotBlank()) {
                    Text(text = plant.scientificName, fontStyle = FontStyle.Italic)
                }
                if (plant.watering.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.detail_watering) + ": " + plant.watering,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

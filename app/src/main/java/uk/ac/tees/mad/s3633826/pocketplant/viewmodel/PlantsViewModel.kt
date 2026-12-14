package uk.ac.tees.mad.s3633826.pocketplant.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant
import uk.ac.tees.mad.s3633826.pocketplant.data.PlantsRepository
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PocketPlantDatabase

class PlantsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        PlantsRepository(PocketPlantDatabase.getDatabase(application).plantDao())

    val plants: StateFlow<List<Plant>> = repository.plants.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun addPlant(plant: Plant) {
        viewModelScope.launch { repository.add(plant) }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch { repository.delete(plant) }
    }

    fun restorePlant(plant: Plant) {
        viewModelScope.launch { repository.restore(plant) }
    }

    fun renamePlant(plant: Plant, nickname: String) {
        viewModelScope.launch { repository.rename(plant, nickname) }
    }

    fun saveLight(plant: Plant, lux: Int) {
        viewModelScope.launch { repository.saveLight(plant, lux) }
    }
}

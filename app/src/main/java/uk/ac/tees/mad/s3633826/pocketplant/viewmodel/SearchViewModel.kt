package uk.ac.tees.mad.s3633826.pocketplant.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import uk.ac.tees.mad.s3633826.pocketplant.R
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant
import uk.ac.tees.mad.s3633826.pocketplant.data.PlantsRepository
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PocketPlantDatabase

data class SearchUiState(
    val loading: Boolean = false,
    val results: List<Plant> = emptyList(),
    @StringRes val message: Int? = null,
    val picked: Plant? = null,
)

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        PlantsRepository(PocketPlantDatabase.getDatabase(application).plantDao())

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    fun search(query: String) {
        if (query.isBlank()) return
        _state.value = SearchUiState(loading = true)
        viewModelScope.launch {
            _state.value = try {
                val results = repository.search(query)
                if (results.isEmpty()) {
                    SearchUiState(message = R.string.search_no_results)
                } else {
                    SearchUiState(results = results)
                }
            } catch (e: IOException) {
                SearchUiState(message = R.string.search_no_internet)
            } catch (e: HttpException) {
                val limitReached = e.code() == 429
                SearchUiState(
                    message = if (limitReached) R.string.search_limit else R.string.search_failed,
                )
            } catch (e: JsonParseException) {
                SearchUiState(message = R.string.search_failed)
            }
        }
    }

    // The care info comes from a second call. If it fails the plant is kept without it.
    fun pick(plant: Plant) {
        _state.value = SearchUiState(loading = true, picked = plant)
        viewModelScope.launch {
            val withCare = try {
                repository.withCareInfo(plant)
            } catch (e: IOException) {
                plant
            } catch (e: HttpException) {
                plant
            } catch (e: JsonParseException) {
                plant
            }
            _state.value = SearchUiState(picked = withCare)
        }
    }

    fun clear() {
        _state.value = SearchUiState()
    }
}

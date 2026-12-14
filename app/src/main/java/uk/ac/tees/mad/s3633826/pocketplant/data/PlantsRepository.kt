package uk.ac.tees.mad.s3633826.pocketplant.data

import kotlinx.coroutines.flow.Flow
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PlantDao
import uk.ac.tees.mad.s3633826.pocketplant.data.remote.PerenualApi
import uk.ac.tees.mad.s3633826.pocketplant.data.remote.toPlant

class PlantsRepository(
    private val dao: PlantDao,
    private val api: PerenualApi = PerenualApi.instance,
) {

    val plants: Flow<List<Plant>> = dao.getAll()

    suspend fun add(plant: Plant) {
        val name = plant.commonName.trim()
        val nick = plant.nickname.trim()
        if (name.isEmpty() || nick.isEmpty()) return
        dao.insert(plant.copy(commonName = name, nickname = nick))
    }

    suspend fun delete(plant: Plant) {
        dao.delete(plant)
    }

    suspend fun restore(plant: Plant) {
        dao.insert(plant)
    }

    suspend fun rename(plant: Plant, nickname: String) {
        val nick = nickname.trim()
        if (nick.isEmpty()) return
        dao.update(plant.copy(nickname = nick))
    }

    suspend fun saveLight(plant: Plant, lux: Int) {
        dao.update(plant.copy(lightLux = lux))
    }

    suspend fun search(query: String): List<Plant> {
        return api.search(query.trim()).data
            .map { it.toPlant() }
            .filter { it.commonName.isNotBlank() }
    }

    suspend fun withCareInfo(plant: Plant): Plant {
        val details = api.details(plant.perenualId)
        return plant.copy(
            watering = details.watering.orEmpty(),
            sunlight = details.sunlight.orEmpty().joinToString(", "),
            careLevel = details.careLevel.orEmpty(),
        )
    }
}

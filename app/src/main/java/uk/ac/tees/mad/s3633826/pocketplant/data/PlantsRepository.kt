package uk.ac.tees.mad.s3633826.pocketplant.data

import kotlinx.coroutines.flow.Flow
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PlantDao

class PlantsRepository(private val dao: PlantDao) {

    val plants: Flow<List<Plant>> = dao.getAll()

    suspend fun add(commonName: String, nickname: String) {
        val name = commonName.trim()
        val nick = nickname.trim()
        if (name.isEmpty() || nick.isEmpty()) return
        dao.insert(Plant(commonName = name, nickname = nick))
    }

    suspend fun delete(plant: Plant) {
        dao.delete(plant)
    }

    suspend fun restore(plant: Plant) {
        dao.insert(plant)
    }
}

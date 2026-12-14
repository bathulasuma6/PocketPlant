package uk.ac.tees.mad.s3633826.pocketplant

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant
import uk.ac.tees.mad.s3633826.pocketplant.data.PlantsRepository
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PlantDao
import uk.ac.tees.mad.s3633826.pocketplant.data.remote.ImageDto
import uk.ac.tees.mad.s3633826.pocketplant.data.remote.PerenualApi
import uk.ac.tees.mad.s3633826.pocketplant.data.remote.SearchResponse
import uk.ac.tees.mad.s3633826.pocketplant.data.remote.SpeciesDto

// These tests use a fake database and a fake API, so they need no phone and no internet.
class PlantsRepositoryTest {

    private val dao = FakeDao()
    private val repository = PlantsRepository(dao, FakeApi())

    @Test
    fun addTrimsTheNames() = runBlocking {
        repository.add(Plant(commonName = "  Fern ", nickname = " Ferny  "))
        assertEquals("Fern", dao.saved.single().commonName)
        assertEquals("Ferny", dao.saved.single().nickname)
    }

    @Test
    fun addSkipsBlankNames() = runBlocking {
        repository.add(Plant(commonName = "Fern", nickname = "   "))
        repository.add(Plant(commonName = "", nickname = "Ferny"))
        assertTrue(dao.saved.isEmpty())
    }

    @Test
    fun saveLightKeepsTheReading() = runBlocking {
        val plant = Plant(id = 1, commonName = "Fern", nickname = "Ferny")
        dao.insert(plant)
        repository.saveLight(plant, 800)
        assertEquals(800, dao.saved.single().lightLux)
    }

    @Test
    fun renameChangesTheNickname() = runBlocking {
        val plant = Plant(id = 1, commonName = "Fern", nickname = "Ferny")
        dao.insert(plant)
        repository.rename(plant, " Fernando ")
        assertEquals("Fernando", dao.saved.single().nickname)
    }

    @Test
    fun renameIgnoresABlankNickname() = runBlocking {
        val plant = Plant(id = 1, commonName = "Fern", nickname = "Ferny")
        dao.insert(plant)
        repository.rename(plant, "  ")
        assertEquals("Ferny", dao.saved.single().nickname)
    }

    @Test
    fun searchDropsResultsWithNoNameAndPlaceholderPhotos() = runBlocking {
        val results = repository.search("aloe")
        assertEquals(listOf("torch plant", "Cape aloe"), results.map { it.commonName })
        assertEquals("https://example.com/torch.jpg", results[0].imageUrl)
        assertEquals("", results[1].imageUrl)
    }

    @Test
    fun withCareInfoAddsWateringSunlightAndCareLevel() = runBlocking {
        val plant = repository.withCareInfo(Plant(commonName = "torch plant", nickname = "", perenualId = 1))
        assertEquals("Average", plant.watering)
        assertEquals("full sun, part shade", plant.sunlight)
        assertEquals("Medium", plant.careLevel)
    }
}

private class FakeDao : PlantDao {
    val saved = mutableListOf<Plant>()

    override fun getAll(): Flow<List<Plant>> = flowOf(saved)

    override suspend fun insert(plant: Plant) {
        saved.removeAll { it.id == plant.id && plant.id != 0L }
        saved.add(plant)
    }

    override suspend fun update(plant: Plant) {
        saved.replaceAll { if (it.id == plant.id) plant else it }
    }

    override suspend fun delete(plant: Plant) {
        saved.removeAll { it.id == plant.id }
    }
}

private class FakeApi : PerenualApi {

    override suspend fun search(query: String, key: String) = SearchResponse(
        listOf(
            species(1, "torch plant", "https://example.com/torch.jpg"),
            species(2, null, "https://example.com/unnamed.jpg"),
            species(3, "Cape aloe", "https://example.com/upgrade_access.jpg"),
        ),
    )

    override suspend fun details(id: Int, key: String) = SpeciesDto(
        id = id,
        commonName = "torch plant",
        scientificName = listOf("Aloe aristata"),
        watering = "Average",
        sunlight = listOf("full sun", "part shade"),
        careLevel = "Medium",
        image = null,
    )

    private fun species(id: Int, name: String?, photo: String) = SpeciesDto(
        id = id,
        commonName = name,
        scientificName = null,
        watering = null,
        sunlight = null,
        careLevel = null,
        image = ImageDto(photo),
    )
}

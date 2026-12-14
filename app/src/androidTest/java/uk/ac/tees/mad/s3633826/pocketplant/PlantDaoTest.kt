package uk.ac.tees.mad.s3633826.pocketplant

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PlantDao
import uk.ac.tees.mad.s3633826.pocketplant.data.local.PocketPlantDatabase

// Runs on a phone or emulator with a real Room database that only lives in memory.
@RunWith(AndroidJUnit4::class)
class PlantDaoTest {

    private lateinit var database: PocketPlantDatabase
    private lateinit var dao: PlantDao

    @Before
    fun openDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            PocketPlantDatabase::class.java,
        ).build()
        dao = database.plantDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun newestPlantComesFirst() = runBlocking {
        dao.insert(Plant(commonName = "Fern", nickname = "Old", addedAt = 1))
        dao.insert(Plant(commonName = "Aloe", nickname = "New", addedAt = 2))
        assertEquals(listOf("New", "Old"), dao.getAll().first().map { it.nickname })
    }

    @Test
    fun newPlantHasNoLightReading() = runBlocking {
        dao.insert(Plant(commonName = "Fern", nickname = "Ferny"))
        assertEquals(-1, dao.getAll().first().single().lightLux)
    }

    @Test
    fun updateSavesTheLightReading() = runBlocking {
        dao.insert(Plant(commonName = "Fern", nickname = "Ferny"))
        val saved = dao.getAll().first().single()
        dao.update(saved.copy(lightLux = 800))
        assertEquals(800, dao.getAll().first().single().lightLux)
    }

    @Test
    fun deletedPlantCanBePutBackWithTheSameId() = runBlocking {
        dao.insert(Plant(commonName = "Fern", nickname = "Ferny"))
        val saved = dao.getAll().first().single()
        dao.delete(saved)
        assertTrue(dao.getAll().first().isEmpty())
        dao.insert(saved)
        assertEquals(saved, dao.getAll().first().single())
    }
}

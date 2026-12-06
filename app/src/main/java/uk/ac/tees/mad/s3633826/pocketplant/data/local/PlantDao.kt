package uk.ac.tees.mad.s3633826.pocketplant.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant

@Dao
interface PlantDao {

    @Query("SELECT * FROM plants ORDER BY added_at DESC")
    fun getAll(): Flow<List<Plant>>

    // REPLACE so Undo can put a deleted plant back with its old id
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plant: Plant)

    @Update
    suspend fun update(plant: Plant)

    @Delete
    suspend fun delete(plant: Plant)
}

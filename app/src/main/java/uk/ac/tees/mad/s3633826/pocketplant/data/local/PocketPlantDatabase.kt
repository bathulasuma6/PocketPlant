package uk.ac.tees.mad.s3633826.pocketplant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant

@Database(entities = [Plant::class], version = 1, exportSchema = false)
abstract class PocketPlantDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao

    companion object {
        @Volatile
        private var instance: PocketPlantDatabase? = null

        fun getDatabase(context: Context): PocketPlantDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PocketPlantDatabase::class.java,
                    "pocketplant.db",
                ).build().also { instance = it }
            }
        }
    }
}

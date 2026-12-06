package uk.ac.tees.mad.s3633826.pocketplant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant

@Database(entities = [Plant::class], version = 3, exportSchema = false)
abstract class PocketPlantDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao

    companion object {
        // Sprint 3 added the care info columns. Plants saved before keep their data.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE plants ADD COLUMN perenual_id INTEGER NOT NULL DEFAULT 0")
                val textColumns =
                    listOf("scientific_name", "watering", "sunlight", "care_level", "image_url")
                for (column in textColumns) {
                    db.execSQL("ALTER TABLE plants ADD COLUMN $column TEXT NOT NULL DEFAULT ''")
                }
            }
        }

        // Sprint 4 added the light reading column.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE plants ADD COLUMN light_lux INTEGER NOT NULL DEFAULT -1")
            }
        }

        @Volatile
        private var instance: PocketPlantDatabase? = null

        fun getDatabase(context: Context): PocketPlantDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PocketPlantDatabase::class.java,
                    "pocketplant.db",
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
        }
    }
}

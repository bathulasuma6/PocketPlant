package uk.ac.tees.mad.s3633826.pocketplant.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "common_name") val commonName: String,
    val nickname: String,
    @ColumnInfo(name = "added_at") val addedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "perenual_id", defaultValue = "0") val perenualId: Int = 0,
    @ColumnInfo(name = "scientific_name", defaultValue = "") val scientificName: String = "",
    @ColumnInfo(defaultValue = "") val watering: String = "",
    @ColumnInfo(defaultValue = "") val sunlight: String = "",
    @ColumnInfo(name = "care_level", defaultValue = "") val careLevel: String = "",
    @ColumnInfo(name = "image_url", defaultValue = "") val imageUrl: String = "",
    // last light sensor reading in lux, -1 means not measured yet
    @ColumnInfo(name = "light_lux", defaultValue = "-1") val lightLux: Int = -1,
)

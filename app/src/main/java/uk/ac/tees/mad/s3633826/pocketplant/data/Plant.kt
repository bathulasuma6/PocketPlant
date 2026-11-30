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
)

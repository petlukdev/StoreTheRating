package cz.petlukdev.storetherating.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val type: MediaType,
    val rating: Float,
    val genres: List<String>,
    val description: String? = null,
    val review: String,
    val imagePath: String? = null
)

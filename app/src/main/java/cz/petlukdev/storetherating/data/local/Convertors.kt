package cz.petlukdev.storetherating.data.local

import androidx.room.TypeConverter
import cz.petlukdev.storetherating.data.model.MediaType

class Convertors {
    @TypeConverter
    fun fromGenreList(genres: List<String>): String {
        return genres.joinToString(separator = ",")
    }

    @TypeConverter
    fun toGenreList(genresString: String): List<String> {
        if (genresString.isBlank()) return emptyList()
        return genresString.split(",")
    }

    @TypeConverter
    fun fromMediaType(type: MediaType): String {
        return type.name
    }

    @TypeConverter
    fun toMediaType(typeName: String): MediaType {
        return MediaType.valueOf(typeName)
    }
}
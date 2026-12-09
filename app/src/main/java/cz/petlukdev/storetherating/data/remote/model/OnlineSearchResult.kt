package cz.petlukdev.storetherating.data.remote.model

import cz.petlukdev.storetherating.data.model.MediaType

data class OnlineSearchResult(
    val externalId: String,
    val title: String,
    val year: String?,
    val type: MediaType,
    val description: String,
    val genres: List<String>,
    val thumbnailUrl: String?,
    val posterUrl: String?,
    val subtitle: String? = null
)

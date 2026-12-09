package cz.petlukdev.storetherating.ui.add_edit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petlukdev.storetherating.data.local.deleteImageFromInternalStorage
import cz.petlukdev.storetherating.data.local.downloadImageToInternalStorage
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.model.PredefinedGenres
import cz.petlukdev.storetherating.data.repository.MediaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AddEditUiState(
    val id: Int? = null,
    val title: String = "",
    val type: MediaType = MediaType.MOVIE,
    val rating: Float = 0f,
    val description: String = "",
    val review: String = "",
    val genres: List<String> = emptyList(),
    val genreInput: String = "",
    val imagePath: String? = null
)

class AddEditViewModel(
    private val repository: MediaRepository,
    private val mediaId: Int? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var originalImagePath: String? = null

    init {
        if (mediaId != null) {
            viewModelScope.launch {
                repository.getMediaStream(mediaId).collect { item ->
                    if (item != null) {
                        _uiState.value = AddEditUiState(
                            id = item.id,
                            title = item.title,
                            type = item.type,
                            rating = item.rating,
                            description = item.description ?: "",
                            review = item.review,
                            genres = item.genres,
                            imagePath = item.imagePath
                        )
                        originalImagePath = item.imagePath
                    }
                }
            }
        }
    }

    fun updateTitle(newTitle: String) = _uiState.update { it.copy(title = newTitle) }

    fun updateType(newType: MediaType) = _uiState.update { it.copy(type = newType) }

    fun updateRating(newRating: Float) = _uiState.update { it.copy(rating = newRating) }

    fun updateDescription(newDescription: String) = _uiState.update { it.copy(description = newDescription) }

    fun updateReview(newReview: String) = _uiState.update { it.copy(review = newReview) }

    fun updateGenreInput(input: String) = _uiState.update { it.copy(genreInput = input) }

    fun updateImagePath(path: String?) = _uiState.update { it.copy(imagePath = path) }

    fun toggleGenre(genre: String) {
        _uiState.update { state ->
            val updatedGenres = if (state.genres.contains(genre)) {
                state.genres - genre
            } else {
                state.genres + genre
            }
            state.copy(genres = updatedGenres)
        }
    }

    fun addGenre() {
        val currentInput = _uiState.value.genreInput.trim()
        if (currentInput.isEmpty()) return

        val matchedPredefined = PredefinedGenres.entries.find { it.displayName.equals(currentInput, ignoreCase = true) }?.displayName
        val genreToAdd = matchedPredefined ?: currentInput

        val alreadySelected = _uiState.value.genres.any { it.equals(genreToAdd, ignoreCase = true) }
        if (!alreadySelected) {
            _uiState.update {
                it.copy(
                    genres = it.genres + genreToAdd,
                    genreInput = ""
                )
            }
        } else {
            _uiState.update { it.copy(genreInput = "") }
        }
    }

    fun saveMedia(onNavigateBack: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.title.isBlank()) return

        val mediaItem = MediaItem(
            id = currentState.id ?: 0, // autoGenerate
            title = currentState.title.trim(),
            type = currentState.type,
            rating = currentState.rating,
            description = currentState.description.trim().ifBlank { null },
            review = currentState.review.trim(),
            genres = currentState.genres,
            imagePath = currentState.imagePath
        )

        viewModelScope.launch {
            repository.insertMedia(mediaItem)

            if (originalImagePath != null && originalImagePath != currentState.imagePath) {
                withContext(Dispatchers.IO) {
                    deleteImageFromInternalStorage(originalImagePath)
                }
            }
            onNavigateBack()
        }
    }

    fun prefillFromOnline(
        context: Context,
        title: String,
        type: MediaType,
        description: String,
        genres: List<String>,
        posterUrl: String?,
        fallbackThumbnailUrl: String? = null
    ) {
        _uiState.update {
            it.copy(
                title = title,
                type = type,
                description = description,
                genres = genres
            )
        }

        val primaryUrl = posterUrl ?: fallbackThumbnailUrl
        if (!primaryUrl.isNullOrBlank()) {
            viewModelScope.launch {
                val localPath = downloadImageToInternalStorage(context, primaryUrl)
                    ?: fallbackThumbnailUrl?.takeIf { it != primaryUrl }?.let {
                        downloadImageToInternalStorage(context, it)
                    }

                if (localPath != null) {
                    _uiState.update { it.copy(imagePath = localPath) }
                }
            }
        }
    }
}
package cz.petlukdev.storetherating.ui.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petlukdev.storetherating.data.local.deleteImageFromInternalStorage
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.model.MediaType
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
    val review: String = "",
    val genres: List<String> = emptyList(),
    val genreInput: String = "",
    val imagePath: String? = null
)

class AddEditViewModel(
    private val repository: MediaRepository,
    savedStateHandle: SavedStateHandle // Slouží k získání ID z navigace při úpravě existujícího záznamu
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var originalImagePath: String? = null

    init {
        val mediaId: Int? = savedStateHandle.get<String>("mediaId")?.toIntOrNull()
        if (mediaId != null) {
            viewModelScope.launch {
                repository.getMediaStream(mediaId).collect { item ->
                    if (item != null) {
                        _uiState.value = AddEditUiState(
                            id = item.id,
                            title = item.title,
                            type = item.type,
                            rating = item.rating,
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

    fun updateReview(newReview: String) = _uiState.update { it.copy(review = newReview) }

    fun updateGenreInput(input: String) = _uiState.update { it.copy(genreInput = input) }

    fun updateImagePath(path: String?) = _uiState.update { it.copy(imagePath = path) }

    fun addGenre() {
        val currentInput = _uiState.value.genreInput.trim()
        if (currentInput.isNotEmpty() && !_uiState.value.genres.contains(currentInput)) {
            _uiState.update {
                it.copy(
                    genres = it.genres + currentInput,
                    genreInput = ""
                )
            }
        }
    }

    fun removeGenre(genre: String) {
        _uiState.update { it.copy(genres = it.genres - genre) }
    }

    fun saveMedia(onNavigateBack: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.title.isBlank()) return

        val mediaItem = MediaItem(
            id = currentState.id ?: 0, // autoGenerate
            title = currentState.title.trim(),
            type = currentState.type,
            rating = currentState.rating,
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
}
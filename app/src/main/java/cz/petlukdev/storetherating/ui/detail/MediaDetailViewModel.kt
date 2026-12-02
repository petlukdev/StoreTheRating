package cz.petlukdev.storetherating.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MediaDetailViewModel(
    private val repository: MediaRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val mediaId: Int? = savedStateHandle.get<String>("mediaId")?.toIntOrNull()

    val mediaItem: StateFlow<MediaItem?> = if (mediaId != null) {
        repository.getMediaStream(mediaId)
    } else {
        flowOf(null)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun deleteMedia(onDeleted: () -> Unit) {
        val currentItem = mediaItem.value ?: return
        viewModelScope.launch {
            repository.deleteMedia(currentItem)
            onDeleted()
        }
    }
}
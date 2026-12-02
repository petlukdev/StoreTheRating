package cz.petlukdev.storetherating.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.repository.MediaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MediaDetailViewModel(
    private val repository: MediaRepository,
    private val mediaId: Int
) : ViewModel() {
    val mediaItem: StateFlow<MediaItem?> = repository.getMediaStream(mediaId)
        .stateIn(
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
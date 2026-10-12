package cz.petlukdev.storetherating.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petlukdev.storetherating.data.model.MediaItem
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MediaListUiState(
    val items: List<MediaItem> = emptyList(),
    val allItems: List<MediaItem> = emptyList()
)

class MediaListViewModel(
    private val repository: MediaRepository
) : ViewModel() {
    private val _selectedFilter = MutableStateFlow<MediaType?>(null)
    val selectedFilter: StateFlow<MediaType?> = _selectedFilter

    val uiState: StateFlow<MediaListUiState> = combine(
        repository.getAllMediaStream(),
        _selectedFilter
    ) { items, filter ->
        val filteredItems = if (filter == null) {
            items
        } else {
            items.filter { it.type == filter }
        }
        MediaListUiState(items = filteredItems, allItems = items)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MediaListUiState()
    )

    fun setFilter(mediaType: MediaType?) {
        _selectedFilter.value = mediaType
    }
}
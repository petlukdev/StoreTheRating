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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val uiState: StateFlow<MediaListUiState> = combine(
        repository.getAllMediaStream(),
        _selectedFilter,
        _searchQuery
    ) { items, filter, query ->
        val filteredItems = items.filter { item ->
            val matchesType = filter == null || item.type == filter
            val matchesQuery = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.genres.any { it.contains(query, ignoreCase = true) } ||
                    (item.description?.contains(query, ignoreCase = true) == true)

            matchesType && matchesQuery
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

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
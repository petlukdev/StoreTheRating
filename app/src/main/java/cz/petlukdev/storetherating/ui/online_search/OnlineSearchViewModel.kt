package cz.petlukdev.storetherating.ui.online_search

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cz.petlukdev.storetherating.data.local.ApiKeysPreferences
import cz.petlukdev.storetherating.data.local.UserApiKeys
import cz.petlukdev.storetherating.data.local.downloadImageToInternalStorage
import cz.petlukdev.storetherating.data.model.MediaType
import cz.petlukdev.storetherating.data.remote.model.OnlineSearchResult
import cz.petlukdev.storetherating.data.repository.OnlineSearchRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OnlineSearchUiState(
    val query: String = "",
    val selectedType: MediaType = MediaType.MOVIE,
    val results: List<OnlineSearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val isDownloadingPoster: Boolean = false,
    val errorMessage: String? = null
)

class OnlineSearchViewModel(
    private val repository: OnlineSearchRepository,
    apiKeysPreferences: ApiKeysPreferences
) : ViewModel() {

    val userApiKeys: StateFlow<UserApiKeys> = apiKeysPreferences.apiKeysFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserApiKeys())

    private val _uiState = MutableStateFlow(OnlineSearchUiState())
    val uiState: StateFlow<OnlineSearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val keys = userApiKeys.first()
            val defaultType = when {
                keys.hasTmdbKey -> MediaType.MOVIE
                keys.hasIgdbKeys -> MediaType.GAME
                else -> MediaType.BOOK
            }
            _uiState.update { it.copy(selectedType = defaultType) }
        }
    }

    fun updateQuery(newQuery: String) {
        _uiState.update { it.copy(query = newQuery, errorMessage = null) }
    }

    fun selectType(type: MediaType) {
        _uiState.update { it.copy(selectedType = type, results = emptyList(), errorMessage = null) }
        if (_uiState.value.query.isNotBlank()) {
            performSearch()
        }
    }

    fun performSearch() {
        val currentQuery = _uiState.value.query.trim()
        if (currentQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val items = repository.search(currentQuery, _uiState.value.selectedType)
                _uiState.update {
                    it.copy(
                        results = items,
                        isLoading = false,
                        errorMessage = if (items.isEmpty()) "No results found." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Search failed. Check your internet connection or API keys."
                    )
                }
            }
        }
    }

    fun selectResult(
        context: Context,
        result: OnlineSearchResult,
        onReadyToPrefill: (OnlineSearchResult, String?) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloadingPoster = true) }
            val localPath = result.posterUrl?.let { url ->
                downloadImageToInternalStorage(context, url)
            }
            _uiState.update { it.copy(isDownloadingPoster = false) }
            onReadyToPrefill(result, localPath)
        }
    }

    class Factory(
        private val repository: OnlineSearchRepository,
        private val apiKeysPreferences: ApiKeysPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnlineSearchViewModel(repository, apiKeysPreferences) as T
        }
    }
}
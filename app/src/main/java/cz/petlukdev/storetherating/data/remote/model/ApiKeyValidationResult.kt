package cz.petlukdev.storetherating.data.remote.model

sealed interface ApiKeyValidationResult {
    data object Idle : ApiKeyValidationResult
    data object Loading : ApiKeyValidationResult
    data class Success(val message: String) : ApiKeyValidationResult
    data class Error(val message: String) : ApiKeyValidationResult
}
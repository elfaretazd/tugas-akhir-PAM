package com.example.shopind.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopind.data.model.Profile
import com.example.shopind.data.repository.AuthRepository
import com.example.shopind.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: Profile? = null,
    val email: String = "",
    val totalItems: Int = 0,
    val availableItems: Int = 0,
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false,
    val error: String? = null
)

class ProfileViewModel : ViewModel() {
    private val authRepository = AuthRepository()
    private val itemRepository = ItemRepository()

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = authRepository.getCurrentUserId() ?: throw Exception("Sesi kadaluarsa")
                val email = authRepository.getCurrentUserEmail() ?: ""
                val profile = itemRepository.getProfile(userId)
                val userItems = itemRepository.getUserItems(userId)

                _uiState.update {
                    it.copy(
                        profile = profile,
                        email = email,
                        totalItems = userItems.size,
                        availableItems = userItems.count { item -> item.isAvailable },
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat profil")
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
                _uiState.update { it.copy(isLoggedOut = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Gagal logout") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

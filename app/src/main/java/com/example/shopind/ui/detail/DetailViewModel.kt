package com.example.shopind.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopind.data.model.Item
import com.example.shopind.data.repository.AuthRepository
import com.example.shopind.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val item: Item? = null,
    val isLoading: Boolean = false,
    val isOwner: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null
)

class DetailViewModel : ViewModel() {
    private val repo = ItemRepository()
    private val authRepo = AuthRepository()
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadItem(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val item = repo.getItemById(id)
                val currentUserId = authRepo.getCurrentUserId()
                val isOwner = currentUserId != null && item.userId == currentUserId
                _uiState.update { it.copy(item = item, isOwner = isOwner, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat item") }
            }
        }
    }

    fun deleteItem() {
        val itemId = _uiState.value.item?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repo.deleteItem(itemId)
                _uiState.update { it.copy(isLoading = false, isDeleted = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Gagal menghapus item") }
            }
        }
    }
}

package com.example.shopind.ui.form

import android.content.Context
import android.net.Uri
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

data class FormUiState(
    val name: String = "",
    val description: String = "",
    val category: String = "Elektronik",
    val price: String = "",
    val isAvailable: Boolean = true,
    val imageUri: Uri? = null,
    val existingImageUrl: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class FormViewModel : ViewModel() {
    private val repo = ItemRepository()
    private val authRepo = AuthRepository()
    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    private var editingItemId: String? = null

    fun loadItem(itemId: String?) {
        if (itemId == null) return
        editingItemId = itemId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val item = repo.getItemById(itemId)
                _uiState.update {
                    it.copy(
                        name = item.name,
                        description = item.description ?: "",
                        category = item.category,
                        price = item.price.toLong().toString(),
                        isAvailable = item.isAvailable,
                        existingImageUrl = item.imageUrl,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Gagal memuat data form") }
            }
        }
    }

    fun updateName(name: String) = _uiState.update { it.copy(name = name) }
    fun updateDescription(desc: String) = _uiState.update { it.copy(description = desc) }
    fun updateCategory(cat: String) = _uiState.update { it.copy(category = cat) }
    fun updatePrice(price: String) = _uiState.update { it.copy(price = price) }
    fun updateAvailability(isAvailable: Boolean) = _uiState.update { it.copy(isAvailable = isAvailable) }
    fun setImageUri(uri: Uri?) = _uiState.update { it.copy(imageUri = uri) }

    fun saveItem(context: Context) {
        val state = _uiState.value
        if (state.name.isBlank() || state.price.isBlank()) {
            _uiState.update { it.copy(error = "Nama dan harga wajib diisi") }
            return
        }

        val priceDouble = state.price.toDoubleOrNull()
        if (priceDouble == null) {
            _uiState.update { it.copy(error = "Harga tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = authRepo.getCurrentUserId() ?: throw Exception("Sesi tidak valid")
                var imageUrl = state.existingImageUrl

                // Proses upload gambar jika ada uri baru
                if (state.imageUri != null) {
                    val bytes = context.contentResolver.openInputStream(state.imageUri)?.readBytes()
                    if (bytes != null) {
                        val fileName = "${System.currentTimeMillis()}.jpg"
                        imageUrl = repo.uploadImage(userId, bytes, fileName)
                    }
                }

                val itemToSave = Item(
                    id = editingItemId ?: "", // biarkan kosong untuk mode insert, database akan auto generate
                    userId = userId,
                    name = state.name,
                    description = state.description.takeIf { it.isNotBlank() },
                    category = state.category,
                    price = priceDouble,
                    imageUrl = imageUrl,
                    isAvailable = state.isAvailable
                )

                if (editingItemId == null) {
                    // Item class definition assigns "" to id, we need to pass a clean insert object
                    val insertItem = Item(
                        userId = userId,
                        name = state.name,
                        description = state.description.takeIf { it.isNotBlank() },
                        category = state.category,
                        price = priceDouble,
                        imageUrl = imageUrl,
                        isAvailable = state.isAvailable
                    )
                    repo.insertItem(insertItem)
                } else {
                    repo.updateItem(itemToSave)
                }

                _uiState.update { it.copy(isLoading = false, isSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Gagal menyimpan data") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

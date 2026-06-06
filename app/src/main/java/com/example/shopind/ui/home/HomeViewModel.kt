package com.example.shopind.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shopind.data.model.Item
import com.example.shopind.data.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String = "Semua"
)

class HomeViewModel : ViewModel() {
    private val repo = ItemRepository()
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var allItems = listOf<Item>()

    init {
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                allItems = repo.getAllItems()
                applyFilter()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat data") }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilter()
    }

    fun updateCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        applyFilter()
    }

    private fun applyFilter() {
        val query = _uiState.value.searchQuery.lowercase()
        val category = _uiState.value.selectedCategory

        val filtered = allItems.filter {
            val matchQuery = it.name.lowercase().contains(query) || 
                             (it.description?.lowercase()?.contains(query) ?: false)
            val matchCat = if (category == "Semua") true else it.category == category
            matchQuery && matchCat
        }

        _uiState.update { it.copy(items = filtered, isLoading = false) }
    }
}

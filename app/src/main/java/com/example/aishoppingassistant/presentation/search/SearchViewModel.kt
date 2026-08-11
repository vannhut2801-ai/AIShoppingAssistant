package com.example.aishoppingassistant.presentation.search

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.usecase.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    application: Application,
    private val searchProductsUseCase: SearchProductsUseCase
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("search_prefs", Context.MODE_PRIVATE)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Product>>(emptyList())
    val searchResults: StateFlow<List<Product>> = _searchResults.asStateFlow()

    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Filter state
    private val _minPrice = MutableStateFlow("")
    val minPrice: StateFlow<String> = _minPrice.asStateFlow()

    private val _maxPrice = MutableStateFlow("")
    val maxPrice: StateFlow<String> = _maxPrice.asStateFlow()

    private val _selectedCategory = MutableStateFlow("")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortBy = MutableStateFlow(SortBy.POPULAR)
    val sortBy: StateFlow<SortBy> = _sortBy.asStateFlow()

    private val _showFilter = MutableStateFlow(false)
    val showFilter: StateFlow<Boolean> = _showFilter.asStateFlow()

    private val _noResults = MutableStateFlow(false)
    val noResults: StateFlow<Boolean> = _noResults.asStateFlow()

    private var searchJob: Job? = null

    // Cached all results for client-side filter/sort
    private var allResults: List<Product> = emptyList()

    init {
        loadRecentSearches()
    }

    fun onQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _isSearching.value = false
            _searchResults.value = emptyList()
            _suggestions.value = emptyList()
            _noResults.value = false
        } else {
            loadSuggestions(query)
        }
    }

    fun search(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) return
        _isSearching.value = true
        _isLoading.value = true
        _noResults.value = false

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300) // debounce
            searchProductsUseCase(query).collect { products ->
                allResults = products
                applyFilters()
                _isLoading.value = false
                if (products.isEmpty()) {
                    _noResults.value = true
                }
            }
        }
    }

    fun onSearchSubmit(query: String) {
        saveRecentSearch(query)
        search(query)
    }

    fun onClearQuery() {
        _searchQuery.value = ""
        _isSearching.value = false
        _searchResults.value = emptyList()
        _suggestions.value = emptyList()
        _noResults.value = false
    }

    fun saveRecentSearch(query: String) {
        val list = _recentSearches.value.toMutableList()
        list.remove(query)
        list.add(0, query)
        val trimmed = list.take(10)
        _recentSearches.value = trimmed
        prefs.edit().putString("recent_searches", JSONArray(trimmed).toString()).apply()
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
        prefs.edit().remove("recent_searches").apply()
    }

    fun loadSuggestions(query: String) {
        val fromRecent = _recentSearches.value.filter {
            it.contains(query, ignoreCase = true) && it != query
        }.take(5)
        _suggestions.value = fromRecent
    }

    fun onFilterChanged(min: String, max: String, category: String, sort: SortBy) {
        _minPrice.value = min
        _maxPrice.value = max
        _selectedCategory.value = category
        _sortBy.value = sort
        applyFilters()
        _showFilter.value = false
    }

    fun toggleFilter() {
        _showFilter.value = !_showFilter.value
    }

    private fun applyFilters() {
        var filtered = allResults.toList()

        val min = _minPrice.value.toDoubleOrNull()
        val max = _maxPrice.value.toDoubleOrNull()
        val category = _selectedCategory.value

        if (min != null) filtered = filtered.filter { it.price >= min }
        if (max != null) filtered = filtered.filter { it.price <= max }
        if (category.isNotBlank()) filtered = filtered.filter { it.category.equals(category, ignoreCase = true) }

        filtered = when (_sortBy.value) {
            SortBy.POPULAR -> filtered.sortedByDescending { it.rating }
            SortBy.PRICE_ASC -> filtered.sortedBy { it.price }
            SortBy.PRICE_DESC -> filtered.sortedByDescending { it.price }
            SortBy.NEWEST -> filtered // keep original order from search results
        }

        _searchResults.value = filtered
        _noResults.value = filtered.isEmpty() && allResults.isNotEmpty()
    }

    private fun loadRecentSearches() {
        val json = prefs.getString("recent_searches", "[]") ?: "[]"
        try {
            val arr = JSONArray(json)
            val list = (0 until arr.length()).map { arr.getString(it) }
            _recentSearches.value = list
        } catch (_: Exception) { }
    }

    enum class SortBy(val labelVi: String, val labelEn: String) {
        POPULAR("Phổ biến", "Popular"),
        PRICE_ASC("Giá tăng dần", "Price: Low to High"),
        PRICE_DESC("Giá giảm dần", "Price: High to Low"),
        NEWEST("Mới nhất", "Newest")
    }
}

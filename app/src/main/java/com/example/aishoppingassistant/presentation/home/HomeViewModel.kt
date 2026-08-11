package com.example.aishoppingassistant.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.model.FlashSale
import com.example.aishoppingassistant.domain.model.PromoBanner
import com.example.aishoppingassistant.domain.repository.CartRepository
import com.example.aishoppingassistant.domain.repository.ProductRepository
import com.example.aishoppingassistant.domain.repository.ReviewRepository
import com.example.aishoppingassistant.data.repository.FlashSaleRepository
import com.example.aishoppingassistant.data.repository.PromoBannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val reviewRepository: ReviewRepository,
    private val flashSaleRepository: FlashSaleRepository,
    private val promoBannerRepository: PromoBannerRepository
) : ViewModel() {

    private val _cartCount = MutableStateFlow(0)
    val cartCount: StateFlow<Int> = _cartCount.asStateFlow()

    private val _featuredProducts = MutableStateFlow<List<FeaturedProduct>>(emptyList())
    val featuredProducts: StateFlow<List<FeaturedProduct>> = _featuredProducts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _flashSales = MutableStateFlow<List<FeaturedProduct>>(emptyList())
    val flashSales: StateFlow<List<FeaturedProduct>> = _flashSales.asStateFlow()

    private val _flashSaleEndTime = MutableStateFlow(0L)
    val flashSaleEndTime: StateFlow<Long> = _flashSaleEndTime.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<FeaturedProduct>>(emptyList())
    val searchResults: StateFlow<List<FeaturedProduct>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _banners = MutableStateFlow<List<PromoBanner>>(emptyList())
    val banners: StateFlow<List<PromoBanner>> = _banners.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())

    // Map: productId -> (reviewCount, averageRating) built from reviews collection
    private val _productReviewStats = MutableStateFlow<Map<String, Pair<Int, Float>>>(emptyMap())

    init {
        loadFeaturedProducts()
        loadFlashSales()
        loadBanners()
        observeCartCount()
    }

    private fun loadFeaturedProducts() {
        viewModelScope.launch {
            _isLoading.value = true

            // Load review stats from reviews collection (best-effort, don't block products)
            try {
                val reviews = reviewRepository.getAllReviews()
                _productReviewStats.value = reviews
                    .groupBy { it.productId }
                    .mapValues { (_, productReviews) ->
                        val count = productReviews.size
                        val avgRating = productReviews.map { it.rating }.average().toFloat()
                        Pair(count, avgRating)
                    }
            } catch (_: Exception) {
                // Keep empty map, reviewCount will be 0
            }

            productRepository.getProducts().collect { products ->
                _featuredProducts.value = products.take(20).map { it.toFeaturedProduct() }
                _isLoading.value = false
            }
        }
    }

    private fun loadFlashSales() {
        viewModelScope.launch {
            try {
                val sales = flashSaleRepository.getActiveFlashSales()
                if (sales.isNotEmpty()) {
                    _flashSaleEndTime.value = sales.maxOf { it.endTime }
                }
                _flashSales.value = sales.shuffled().take(6).map { flashSale ->
                    FeaturedProduct(
                        id = flashSale.productId,
                        name = flashSale.productName,
                        imageUrl = flashSale.productImage,
                        imageUrls = emptyList(),
                        price = flashSale.salePrice,
                        oldPrice = flashSale.originalPrice,
                        discountPercent = flashSale.discountPercent,
                        isNew = false,
                        rating = 0f,
                        reviewCount = 0,
                        category = "",
                        isFavorite = false
                    )
                }
            } catch (_: Exception) {
                // Keep empty - fall back to client-side filter if no flash sales
                _flashSales.value = emptyList()
            }
        }
    }

    private fun loadBanners() {
        viewModelScope.launch {
            try {
                val banners = promoBannerRepository.getActiveBanners()
                if (banners.isNotEmpty()) {
                    _banners.value = banners
                } else {
                    _banners.value = defaultBanners
                }
            } catch (_: Exception) {
                _banners.value = defaultBanners
            }
        }
    }

    private fun observeCartCount() {
        viewModelScope.launch {
            cartRepository.getCartCount().collect { count ->
                _cartCount.value = count
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            productRepository.searchProducts(query).collect { products ->
                _searchResults.value = products.map { it.toFeaturedProduct() }
                _isSearching.value = false
            }
        }
    }

    fun toggleFavorite(productId: String) {
        val current = _favoriteIds.value
        _favoriteIds.value = if (productId in current) {
            current - productId
        } else {
            current + productId
        }
        // Update isFavorite in featured products
        _featuredProducts.value = _featuredProducts.value.map { product ->
            if (product.id == productId) {
                product.copy(isFavorite = productId in _favoriteIds.value)
            } else product
        }
    }

    fun isFavorite(productId: String): Boolean = productId in _favoriteIds.value

    fun addToCart(product: FeaturedProduct) {
        viewModelScope.launch {
            cartRepository.addToCart(
                product = Product(
                    id = product.id,
                    name = product.name,
                    description = "",
                    price = product.price,
                    imageUrl = product.imageUrl,
                    category = "",
                    brand = "",
                    rating = product.rating,
                    stockCount = 0,
                    barcode = null
                ),
                quantity = 1
            )
        }
    }

    fun getCategories(): List<String> {
        val products = _featuredProducts.value
        if (products.isEmpty()) return defaultCategories
        val fromProducts = products.map { it.category }.distinct().filter { it.isNotBlank() }
        return if (fromProducts.size >= 4) fromProducts.take(8)
        else (fromProducts + defaultCategories).distinct().take(8)
    }

    private fun Product.toFeaturedProduct(): FeaturedProduct {
        val oldPrice = (price * 1.25)
        val discountPercent = ((oldPrice - price) / oldPrice * 100).toInt()
        val stats = _productReviewStats.value[id]
        return FeaturedProduct(
            id = id,
            name = name,
            imageUrl = imageUrl,
            imageUrls = imageUrls,
            price = price,
            oldPrice = oldPrice,
            discountPercent = discountPercent.coerceIn(0, 99),
            isNew = false,
            rating = stats?.second ?: rating,
            reviewCount = stats?.first ?: 0,
            category = category,
            isFavorite = id in _favoriteIds.value
        )
    }

    companion object {
        val defaultCategories = listOf(
            "Fashion", "Shoes", "Electronics", "Beauty", "Home", "Sports"
        )

        val defaultBanners = listOf(
            PromoBanner(title = "Khuyến mãi mùa hè", subtitle = "Giảm đến 50%", order = 0),
            PromoBanner(title = "Hàng mới về", subtitle = "Khám phá ngay", order = 1),
            PromoBanner(title = "Miễn phí vận chuyển", subtitle = "Cho đơn từ 200K", order = 2)
        )
    }
}

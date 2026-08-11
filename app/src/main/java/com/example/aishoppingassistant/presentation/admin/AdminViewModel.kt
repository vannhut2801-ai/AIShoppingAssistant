package com.example.aishoppingassistant.presentation.admin

import com.example.aishoppingassistant.R
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.AppNotification
import com.example.aishoppingassistant.domain.model.FlashSale
import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.OrderStatus
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.model.PromoBanner
import com.example.aishoppingassistant.domain.model.Review
import com.example.aishoppingassistant.domain.model.ShopInfo
import com.example.aishoppingassistant.domain.model.User
import com.example.aishoppingassistant.domain.model.Category
import com.example.aishoppingassistant.domain.model.AdminSettings
import com.example.aishoppingassistant.data.repository.FlashSaleRepository
import com.example.aishoppingassistant.data.repository.PromoBannerRepository
import com.example.aishoppingassistant.domain.repository.NotificationRepository
import com.example.aishoppingassistant.domain.repository.OrderRepository
import com.example.aishoppingassistant.domain.repository.ProductRepository
import com.example.aishoppingassistant.domain.repository.ReviewRepository
import com.example.aishoppingassistant.data.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val reviewRepository: ReviewRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val flashSaleRepository: FlashSaleRepository,
    private val promoBannerRepository: PromoBannerRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _description = MutableStateFlow("")
    val description = _description.asStateFlow()

    private val _price = MutableStateFlow("")
    val price = _price.asStateFlow()

    private val _originalPrice = MutableStateFlow("")
    val originalPrice = _originalPrice.asStateFlow()

    private val _discountPrice = MutableStateFlow("")
    val discountPrice = _discountPrice.asStateFlow()

    private val _category = MutableStateFlow("")
    val category = _category.asStateFlow()

    private val _brand = MutableStateFlow("")
    val brand = _brand.asStateFlow()

    private val _stockCount = MutableStateFlow("")
    val stockCount = _stockCount.asStateFlow()

    private val _barcode = MutableStateFlow("")
    val barcode = _barcode.asStateFlow()

    private val _imageUrl = MutableStateFlow("")
    val imageUrl = _imageUrl.asStateFlow()

    private val _imageUrls = MutableStateFlow<List<String>>(emptyList())
    val imageUrls = _imageUrls.asStateFlow()

    private val _selectedImageUris = MutableStateFlow<List<Uri>>(emptyList())
    val selectedImageUris = _selectedImageUris.asStateFlow()

    private val _editingProductId = MutableStateFlow<String?>(null)
    val editingProductId = _editingProductId.asStateFlow()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders = _orders.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews = _reviews.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val _replyResult = MutableStateFlow<Result<Unit>?>(null)
    val replyResult = _replyResult.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users = _users.asStateFlow()

    // ── Customer management ─────────────────────────────
    private val _customerSearchQuery = MutableStateFlow("")
    val customerSearchQuery = _customerSearchQuery.asStateFlow()

    private val _customerFilterRole = MutableStateFlow("all")
    val customerFilterRole = _customerFilterRole.asStateFlow()

    private val _customerCurrentPage = MutableStateFlow(1)
    val customerCurrentPage = _customerCurrentPage.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<User?>(null)
    val selectedCustomer = _selectedCustomer.asStateFlow()

    private val _showRoleDialog = MutableStateFlow(false)
    val showRoleDialog = _showRoleDialog.asStateFlow()

    private val _showDetailDialog = MutableStateFlow(false)
    val showDetailDialog = _showDetailDialog.asStateFlow()

    private val _showLockDialog = MutableStateFlow(false)
    val showLockDialog = _showLockDialog.asStateFlow()

    // ── Flash Sale ──────────────────────────────────────
    private val _flashSales = MutableStateFlow<List<FlashSale>>(emptyList())
    val flashSales = _flashSales.asStateFlow()

    private val _flashSaleLoading = MutableStateFlow(false)
    val flashSaleLoading = _flashSaleLoading.asStateFlow()

    private val _banners = MutableStateFlow<List<PromoBanner>>(emptyList())
    val banners = _banners.asStateFlow()

    private val _bannerLoading = MutableStateFlow(false)
    val bannerLoading = _bannerLoading.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdminFlow = _isAdmin.asStateFlow()

    val isAdmin: Boolean
        get() = _isAdmin.value

    private val _shopInfo = MutableStateFlow(ShopInfo())
    val shopInfo = _shopInfo.asStateFlow()

    // ── Dashboard ─────────────────────────────────────────
    private val _revenue = MutableStateFlow(0.0)
    val revenue = _revenue.asStateFlow()

    private val _orderCount = MutableStateFlow(0)
    val orderCount = _orderCount.asStateFlow()

    private val _customerCount = MutableStateFlow(0)
    val customerCount = _customerCount.asStateFlow()

    private val _productCount = MutableStateFlow(0)
    val productCount = _productCount.asStateFlow()

    private val _revenueGrowth = MutableStateFlow(0f)
    val revenueGrowth = _revenueGrowth.asStateFlow()

    private val _orderGrowth = MutableStateFlow(0f)
    val orderGrowth = _orderGrowth.asStateFlow()

    private val _customerGrowth = MutableStateFlow(0f)
    val customerGrowth = _customerGrowth.asStateFlow()

    private val _productGrowth = MutableStateFlow(0f)
    val productGrowth = _productGrowth.asStateFlow()

    private val _dashboardDateRange = MutableStateFlow("")
    val dashboardDateRange = _dashboardDateRange.asStateFlow()

    private val _dailyRevenue = MutableStateFlow<Map<String, Double>>(emptyMap())
    val dailyRevenue = _dailyRevenue.asStateFlow()

    private val _orderStatusStats = MutableStateFlow<List<OrderStatusStat>>(emptyList())
    val orderStatusStats = _orderStatusStats.asStateFlow()

    private val _topSellingProducts = MutableStateFlow<List<TopProduct>>(emptyList())
    val topSellingProducts = _topSellingProducts.asStateFlow()

    // ── Orders ──────────────────────────────────────────
    private val _orderSearchQuery = MutableStateFlow("")
    val orderSearchQuery = _orderSearchQuery.asStateFlow()

    private val _selectedOrder = MutableStateFlow<Order?>(null)
    val selectedOrder = _selectedOrder.asStateFlow()

    // ── Categories ──────────────────────────────────────
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    // ── Analytics ───────────────────────────────────────
    private val _analyticsFilter = MutableStateFlow("month")
    val analyticsFilter = _analyticsFilter.asStateFlow()

    private val _monthlyRevenue = MutableStateFlow<Map<String, Double>>(emptyMap())
    val monthlyRevenue = _monthlyRevenue.asStateFlow()

    private val _monthlyOrders = MutableStateFlow<Map<String, Int>>(emptyMap())
    val monthlyOrders = _monthlyOrders.asStateFlow()

    private val _monthlyGrowth = MutableStateFlow<Map<String, Float>>(emptyMap())
    val monthlyGrowth = _monthlyGrowth.asStateFlow()

    // ── Analytics (tab Thống kê) ────────────────────────
    private val _analyticsTotalRevenue = MutableStateFlow(0.0)
    val analyticsTotalRevenue = _analyticsTotalRevenue.asStateFlow()

    private val _analyticsTotalOrders = MutableStateFlow(0)
    val analyticsTotalOrders = _analyticsTotalOrders.asStateFlow()

    private val _analyticsInventoryValue = MutableStateFlow(0.0)
    val analyticsInventoryValue = _analyticsInventoryValue.asStateFlow()

    private val _analyticsTopCategory = MutableStateFlow("—")
    val analyticsTopCategory = _analyticsTopCategory.asStateFlow()

    private val _analyticsRevenueChange = MutableStateFlow(Float.NaN)
    val analyticsRevenueChange = _analyticsRevenueChange.asStateFlow()

    private val _analyticsOrdersChange = MutableStateFlow(Float.NaN)
    val analyticsOrdersChange = _analyticsOrdersChange.asStateFlow()

    private val _analyticsCategoryRevenue = MutableStateFlow<Map<String, Double>>(emptyMap())
    val analyticsCategoryRevenue = _analyticsCategoryRevenue.asStateFlow()

    // ── Settings ────────────────────────────────────────
    private val _adminSettings = MutableStateFlow(AdminSettings())
    val adminSettings = _adminSettings.asStateFlow()

    // ── Header: Notifications ──────────────────────────
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val _notificationList = MutableStateFlow<List<AppNotification>>(emptyList())
    val notificationList: StateFlow<List<AppNotification>> = _notificationList.asStateFlow()

    // ── Header: Current Admin User ─────────────────────
    private val _currentAdminUser = MutableStateFlow<User?>(null)
    val currentAdminUser: StateFlow<User?> = _currentAdminUser.asStateFlow()

    init {
        loadProducts()
        loadOrders()
        loadReviews()
        checkAdminRole()
        loadUsers()
        loadShopInfo()
        loadCategories()
        loadAdminSettings()
        loadNotifications()
        loadCurrentAdminUser()
        loadBanners()
    }

    private fun checkAdminRole() {
        viewModelScope.launch {
            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            val role = userRepository.getUserRole(userId)
            _isAdmin.value = role == "admin"
        }
    }

    fun loadShopInfo() {
        viewModelScope.launch {
            try {
                _shopInfo.value = userRepository.getShopInfo()
            } catch (e: Exception) {
                // silently fail
            }
        }
    }

    fun saveShopInfo(info: ShopInfo) {
        viewModelScope.launch {
            try {
                userRepository.saveShopInfo(info.copy(updatedAt = System.currentTimeMillis()))
                _shopInfo.value = info
                _message.value = context.getString(R.string.admin_settings_saved)
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
            }
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            try {
                _users.value = userRepository.getAllUsers()
            } catch (e: Exception) {
                // silently fail
            }
        }
    }

    fun promoteToAdmin(userId: String) {
        viewModelScope.launch {
            try {
                userRepository.setUserRole(userId, "admin")
                loadUsers()
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
            }
        }
    }

    fun demoteToCustomer(userId: String) {
        viewModelScope.launch {
            try {
                userRepository.setUserRole(userId, "customer")
                loadUsers()
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
            }
        }
    }

    fun toggleUserActive(userId: String, isActive: Boolean) {
        viewModelScope.launch {
            try {
                userRepository.toggleUserActive(userId, isActive)
                loadUsers()
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
            }
        }
    }

    fun setCustomerSearchQuery(query: String) {
        _customerSearchQuery.value = query
        _customerCurrentPage.value = 1
    }

    fun setCustomerFilterRole(role: String) {
        _customerFilterRole.value = role
        _customerCurrentPage.value = 1
    }

    fun setCustomerPage(page: Int) { _customerCurrentPage.value = page }

    fun selectCustomer(user: User) { _selectedCustomer.value = user }
    fun clearSelectedCustomer() { _selectedCustomer.value = null }

    fun showRoleDialog() { _showRoleDialog.value = true }
    fun hideRoleDialog() { _showRoleDialog.value = false }
    fun showDetailDialog() { _showDetailDialog.value = true }
    fun hideDetailDialog() { _showDetailDialog.value = false }
    fun showLockDialog() { _showLockDialog.value = true }
    fun hideLockDialog() { _showLockDialog.value = false }

    private fun loadProducts() {
        viewModelScope.launch {
            productRepository.getProducts().collect { productList ->
                _products.value = productList
            }
        }
    }

    private fun loadOrders() {
        viewModelScope.launch {
            orderRepository.getAllOrders().collect { orderList ->
                _orders.value = orderList
            }
        }
    }

    private fun loadReviews() {
        viewModelScope.launch {
            try {
                _reviews.value = reviewRepository.getAllReviews()
            } catch (e: Exception) {
                // silently fail, reviews empty
            }
        }
    }

    // ── Dashboard computations ─────────────────────────────
    fun computeDashboardStats() {
        val orders = _orders.value
        val products = _products.value
        val users = _users.value
        val now = System.currentTimeMillis()

        // Calculate Monday of this week (00:00)
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = now
        cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        val thisWeekStart = cal.timeInMillis

        // Last week: Monday - 7 days
        cal.add(java.util.Calendar.DAY_OF_MONTH, -7)
        val lastWeekStart = cal.timeInMillis

        val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
        _dashboardDateRange.value = "${sdf.format(java.util.Date(thisWeekStart))} - ${sdf.format(java.util.Date(now))}"

        // --- This week data ---
        val thisWeekOrders = orders.filter { it.createdAt >= thisWeekStart }
        val thisWeekCompletedRevenue = thisWeekOrders
            .filter { it.status == OrderStatus.DELIVERED }
            .sumOf { it.totalAmount }

        // --- Last week data ---
        val lastWeekOrders = orders.filter { it.createdAt in lastWeekStart until thisWeekStart }
        val lastWeekCompletedRevenue = lastWeekOrders
            .filter { it.status == OrderStatus.DELIVERED }
            .sumOf { it.totalAmount }

        _revenue.value = thisWeekCompletedRevenue
        _orderCount.value = thisWeekOrders.size
        _productCount.value = products.size
        _customerCount.value = users.size

        // Growth calculations: use Float.NaN to signal "Mới" when last week = 0
        _revenueGrowth.value = if (lastWeekCompletedRevenue > 0) {
            ((thisWeekCompletedRevenue - lastWeekCompletedRevenue) / lastWeekCompletedRevenue * 100).toFloat()
        } else if (thisWeekCompletedRevenue > 0) Float.NaN else 0f

        _orderGrowth.value = if (lastWeekOrders.isNotEmpty()) {
            ((thisWeekOrders.size - lastWeekOrders.size).toFloat() / lastWeekOrders.size * 100)
        } else if (thisWeekOrders.isNotEmpty()) Float.NaN else 0f

        val thisWeekNewUsers = users.filter { it.createdAt >= thisWeekStart }.size
        val lastWeekNewUsers = users.filter { it.createdAt in lastWeekStart until thisWeekStart }.size
        _customerGrowth.value = if (lastWeekNewUsers > 0) {
            ((thisWeekNewUsers - lastWeekNewUsers).toFloat() / lastWeekNewUsers * 100)
        } else if (thisWeekNewUsers > 0) Float.NaN else 0f

        _productGrowth.value = 0f

        // --- Daily revenue for bar chart (Mon=Thứ 2 ... Sun=Chủ nhật) ---
        val dayNames = listOf("Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ nhật")
        val dayRevenue = linkedMapOf<String, Double>()
        val dayFormatter = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
        val thisWeekOrdersByDay = thisWeekOrders.groupBy { dayFormatter.format(java.util.Date(it.createdAt)) }

        for (i in 0..6) {
            cal.timeInMillis = thisWeekStart
            cal.add(java.util.Calendar.DAY_OF_MONTH, i)
            val dayKey = dayFormatter.format(java.util.Date(cal.timeInMillis))
            val dayTotal = thisWeekOrdersByDay[dayKey]?.sumOf { it.totalAmount } ?: 0.0
            dayRevenue[dayNames[i]] = dayTotal
        }
        _dailyRevenue.value = dayRevenue

        // --- Order status stats ---
        val statusStats = OrderStatus.entries.map { status ->
            val filtered = thisWeekOrders.filter { it.status == status }
            OrderStatusStat(
                status = status,
                count = filtered.size,
                totalAmount = filtered.sumOf { it.totalAmount }
            )
        }
        _orderStatusStats.value = statusStats

        // --- Top 5 selling products (from order items) ---
        val productSales = mutableMapOf<String, Pair<Int, Double>>() // productName -> (quantity, revenue)
        orders.forEach { order ->
            order.items.forEach { item ->
                val existing = productSales[item.productName]
                if (existing == null) {
                    productSales[item.productName] = Pair(item.quantity, item.price * item.quantity)
                } else {
                    productSales[item.productName] = Pair(
                        existing.first + item.quantity,
                        existing.second + item.price * item.quantity
                    )
                }
            }
        }
        _topSellingProducts.value = productSales.entries
            .sortedByDescending { it.value.first }
            .take(5)
            .map { TopProduct(name = it.key, soldCount = it.value.first, revenue = it.value.second) }
    }

    // ── Order search & detail ─────────────────────────────
    fun updateOrderSearch(query: String) { _orderSearchQuery.value = query }
    fun selectOrder(order: Order?) { _selectedOrder.value = order }

    // ── Categories CRUD (SharedPreferences) ───────────────
    fun loadCategories() {
        val prefs = context.getSharedPreferences("admin_categories", Context.MODE_PRIVATE)
        val json = prefs.getString("categories_json", "[]") ?: "[]"
        try {
            val arr = org.json.JSONArray(json)
            val list = mutableListOf<Category>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(Category(
                    id = obj.optString("id", ""),
                    name = obj.optString("name", ""),
                    icon = obj.optString("icon", "")
                ))
            }
            _categories.value = list
        } catch (e: Exception) {
            _categories.value = emptyList()
        }
    }

    fun addCategory(name: String, icon: String) {
        val cat = Category(id = UUID.randomUUID().toString(), name = name, icon = icon)
        val updated = _categories.value.toMutableList()
        updated.add(cat)
        _categories.value = updated
        saveCategoriesToPrefs()
        _message.value = context.getString(R.string.admin_settings_saved)
    }

    fun updateCategory(id: String, name: String, icon: String) {
        val updated = _categories.value.map { if (it.id == id) it.copy(name = name, icon = icon) else it }
        _categories.value = updated
        saveCategoriesToPrefs()
        _message.value = context.getString(R.string.admin_settings_saved)
    }

    fun deleteCategory(id: String) {
        val updated = _categories.value.filter { it.id != id }
        _categories.value = updated
        saveCategoriesToPrefs()
        _message.value = context.getString(R.string.admin_settings_saved)
    }

    private fun saveCategoriesToPrefs() {
        val arr = org.json.JSONArray()
        _categories.value.forEach { cat ->
            val obj = org.json.JSONObject()
            obj.put("id", cat.id)
            obj.put("name", cat.name)
            obj.put("icon", cat.icon)
            arr.put(obj)
        }
        context.getSharedPreferences("admin_categories", Context.MODE_PRIVATE)
            .edit().putString("categories_json", arr.toString()).apply()
    }

    // ── Reviews toggle ────────────────────────────────────
    fun toggleReviewHidden(reviewId: String, isHidden: Boolean) {
        viewModelScope.launch {
            val result = reviewRepository.toggleReviewHidden(reviewId, isHidden)
            if (result.isSuccess) {
                loadReviews()
            } else {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    // ── Analytics ─────────────────────────────────────────
    fun updateAnalyticsFilter(filter: String) { _analyticsFilter.value = filter }

    fun computeAnalytics() {
        val orders = _orders.value
        val products = _products.value
        val filter = _analyticsFilter.value

        // ── Time range ──────────────────────────────────
        val now = System.currentTimeMillis()
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = now

        fun startOfDay(c: java.util.Calendar): Long {
            c.set(java.util.Calendar.HOUR_OF_DAY, 0)
            c.set(java.util.Calendar.MINUTE, 0)
            c.set(java.util.Calendar.SECOND, 0)
            c.set(java.util.Calendar.MILLISECOND, 0)
            return c.timeInMillis
        }

        val (startTime, prevStartTime, prevEndTime) = when (filter) {
            "today" -> {
                val s = startOfDay(cal.clone() as java.util.Calendar)
                val pc = cal.clone() as java.util.Calendar
                pc.add(java.util.Calendar.DAY_OF_YEAR, -1)
                val ps = startOfDay(pc)
                val pe = s - 1
                Triple(s, ps, pe)
            }
            "week" -> {
                cal.set(java.util.Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                val s = startOfDay(cal)
                val pe = s - 1
                val pc = cal.clone() as java.util.Calendar
                pc.add(java.util.Calendar.WEEK_OF_YEAR, -1)
                pc.set(java.util.Calendar.DAY_OF_WEEK, pc.firstDayOfWeek)
                val ps = startOfDay(pc)
                Triple(s, ps, pe)
            }
            "month" -> {
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
                val s = startOfDay(cal)
                val pe = s - 1
                val pc = cal.clone() as java.util.Calendar
                pc.add(java.util.Calendar.MONTH, -1)
                pc.set(java.util.Calendar.DAY_OF_MONTH, 1)
                val ps = startOfDay(pc)
                Triple(s, ps, pe)
            }
            "year" -> {
                cal.set(java.util.Calendar.DAY_OF_YEAR, 1)
                val s = startOfDay(cal)
                val pe = s - 1
                val pc = cal.clone() as java.util.Calendar
                pc.add(java.util.Calendar.YEAR, -1)
                pc.set(java.util.Calendar.DAY_OF_YEAR, 1)
                val ps = startOfDay(pc)
                Triple(s, ps, pe)
            }
            else -> Triple(0L, 0L, 0L) // "all"
        }

        // ── Filter orders ────────────────────────────────
        val filteredOrders = if (filter == "all") orders
            else orders.filter { it.createdAt >= startTime }
        val deliveredOrders = filteredOrders.filter { it.status == OrderStatus.DELIVERED }

        // ── KPI: Total Revenue (DELIVERED orders) ────────
        val totalRevenue = deliveredOrders.sumOf { it.totalAmount }
        _analyticsTotalRevenue.value = totalRevenue

        // ── KPI: Total Orders ────────────────────────────
        _analyticsTotalOrders.value = filteredOrders.size

        // ── KPI: Inventory Value ─────────────────────────
        _analyticsInventoryValue.value = products.sumOf { it.price * it.stockCount }

        // ── ProductId → Category map ─────────────────────
        val productCategoryMap = products.associate { it.id to it.category }

        // ── Category Revenue from order items ────────────
        val catRevenue = mutableMapOf<String, Double>()
        deliveredOrders.forEach { order ->
            order.items.forEach { item ->
                val cat = productCategoryMap[item.productId] ?: "Khác"
                catRevenue[cat] = (catRevenue[cat] ?: 0.0) + item.price * item.quantity
            }
        }
        _analyticsCategoryRevenue.value = catRevenue

        // ── KPI: Top Category ────────────────────────────
        _analyticsTopCategory.value = catRevenue.maxByOrNull { it.value }?.key ?: "—"

        // ── Period comparison ────────────────────────────
        if (filter != "all" && prevStartTime > 0) {
            val prevDelivered = orders.filter {
                it.createdAt in prevStartTime..prevEndTime && it.status == OrderStatus.DELIVERED
            }
            val prevRevenue = prevDelivered.sumOf { it.totalAmount }
            val prevOrders = orders.filter {
                it.createdAt in prevStartTime..prevEndTime
            }.size

            _analyticsRevenueChange.value = if (prevRevenue > 0)
                ((totalRevenue - prevRevenue) / prevRevenue * 100).toFloat()
            else if (totalRevenue > 0) Float.NaN else 0f

            _analyticsOrdersChange.value = if (prevOrders > 0)
                ((filteredOrders.size - prevOrders).toFloat() / prevOrders * 100)
            else if (filteredOrders.isNotEmpty()) Float.NaN else 0f
        } else {
            _analyticsRevenueChange.value = Float.NaN
            _analyticsOrdersChange.value = Float.NaN
        }

        // ── Monthly revenue (12 months) ──────────────────
        val monthNames = listOf("T1","T2","T3","T4","T5","T6","T7","T8","T9","T10","T11","T12")
        val revenue12 = mutableMapOf<String, Double>()
        val orders12 = mutableMapOf<String, Int>()
        val growth12 = mutableMapOf<String, Float>()

        for (i in 11 downTo 0) {
            val c = java.util.Calendar.getInstance()
            c.add(java.util.Calendar.MONTH, -i)
            val month = c.get(java.util.Calendar.MONTH)
            val label = monthNames[month]
            revenue12[label] = 0.0
            orders12[label] = 0
        }

        val delivered = orders.filter { it.status == OrderStatus.DELIVERED }
        delivered.forEach { o ->
            val c = java.util.Calendar.getInstance()
            c.timeInMillis = o.createdAt
            val label = monthNames[c.get(java.util.Calendar.MONTH)]
            revenue12[label] = (revenue12[label] ?: 0.0) + o.totalAmount
            orders12[label] = (orders12[label] ?: 0) + 1
        }

        val labels12 = revenue12.keys.toList()
        labels12.forEachIndexed { idx, label ->
            if (idx == 0) growth12[label] = 0f
            else {
                val prev = revenue12[labels12[idx - 1]] ?: 0.0
                val cur = revenue12[label] ?: 0.0
                growth12[label] = if (prev > 0) ((cur - prev) / prev * 100).toFloat() else 0f
            }
        }

        _monthlyRevenue.value = revenue12
        _monthlyOrders.value = orders12
        _monthlyGrowth.value = growth12
    }

    fun refreshAnalytics() {
        viewModelScope.launch {
            try {
                orderRepository.getAllOrders().collect {}
                productRepository.getProducts().collect {}
            } catch (_: Exception) {}
        }
        loadProducts()
        loadOrders()
    }

    fun exportAnalyticsCsv(): String {
        val sb = StringBuilder()
        sb.appendLine("Loại,Giá trị")
        sb.appendLine("Tổng doanh thu,${_analyticsTotalRevenue.value}")
        sb.appendLine("Tổng đơn hàng,${_analyticsTotalOrders.value}")
        sb.appendLine("Giá trị tồn kho,${_analyticsInventoryValue.value}")
        sb.appendLine("Danh mục hàng đầu,${_analyticsTopCategory.value}")
        sb.appendLine()
        sb.appendLine("Danh mục,Doanh thu")
        _analyticsCategoryRevenue.value.forEach { (cat, rev) ->
            sb.appendLine("$cat,$rev")
        }
        sb.appendLine()
        sb.appendLine("Tháng,Doanh thu,Số đơn")
        _monthlyRevenue.value.forEach { (month, rev) ->
            sb.appendLine("$month,$rev,${_monthlyOrders.value[month] ?: 0}")
        }
        return sb.toString()
    }

    // ── Settings ──────────────────────────────────────────
    fun loadAdminSettings() {
        viewModelScope.launch {
            try {
                _adminSettings.value = userRepository.getAdminSettings()
            } catch (_: Exception) {}
        }
    }

    fun updateAdminSetting(update: (AdminSettings) -> AdminSettings) {
        val newSettings = update(_adminSettings.value)
        _adminSettings.value = newSettings
        viewModelScope.launch {
            try {
                userRepository.saveAdminSettings(newSettings)
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
            }
        }
    }

    fun resetData(onDone: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val deleted = userRepository.deleteTestData()
                _message.value = "Đã xóa $deleted mục dữ liệu test"
                onDone(deleted)
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
                onDone(0)
            }
        }
    }

    // ── Header: Notifications ────────────────────────────
    fun loadNotifications() {
        viewModelScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            try {
                val list = notificationRepository.getNotifications(uid)
                _notificationList.value = list
                _unreadCount.value = list.count { !it.isRead }
            } catch (_: Exception) {}
        }
    }

    fun markNotificationAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                notificationRepository.markAsRead(notificationId)
                loadNotifications()
            } catch (_: Exception) {}
        }
    }

    // ── Header: Current Admin User ───────────────────────
    fun loadCurrentAdminUser() {
        viewModelScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            try {
                _currentAdminUser.value = userRepository.getUserById(uid)
            } catch (_: Exception) {}
        }
    }

    // ── Header: Password Reset ───────────────────────────
    fun sendAdminPasswordReset() {
        val email = FirebaseAuth.getInstance().currentUser?.email ?: return
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().sendPasswordResetEmail(email).await()
                _message.value = context.getString(R.string.admin_header_password_reset_sent)
            } catch (e: Exception) {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${e.message}"
            }
        }
    }

    // ── Header: Sign Out ─────────────────────────────────
    fun adminSignOut() {
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {}
        }
    }

    fun updateName(value: String) { _name.value = value }
    fun updateDescription(value: String) { _description.value = value }
    fun updatePrice(value: String) { _price.value = value }
    fun updateOriginalPrice(value: String) { _originalPrice.value = value }
    fun updateDiscountPrice(value: String) { _discountPrice.value = value }
    fun updateCategory(value: String) { _category.value = value }
    fun updateBrand(value: String) { _brand.value = value }
    fun updateStockCount(value: String) { _stockCount.value = value }
    fun updateBarcode(value: String) { _barcode.value = value }
    fun updateImageUrl(value: String) { _imageUrl.value = value }
    fun addImageUris(uris: List<Uri>) {
        _selectedImageUris.value = _selectedImageUris.value + uris
    }
    fun removeImageUri(index: Int) {
        _selectedImageUris.value = _selectedImageUris.value.toMutableList().also { if (index in it.indices) it.removeAt(index) }
    }
    fun removeImageUrl(index: Int) {
        _imageUrls.value = _imageUrls.value.toMutableList().also { if (index in it.indices) it.removeAt(index) }
    }
    fun clearMessage() { _message.value = null }

    fun clearReplyResult() { _replyResult.value = null }

    fun submitReply(reviewId: String, reply: String) {
        viewModelScope.launch {
            val result = reviewRepository.submitReply(reviewId, reply)
            _replyResult.value = result
            if (result.isSuccess) {
                loadReviews()
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, status)
            _message.value = context.getString(R.string.str_đã_cập_nhật_trạng_0e2a81)
        }
    }

    fun selectProductForEdit(product: Product) {
        _editingProductId.value = product.id
        _name.value = product.name
        _description.value = product.description
        _price.value = product.price.toString()
        _originalPrice.value = if (product.originalPrice > 0) product.originalPrice.toString() else ""
        _discountPrice.value = product.discountPrice?.toString() ?: ""
        _category.value = product.category
        _brand.value = product.brand
        _stockCount.value = product.stockCount.toString()
        _barcode.value = product.barcode ?: ""
        _imageUrl.value = product.imageUrl
        _imageUrls.value = product.imageUrls
        _selectedImageUris.value = emptyList()
    }

    fun resetForm() {
        _editingProductId.value = null
        _name.value = ""
        _description.value = ""
        _price.value = ""
        _originalPrice.value = ""
        _discountPrice.value = ""
        _category.value = ""
        _brand.value = ""
        _stockCount.value = ""
        _barcode.value = ""
        _imageUrl.value = ""
        _imageUrls.value = emptyList()
        _selectedImageUris.value = emptyList()
    }

    fun addProduct(imageBytes: List<ByteArray>?) {
        viewModelScope.launch {
            _isLoading.value = true
            val product = buildProduct()
            val result = productRepository.addProduct(product, imageBytes)
            result.onSuccess {
                _message.value = context.getString(R.string.str_thêm_sản_phẩm_thành_efe11c)
                resetForm()
            }.onFailure {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun updateProduct(imageBytes: List<ByteArray>?) {
        viewModelScope.launch {
            _isLoading.value = true
            val productId = _editingProductId.value ?: return@launch
            val product = buildProduct().copy(id = productId)
            val result = productRepository.updateProduct(product, imageBytes)
            result.onSuccess {
                _message.value = context.getString(R.string.str_cập_nhật_sản_phẩm_802850)
                resetForm()
            }.onFailure {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = productRepository.deleteProduct(productId)
            result.onSuccess {
                _message.value = context.getString(R.string.str_xóa_sản_phẩm_thành_85349f)
            }.onFailure {
                _message.value = "${context.getString(R.string.str_error_prefix)}: ${it.message}"
            }
            _isLoading.value = false
        }
    }

    private fun buildProduct(): Product {
        return Product(
            id = _editingProductId.value ?: UUID.randomUUID().toString(),
            name = _name.value,
            description = _description.value,
            price = _price.value.toDoubleOrNull() ?: 0.0,
            originalPrice = _originalPrice.value.toDoubleOrNull() ?: 0.0,
            discountPrice = _discountPrice.value.toDoubleOrNull(),
            imageUrl = _imageUrl.value,
            imageUrls = _imageUrls.value,
            category = _category.value,
            brand = _brand.value,
            rating = 0f,
            stockCount = _stockCount.value.toIntOrNull() ?: 0,
            barcode = _barcode.value.ifBlank { null }
        )
    }
    // ── Flash Sale ──────────────────────────────────────
    fun loadFlashSales() {
        viewModelScope.launch {
            _flashSaleLoading.value = true
            try {
                _flashSales.value = flashSaleRepository.getAllFlashSales()
            } catch (e: Exception) {
                _message.value = e.message
            } finally {
                _flashSaleLoading.value = false
            }
        }
    }

    fun addFlashSale(sale: FlashSale) {
        viewModelScope.launch {
            try {
                val result = flashSaleRepository.addFlashSale(sale)
                result.onSuccess {
                    _message.value = context.getString(R.string.admin_reply_success)
                    loadFlashSales()
                }.onFailure {
                    _message.value = it.message
                }
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }

    fun deleteFlashSale(id: String) {
        viewModelScope.launch {
            try {
                flashSaleRepository.deleteFlashSale(id)
                loadFlashSales()
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }

    fun toggleFlashSaleActive(id: String, active: Boolean) {
        viewModelScope.launch {
            try {
                flashSaleRepository.toggleActive(id, active)
                loadFlashSales()
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }

    // ── Promo Banner CRUD ────────────────────────────────────
    fun loadBanners() {
        viewModelScope.launch {
            _bannerLoading.value = true
            try {
                _banners.value = promoBannerRepository.getAllBanners()
            } catch (e: Exception) {
                _message.value = e.message
            } finally {
                _bannerLoading.value = false
            }
        }
    }

    fun addBanner(banner: PromoBanner) {
        viewModelScope.launch {
            try {
                val result = promoBannerRepository.addBanner(banner)
                result.fold(
                    onSuccess = { loadBanners() },
                    onFailure = { _message.value = it.message }
                )
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }

    fun updateBanner(banner: PromoBanner) {
        viewModelScope.launch {
            try {
                val result = promoBannerRepository.updateBanner(banner)
                result.fold(
                    onSuccess = { loadBanners() },
                    onFailure = { _message.value = it.message }
                )
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }

    fun deleteBanner(id: String) {
        viewModelScope.launch {
            try {
                val result = promoBannerRepository.deleteBanner(id)
                result.fold(
                    onSuccess = { loadBanners() },
                    onFailure = { _message.value = it.message }
                )
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }

    fun toggleBannerActive(id: String, active: Boolean) {
        viewModelScope.launch {
            try {
                promoBannerRepository.toggleActive(id, active)
                loadBanners()
            } catch (e: Exception) {
                _message.value = e.message
            }
        }
    }
}

data class OrderStatusStat(
    val status: com.example.aishoppingassistant.domain.model.OrderStatus,
    val count: Int,
    val totalAmount: Double
)

data class TopProduct(
    val name: String,
    val soldCount: Int,
    val revenue: Double
)

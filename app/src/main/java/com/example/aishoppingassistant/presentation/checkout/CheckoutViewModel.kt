package com.example.aishoppingassistant.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.*
import com.example.aishoppingassistant.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import android.util.Log
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val couponRepository: CouponRepository,
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    // ── State ─────────────────────────────────────────────────

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    private val _selectedAddress = MutableStateFlow<Address?>(null)
    val selectedAddress: StateFlow<Address?> = _selectedAddress

    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    val addresses: StateFlow<List<Address>> = _addresses

    private val _selectedShippingMethod = MutableStateFlow(ShippingMethod.STANDARD)
    val selectedShippingMethod: StateFlow<ShippingMethod> = _selectedShippingMethod

    private val _selectedPaymentMethod = MutableStateFlow(PaymentMethod.COD)
    val selectedPaymentMethod: StateFlow<PaymentMethod> = _selectedPaymentMethod

    private val _couponCode = MutableStateFlow("")
    val couponCode: StateFlow<String> = _couponCode

    private val _appliedCoupon = MutableStateFlow<AppliedCoupon?>(null)
    val appliedCoupon: StateFlow<AppliedCoupon?> = _appliedCoupon

    private val _couponError = MutableStateFlow<String?>(null)
    val couponError: StateFlow<String?> = _couponError

    private val _currentStep = MutableStateFlow(0)
    val currentStep: StateFlow<Int> = _currentStep

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder: StateFlow<Boolean> = _isPlacingOrder

    private val _orderSuccessId = MutableStateFlow<String?>(null)
    val orderSuccessId: StateFlow<String?> = _orderSuccessId

    private val _orderError = MutableStateFlow<String?>(null)
    val orderError: StateFlow<String?> = _orderError

    // ── Computed ──────────────────────────────────────────────

    val subtotal: StateFlow<Double> = _cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val shippingFee: StateFlow<Double> = _selectedShippingMethod
        .map { it.fee }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val discountAmount: StateFlow<Double> = _appliedCoupon
        .map { it?.discountAmount ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val total: StateFlow<Double> = combine(subtotal, shippingFee, discountAmount) { st, sf, dc ->
        maxOf(0.0, st + sf - dc)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val itemCount: StateFlow<Int> = _cartItems.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ── Init ──────────────────────────────────────────────────

    init {
        loadCart()
        loadAddresses()
        loadAvailableCoupons()
    }

    // ── Currency Format ───────────────────────────────────────

    fun formatCurrency(amount: Double): String {
        val fmt = DecimalFormat("#,###")
        return "${fmt.format(amount).replace(',', '.')}đ"
    }

    // ── Cart ──────────────────────────────────────────────────

    fun loadCart() {
        viewModelScope.launch {
            cartRepository.getCartItems().collect { items ->
                _cartItems.value = items
            }
        }
    }

    // ── Addresses ─────────────────────────────────────────────

    fun loadAddresses() {
        // Load hardcoded demo addresses for now; in production
        // this would fetch from a backend or local DB.
        _addresses.value = listOf(
            Address(
                id = "addr1",
                name = "Nguyen Van A",
                phone = "(+84) 912 345 678",
                street = "123 Le Loi Street",
                district = "District 1",
                city = "Ho Chi Minh City",
                isDefault = true
            ),
            Address(
                id = "addr2",
                name = "Nguyen Van B",
                phone = "(+84) 987 654 321",
                street = "45 Nguyen Hue Street",
                district = "District 1",
                city = "Ho Chi Minh City",
                isDefault = false
            )
        )
        if (_selectedAddress.value == null) {
            _selectedAddress.value = _addresses.value.firstOrNull()
        }
    }

    fun selectAddress(address: Address) {
        _selectedAddress.value = address
    }

    fun addNewAddress(address: Address) {
        val newList = if (address.isDefault) {
            _addresses.value.map { it.copy(isDefault = false) } + address
        } else {
            _addresses.value + address
        }
        _addresses.value = newList
        _selectedAddress.value = address
    }

    // ── Shipping Method ───────────────────────────────────────

    fun selectShippingMethod(method: ShippingMethod) {
        _selectedShippingMethod.value = method
    }

    // ── Payment Method ────────────────────────────────────────

    fun selectPaymentMethod(method: PaymentMethod) {
        _selectedPaymentMethod.value = method
    }

    // ── Coupon ────────────────────────────────────────────────

    private val _availableCoupons = MutableStateFlow<List<Coupon>>(emptyList())
    val availableCoupons: StateFlow<List<Coupon>> = _availableCoupons

    fun setCouponCode(code: String) {
        _couponCode.value = code
        _couponError.value = null
    }

    fun applyCoupon() {
        val code = _couponCode.value.trim()
        if (code.isEmpty()) {
            _couponError.value = "Vui lòng nhập mã giảm giá"
            return
        }
        viewModelScope.launch {
            couponRepository.applyCoupon(code, subtotal.value)
                .onSuccess { result ->
                    if (result.isValid) {
                        _appliedCoupon.value = AppliedCoupon(
                            code = result.couponCode,
                            discountAmount = result.discountAmount,
                            description = result.message
                        )
                        _couponCode.value = ""
                        _couponError.value = null
                    } else {
                        _couponError.value = result.message
                    }
                }
                .onFailure { e ->
                    _couponError.value = e.message ?: "Lỗi áp dụng mã giảm giá"
                }
        }
    }

    fun selectCoupon(coupon: Coupon) {
        // Validate minimum order value
        val cartSubtotal = subtotal.value
        if (cartSubtotal < coupon.minOrderValue) {
            _couponError.value = "Đơn tối thiểu ${formatCurrency(coupon.minOrderValue)} để áp dụng mã này"
            _appliedCoupon.value = null
            return
        }
        _couponCode.value = coupon.code
        applyCoupon()
    }

    fun clearCoupon() {
        _appliedCoupon.value = null
        _couponCode.value = ""
        _couponError.value = null
    }

    fun loadAvailableCoupons() {
        viewModelScope.launch {
            try {
                val coupons = couponRepository.getAvailableCoupons()
                _availableCoupons.value = coupons.ifEmpty { getFallbackCoupons() }
            } catch (e: Exception) {
                Log.e("CheckoutVM", "Failed to load coupons from Firestore, using fallback", e)
                _availableCoupons.value = getFallbackCoupons()
            }
        }
    }

    private fun getFallbackCoupons(): List<Coupon> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return listOf(
            Coupon(
                id = "fb_welcome10", code = "WELCOME10",
                description = "Giảm 10% cho đơn hàng đầu tiên",
                discountType = DiscountType.PERCENTAGE, discountValue = 10.0,
                minOrderValue = 0.0, maxDiscount = 100000.0,
                expiryDate = sdf.parse("2026-12-31")!!.time,
                usageLimit = 1000, usedCount = 0, isActive = true, createdAt = System.currentTimeMillis()
            ),
            Coupon(
                id = "fb_sale50", code = "SALE50",
                description = "Giảm 50.000đ cho mọi đơn hàng",
                discountType = DiscountType.FIXED, discountValue = 50000.0,
                minOrderValue = 200000.0, maxDiscount = null,
                expiryDate = sdf.parse("2026-09-30")!!.time,
                usageLimit = 500, usedCount = 0, isActive = true, createdAt = System.currentTimeMillis()
            ),
            Coupon(
                id = "fb_freeship", code = "FREESHIP",
                description = "Miễn phí vận chuyển toàn quốc",
                discountType = DiscountType.FIXED, discountValue = 30000.0,
                minOrderValue = 0.0, maxDiscount = null,
                expiryDate = sdf.parse("2026-12-31")!!.time,
                usageLimit = 2000, usedCount = 0, isActive = true, createdAt = System.currentTimeMillis()
            ),
            Coupon(
                id = "fb_vip20", code = "VIP20",
                description = "Ưu đãi đặc biệt cho khách hàng VIP",
                discountType = DiscountType.PERCENTAGE, discountValue = 20.0,
                minOrderValue = 500000.0, maxDiscount = 200000.0,
                expiryDate = sdf.parse("2026-12-31")!!.time,
                usageLimit = 300, usedCount = 0, isActive = true, createdAt = System.currentTimeMillis()
            ),
            Coupon(
                id = "fb_summer15", code = "SUMMER15",
                description = "Khuyến mãi mùa hè 2026",
                discountType = DiscountType.PERCENTAGE, discountValue = 15.0,
                minOrderValue = 300000.0, maxDiscount = 150000.0,
                expiryDate = sdf.parse("2026-08-31")!!.time,
                usageLimit = 100, usedCount = 0, isActive = true, createdAt = System.currentTimeMillis()
            )
        )
    }

    // ── Place Order ───────────────────────────────────────────

    fun placeOrder() {
        val address = _selectedAddress.value
        if (address == null) {
            _orderError.value = "Vui lòng chọn địa chỉ giao hàng"
            return
        }
        if (_cartItems.value.isEmpty()) {
            _orderError.value = "Giỏ hàng trống"
            return
        }

        val userId = authRepository.getCurrentUserId()
        if (userId == null) {
            _orderError.value = "Vui lòng đăng nhập để đặt hàng"
            return
        }

        viewModelScope.launch {
            _isPlacingOrder.value = true
            _orderError.value = null

            val orderItems = _cartItems.value.map { item ->
                OrderItem(
                    productId = item.productId,
                    productName = item.name,
                    quantity = item.quantity,
                    price = item.price
                )
            }

            val fullAddress = "${address.street}, ${address.district}, ${address.city}"
            val paymentLabel = when (_selectedPaymentMethod.value) {
                PaymentMethod.COD -> "COD"
                PaymentMethod.MOMO -> "MoMo"
                PaymentMethod.ZALOPAY -> "ZaloPay"
                PaymentMethod.CARD -> "Credit Card"
            }

            orderRepository.createOrder(userId, orderItems, fullAddress, paymentLabel)
                .onSuccess { order ->
                    // Update stock
                    for (item in _cartItems.value) {
                        val product = productRepository.getProductById(item.productId)
                        if (product != null) {
                            productRepository.updateStock(
                                item.productId,
                                maxOf(0, product.stockCount - item.quantity)
                            )
                        }
                    }
                    cartRepository.clearCart()
                    _orderSuccessId.value = order.orderId
                    _isPlacingOrder.value = false
                }
                .onFailure { e ->
                    _orderError.value = e.message ?: "Đặt hàng thất bại"
                    _isPlacingOrder.value = false
                }
        }
    }

    fun clearOrderResult() {
        _orderSuccessId.value = null
        _orderError.value = null
    }

    fun placeOrderWithData(
        items: List<CartItem>,
        address: String,
        method: String,
        orderId: String? = null
    ) {
        val userId = authRepository.getCurrentUserId() ?: run {
            _orderError.value = "Vui lòng đăng nhập"
            return
        }

        viewModelScope.launch {
            _isPlacingOrder.value = true
            _orderError.value = null

            val orderItems = items.map { item ->
                OrderItem(
                    productId = item.productId,
                    productName = item.name,
                    quantity = item.quantity,
                    price = item.price
                )
            }

            // COD -> pending; online wallets (MoMo/ZaloPay) -> paid (đã thanh toán qua gateway)
            val paymentStatus = if (method == "COD") "pending" else "paid"

            orderRepository.createOrder(userId, orderItems, address, method, paymentStatus, orderId)
                .onSuccess { order ->
                    for (item in items) {
                        val product = productRepository.getProductById(item.productId)
                        if (product != null) {
                            productRepository.updateStock(
                                item.productId,
                                maxOf(0, product.stockCount - item.quantity)
                            )
                        }
                    }
                    cartRepository.clearCart()
                    _orderSuccessId.value = order.orderId
                    _isPlacingOrder.value = false
                }
                .onFailure { e ->
                    _orderError.value = e.message ?: "Đặt hàng thất bại"
                    _isPlacingOrder.value = false
                }
        }
    }
}

package com.example.aishoppingassistant.presentation.cart

import com.example.aishoppingassistant.R
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.CartItem
import com.example.aishoppingassistant.domain.model.Product
import com.example.aishoppingassistant.domain.model.Promo
import com.example.aishoppingassistant.domain.model.Voucher
import com.example.aishoppingassistant.domain.repository.PromoRepository
import com.example.aishoppingassistant.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getCartItemsUseCase: GetCartItemsUseCase,
    private val getCartTotalUseCase: GetCartTotalUseCase,
    private val getCartCountUseCase: GetCartCountUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val updateCartQuantityUseCase: UpdateCartQuantityUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
    private val clearCartUseCase: ClearCartUseCase,
    private val promoRepository: PromoRepository,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase
) : ViewModel() {

    val cartItems = getCartItemsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartTotal = getCartTotalUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartCount = getCartCountUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ─── Promo & Voucher state ───

    private val _appliedPromo = MutableStateFlow<Promo?>(null)
    val appliedPromo: StateFlow<Promo?> = _appliedPromo.asStateFlow()

    private val _appliedVoucher = MutableStateFlow<Voucher?>(null)
    val appliedVoucher: StateFlow<Voucher?> = _appliedVoucher.asStateFlow()

    private val _discountAmount = MutableStateFlow(0.0)
    val discountAmount: StateFlow<Double> = _discountAmount.asStateFlow()

    private val _finalTotal = MutableStateFlow(0.0)
    val finalTotal: StateFlow<Double> = _finalTotal.asStateFlow()

    private val _availableVouchers = MutableStateFlow<List<Voucher>>(emptyList())
    val availableVouchers: StateFlow<List<Voucher>> = _availableVouchers.asStateFlow()

    private val _promoMessage = MutableStateFlow<String?>(null)
    val promoMessage: StateFlow<String?> = _promoMessage.asStateFlow()

    // ─── Cart actions ───

    fun addItem(product: Product) {
        viewModelScope.launch {
            addToCartUseCase(product, 1)
        }
    }

    fun increaseQuantity(item: CartItem) {
        viewModelScope.launch {
            updateCartQuantityUseCase(item.productId, item.quantity + 1)
        }
    }

    fun decreaseQuantity(item: CartItem) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                updateCartQuantityUseCase(item.productId, item.quantity - 1)
            } else {
                removeFromCartUseCase(item.productId)
            }
        }
    }

    fun removeItem(productId: String) {
        viewModelScope.launch { removeFromCartUseCase(productId) }
    }

    fun clearCart() {
        viewModelScope.launch { clearCartUseCase() }
    }

    // ─── Promo & Voucher actions ───

    fun applyPromoCode(code: String) {
        viewModelScope.launch {
            _promoMessage.value = null
            val result = promoRepository.validatePromoCode(code.trim().uppercase())
            result.onSuccess { promo ->
                val cartTotal = cartTotal.value
                if (promo.minOrder > 0 && cartTotal < promo.minOrder) {
                    _promoMessage.value = "${context.getString(R.string.str_min_order)} \$${promo.minOrder}"
                    return@launch
                }
                _appliedPromo.value = promo
                _appliedVoucher.value = null
                calculateDiscount()
                _promoMessage.value = "${context.getString(R.string.str_promo_applied)} ${promo.code}"
            }.onFailure { e ->
                _promoMessage.value = e.message ?: context.getString(R.string.str_mã_không_hợp_lệ_269bf4)
            }
        }
    }

    fun applyVoucher(voucher: Voucher) {
        _appliedVoucher.value = voucher
        _appliedPromo.value = null
        calculateDiscount()
    }

    fun removePromo() {
        _appliedPromo.value = null
        _promoMessage.value = null
        calculateDiscount()
    }

    fun removeVoucher() {
        _appliedVoucher.value = null
        calculateDiscount()
    }

    fun loadVouchers() {
        viewModelScope.launch {
            val userId = getCurrentUserIdUseCase() ?: ""
            _availableVouchers.value = promoRepository.getAvailableVouchers(userId)
        }
    }

    // ─── Private helpers ───

    private fun calculateDiscount() {
        val cartTotal = cartTotal.value
        var discount = 0.0

        _appliedPromo.value?.let { promo ->
            discount += when (promo.discountType) {
                "percentage" -> minOf(cartTotal * promo.discountValue / 100.0, promo.maxDiscount)
                "fixed" -> minOf(promo.discountValue, cartTotal)
                else -> 0.0
            }
        }

        _appliedVoucher.value?.let { voucher ->
            discount += when (voucher.discountType) {
                "percentage" -> minOf(cartTotal * voucher.discountValue / 100.0, voucher.maxDiscount)
                "fixed" -> minOf(voucher.discountValue, cartTotal)
                else -> 0.0
            }
        }

        _discountAmount.value = minOf(discount, cartTotal)
        _finalTotal.value = maxOf(cartTotal - discount, 0.0)
    }
}

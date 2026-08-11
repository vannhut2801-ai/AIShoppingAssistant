package com.example.aishoppingassistant.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Coupon
import com.example.aishoppingassistant.domain.model.DiscountType
import com.example.aishoppingassistant.domain.repository.CouponRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CouponViewModel @Inject constructor(
    private val couponRepository: CouponRepository
) : ViewModel() {

    private val _coupons = MutableStateFlow<List<Coupon>>(emptyList())
    val coupons: StateFlow<List<Coupon>> = _coupons.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // Form fields
    private val _formCode = MutableStateFlow("")
    val formCode = _formCode.asStateFlow()

    private val _formDescription = MutableStateFlow("")
    val formDescription = _formDescription.asStateFlow()

    private val _formDiscountType = MutableStateFlow(DiscountType.PERCENTAGE)
    val formDiscountType = _formDiscountType.asStateFlow()

    private val _formDiscountValue = MutableStateFlow("")
    val formDiscountValue = _formDiscountValue.asStateFlow()

    private val _formMinOrderValue = MutableStateFlow("")
    val formMinOrderValue = _formMinOrderValue.asStateFlow()

    private val _formMaxDiscount = MutableStateFlow("")
    val formMaxDiscount = _formMaxDiscount.asStateFlow()

    private val _formExpiryDate = MutableStateFlow("")
    val formExpiryDate = _formExpiryDate.asStateFlow()

    private val _formUsageLimit = MutableStateFlow("")
    val formUsageLimit = _formUsageLimit.asStateFlow()

    private val _editingCoupon = MutableStateFlow<Coupon?>(null)
    val editingCoupon: StateFlow<Coupon?> = _editingCoupon.asStateFlow()

    init { loadCoupons() }

    fun loadCoupons() {
        viewModelScope.launch {
            _isLoading.value = true
            _coupons.value = couponRepository.getAllCoupons()
            _isLoading.value = false
        }
    }

    fun setFormField(field: String, value: String) {
        when (field) {
            "code" -> _formCode.value = value
            "description" -> _formDescription.value = value
            "discountValue" -> _formDiscountValue.value = value
            "minOrderValue" -> _formMinOrderValue.value = value
            "maxDiscount" -> _formMaxDiscount.value = value
            "expiryDate" -> _formExpiryDate.value = value
            "usageLimit" -> _formUsageLimit.value = value
        }
    }

    fun setFormDiscountType(type: DiscountType) {
        _formDiscountType.value = type
    }

    fun startEdit(coupon: Coupon) {
        _editingCoupon.value = coupon
        _formCode.value = coupon.code
        _formDescription.value = coupon.description
        _formDiscountType.value = coupon.discountType
        _formDiscountValue.value = coupon.discountValue.toString()
        _formMinOrderValue.value = coupon.minOrderValue.toString()
        _formMaxDiscount.value = coupon.maxDiscount?.toString() ?: ""
        _formExpiryDate.value = coupon.expiryDate.toString()
        _formUsageLimit.value = coupon.usageLimit.toString()
    }

    fun startAdd() {
        _editingCoupon.value = null
        _formCode.value = ""
        _formDescription.value = ""
        _formDiscountType.value = DiscountType.PERCENTAGE
        _formDiscountValue.value = ""
        _formMinOrderValue.value = ""
        _formMaxDiscount.value = ""
        _formExpiryDate.value = ""
        _formUsageLimit.value = ""
    }

    fun resetEditing() {
        _editingCoupon.value = null
    }

    fun saveCoupon() {
        viewModelScope.launch {
            val code = _formCode.value.trim()
            val desc = _formDescription.value.trim()
            if (code.isBlank()) {
                _message.value = "Coupon code is required"
                return@launch
            }
            val discountVal = _formDiscountValue.value.toDoubleOrNull() ?: 0.0
            val minOrder = _formMinOrderValue.value.toDoubleOrNull() ?: 0.0
            val maxDiscount = _formMaxDiscount.value.toDoubleOrNull()
            val expiry = _formExpiryDate.value.toLongOrNull() ?: 0L
            val usageLimit = _formUsageLimit.value.toIntOrNull() ?: 0

            val existing = _editingCoupon.value
            if (existing != null) {
                val result = couponRepository.updateCoupon(existing.copy(
                    code = code,
                    description = desc,
                    discountType = _formDiscountType.value,
                    discountValue = discountVal,
                    minOrderValue = minOrder,
                    maxDiscount = maxDiscount,
                    expiryDate = expiry,
                    usageLimit = usageLimit
                ))
                result.onSuccess {
                    _message.value = "Coupon updated"
                    loadCoupons()
                    resetEditing()
                }.onFailure { _message.value = it.message }
            } else {
                val result = couponRepository.addCoupon(Coupon(
                    code = code,
                    description = desc,
                    discountType = _formDiscountType.value,
                    discountValue = discountVal,
                    minOrderValue = minOrder,
                    maxDiscount = maxDiscount,
                    expiryDate = expiry,
                    usageLimit = usageLimit
                ))
                result.onSuccess {
                    _message.value = "Coupon created"
                    loadCoupons()
                    startAdd()
                }.onFailure { _message.value = it.message }
            }
        }
    }

    fun deleteCoupon(couponId: String) {
        viewModelScope.launch {
            couponRepository.deleteCoupon(couponId)
                .onSuccess {
                    _message.value = "Coupon deleted"
                    loadCoupons()
                }
                .onFailure { _message.value = it.message }
        }
    }

    fun toggleActive(coupon: Coupon) {
        viewModelScope.launch {
            couponRepository.updateCoupon(coupon.copy(isActive = !coupon.isActive))
                .onSuccess { loadCoupons() }
                .onFailure { _message.value = it.message }
        }
    }

    fun clearMessage() { _message.value = null }
}

package com.example.aishoppingassistant.presentation.coupon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Coupon
import com.example.aishoppingassistant.domain.model.UserCoupon
import com.example.aishoppingassistant.domain.repository.CouponRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CouponUserViewModel @Inject constructor(
    private val couponRepository: CouponRepository
) : ViewModel() {

    private val _availableCoupons = MutableStateFlow<List<Coupon>>(emptyList())
    val availableCoupons: StateFlow<List<Coupon>> = _availableCoupons.asStateFlow()

    private val _userCoupons = MutableStateFlow<List<UserCoupon>>(emptyList())
    val userCoupons: StateFlow<List<UserCoupon>> = _userCoupons.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun loadCoupons(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _availableCoupons.value = couponRepository.getAvailableCoupons()
            _userCoupons.value = couponRepository.getUserCoupons(userId)
            _isLoading.value = false
        }
    }

    fun claimCoupon(userId: String, couponId: String) {
        viewModelScope.launch {
            couponRepository.claimCoupon(userId, couponId)
                .onSuccess {
                    _message.value = "Đã lưu mã giảm giá"
                    _availableCoupons.value = couponRepository.getAvailableCoupons()
                    _userCoupons.value = couponRepository.getUserCoupons(userId)
                }
                .onFailure { _message.value = it.message }
        }
    }

    fun clearMessage() { _message.value = null }
}

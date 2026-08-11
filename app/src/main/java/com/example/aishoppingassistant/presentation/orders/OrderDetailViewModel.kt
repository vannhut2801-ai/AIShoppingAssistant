package com.example.aishoppingassistant.presentation.orders

import com.example.aishoppingassistant.R
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aishoppingassistant.domain.model.Order
import com.example.aishoppingassistant.domain.model.Review
import com.example.aishoppingassistant.domain.usecase.CancelOrderUseCase
import com.example.aishoppingassistant.domain.usecase.GetOrderByIdUseCase
import com.example.aishoppingassistant.domain.usecase.GetOrderReviewsUseCase
import com.example.aishoppingassistant.domain.usecase.SubmitReviewUseCase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getOrderByIdUseCase: GetOrderByIdUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val submitReviewUseCase: SubmitReviewUseCase,
    private val getOrderReviewsUseCase: GetOrderReviewsUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _order = MutableStateFlow<Order?>(null)
    val order: StateFlow<Order?> = _order.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _cancelResult = MutableSharedFlow<CancelResult>()
    val cancelResult: SharedFlow<CancelResult> = _cancelResult.asSharedFlow()

    // Review state
    private val _reviewRating = MutableStateFlow(0f)
    val reviewRating: StateFlow<Float> = _reviewRating.asStateFlow()

    private val _reviewComment = MutableStateFlow("")
    val reviewComment: StateFlow<String> = _reviewComment.asStateFlow()

    private val _isSubmittingReview = MutableStateFlow(false)
    val isSubmittingReview: StateFlow<Boolean> = _isSubmittingReview.asStateFlow()

    private val _reviewResult = MutableSharedFlow<ReviewResult>()
    val reviewResult: SharedFlow<ReviewResult> = _reviewResult.asSharedFlow()

    private val _hasReviewed = MutableStateFlow(false)
    val hasReviewed: StateFlow<Boolean> = _hasReviewed.asStateFlow()

    fun loadOrder(orderId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _order.value = getOrderByIdUseCase(orderId)
            _isLoading.value = false
            checkIfReviewed(orderId)
        }
    }

    fun cancelOrder() {
        val currentOrder = _order.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            cancelOrderUseCase(currentOrder)
                .onSuccess {
                    _order.value = getOrderByIdUseCase(currentOrder.orderId)
                    _cancelResult.emit(CancelResult.Success)
                }
                .onFailure { e ->
                    _cancelResult.emit(CancelResult.Error(e.message ?: context.getString(R.string.str_hủy_đơn_hàng_thất_b8cf19)))
                }
            _isLoading.value = false
        }
    }

    fun updateRating(rating: Float) {
        _reviewRating.value = rating
    }

    fun updateComment(comment: String) {
        _reviewComment.value = comment
    }

    fun submitReview(imageUris: List<android.net.Uri> = emptyList()) {
        val currentOrder = _order.value ?: return
        val rating = _reviewRating.value
        if (rating < 1f) return

        val uriStrings = imageUris.map { it.toString() }

        viewModelScope.launch {
            _isSubmittingReview.value = true
            // Submit a review for each product in the order
            var hasError = false
            for (item in currentOrder.items) {
                val review = Review(
                    orderId = currentOrder.orderId,
                    productId = item.productId,
                    userId = currentOrder.userId,
                    userName = firebaseAuth.currentUser?.displayName ?: "",
                    rating = rating,
                    comment = _reviewComment.value
                )
                submitReviewUseCase(review, uriStrings)
                    .onFailure {
                        hasError = true
                    }
            }
            _isSubmittingReview.value = false
            if (hasError) {
                _reviewResult.emit(ReviewResult.Error(context.getString(R.string.str_gửi_đánh_giá_thất_e9bf93)))
            } else {
                _hasReviewed.value = true
                _reviewResult.emit(ReviewResult.Success)
            }
        }
    }

    private suspend fun checkIfReviewed(orderId: String) {
        val reviews = getOrderReviewsUseCase(orderId)
        _hasReviewed.value = reviews.isNotEmpty()
    }

    sealed class CancelResult {
        data object Success : CancelResult()
        data class Error(val message: String) : CancelResult()
    }

    sealed class ReviewResult {
        data object Success : ReviewResult()
        data class Error(val message: String) : ReviewResult()
    }
}

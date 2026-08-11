package com.example.aishoppingassistant.domain.usecase

import com.example.aishoppingassistant.domain.model.Review
import com.example.aishoppingassistant.domain.repository.ReviewRepository
import javax.inject.Inject

class SubmitReviewUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    suspend operator fun invoke(review: Review, imageUris: List<String> = emptyList()): Result<Unit> {
        if (review.rating < 1f || review.rating > 5f) {
            return Result.failure(IllegalArgumentException("Rating must be between 1 and 5"))
        }
        return repository.submitReview(review, imageUris)
    }
}

class GetUserReviewsUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    suspend operator fun invoke(userId: String): List<Review> {
        return repository.getUserReviews(userId)
    }
}

class GetOrderReviewsUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    suspend operator fun invoke(orderId: String): List<Review> {
        return repository.getOrderReviews(orderId)
    }
}

class GetProductReviewsUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    suspend operator fun invoke(productId: String): List<Review> {
        return repository.getProductReviews(productId)
    }
}

class GetAllReviewsUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    suspend operator fun invoke(): List<Review> {
        return repository.getAllReviews()
    }
}

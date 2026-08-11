package com.example.aishoppingassistant.domain.repository

import com.example.aishoppingassistant.domain.model.Promo
import com.example.aishoppingassistant.domain.model.Voucher

interface PromoRepository {
    suspend fun validatePromoCode(code: String): Result<Promo>
    suspend fun getAvailableVouchers(userId: String): List<Voucher>
}

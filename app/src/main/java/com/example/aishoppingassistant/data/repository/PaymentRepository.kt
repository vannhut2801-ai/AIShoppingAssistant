package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PaymentRepository (P0.2)
 *
 * Giao tiếp với Cloud Functions (giữ key & tạo chữ ký) để tạo thanh toán thật:
 *  - MoMo: Web Payment → Cloud Function trả payUrl, app mở WebView
 *  - ZaloPay: Gateway → Cloud Function tạo đơn, trả orderUrl, app mở WebView
 *
 * KHÔNG bao giờ nhúng secret key vào app — chữ ký chỉ sinh ở Cloud Function.
 */
@Singleton
class PaymentRepository @Inject constructor() {

    data class MoMoPaymentResult(
        val payUrl: String,
        val requestId: String,
        val orderId: String,
        val raw: String
    )

    data class ZaloPayOrderResult(
        val orderUrl: String,
        val appTransId: String,
        val orderId: String,
        val raw: String
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val baseUrl = BuildConfig.CLOUD_FUNCTIONS_BASE_URL

    /**
     * Tạo giao dịch MoMo (Web Payment).
     * Cloud Function "momoSign" giữ MOMO_SECRET_KEY, tạo signature & gọi MoMo API,
     * trả về { payUrl, requestId, orderId }.
     */
    suspend fun createMoMoPayment(
        amount: Long,
        orderId: String,
        orderInfo: String,
        redirectUrl: String = "https://ai-shopping-assistant.web.app/payment-result"
    ): Result<MoMoPaymentResult> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("amount", amount)
                put("orderId", orderId)
                put("orderInfo", orderInfo)
                put("redirectUrl", redirectUrl)
            }
            val result = callCloudFunction("momoSign", payload)
            val payUrl = result.optString("payUrl")
            if (payUrl.isEmpty()) {
                error("Không nhận được payUrl từ MoMo: ${result.toString()}")
            }
            Result.success(
                MoMoPaymentResult(
                    payUrl = payUrl,
                    requestId = result.optString("requestId", orderId),
                    orderId = orderId,
                    raw = result.toString()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Tạo đơn hàng ZaloPay Gateway.
     * Cloud Function "zalopaySign" giữ ZALOPAY_KEY1, sinh appTransId/appTime/mac,
     * gọi ZaloPay API và trả về { orderUrl, appTransId, orderId }.
     */
    suspend fun createZaloPayOrder(
        amount: Long,
        orderId: String,
        description: String,
        redirectUrl: String = "https://ai-shopping-assistant.web.app/payment-result"
    ): Result<ZaloPayOrderResult> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("amount", amount)
                put("orderId", orderId)
                put("description", description)
                put("redirectUrl", redirectUrl)
            }
            val result = callCloudFunction("zalopaySign", payload)
            val orderUrl = result.optString("orderUrl").ifEmpty { result.optString("order_url") }
            if (orderUrl.isEmpty()) {
                error("Không nhận được orderUrl từ ZaloPay: ${result.toString()}")
            }
            Result.success(
                ZaloPayOrderResult(
                    orderUrl = orderUrl,
                    appTransId = result.optString("appTransId").ifEmpty { result.optString("app_trans_id") },
                    orderId = orderId,
                    raw = result.toString()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Xác minh callback ZaloPay (mac với key2) — dùng khi app nhận deep link từ ZaloPay.
     */
    suspend fun verifyZaloPayCallback(data: String, mac: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("data", data)
                    put("mac", mac)
                }
                val result = callCloudFunction("zalopayVerify", payload)
                Result.success(result.optBoolean("valid", false))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Gọi Cloud Function dạng https.onCall: POST { "data": {...} } → { "result": {...} }
     */
    private fun callCloudFunction(name: String, data: JSONObject): JSONObject {
        val url = "$baseUrl/$name"
        val requestBody = JSONObject().put("data", data).toString()
            .toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("Content-Type", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
            val bodyText = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("Cloud Function $name thất bại (${response.code}): $bodyText")
            }
            val json = JSONObject(bodyText)
            if (json.has("error")) {
                val err = json.optJSONObject("error")
                error("Cloud Function $name lỗi: ${err?.optString("message") ?: json.getString("error")}")
            }
            return json.optJSONObject("result") ?: json
        }
    }
}

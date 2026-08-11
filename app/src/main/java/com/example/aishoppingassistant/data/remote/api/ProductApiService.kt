package com.example.aishoppingassistant.data.remote.api

import com.example.aishoppingassistant.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ProductApiService {

    @POST("orders")
    suspend fun createOrder(@Body request: OrderRequest): Response<OrderResponse>

    @GET("orders/{orderId}")
    suspend fun getOrderStatus(@Path("orderId") orderId: String): Response<OrderResponse>

    @GET("orders/user/{userId}")
    suspend fun getUserOrders(@Path("userId") userId: String): Response<List<OrderResponse>>
}

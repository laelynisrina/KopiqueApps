package com.example.kopiqueapps.core.data

import com.example.kopiqueapps.core.Order
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface KopiqueApiService {
    @GET("orders")
    suspend fun getOrders(): List<Order>

    @POST("orders")
    suspend fun createOrder(@Body order: Order): Response<Unit>
}
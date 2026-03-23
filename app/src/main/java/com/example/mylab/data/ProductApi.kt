package com.example.mylab.data

import com.example.mylab.domain.Product
import retrofit2.http.GET

interface ProductApi {
    @GET("products")
    suspend fun getProducts(): List<Product>
}
package com.example.mylab.data

import com.example.mylab.domain.Product
import com.example.mylab.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ProductRepository(private val dao: ProductDao) {

    private val api: ProductApi = Retrofit.Builder()
        .baseUrl("https://fakestoreapi.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ProductApi::class.java)

    fun getProducts(): Flow<Result<List<Product>>> = flow {
        emit(Result.Loading)

        val cachedProducts = dao.getAll().map { it.toDomain() }
        if (cachedProducts.isNotEmpty()) {
            emit(Result.Success(cachedProducts))
        }

        try {
            val remoteProducts = api.getProducts()
            dao.clearAll()
            dao.insertAll(remoteProducts.map { it.toEntity() })
            emit(Result.Success(remoteProducts))
        } catch (e: Exception) {
            if (cachedProducts.isEmpty()) {
                emit(Result.Error("Ошибка сети. Проверьте подключение."))
            }
        }
    }
}
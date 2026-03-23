package com.example.mylab.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mylab.domain.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val image: String
) {
    fun toDomain() = Product(id, title, price, image)
}

fun Product.toEntity() = ProductEntity(id, title, price, image)
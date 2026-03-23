package com.example.mylab.presentation

import com.example.mylab.domain.Product

data class ProductUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val errorMessage: String? = null,
    val searchQuery: String = ""
)

sealed class ProductEvent {
    object LoadProducts : ProductEvent()
    data class OnSearchQueryChanged(val query: String) : ProductEvent()
}
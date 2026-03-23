package com.example.mylab.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(viewModel: ProductViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsState()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            ProductListScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onProductClick = { id -> navController.navigate("detail/$id") }
            )
        }
        composable("detail/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")?.toIntOrNull()
            val product = state.products.find { it.id == productId }
            ProductDetailScreen(product, onBack = { navController.popBackStack() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    state: ProductUiState,
    onEvent: (ProductEvent) -> Unit,
    onProductClick: (Int) -> Unit
) {
    var localSearch by rememberSaveable { mutableStateOf(state.searchQuery) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Каталог товаров") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = localSearch,
                onValueChange = {
                    localSearch = it
                    onEvent(ProductEvent.OnSearchQueryChanged(it))
                },
                label = { Text("Поиск (демо)") },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            if (state.isLoading && state.products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.errorMessage != null && state.products.isEmpty()) {
                Text(text = state.errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.products) { product ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .clickable { onProductClick(product.id) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = product.title, style = MaterialTheme.typography.titleMedium)
                                Text(text = "${product.price} $", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(product: com.example.mylab.domain.Product?, onBack: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Детали") }, navigationIcon = {
            Button(onClick = onBack) { Text("Назад") }
        }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (product != null) {
                Text(text = product.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Цена: ${product.price} $", style = MaterialTheme.typography.titleLarge)
            } else {
                Text("Товар не найден")
            }
        }
    }
}
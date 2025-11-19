package com.example.myapplication


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage

// --- Screen 1: Product List [cite: 23] ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController, viewModel: AppViewModel) {
    val products by viewModel.filteredProducts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val query by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FakeStore") },
                actions = {
                    IconButton(onClick = { navController.navigate("cart") }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            // Search Bar [cite: 28]
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchQueryChanged,
                label = { Text("Search Products") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, null) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(products) { product ->
                        ProductItem(product) {
                            navController.navigate("details/${product.id}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.padding(vertical = 8.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(8.dp)) {
            AsyncImage(
                model = product.image, contentDescription = null,
                modifier = Modifier.height(120.dp).fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
            Text(product.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            Text("$${product.price}", style = MaterialTheme.typography.titleMedium, color = Color.Green)
        }
    }
}

// --- Screen 2: Product Details [cite: 30] ---
@Composable
fun ProductDetailScreen(productId: Int, viewModel: AppViewModel, navController: NavController) {
    // Fetch product (simplified for demo)
    var product by remember { mutableStateOf<Product?>(null) }

    LaunchedEffect(productId) {
        product = viewModel.getProductById(productId)
    }

    product?.let { item ->
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            AsyncImage(
                model = item.image, contentDescription = null,
                modifier = Modifier.height(250.dp).fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(16.dp))
            Text(item.title, style = MaterialTheme.typography.headlineSmall)
            Text(item.category, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Text("$${item.price}", style = MaterialTheme.typography.headlineMedium, color = Color.Green)
            Spacer(Modifier.height(8.dp))
            Text(item.description, style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.addToCart(item)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Cart")
            }
        }
    }
}

// --- Screen 3: Cart Screen [cite: 39] ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: AppViewModel, navController: NavController) {
    val cartItems by viewModel.cartItems.collectAsState()
    val total by viewModel.cartTotal.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Cart") }) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(Modifier.weight(1f)) {
                items(cartItems) { item ->
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(item.image, null, Modifier.size(60.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, maxLines = 1)
                            Text("$${item.price * item.quantity}", color = Color.Green)
                        }
                        IconButton(onClick = { viewModel.decreaseQuantity(item) }) { Icon(Icons.Default.KeyboardArrowDown, null) } // Using Down as Minus placeholder or replace with painterResource
                        Text("${item.quantity}")
                        IconButton(onClick = { viewModel.increaseQuantity(item) }) { Icon(Icons.Default.KeyboardArrowUp, null) }
                    }
                }
            }
            Card(Modifier.fillMaxWidth().padding(16.dp), elevation = CardDefaults.cardElevation(8.dp)) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total:", style = MaterialTheme.typography.headlineSmall)
                    Text("$${String.format("%.2f", total)}", style = MaterialTheme.typography.headlineSmall, color = Color.Green)
                }
            }
        }
    }
}
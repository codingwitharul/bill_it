package com.codingwitharul.bill_it.presentation.ui.home.screens.bill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.SavedStateHandle
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.navigation.NavHostController
import androidx.window.core.layout.WindowWidthSizeClass
import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.arrow_down
import bill_it.composeapp.generated.resources.bell
import bill_it.composeapp.generated.resources.shoes
import bill_it.composeapp.generated.resources.sort
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.model.defaultCategory
import com.codingwitharul.bill_it.presentation.theme.PrimaryBackground
import com.codingwitharul.bill_it.presentation.ui.home.screens.bill.ProductCard
import com.codingwitharul.bill_it.utils.Constants
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject
import kotlin.collections.filter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillScreen(
    windowClass: WindowWidthSizeClass,
    navController: NavHostController,
    onRouteToProduct: (Boolean) -> Unit
) {
    val vm: BillViewModel = koinInject()
    val state = vm.billState.collectAsState()

    var refreshTrigger by remember { mutableStateOf(0) } // Simple trigger for refresh

    val currentBackStackEntry = navController.currentBackStackEntry
    LaunchedEffect(currentBackStackEntry, refreshTrigger) {
        val savedStateHandle: SavedStateHandle? = currentBackStackEntry?.savedStateHandle
        val result = savedStateHandle?.get<Boolean>(Constants.REDIRECT_PRODUCT_URL)

        if (result == true) {
            vm.loadData()
            savedStateHandle.remove<Boolean>(Constants.REDIRECT_PRODUCT_URL)
        }
    }

    if (state.value.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (state.value.categories.isNullOrEmpty() || state.value.products.isNullOrEmpty()) {
        NoDataFound(onRouteToProduct)
    } else {
        BillContent(windowClass, state.value.categories!!, state.value.products!!, onRouteToProduct)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillContent(
    windowClass: WindowWidthSizeClass,
    categories: List<Category>,
    products: List<Product>,
    onRouteToProduct: (Boolean) -> Unit
) {

    var selectedCategory by remember { mutableStateOf(categories.first()) }
    val filteredProducts = if (selectedCategory.name == "All") {
        products
    } else {
        products.filter { it.category == selectedCategory.id }
    }

    val columns = when (windowClass) {
        WindowWidthSizeClass.COMPACT -> GridCells.Fixed(2) // Two columns for mobile
        WindowWidthSizeClass.MEDIUM -> GridCells.Fixed(4) // Two columns for mobile
        else -> GridCells.Adaptive(minSize = 250.dp) // Adaptive for larger screens
    }

    val bottomSheetState = rememberModalBottomSheetState()
    val selectedProductForBilling = rememberSaveable {
        mutableStateMapOf<Product, Int>() // Initial empty map
    }

    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(PrimaryBackground)) {

        Column(modifier = Modifier.fillMaxSize()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                userScrollEnabled = true
            ) {
                item {
                    CategoryChip(
                        defaultCategory,
                        isSelected = defaultCategory == selectedCategory
                    ) {
                        selectedCategory = defaultCategory
                    }
                }
                items(categories) { category ->
                    CategoryChip(category = category, isSelected = category == selectedCategory) {
                        selectedCategory = category
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                NoDataFound(onRouteToProduct)
            } else
                LazyVerticalGrid(
                    columns = columns,
                    modifier = Modifier.fillMaxSize().padding(8.dp)
                ) {
                    items(filteredProducts.size) { index ->
                        val product = filteredProducts[index]
                        ProductCard(product) {
                            if (selectedProductForBilling.get(product) != null) {
                                selectedProductForBilling[product] =
                                    selectedProductForBilling[product]!! + 1
                            } else
                                selectedProductForBilling.put(product, 1)
                        }
                    }
                }
        }
        if (selectedProductForBilling.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
                CartSection(windowClass, selectedProductForBilling)
            }
        }
    }
}

@Composable
fun CartSection(
    windowClass: WindowWidthSizeClass,
    selectedProduct: SnapshotStateMap<Product, Int>
) {
    val filter = selectedProduct.toMap().filter { it.value > 0 }
        .map { (product, value) -> "${product.name} ($value)" }.joinToString(",")
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 300.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Text("Cart", style = MaterialTheme.typography.titleLarge)
        Row {
            Text(filter)
        }
    }
}

@Composable
fun CategoryChip(category: Category, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.clickable {
            onSelect()
        }.padding(horizontal = 12.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.background
        ),
        border = BorderStroke(1.dp, color = Color.LightGray)
    ) {
        Text(
            category.name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun NoDataFound(onRouteToProduct: (Boolean) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "No Data Found", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Image(vectorResource(Res.drawable.bell), "")
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { onRouteToProduct(true) }) {
                Text("Add Product")
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) { // Added missing parameter
    Card(
        modifier = Modifier.padding(4.dp).fillMaxWidth().clickable { onClick() }, // Added padding
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp) // Added elevation
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(Res.drawable.shoes), // Provide a default image
                contentDescription = product.name,
                modifier = Modifier.size(60.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = product.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = "Price: $${product.price}", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun BillingDetailsBottomSheet(product: Product) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Billing Details for ${product.name}",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Icon(
                imageVector = vectorResource(Res.drawable.arrow_down),
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Product: ${product.name}")
            Text(text = "Category: ${product.category}")
            Text(text = "Price: $${product.price}")
            // Add more billing details here as needed
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { /* Handle Add to Bill action */ },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(vectorResource(Res.drawable.sort), contentDescription = "Add to Bill")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add to Bill")
            }
        }
    }
}

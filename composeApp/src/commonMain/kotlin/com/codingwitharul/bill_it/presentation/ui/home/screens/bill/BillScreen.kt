package com.codingwitharul.bill_it.presentation.ui.home.screens.bill

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavHostController
import androidx.window.core.layout.WindowWidthSizeClass
import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.arrow_down
import bill_it.composeapp.generated.resources.arrow_right
import bill_it.composeapp.generated.resources.bell
import bill_it.composeapp.generated.resources.cart
import bill_it.composeapp.generated.resources.close
import bill_it.composeapp.generated.resources.delete
import bill_it.composeapp.generated.resources.offer
import bill_it.composeapp.generated.resources.sort
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.model.defaultCategory
import com.codingwitharul.bill_it.presentation.components.AppTopAppBar
import com.codingwitharul.bill_it.presentation.theme.PrimaryBackground
import com.codingwitharul.bill_it.presentation.theme.lightSurface
import com.codingwitharul.bill_it.utils.Constants
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject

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
    val isDesktop = windowClass == WindowWidthSizeClass.EXPANDED
    Scaffold(topBar = {
        if (isDesktop.not())
            AppTopAppBar("Dashboard")
    }) {
        Column(modifier = Modifier.fillMaxSize().padding(it)) {
            if (state.value.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.value.categories.isNullOrEmpty() || state.value.products.isNullOrEmpty()) {
                NoDataFound(onRouteToProduct)
            } else {
                BillContent(
                    windowClass,
                    state.value.categories!!,
                    state.value.products!!,
                    onRouteToProduct
                )
            }
        }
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

    var selectedCategory by remember { mutableStateOf(defaultCategory) }
    val filteredProducts = if (selectedCategory == defaultCategory) {
        products
    } else {
        products.filter { it.category == selectedCategory.id }
    }

    val columns = when (windowClass) {
        WindowWidthSizeClass.COMPACT -> GridCells.Fixed(2) // Two columns for mobile
        else -> GridCells.Adaptive(minSize = 250.dp) // Adaptive for larger screens
    }

    val selectedProductForBilling = remember {
        mutableStateMapOf<Product, Int>() // Initial empty map
    }
    val total by remember {
        derivedStateOf { selectedProductForBilling.map { it.value * it.key.price }.sum() }
    }
    val isDesktop = windowClass == WindowWidthSizeClass.EXPANDED

    Box(modifier = Modifier.fillMaxSize().background(PrimaryBackground)) {

        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize().weight(1f)) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .height(48.dp).clip(RoundedCornerShape(8.dp))
                        .background(lightSurface)
                ) {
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
                            CategoryChip(
                                category = category,
                                isSelected = category == selectedCategory
                            ) {
                                selectedCategory = category
                            }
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
            if (isDesktop) {
                CartSectionDesktop(selectedProductForBilling, total)
            }
        }

        if (selectedProductForBilling.isNotEmpty() && isDesktop.not()) {
            Box(
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(8.dp)
            ) {
                CartSectionMobile(selectedProductForBilling, total)
            }
        }
    }
}

@Composable
fun CartSectionDesktop(data: SnapshotStateMap<Product, Int>, total: Double) {
    Card(
        modifier = Modifier.fillMaxHeight().widthIn(min = 350.dp, max = 450.dp).padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Cart", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            IconButton(onClick = { data.clear() }) {
                Icon(vectorResource(Res.drawable.close), "Cart")
            }
        }
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        if (data.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize()) {
                Text("No items in cart", modifier = Modifier.align(Alignment.Center))
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f).padding(8.dp)) {
                data.map { cate ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 2.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                                    .padding(start = 8.dp, top = 8.dp, end = 8.dp)
                            ) {
                                Image(
                                    vectorResource(Res.drawable.cart),
                                    "",
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    cate.key.name,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = {
                                    data.remove(cate.key)
                                }) {
                                    Icon(
                                        vectorResource(Res.drawable.delete),
                                        "delete",
                                        tint = Color.Red
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Row(
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${cate.key.price}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        " x ${cate.value} = "
                                    )
                                    Text(
                                        "${cate.key.price * cate.value}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                IconButton(onClick = {
                                    val value = data[cate.key]
                                    if (value != null && value > 1) {
                                        data[cate.key] = data[cate.key]?.minus(1) ?: 0
                                    } else {
                                        data.remove(cate.key)
                                    }
                                }, modifier = Modifier.size(48.dp)) {
                                    Icon(
                                        vectorResource(Res.drawable.arrow_down),
                                        "down",
                                        tint = Color.Red
                                    )
                                }
                                Text(
                                    "${data[cate.key] ?: 0}",
                                    fontSize = 22.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(onClick = {
                                    data[cate.key] = data[cate.key]?.plus(1) ?: 1
                                }, modifier = Modifier.size(48.dp)) {
                                    Icon(
                                        vectorResource(Res.drawable.arrow_right),
                                        "increase",
                                        tint = Color.Green
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Total: $total Rs.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                textAlign = TextAlign.End
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Text("Checkout")
            }
        }
    }
}

@Composable
fun CartSectionMobile(
    selectedProduct: SnapshotStateMap<Product, Int>,
    total: Double
) {
    val filter = selectedProduct.toMap().filter { it.value > 0 }
        .map { (product, value) -> "${product.name} ($value)" }.joinToString(",")

    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 300.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text("Cart", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Text(
                    "Products: $filter",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { /* Handle clear cart action */ },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(vectorResource(Res.drawable.cart), "Cart")
                }
            }
        }
    }
}

@Composable
fun CategoryChip(category: Category, isSelected: Boolean, onSelect: () -> Unit) {
    Card(
        modifier = Modifier.clickable {
            onSelect()
        }.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxHeight(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color.White else Color.Transparent
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                category.name,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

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
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.padding(4.dp).fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(Res.drawable.offer), // Provide a default image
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

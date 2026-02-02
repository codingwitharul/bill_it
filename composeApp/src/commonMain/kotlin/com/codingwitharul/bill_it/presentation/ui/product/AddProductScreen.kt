package com.codingwitharul.bill_it.presentation.ui.product

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.arrow_down
import bill_it.composeapp.generated.resources.phone
import bill_it.composeapp.generated.resources.sort
import com.codingwitharul.bill_it.domain.model.Category
import com.codingwitharul.bill_it.domain.model.Product
import com.codingwitharul.bill_it.domain.model.defaultCategory
import com.codingwitharul.bill_it.presentation.components.AppTopAppBar
import com.codingwitharul.bill_it.presentation.theme.PrimaryBackground
import com.codingwitharul.bill_it.utils.Constants
import multiplatform.network.cmptoast.showToast
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject

@Composable
fun AddProductScreen(
    navController: NavController,
    newProduct: Boolean,
) {
    val viewModel: ProductViewModel = koinInject()
    val state by viewModel.productStat.collectAsState()

    val productName = remember { mutableStateOf("") }
    val productPrice = remember { mutableStateOf("") }
    val productStock = remember { mutableStateOf("") }

    val productCategory = remember { mutableStateOf<Category?>(null) }
    var showCategoryBottomSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.productFlow.collect { event ->
            when(event) {
                ProductScreenEvent.ProductAddedAndClose -> {
                    showToast("Product added successfully")
                    navController.previousBackStackEntry?.savedStateHandle?.set(Constants.REDIRECT_PRODUCT_URL, true)
                    navController.popBackStack()
                }
                is ProductScreenEvent.ProductAddedFailed -> {
                    showToast(event.message)
                }
            }
        }
    }

    fun onAddProduct() {
        val name = productName.value
        val price = productPrice.value.toDoubleOrNull()
        val stock = productStock.value.toLongOrNull()

        if (name.isEmpty() || price == null || stock == null || productCategory.value == null) {
            showToast("Please fill all fields")
            return
        }

        val product = Product(
            name = name,
            price = price,
            quantity = stock,
            image = "",
            category = productCategory.value?.id ?: -1,
            description = "",
            createdAt = ""
        )
        viewModel.addProduct(product)
    }
    Scaffold(
        topBar = {
            AppTopAppBar(
                title = "Add Product",
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(vectorResource(Res.drawable.arrow_down), contentDescription = "Back")
                    }
                },
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().background(PrimaryBackground)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1F)
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = 200.dp, max = 300.dp)
                        .background(Color.White)
                        .clickable {

                        }
                        .dashedBorder(
                            color = Color.LightGray,
                            strokeWidth = 3.dp,
                            shape = RoundedCornerShape(8.dp)
                        ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().background(Color.White),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            vectorResource(Res.drawable.sort),
                            contentDescription = "Product Image",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Upload Product Image", style = MaterialTheme.typography.displaySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Click to Upload", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                ProductTitle("Product Name")
                ProductField("Enter Name", productName)
                ProductTitle("Product Price")
                ProductField("Enter Price", productPrice)
                ProductTitle("Stock")
                ProductField(
                    "0", productStock, keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                CategoryDropdown(state.categories, onAddCategory = {
                    showCategoryBottomSheet = true
                }) { cat ->
                    productCategory.value = cat
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Column(modifier = Modifier.background(PrimaryBackground).padding(8.dp)) {
                Button(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = ::onAddProduct,
                    colors = ButtonDefaults.buttonColors()
                        .copy(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Save Product", color = Color.White)
                }
            }
        }

        if (showCategoryBottomSheet) {
            CategoryDialog(
                onDismiss = { showCategoryBottomSheet = false },
                onAddCategory = { category ->
                    viewModel.addCategory(category)
                    showCategoryBottomSheet = false
                }
            )
        }
    }
}


@Composable
fun CategoryDialog(
    onDismiss: () -> Unit,
    onAddCategory: (Category) -> Unit
) {
    val categoryName = remember { mutableStateOf("") }
    val categoryDescription = remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Category") },
        text = {
            Column {
                ProductTitle("Category *")
                Spacer(modifier = Modifier.height(4.dp))
                ProductField(
                    "Enter Category Name",
                    data = categoryName,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                ProductTitle("Description")
                Spacer(modifier = Modifier.height(4.dp))
                ProductField(
                    "Enter Description",
                    data = categoryDescription,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (categoryName.value.isNotBlank()) {
                        onAddCategory(Category(id = 1, name = categoryName.value, categoryDescription.value))
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

}

@Composable
fun ProductField(
    placeHolder: String,
    data: MutableState<String>,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    TextField(
        value = data.value,
        onValueChange = { data.value = it },
        placeholder = { Text(placeHolder, color = Color.LightGray) },
        keyboardOptions = keyboardOptions,
        modifier = Modifier.fillMaxWidth(),

        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
        )
    )
}

@Composable
fun CategoryDropdown(
    categories: List<Category>,
    onAddCategory: () -> Unit,
    onSelectCategory: (Category) -> Unit
) {
    val textFieldState = rememberTextFieldState()
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        ProductTitle("Choose a category *")
        Spacer(modifier = Modifier.height(6.dp))
        Box {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    expanded = true
                }.background(Color.White).padding(vertical = 12.dp, horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .widthIn(min = 200.dp, max = 300.dp)
            ) {
                Text(
                    if (textFieldState.text.isEmpty())
                        "Select Category" else textFieldState.text.toString(),
                    modifier = Modifier.weight(1f),
                    color = if (textFieldState.text.isEmpty()) Color.LightGray else Color.Black
                )
                Spacer(Modifier.width(8.dp))
                Image(
                    painter = painterResource(Res.drawable.arrow_down),
                    contentDescription = "DropDown Icon"
                )
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(onClick = {
                    textFieldState.setTextAndPlaceCursorAtEnd(defaultCategory.name)
                    onSelectCategory(defaultCategory)
                    expanded = false
                }, text = {
                    Text(defaultCategory.name)
                },modifier = Modifier.background(Color.White))
                categories.forEach { category ->
                    DropdownMenuItem(onClick = {
                        textFieldState.setTextAndPlaceCursorAtEnd(category.name)
                        onSelectCategory(category)
                        expanded = false
                    }, text = {
                        Text(category.name)
                    }, modifier = Modifier.background(Color.White))
                }
            }
        }
        TextButton(onClick = {
            onAddCategory()
        }) {
            Icon(
                vectorResource(Res.drawable.phone),
                contentDescription = "Localized description"
            )
            Spacer(Modifier.width(8.dp))
            Text("Add Category")
        }
    }
}

@Composable
fun ProductTitle(title: String) {
    Text(
        title,
        modifier = Modifier.fillMaxWidth(),
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )
}

@Composable
fun AppEntryField(productStock: MutableState<String>, label: String = "Product Stock") {
    OutlinedTextField(
        value = productStock.value,
        onValueChange = { productStock.value = it },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth()
    )
}


fun Modifier.dashedBorder(
    color: Color,
    shape: Shape,
    strokeWidth: Dp = 2.dp,
    dashLength: Dp = 4.dp,
    gapLength: Dp = 4.dp,
    cap: StrokeCap = StrokeCap.Round
) = dashedBorder(brush = SolidColor(color), shape, strokeWidth, dashLength, gapLength, cap)

fun Modifier.dashedBorder(
    brush: Brush,
    shape: Shape,
    strokeWidth: Dp = 2.dp,
    dashLength: Dp = 4.dp,
    gapLength: Dp = 4.dp,
    cap: StrokeCap = StrokeCap.Round
) = this.drawWithContent {

    val outline = shape.createOutline(size, layoutDirection, density = this)

    val dashedStroke = Stroke(
        cap = cap,
        width = strokeWidth.toPx(),
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(dashLength.toPx(), gapLength.toPx())
        )
    )

    drawContent()

    drawOutline(
        outline = outline,
        style = dashedStroke,
        brush = brush
    )
}
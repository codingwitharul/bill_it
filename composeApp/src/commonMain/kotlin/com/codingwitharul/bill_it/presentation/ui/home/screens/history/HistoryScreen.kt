package com.codingwitharul.bill_it.presentation.ui.home.screens.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material.icons.filled.Print
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.codingwitharul.bill_it.domain.model.Bill
//import com.codingwitharul.bill_it.presentation.ui.components.BillCard
//import com.codingwitharul.bill_it.presentation.ui.components.ConfirmationDialog
//import com.codingwitharul.bill_it.presentation.ui.components.IconButtonWithText
import com.codingwitharul.bill_it.presentation.ui.home.HomeViewModel
import org.koin.compose.koinInject

@Composable
fun HistoryScreen() {
//    val viewModel: HomeViewModel = koinInject()
//    val bills = viewModel.bills.value
//    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
//    var billToDelete by remember { mutableStateOf<Bill?>(null) }
//
//    if (showDeleteConfirmationDialog && billToDelete != null) {
//        ConfirmationDialog(
//            title = "Delete Bill",
//            message = "Are you sure you want to delete this bill?",
//            onConfirm = {
//                billToDelete?.let { viewModel.deleteBill(it) }
//                showDeleteConfirmationDialog = false
//                billToDelete = null
//            },
//            onDismiss = {
//                showDeleteConfirmationDialog = false
//                billToDelete = null
//            }
//        )
//    }
//
//    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
//        if (bills.isEmpty()) {
//            // Optionally, show a message when there are no bills
//        } else {
//            LazyColumn(
//                modifier = Modifier.fillMaxSize(),
//                verticalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                items(bills, key = { it.id }) { bill ->
//                    var expanded by remember { mutableStateOf(false) }
//                    BillHistoryItem(
//                        bill = bill,
//                        expanded = expanded,
//                        onExpandToggle = { expanded = !expanded },
//                        onPrintClick = {
//                            // Implement print functionality
//                            // For now, let's just log or show a toast
//                            println("Print bill: ${bill.billNumber}")
//                        },
//                        onDeleteClick = {
//                            billToDelete = bill
//                            showDeleteConfirmationDialog = true
//                        }
//                    )
//                }
//            }
//        }
//    }
}

@Composable
fun BillHistoryItem(
    bill: Bill,
    expanded: Boolean,
    onExpandToggle: () -> Unit,
    onPrintClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
//    Column(modifier = Modifier.fillMaxWidth().clickable { onExpandToggle() }) {
//        BillCard(bill = bill, isExpanded = expanded) // Use the existing BillCard or a simplified version
//
//        AnimatedVisibility(visible = expanded) {
//            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
//                // Add more details about the bill here if needed,
//                // for example, list of items, tax details etc.
//                // For simplicity, we'll just add action buttons.
//                Spacer(modifier = Modifier.height(8.dp))
//                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
//                    IconButtonWithText(icon = Icons.Default.Print, text = "Print", onClick = onPrintClick)
//                    IconButtonWithText(icon = Icons.Default.Delete, text = "Delete", onClick = onDeleteClick)
//                }
//            }
//        }
//    }
}
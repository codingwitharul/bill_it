package com.codingwitharul.bill_it

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key.Companion.X
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

fun main() = application {
    var showAboutDialog by remember { mutableStateOf(false) }
    var isUserLoggedIn by remember { mutableStateOf(true) }
    val appFlow = MutableSharedFlow<AppEvent>(extraBufferCapacity = 1)

    val scope = rememberCoroutineScope()

    fun performLogout() {
        scope.launch {
            isUserLoggedIn = false
            appFlow.emit(AppEvent.Logout)
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "bill_it",
    ) {
        MenuBar {
            Menu("File", mnemonic = 'F') {
                if (isUserLoggedIn) {
                    Item(
                        "Logout",
                        onClick = { performLogout() },
                        // You can add a shortcut if desired
                    )
                }
                Item(
                    "Exit",
                    onClick = { exitApplication() },
                    shortcut = KeyShortcut(
                        key = X,
                        alt = true
                    ) // Alt+X exit
                )
            }
            Menu("Help", mnemonic = 'H') {
                Item(
                    "About Us", // Dynamic app name in menu item
                    onClick = { showAboutDialog = true }
                )
            }
        }
        App(appFlow) {

        }
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = { Text("About") },
                text = {
                    Text(
                        "Version: 1.0.0\n\n" +
                                "Bill It is a fantastic application for managing your bills.\n" +
                                "(c) ${java.time.Year.now().value} CodingWithArul. All rights reserved."
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showAboutDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}
package com.codingwitharul.bill_it

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "bill_it",
    ) {
        App {

        }
    }
}
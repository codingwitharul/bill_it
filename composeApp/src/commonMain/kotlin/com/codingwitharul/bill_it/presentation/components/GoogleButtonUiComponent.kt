package com.codingwitharul.bill_it.presentation.components

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier


interface GoogleButtonUiContainerScope {
    fun onClick()
}

@Composable
fun GoogleButtonUiContainer(
    modifier: Modifier = Modifier,
    onClickLogIn: () -> Unit,
    content: @Composable GoogleButtonUiContainerScope.() -> Unit,
) {

    val uiContainerScope = remember {
        object : GoogleButtonUiContainerScope {
            override fun onClick() {
                onClickLogIn()
            }
        }
    }
    Surface(
        modifier = modifier,
        content = { uiContainerScope.content() }
    )
}
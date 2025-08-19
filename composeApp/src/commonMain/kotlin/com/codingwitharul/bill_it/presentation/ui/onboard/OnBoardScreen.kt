package com.codingwitharul.bill_it.presentation.ui.onboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bill_it.composeapp.generated.resources.Res
import bill_it.composeapp.generated.resources.facebook
import bill_it.composeapp.generated.resources.google
import bill_it.composeapp.generated.resources.paypal
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

data class OnboardPage(
    val imageRes: DrawableResource,
    val title: String,
    val description: String
)

val onboardPages = listOf(
    OnboardPage(
        imageRes = Res.drawable.google,
        title = "Welcome to Bill-It!",
        description = "Easily manage your bills and stay on top of your finances."
    ),
    OnboardPage(
        imageRes = Res.drawable.facebook,
        title = "Track Your Expenses",
        description = "Keep a record of all your bills in one place. Never miss a payment again."
    ),
    OnboardPage(
        imageRes = Res.drawable.paypal,
        title = "Get Started",
        description = "Let's get you set up and ready to manage your bills effectively."
    )
)

@Composable
fun OnboardScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardPages.size })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            OnboardPageItem(page = onboardPages[page])
        }

//
//        HorizontalPagerIndicator(
//            pagerState = pagerState,
//            modifier = Modifier
//                .align(Alignment.CenterHorizontally)
//                .padding(16.dp),
//            activeColor = MaterialTheme.colorScheme.primary,
//            inactiveColor = Color.LightGray
//        )

        Button(
            onClick = {
                if (pagerState.currentPage < onboardPages.size - 1) {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                } else {
                    onFinish()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(text = if (pagerState.currentPage < onboardPages.size - 1) "Next" else "Finish")
        }
    }
}

@Composable
fun OnboardPageItem(page: OnboardPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(page.imageRes),
            contentDescription = page.title,
            modifier = Modifier.size(200.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = page.title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = page.description,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}
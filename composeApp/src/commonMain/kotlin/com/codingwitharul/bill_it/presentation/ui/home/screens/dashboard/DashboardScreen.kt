package com.codingwitharul.bill_it.presentation.ui.home.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowWidthSizeClass
import com.codingwitharul.bill_it.presentation.components.AppTopAppBar
import com.codingwitharul.bill_it.presentation.theme.AppTheme
import com.codingwitharul.bill_it.presentation.theme.PrimaryBackground
import com.patrykandpatrick.vico.multiplatform.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.multiplatform.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.multiplatform.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.multiplatform.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.multiplatform.cartesian.data.lineSeries
import com.patrykandpatrick.vico.multiplatform.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.multiplatform.cartesian.rememberCartesianChart
import io.github.davidepianca98.MQTTClient
import io.github.davidepianca98.mqtt.MQTTVersion
import io.github.davidepianca98.mqtt.Subscription
import io.github.davidepianca98.mqtt.packets.Qos
import io.github.davidepianca98.mqtt.packets.mqttv5.ReasonCode
import io.github.davidepianca98.mqtt.packets.mqttv5.SubscriptionOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalUnsignedTypes::class)
@Composable
fun DashboardScreen(windowWidthSizeClass: WindowWidthSizeClass) {

    val isExpanded = windowWidthSizeClass == WindowWidthSizeClass.EXPANDED

    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(Unit) {
        modelProducer.runTransaction {
            lineSeries { series(13, 8, 7, 12, 0, 1, 15, 14, 0, 11, 6, 12, 0, 11, 12, 11) }
        }
    }

    var temperature by remember { mutableStateOf("...") }
    val scope = rememberCoroutineScope()

    var mqttClient by remember { mutableStateOf<MQTTClient?>(null) }

    LaunchedEffect(key1 = Unit) {
        withContext(Dispatchers.IO) {
            mqttClient = MQTTClient(
                MQTTVersion.MQTT5,
                "test.mosquitto.org",
                1883,
                null,
                debugLog = true,
                onConnected = { mq ->
                    println("MQTT5 onConnected init $mq")
                },
            ) {
                println("MQTT5 broker init $it")
                val temp = it.payload?.toByteArray()?.decodeToString()
                if (temp != null) {
                    temperature = temp
                }
                println("MQTT5 broker data $temp")
                println(temp)
            }
            mqttClient?.subscribe(
                listOf(
                    Subscription(
                        "/temperature",
                        SubscriptionOptions(Qos.EXACTLY_ONCE)
                    )
                )
            )
            mqttClient?.run()
            println("MQTT client ${mqttClient} ${mqttClient?.isConnackReceived()}");
        }
    }

    DisposableEffect(mqttClient) {
        val job = mqttClient?.let { client ->
            scope.launch {
                withContext(Dispatchers.IO) {
                    do {
                        val temp = Random.nextInt(-50, 100)
                        mqttClient?.publish(
                            false,
                            Qos.EXACTLY_ONCE,
                            "/temperature",
                            temp.toString().encodeToByteArray().toUByteArray()
                        )
                        println("Sending MQTT data") // sample
                        delay(3000)
                    } while (true)
                }
            }
        }
        onDispose {
            job?.cancel()
            scope.launch {
                if (mqttClient?.isConnackReceived() == true) {
                    mqttClient?.disconnect(
                        ReasonCode.SUCCESS
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = PrimaryBackground,
        topBar = {
            if (isExpanded.not())
                AppTopAppBar("Dashboard")
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Summary Cards
            Text(
                "Report",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
            SummarySection(temperature)
            Spacer(modifier = Modifier.height(24.dp))
            ReportChartSection(modelProducer)
            Spacer(modifier = Modifier.height(16.dp))
            RecentTransationSection()
        }
    }
}

@Composable
fun SummarySection(temperature: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SummaryCard(
            title = "Current Temprature",
            value = temperature,
            previousDayPercentage = 5.2,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(16.dp))
        SummaryCard(
            title = "Today's Sales",
            value = "$850.75",
            previousDayPercentage = -2.1,
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    SummaryCard(
        title = "Last Bill Amount",
        value = "$55.20",
        previousDayPercentage = 10.0,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportChartSection(modelProducer: CartesianChartModelProducer) {

    Spacer(modifier = Modifier.height(8.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dropdown for sales count or total amount
                var expanded by remember { mutableStateOf(false) }
                val items = listOf("Sales", "Amount")
                var selectedItem by remember { mutableStateOf(items[0]) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    TextField(
                        value = selectedItem,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        items.forEach { item ->
                            DropdownMenuItem(text = { Text(text = item) }, onClick = {
                                selectedItem = item
                                expanded = false
                            })
                        }
                    }
                }
                ReportTimeFilterSwitches {

                }
            }
            CartesianChartHost(
                rememberCartesianChart(
                    rememberLineCartesianLayer(),
                    startAxis = VerticalAxis.rememberStart(),
                    bottomAxis = HorizontalAxis.rememberBottom(),
                ),
                modelProducer,
            )
        }
    }
}


@Composable
fun ReportTimeFilterSwitches(onFilterChanged: (String) -> Unit) {
    val reportSection = listOf(
        "Day", "Week", "Month"
    )
    var selectedFilter by remember { mutableStateOf(reportSection.first()) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        reportSection.map { item ->
            Card(
                modifier = Modifier.clickable {
                    selectedFilter = item
                    onFilterChanged(selectedFilter)
                },
                border = if (selectedFilter == item) BorderStroke(width = 1.dp, color = Color.LightGray) else null,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(item, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}


@Composable
fun RecentTransationSection() {
    // Recent Transactions
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Recent Transactions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = { /* Handle View More */ }) {
            Text("View More")
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
        item { RecentTransactionItem(price = "$25.50", time = "10:30 AM", productCount = 3) }
        item { RecentTransactionItem(price = "$12.00", time = "11:15AM", productCount = 1) }
        item { RecentTransactionItem(price = "$48.75", time = "01:45 PM", productCount = 5) }
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    previousDayPercentage: Double,
    modifier: Modifier = Modifier
) {
    val percentageColor = if (previousDayPercentage >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
    val formattedPercentage = previousDayPercentage
    val percentageText =
        if (previousDayPercentage >= 0) "+$formattedPercentage%" else "$formattedPercentage%"

    OutlinedCard(
        modifier = modifier,
        colors = CardDefaults.outlinedCardColors(
            containerColor = when (title) {
                "Total Bills Count" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                "Today's Sales" -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                "Last Bill Amount" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = percentageText,
                style = MaterialTheme.typography.labelSmall,
                color = percentageColor
            )
        }
    }
}

@Composable
fun RecentTransactionItem(price: String, time: String, productCount: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = price,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$productCount Product${if (productCount > 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = time,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
fun DashboardScreenPreview() {
    val adaptiveInfo = currentWindowAdaptiveInfo()

    AppTheme {
        DashboardScreen(adaptiveInfo.windowSizeClass.windowWidthSizeClass)
    }
}

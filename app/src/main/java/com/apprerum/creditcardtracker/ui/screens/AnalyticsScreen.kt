package com.apprerum.creditcardtracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CreditCard
import com.apprerum.creditcardtracker.ui.components.FilterPill
import com.apprerum.creditcardtracker.ui.components.CommonCard
import com.apprerum.creditcardtracker.ui.navigation.Screen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collect
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.apprerum.creditcardtracker.ui.theme.CardBackground

import com.apprerum.creditcardtracker.ui.theme.TextSecondary
import com.apprerum.creditcardtracker.ui.viewmodel.AnalyticsViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val totalSpending by viewModel.totalSpending.collectAsState()
    val bankWiseSpend by viewModel.bankWiseSpend.collectAsState()
    val cardWiseSpend by viewModel.cardWiseSpend.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()

    val isFinancialYear by viewModel.isFinancialYear.collectAsState()

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
    val years = (2020..Calendar.getInstance().get(Calendar.YEAR)).toList().reversed()
    val months = (0..11).toList()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Spending Analytics",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Compact Header: Tabs + Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Row 1: Tabs and Year Filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Compact Tabs
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(2.dp)
                        ) {
                            Row {
                                // Monthly Tab
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selectedTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { viewModel.setTab(0) }
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Monthly",
                                        color = if (selectedTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                // Annual Tab
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selectedTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { viewModel.setTab(1) }
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Annual",
                                        color = if (selectedTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // Year Filter
                        FilterPill(
                            label = "Year",
                            options = years.map { it.toString() },
                            selectedOption = selectedYear.toString(),
                            onOptionSelected = { viewModel.setYear(it?.toIntOrNull() ?: selectedYear) },
                            modifier = Modifier.width(100.dp)
                        )
                    }

                    // Row 2: Month Filter or Financial Year Toggle
                    if (selectedTab == 0) {
                        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val halfWidth = maxWidth / 2
                            val itemWidth = 60.dp 
                            val startPadding = halfWidth - (itemWidth / 2)
                            
                            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
                            val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

                            // Initial Scroll to Center-ish
                            androidx.compose.runtime.LaunchedEffect(Unit) {
                                val infiniteStart = Int.MAX_VALUE / 2
                                val initialIndex = infiniteStart - (infiniteStart % months.size) + selectedMonth
                                listState.scrollToItem(initialIndex)
                            }

                            // Observe Scroll to Update Selection
                            androidx.compose.runtime.LaunchedEffect(listState) {
                                snapshotFlow { listState.layoutInfo }
                                    .map { layoutInfo ->
                                        val viewportCenter = (layoutInfo.viewportEndOffset + layoutInfo.viewportStartOffset) / 2
                                        layoutInfo.visibleItemsInfo
                                            .minByOrNull { kotlin.math.abs((it.offset + it.size / 2) - viewportCenter) }
                                            ?.index
                                    }
                                    .distinctUntilChanged()
                                    .collect { index ->
                                        if (index != null) {
                                            val realIndex = index % months.size
                                            val currentReal = months[realIndex]
                                            if (selectedMonth != currentReal) {
                                                viewModel.setMonth(currentReal)
                                            }
                                        }
                                    }
                            }

                            androidx.compose.foundation.lazy.LazyRow(
                                state = listState,
                                flingBehavior = flingBehavior, // Snap to items
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = startPadding),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(Int.MAX_VALUE) { index ->
                                    val monthIndex = months[index % months.size]
                                    val isSelected = monthIndex == selectedMonth
                                    
                                    val monthName = remember(monthIndex) {
                                        val cal = Calendar.getInstance()
                                        cal.set(Calendar.MONTH, monthIndex)
                                        SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
                                    }

                                    Box(
                                        modifier = Modifier.width(itemWidth),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = monthName,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), // Faded rest
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                            fontSize = if (isSelected) 24.sp else 16.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Financial Year (Apr-Mar)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            androidx.compose.material3.Switch(
                                checked = isFinancialYear,
                                onCheckedChange = { viewModel.toggleFinancialYear(it) },
                                colors = androidx.compose.material3.SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // Total Spending
            item {
                CommonCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Spending", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        Text(
                            currencyFormat.format(totalSpending),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bank-wise Spend
            item {
                Column {
                    Text(
                        "Bank-wise Spend",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    CommonCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            navController.navigate(
                                Screen.BankSpend.createRoute(
                                    month = selectedMonth,
                                    year = selectedYear,
                                    financial = isFinancialYear,
                                    tab = selectedTab
                                )
                            )
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val sorted = remember(bankWiseSpend) { bankWiseSpend.entries.sortedByDescending { it.value } }
                            val displayItems = remember(sorted) {
                                val top3 = sorted.take(3)
                                val othersSum = sorted.drop(3).sumOf { it.value }
                                top3.map { it.toPair() } + if (othersSum > 0) listOf("Others" to othersSum) else emptyList()
                            }
                            
                            val colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                Color(0xFF00A2FF),
                                Color(0xFFFFC107),
                                Color(0xFF9E9E9E)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(0.4f)
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val total = displayItems.sumOf { it.second }
                                    var startAngle = -90f
                                    val gapDegrees = 12f // Significantly larger gap for visibility
                                    val strokeWidth = 32f // Thicker stroke for premium look

                                    // 1. Background Track (Subtle Ring)
                                    drawArc(
                                        color = Color.LightGray.copy(alpha = 0.2f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth)
                                    )

                                    if (total > 0.0) {
                                        val count = displayItems.size
                                        val totalGap = if (count > 1) count * gapDegrees else 0f // Only gap if multiple items
                                        val availableDegrees = 360f - totalGap

                                        displayItems.forEachIndexed { index, entry ->
                                            val sweepAngle = (entry.second / total * availableDegrees).toFloat()
                                            
                                            if (sweepAngle > 0) {
                                                drawArc(
                                                    color = colors.getOrElse(index) { colors.last() },
                                                    startAngle = startAngle,
                                                    sweepAngle = sweepAngle,
                                                    useCenter = false,
                                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                                )
                                                // Advance by sweep + gap
                                                startAngle += sweepAngle + if (count > 1) gapDegrees else 0f
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(24.dp)) // Increased spacing

                            // 2. Bank List (Right Half)
                            Column(
                                modifier = Modifier
                                    .weight(0.6f), // Increased weight for text
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (displayItems.isEmpty()) {
                                    Text(
                                        text = "No Data",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    displayItems.forEachIndexed { index, entry ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            // Color + Name
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                                        .background(colors.getOrElse(index) { colors.last() })
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = entry.first,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                            }
                                            
                                            // Amount
                                            Text(
                                                text = currencyFormat.format(entry.second),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                                modifier = Modifier.padding(start = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card-wise Spend
            item {
                Column {
                    Text(
                        "Card-wise Spend",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        cardWiseSpend.entries.sortedByDescending { it.value }.forEach { (cardName, amount) ->
                            CommonCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CreditCard, // Placeholder icon
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onBackground,
                                                modifier = Modifier.align(Alignment.Center)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cardName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(
                                        currencyFormat.format(amount),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

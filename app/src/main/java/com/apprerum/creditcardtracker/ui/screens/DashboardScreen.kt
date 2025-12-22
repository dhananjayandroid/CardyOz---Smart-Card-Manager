package com.apprerum.creditcardtracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.ui.theme.BackgroundDark
import com.apprerum.creditcardtracker.ui.theme.CardBackground

import com.apprerum.creditcardtracker.ui.theme.TextSecondary
import com.apprerum.creditcardtracker.ui.components.CommonCard
import com.apprerum.creditcardtracker.ui.viewmodel.DashboardViewModel
import com.apprerum.creditcardtracker.ui.viewmodel.GroupedStatements
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val totalDue by viewModel.totalDue.collectAsState()
    val totalOverdue by viewModel.totalOverdue.collectAsState()
    val totalUpcoming by viewModel.totalUpcoming.collectAsState()
    val paidThisMonth by viewModel.paidThisMonth.collectAsState()
    val paidThisYear by viewModel.paidThisYear.collectAsState()
    val overdueGrouped by viewModel.overdueGrouped.collectAsState()
    val upcomingGrouped by viewModel.upcomingGrouped.collectAsState()

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    var showMarkAllOverdueDialog by remember { mutableStateOf(false) }
    var showMarkAllUpcomingDialog by remember { mutableStateOf(false) }

    if (showMarkAllOverdueDialog) {
        AlertDialog(
            onDismissRequest = { showMarkAllOverdueDialog = false },
            title = { Text("Mark Overdue as Paid?", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Are you sure you want to mark ALL overdue statements as paid?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = {
                        val allOverdueStatements = overdueGrouped.flatMap { it.statements }
                        viewModel.markAllAsPaid(allOverdueStatements)
                        showMarkAllOverdueDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text("Yes, Mark Paid")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkAllOverdueDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showMarkAllUpcomingDialog) {
        AlertDialog(
            onDismissRequest = { showMarkAllUpcomingDialog = false },
            title = { Text("Mark Upcoming as Paid?", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Are you sure you want to mark ALL upcoming statements as paid?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = {
                        val allUpcomingStatements = upcomingGrouped.flatMap { it.statements }
                        viewModel.markAllAsPaid(allUpcomingStatements)
                        showMarkAllUpcomingDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text("Yes, Mark Paid")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkAllUpcomingDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp)
            ) {
                Text(
                    text = "CardyOz",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = 180.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Unified Header Card
            item {
                CommonCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp)
                    ) {
                        // 1. Top Row: Title + Last Sync
                        val lastSyncTime by viewModel.lastSmsSyncTime.collectAsState()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "TOTAL OUTSTANDING",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            
                            // Last Sync Text
                            val timeText = if (lastSyncTime != null) {
                                val diff = System.currentTimeMillis() - lastSyncTime!!
                                if (diff < 60 * 1000) "Just now"
                                else if (diff < 60 * 60 * 1000) "${diff / (60 * 1000)}m ago"
                                else if (diff < 24 * 60 * 60 * 1000) "${diff / (60 * 60 * 1000)}h ago"
                                else SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(lastSyncTime!!))
                            } else {
                                "Never"
                            }
                            
                            Box(
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp) // Increased padding
                            ) {
                                Text(
                                    text = "Synced: $timeText",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // 2. Amount with Smaller Decimals
                        val formattedTotal = currencyFormat.format(totalDue.toDouble())
                        val decimalIndex = formattedTotal.lastIndexOf('.')
                        
                        Row(verticalAlignment = Alignment.Bottom) {
                            if (decimalIndex != -1) {
                                Text(
                                    text = formattedTotal.substring(0, decimalIndex),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-1).sp
                                )
                                Text(
                                    text = formattedTotal.substring(decimalIndex),
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha=0.7f),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            } else {
                                Text(
                                    text = formattedTotal,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-1).sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 3. Labels Row (Overdue / Upcoming)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Overdue",
                                    color = Color(0xFFEF5350),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                if (totalOverdue.toDouble() > 0) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFEF5350).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp) // Increased padding
                                    ) {
                                        Text("High", color = Color(0xFFEF5350), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Text(
                                text = "Upcoming",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // 4. Custom Progress Bar
                        val total = totalDue.toDouble().takeIf { it > 0 } ?: 1.0
                        val overdueWeight = (totalOverdue.toDouble() / total).toFloat().coerceIn(0f, 1f)
                        val upcomingWeight = (totalUpcoming.toDouble() / total).toFloat().coerceIn(0f, 1f)
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp) // More compact height
                                .clip(RoundedCornerShape(50)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (overdueWeight > 0) {
                                Box(modifier = Modifier.weight(overdueWeight).fillMaxSize().background(Color(0xFFEF5350)))
                            }
                            if (upcomingWeight > 0) {
                                Box(modifier = Modifier.weight(upcomingWeight).fillMaxSize().background(MaterialTheme.colorScheme.primary))
                            }
                            if (overdueWeight == 0f && upcomingWeight == 0f) {
                                Box(modifier = Modifier.weight(1f).fillMaxSize().background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.1f)))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // 5. Amounts Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = currencyFormat.format(totalOverdue.toDouble()),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                            Text(
                                text = currencyFormat.format(totalUpcoming.toDouble()),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Divider
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.08f)))
                        
                        Spacer(modifier = Modifier.height(10.dp))

                        // 6. Bottom Stats (Paid) -- Compact
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Paid Month
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
//                                Spacer(modifier = Modifier.width(2.dp))
                                Column {
                                    Text("PAID (MONTH)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
//                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(currencyFormat.format(paidThisMonth.toDouble()), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            // Paid Year
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
//                                Spacer(modifier = Modifier.width(2.dp))
                                Column {
                                    Text("PAID (YEAR)", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
//                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(currencyFormat.format(paidThisYear.toDouble()), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            // Overdue Section
            if (overdueGrouped.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Overdue",
                        titleColor = Color(0xFFEF5350),
                        onActionClick = { showMarkAllOverdueDialog = true }
                    )
                }
                items(overdueGrouped) { group ->
                    ExpandableCard(
                        group = group,
                        isOverdue = true,
                        currencyFormat = currencyFormat,
                        dateFormat = dateFormat,
                        onMarkAllPaid = { viewModel.markAllAsPaid(it) },
                        onMarkPaid = { viewModel.markAsPaid(it) },
                        onStatementClick = { statement ->
                            navController.navigate("statement_detail/${statement.uniqueKey}")
                        }
                    )
                }
            }

            // Upcoming Section
            if (upcomingGrouped.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Upcoming",
                        titleColor = MaterialTheme.colorScheme.primary,
                        onActionClick = { showMarkAllUpcomingDialog = true }
                    )
                }
                items(upcomingGrouped) { group ->
                    ExpandableCard(
                        group = group,
                        isOverdue = false,
                        currencyFormat = currencyFormat,
                        dateFormat = dateFormat,
                        onMarkAllPaid = { viewModel.markAllAsPaid(it) },
                        onMarkPaid = { viewModel.markAsPaid(it) },
                        onStatementClick = { statement ->
                            navController.navigate("statement_detail/${statement.uniqueKey}")
                        }
                    )
                }
            }
            
             item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ExpandableCard(
    group: GroupedStatements,
    isOverdue: Boolean,
    currencyFormat: NumberFormat,
    dateFormat: SimpleDateFormat,
    onMarkAllPaid: (List<StatementEntity>) -> Unit,
    onMarkPaid: (StatementEntity) -> Unit,
    onStatementClick: (StatementEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showMarkAllDialog by remember { mutableStateOf(false) }
    val rotationState by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "rotation")

    if (showMarkAllDialog) {
        AlertDialog(
            onDismissRequest = { showMarkAllDialog = false },
            title = { Text(text = "Mark All as Paid?", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text(text = "Are you sure you want to mark all statements for this card as paid?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onMarkAllPaid(group.statements)
                        showMarkAllDialog = false
                    }
                ) {
                    Text("Yes", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkAllDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    }

    CommonCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(32.dp)) // Pill shape
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Bank Info
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = group.card?.bankName ?: "Unknown",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = group.card?.last4Digits?.let { "XX$it" } ?: "XXXX",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${group.statements.size} Statements",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.7f),
                        fontSize = 12.sp
                    )
                }

                // Right Side: Amount + Toggle
                Row(verticalAlignment = Alignment.CenterVertically) {
                     Text(
                        text = currencyFormat.format(group.totalDue.toDouble()),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Toggle Button (Arrow)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(rotationState)
                        )
                    }
                }
            }

            // Expanded Content
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Mark All Button
                    Button(
                        onClick = { showMarkAllDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp), // Reduced from 50.dp
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Mark All as Paid",
                            fontSize = 14.sp, // Reduced from 16.sp
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    group.statements.forEachIndexed { index, statement ->
                        val remainingAmount = statement.totalAmountDue - statement.paidAmount
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onStatementClick(statement) }, // Add clickable here
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Total Due: ${currencyFormat.format(statement.totalAmountDue)}",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Remaining: ${currencyFormat.format(remainingAmount)}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, 
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Due: ${dateFormat.format(Date(statement.dueDate))}",
                                        color = if (isOverdue) Color(0xFFEF5350) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 14.sp
                                    )
                                }
                                
                                if (isOverdue) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFEF5350).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "OVERDUE",
                                            color = Color(0xFFEF5350),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { onMarkPaid(statement) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp), // Reduced from 50.dp
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "Mark Paid",
                                    fontSize = 14.sp, // Reduced from 16.sp
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    titleColor: Color,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Title
        Text(
            text = title,
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        // Line (Divider)
        Spacer(modifier = Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        )
        Spacer(modifier = Modifier.width(16.dp))

        // Action Button
        Button(
            onClick = onActionClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentColor = titleColor
            ),
            shape = RoundedCornerShape(50), 
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(32.dp)
        ) {
            Text(
                text = "Mark all paid",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

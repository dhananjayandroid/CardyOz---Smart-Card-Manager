package com.apprerum.creditcardtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.apprerum.creditcardtracker.data.local.entity.CreditCardEntity
import com.apprerum.creditcardtracker.data.local.entity.StatementEntity
import com.apprerum.creditcardtracker.ui.navigation.Screen
import com.apprerum.creditcardtracker.ui.theme.CardBackground

import com.apprerum.creditcardtracker.ui.components.FilterPill
import com.apprerum.creditcardtracker.ui.theme.TextSecondary
import com.apprerum.creditcardtracker.ui.components.CommonCard
import com.apprerum.creditcardtracker.ui.viewmodel.StatementManagementViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StatementManagementScreen(
    navController: NavController,
    viewModel: StatementManagementViewModel = hiltViewModel()
) {
    val statementsByCard by viewModel.statementsByCard.collectAsState()
    val years by viewModel.years.collectAsState()
    val months by viewModel.months.collectAsState()
    val banks by viewModel.banks.collectAsState()
    val cards by viewModel.cards.collectAsState()
    
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val selectedBank by viewModel.selectedBank.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var statementToEdit by remember { mutableStateOf<StatementEntity?>(null) }
    var statementToDelete by remember { mutableStateOf<StatementEntity?>(null) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    if (showAddDialog) {
        AddEditStatementDialog(
            cards = cards,
            banks = banks, // Pass banks list
            onDismiss = { showAddDialog = false },
            onSave = { statement ->
                viewModel.addStatement(statement)
                showAddDialog = false
            }
        )
    }

    if (statementToEdit != null) {
        AddEditStatementDialog(
            cards = cards,
            banks = banks, // Pass banks list
            statement = statementToEdit,
            onDismiss = { statementToEdit = null },
            onSave = { statement ->
                viewModel.updateStatement(statement)
                statementToEdit = null
            }
        )
    }

    if (statementToDelete != null) {
        AlertDialog(
            onDismissRequest = { statementToDelete = null },
            title = { Text("Delete Statement?", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Are you sure you want to delete this statement?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(
                    onClick = {
                        statementToDelete?.let { viewModel.deleteStatement(it) }
                        statementToDelete = null
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { statementToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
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
                    .padding(16.dp)
            ) {
                Text(
                    text = "All Statements",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill(
                    label = "Year",
                    options = years.map { it.toString() },
                    selectedOption = selectedYear?.toString(),
                    onOptionSelected = { viewModel.setYearFilter(it?.toIntOrNull()) },
                    modifier = Modifier.weight(1f)
                )
                FilterPill(
                    label = "Month",
                    options = months.map { 
                        val cal = Calendar.getInstance()
                        cal.set(Calendar.MONTH, it)
                        SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
                    },
                    selectedOption = selectedMonth?.let { 
                        val cal = Calendar.getInstance()
                        cal.set(Calendar.MONTH, it)
                        SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
                    },
                    onOptionSelected = { selectedName ->
                        val index = months.find { 
                            val cal = Calendar.getInstance()
                            cal.set(Calendar.MONTH, it)
                            SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time) == selectedName
                        }
                        viewModel.setMonthFilter(index)
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterPill(
                    label = "Bank",
                    options = banks,
                    selectedOption = selectedBank,
                    onOptionSelected = { viewModel.setBankFilter(it) },
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(statementsByCard.keys.toList()) { cardKey ->
                    val statements = statementsByCard[cardKey] ?: emptyList()
                    val card = cards.find { it.uniqueKey == cardKey }
                    CardStatementsGroup(
                        cardName = card?.bankName ?: "Unknown Card",
                        cardLast4 = card?.last4Digits ?: "XXXX",
                        statements = statements,
                        currencyFormat = currencyFormat,
                        monthFormat = monthFormat,
                        dateFormat = dateFormat,
                        onStatementClick = { statement: StatementEntity ->
                            navController.navigate(Screen.StatementDetail.createRoute(statement.uniqueKey))
                        },
                        onEditClick = { statement: StatementEntity -> statementToEdit = statement },
                        onDeleteClick = { statement: StatementEntity -> statementToDelete = statement }
                    )
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}



@Composable
fun CardStatementsGroup(
    cardName: String,
    cardLast4: String,
    statements: List<StatementEntity>,
    currencyFormat: NumberFormat,
    monthFormat: SimpleDateFormat,
    dateFormat: SimpleDateFormat,
    onStatementClick: (StatementEntity) -> Unit,
    onEditClick: (StatementEntity) -> Unit,
    onDeleteClick: (StatementEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    CommonCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$cardName •• $cardLast4",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${statements.size} Statements",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statements.forEach { statement ->
                    StatementItem(
                        statement = statement,
                        currencyFormat = currencyFormat,
                        monthFormat = monthFormat,
                        dateFormat = dateFormat,
                        onClick = { onStatementClick(statement) },
                        onEdit = { onEditClick(statement) },
                        onDelete = { onDeleteClick(statement) }
                    )
                    if (statement != statements.last()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
fun StatementItem(
    statement: StatementEntity,
    currencyFormat: NumberFormat,
    monthFormat: SimpleDateFormat,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = monthFormat.format(Date(statement.dueDate)),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${currencyFormat.format(statement.totalAmountDue)} due ${dateFormat.format(Date(statement.dueDate))}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val isOverdue = !statement.isPaid && statement.dueDate < System.currentTimeMillis()
                val statusText = when {
                    statement.isPaid -> "Paid"
                    isOverdue -> "Overdue"
                    else -> "Upcoming"
                }
                val statusColor = when {
                    statement.isPaid -> MaterialTheme.colorScheme.primary
                    isOverdue -> Color.Red
                    else -> Color(0xFFFFC107) // Amber for Upcoming
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit", color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                onEdit()
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = Color.Red) },
                            onClick = {
                                onDelete()
                                showMenu = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStatementDialog(
    cards: List<CreditCardEntity>,
    banks: List<String>, // Add banks parameter
    statement: StatementEntity? = null,
    onDismiss: () -> Unit,
    onSave: (StatementEntity) -> Unit
) {
    var selectedBank by remember { mutableStateOf(statement?.let { stmt -> cards.find { it.uniqueKey == stmt.cardUniqueKey }?.bankName } ?: "") }
    var selectedCard by remember { mutableStateOf(cards.find { it.uniqueKey == statement?.cardUniqueKey }) }
    var totalAmount by remember { mutableStateOf(statement?.totalAmountDue?.toString() ?: "") }
    var minAmount by remember { mutableStateOf(statement?.minimumAmountDue?.toString() ?: "") }
    var dueDate by remember { mutableStateOf(statement?.dueDate ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var expandedBankSelect by remember { mutableStateOf(false) }
    var expandedCardSelect by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueDate)

    // Filter cards based on selected bank
    val filteredCards = cards.filter { it.bankName == selectedBank }
    // Use passed banks list instead of deriving from cards
    val uniqueBanks = banks.ifEmpty { cards.map { it.bankName }.distinct() } // Fallback if banks list is empty (shouldn't happen if properly passed)

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dueDate = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                    showDatePicker = false
                }) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            colors = androidx.compose.material3.DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                headlineContentColor = MaterialTheme.colorScheme.onSurface,
                weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                yearContentColor = MaterialTheme.colorScheme.onSurface,
                currentYearContentColor = MaterialTheme.colorScheme.primary,
                selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
                selectedYearContainerColor = MaterialTheme.colorScheme.primary,
                dayContentColor = MaterialTheme.colorScheme.onSurface,
                selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
                selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                todayContentColor = MaterialTheme.colorScheme.primary,
                todayDateBorderColor = MaterialTheme.colorScheme.primary
            )
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (statement == null) "Add Statement" else "Edit Statement", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (statement == null) {
                    // Bank Selection
                    ExposedDropdownMenuBox(
                        expanded = expandedBankSelect,
                        onExpandedChange = { expandedBankSelect = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedBank.ifEmpty { "" },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Bank", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            placeholder = { Text("Select Bank") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBankSelect) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                cursorColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedBankSelect,
                            onDismissRequest = { expandedBankSelect = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            if (uniqueBanks.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No Banks Available", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    onClick = { expandedBankSelect = false }
                                )
                            } else {
                                uniqueBanks.forEach { bank ->
                                    DropdownMenuItem(
                                        text = { Text(bank, color = MaterialTheme.colorScheme.onSurface) },
                                        onClick = {
                                            selectedBank = bank
                                            selectedCard = null // Reset card when bank changes
                                            expandedBankSelect = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Card Selection (only if bank is selected)
                    if (selectedBank.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedCardSelect,
                            onExpandedChange = { expandedCardSelect = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedCard?.let { "**** ${it.last4Digits}" } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Card", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                placeholder = { Text("Select Card") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCardSelect) },
                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    cursorColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedCardSelect,
                                onDismissRequest = { expandedCardSelect = false },
                                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                            ) {
                                filteredCards.forEach { card ->
                                    DropdownMenuItem(
                                        text = { Text("**** ${card.last4Digits}", color = MaterialTheme.colorScheme.onSurface) },
                                        onClick = {
                                            selectedCard = card
                                            expandedCardSelect = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = totalAmount,
                    onValueChange = { totalAmount = it },
                    label = { Text("Total Amount Due", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minAmount,
                    onValueChange = { minAmount = it },
                    label = { Text("Minimum Amount Due (Optional)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showDatePicker = true }
                ) {
                    Text("Due Date: ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dueDate)),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedCard != null && totalAmount.isNotEmpty()) {
                        val newStatement = statement?.copy(
                            totalAmountDue = totalAmount.toDoubleOrNull() ?: 0.0,
                            minimumAmountDue = minAmount.toDoubleOrNull(),
                            dueDate = dueDate
                        ) ?: StatementEntity(
                            uniqueKey = "${selectedCard!!.uniqueKey}_${dueDate}",
                            cardUniqueKey = selectedCard!!.uniqueKey,
                            totalAmountDue = totalAmount.toDoubleOrNull() ?: 0.0,
                            minimumAmountDue = minAmount.toDoubleOrNull(),
                            dueDate = dueDate,
                            isPaid = false,
                            paidAmount = 0.0
                        )
                        onSave(newStatement)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface
    )
}

package com.apprerum.creditcardtracker.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.apprerum.creditcardtracker.BuildConfig
import com.apprerum.creditcardtracker.ui.navigation.Screen
import com.apprerum.creditcardtracker.ui.viewmodel.InitialSmsScanRange
import com.apprerum.creditcardtracker.ui.viewmodel.InitialSmsScanSelection
import com.apprerum.creditcardtracker.ui.viewmodel.PermissionUiState
import com.apprerum.creditcardtracker.ui.viewmodel.PermissionViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionScreen(
    navController: NavController,
    viewModel: PermissionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    
    // Request both permissions
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.READ_SMS,
            Manifest.permission.POST_NOTIFICATIONS
        )
    )
    
    val uiState by viewModel.uiState.collectAsState()
    
    // Track if user has explicitly started syncing
    var isSyncingStarted by remember { mutableStateOf(false) }
    var selectedPreset by rememberSaveable { mutableStateOf(InitialSmsScanRange.THIS_YEAR) }
    var customStartMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var customEndMillis by rememberSaveable { mutableStateOf<Long?>(null) }

    // Determine the current screen state
    val screenState = remember(permissionsState.allPermissionsGranted, isSyncingStarted, uiState) {
        when {
            isSyncingStarted || uiState is PermissionUiState.Loading -> PermissionScreenState.Syncing
            permissionsState.allPermissionsGranted -> PermissionScreenState.Ready
            else -> PermissionScreenState.Request
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is PermissionUiState.Success) {
            val state = uiState as PermissionUiState.Success
            Toast.makeText(
                context,
                "Processed ${state.statements} statements and ${state.payments} payments",
                Toast.LENGTH_LONG
            ).show()
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Permission.route) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = screenState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "PermissionScreenTransition",
                modifier = Modifier.fillMaxSize()
            ) { targetState ->
                when (targetState) {
                    PermissionScreenState.Request -> {
                        PermissionRequestView(
                            onGrantClicked = { permissionsState.launchMultiplePermissionRequest() }
                        )
                    }
                    PermissionScreenState.Ready -> {
                        PermissionReadyView(
                            uiState = uiState,
                            selectedPreset = selectedPreset,
                            customStartMillis = customStartMillis,
                            customEndMillis = customEndMillis,
                            onPresetSelected = {
                                selectedPreset = it
                                if (it != InitialSmsScanRange.ALL) {
                                    customStartMillis = null
                                    customEndMillis = null
                                }
                            },
                            onCustomRangeSelected = { start, end ->
                                selectedPreset = InitialSmsScanRange.ALL
                                customStartMillis = start
                                customEndMillis = end
                            },
                            showDebugFixtureAction = BuildConfig.DEBUG,
                            onSyncClicked = {
                                isSyncingStarted = true
                                val selection = if (
                                    selectedPreset == InitialSmsScanRange.ALL &&
                                    customStartMillis != null &&
                                    customEndMillis != null
                                ) {
                                    InitialSmsScanSelection.custom(customStartMillis!!, customEndMillis!!)
                                } else {
                                    InitialSmsScanSelection.preset(selectedPreset)
                                }
                                viewModel.startSmsSync(selection)
                            },
                            onDebugFixtureClicked = {
                                isSyncingStarted = true
                                viewModel.importDebugFixture()
                            }
                        )
                    }
                    PermissionScreenState.Syncing -> {
                        SyncingView(uiState)
                    }
                }
            }
        }
    }
}

private enum class PermissionScreenState {
    Request, Ready, Syncing
}

@Composable
private fun PermissionRequestView(
    onGrantClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center // Centered content for better balance
    ) {
        // Top Icon
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Sms,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Welcome to CardyOz",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Track your credit card expenses automatically directly from SMS",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Feature List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Why we need permissions?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            FeatureItem("Read SMS for statement analysis", Icons.Outlined.Sms, MaterialTheme.colorScheme.primary)
            FeatureItem("Notifications for due dates", Icons.Default.CheckCircle, MaterialTheme.colorScheme.primary)
            FeatureItem("Local data processing only", Icons.Default.Lock, Color(0xFF2196F3))
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onGrantClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = "Grant Permissions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "We value your privacy. Your data never leaves your device.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PermissionReadyView(
    uiState: PermissionUiState,
    selectedPreset: InitialSmsScanRange,
    customStartMillis: Long?,
    customEndMillis: Long?,
    onPresetSelected: (InitialSmsScanRange) -> Unit,
    onCustomRangeSelected: (Long, Long) -> Unit,
    showDebugFixtureAction: Boolean,
    onSyncClicked: () -> Unit,
    onDebugFixtureClicked: () -> Unit
) {
    val scrollState = rememberScrollState()
    val activeSelection = remember(selectedPreset, customStartMillis, customEndMillis) {
        if (selectedPreset == InitialSmsScanRange.ALL && customStartMillis != null && customEndMillis != null) {
            InitialSmsScanSelection.custom(customStartMillis, customEndMillis)
        } else {
            InitialSmsScanSelection.preset(selectedPreset)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StepPill()
        ScanSuccessHero()
        ScanPeriodSection(
            selectedPreset = selectedPreset,
            customStartMillis = customStartMillis,
            customEndMillis = customEndMillis,
            onPresetSelected = onPresetSelected,
            onCustomRangeSelected = onCustomRangeSelected
        )

        val reviewMessage = when (uiState) {
            is PermissionUiState.ReviewNeeded -> uiState.message
            is PermissionUiState.Error -> uiState.message
            else -> null
        }

        if (reviewMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2A2111)
                ),
                border = BorderStroke(1.dp, Color(0xFF7C6430).copy(alpha = 0.4f))
            ) {
                Text(
                    text = reviewMessage,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFF0D38A)
                )
            }
        }

        ScanSelectionSummary(selection = activeSelection)
        LocalPrivacyBadge()

        Button(
            onClick = onSyncClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = Color(0xFF38E07A).copy(alpha = 0.25f),
                    spotColor = Color(0xFF38E07A).copy(alpha = 0.25f)
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF38E07A),
                contentColor = Color(0xFF062713)
            ),
            shape = RoundedCornerShape(28.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Continue Scan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (showDebugFixtureAction) {
            TextButton(
                onClick = onDebugFixtureClicked,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Use Debug SMS Fixture",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StepPill() {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFF242424))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Step 2/2",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFC7C7C7)
        )
    }
}

@Composable
private fun ScanSuccessHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF134B2F), Color(0xFF0F271B))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(28.dp))
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF32D97A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = Color(0xFF07331A)
                )
            }
            Text(
                text = "Permissions unlocked",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFFF5F5F5),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Choose how far back CardyOz should look before the first dashboard is prepared.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9FB7A8),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScanPeriodSection(
    selectedPreset: InitialSmsScanRange,
    customStartMillis: Long?,
    customEndMillis: Long?,
    onPresetSelected: (InitialSmsScanRange) -> Unit,
    onCustomRangeSelected: (Long, Long) -> Unit
) {
    var showCustomRangePicker by rememberSaveable { mutableStateOf(false) }
    val dateRangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = customStartMillis,
        initialSelectedEndDateMillis = customEndMillis
    )

    if (showCustomRangePicker) {
        DatePickerDialog(
            onDismissRequest = { showCustomRangePicker = false },
            confirmButton = {
                TextButton(
                    enabled = dateRangePickerState.selectedStartDateMillis != null &&
                        dateRangePickerState.selectedEndDateMillis != null,
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis
                        if (start != null && end != null) {
                            onCustomRangeSelected(start, end)
                            showCustomRangePicker = false
                        }
                    }
                ) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomRangePicker = false }) {
                    Text("Cancel")
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = Color(0xFF171717),
                titleContentColor = Color(0xFFF3F3F3),
                headlineContentColor = Color(0xFFF3F3F3),
                weekdayContentColor = Color(0xFFA7A7A7),
                subheadContentColor = Color(0xFFA7A7A7),
                navigationContentColor = Color(0xFFD0B0FF),
                yearContentColor = Color(0xFFF3F3F3),
                currentYearContentColor = Color(0xFFD0B0FF),
                selectedYearContentColor = Color(0xFF171717),
                selectedYearContainerColor = Color(0xFFD0B0FF),
                dayContentColor = Color(0xFFF3F3F3),
                disabledDayContentColor = Color(0xFF666666),
                selectedDayContentColor = Color(0xFF171717),
                selectedDayContainerColor = Color(0xFF38E07A),
                todayContentColor = Color(0xFF38E07A),
                todayDateBorderColor = Color(0xFF38E07A)
            )
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                title = null,
                headline = null,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = Color(0xFF171717),
                    titleContentColor = Color(0xFFF3F3F3),
                    headlineContentColor = Color(0xFFF3F3F3),
                    weekdayContentColor = Color(0xFFA7A7A7),
                    subheadContentColor = Color(0xFFA7A7A7),
                    navigationContentColor = Color(0xFFD0B0FF),
                    yearContentColor = Color(0xFFF3F3F3),
                    currentYearContentColor = Color(0xFFD0B0FF),
                    selectedYearContentColor = Color(0xFF171717),
                    selectedYearContainerColor = Color(0xFFD0B0FF),
                    dayContentColor = Color(0xFFF3F3F3),
                    disabledDayContentColor = Color(0xFF666666),
                    selectedDayContentColor = Color(0xFF171717),
                    selectedDayContainerColor = Color(0xFF38E07A),
                    todayContentColor = Color(0xFF38E07A),
                    todayDateBorderColor = Color(0xFF38E07A)
                )
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scan Period",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "SELECT ONE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScanRangeTile(
                    modifier = Modifier.weight(1f),
                    title = InitialSmsScanRange.LAST_THREE_MONTHS.label,
                    icon = Icons.Default.CalendarMonth,
                    isSelected = selectedPreset == InitialSmsScanRange.LAST_THREE_MONTHS,
                    onClick = { onPresetSelected(InitialSmsScanRange.LAST_THREE_MONTHS) }
                )
                ScanRangeTile(
                    modifier = Modifier.weight(1f),
                    title = InitialSmsScanRange.THIS_YEAR.label,
                    icon = Icons.Default.CalendarToday,
                    isSelected = selectedPreset == InitialSmsScanRange.THIS_YEAR,
                    onClick = { onPresetSelected(InitialSmsScanRange.THIS_YEAR) }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ScanRangeTile(
                    modifier = Modifier.weight(1f),
                    title = InitialSmsScanRange.THIS_FINANCIAL_YEAR.label,
                    icon = Icons.Default.AccountBalance,
                    isSelected = selectedPreset == InitialSmsScanRange.THIS_FINANCIAL_YEAR,
                    onClick = { onPresetSelected(InitialSmsScanRange.THIS_FINANCIAL_YEAR) }
                )
                ScanRangeTile(
                    modifier = Modifier.weight(1f),
                    title = InitialSmsScanRange.ALL.label,
                    icon = Icons.Default.History,
                    isSelected = selectedPreset == InitialSmsScanRange.ALL && customStartMillis == null,
                    onClick = { onPresetSelected(InitialSmsScanRange.ALL) }
                )
            }
        }

        CustomRangeButton(
            customStartMillis = customStartMillis,
            customEndMillis = customEndMillis,
            isSelected = selectedPreset == InitialSmsScanRange.ALL && customStartMillis != null && customEndMillis != null,
            onClick = { showCustomRangePicker = true }
        )
    }
}

@Composable
private fun ScanRangeTile(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFD0A4FF) else Color(0xFF1F1F1F)
        ),
        border = BorderStroke(1.dp, if (isSelected) Color(0xFFE2C6FF) else Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color(0xFF5B2E8E) else Color(0xFF54E98A),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF3B1F5D) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CustomRangeButton(
    customStartMillis: Long?,
    customEndMillis: Long?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val subtitle = if (customStartMillis != null && customEndMillis != null) {
        "${formatRangeDate(customStartMillis)} - ${formatRangeDate(customEndMillis)}"
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF202329) else Color(0xFF1A1A1A)
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) Color(0xFF8DB69C).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.05f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = Color(0xFFDBE0E6),
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Custom Range",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ScanSelectionSummary(selection: InitialSmsScanSelection) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF211A35)),
        border = BorderStroke(1.dp, Color(0xFF7C63A5).copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Message,
                    contentDescription = null,
                    tint = Color(0xFFD2B5FF),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selection.label(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF4EEFF)
                )
                Text(
                    text = selection.description(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC2B6D9)
                )
            }
        }
    }
}

@Composable
private fun LocalPrivacyBadge() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF151515))
            .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color(0xFF9CC4AC),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Local on-device processing only",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF9CC4AC),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SyncingView(uiState: PermissionUiState) {
    val infiniteTransition = rememberInfiniteTransition(label = "sync-loader")
    val scanPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan-phase"
    )
    val syncProgress = (uiState as? PermissionUiState.Loading)?.let { loading ->
        if (loading.total > 0) {
            (loading.current.toFloat() / loading.total.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = syncProgress ?: (0.22f + scanPhase * 0.56f),
        animationSpec = tween(500),
        label = "loader-progress"
    )
    val percentage = ((syncProgress ?: animatedProgress) * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SmsScanLoaderIllustration(
            progress = animatedProgress,
            phase = scanPhase,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )
        
        Spacer(modifier = Modifier.height(28.dp))
        
        Text(
            text = "Analyzing Messages",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Status Message
        if (uiState is PermissionUiState.Loading) {
            Text(
                text = uiState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 26.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF54E98A)
                )
            }
            
            if (uiState.total > 0) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "${uiState.current} of ${uiState.total} messages scanned",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${(uiState.current.toFloat() / uiState.total.toFloat() * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = "Preparing local environment...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeatureItem(text: String, icon: ImageVector, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SmsScanLoaderIllustration(
    progress: Float,
    phase: Float,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier.aspectRatio(1.58f),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(34.dp)
        val scanWaypoints = listOf(
            OffsetFraction(-0.34f, -0.18f),
            OffsetFraction(-0.16f, -0.26f),
            OffsetFraction(0.06f, -0.22f),
            OffsetFraction(0.28f, -0.16f),
            OffsetFraction(0.36f, -0.02f),
            OffsetFraction(0.22f, 0.14f),
            OffsetFraction(0.04f, 0.22f),
            OffsetFraction(-0.18f, 0.18f),
            OffsetFraction(-0.34f, 0.08f),
            OffsetFraction(-0.24f, -0.04f),
            OffsetFraction(0.00f, 0.02f),
            OffsetFraction(0.30f, 0.10f)
        )
        val segmentCount = scanWaypoints.size - 1
        val rawSegment = (phase * segmentCount).coerceIn(0f, segmentCount.toFloat())
        val segmentIndex = rawSegment.toInt().coerceAtMost(segmentCount - 1)
        val segmentProgress = (rawSegment - segmentIndex).coerceIn(0f, 1f)
        val easedProgress = FastOutSlowInEasing.transform(segmentProgress)
        val start = scanWaypoints[segmentIndex]
        val end = scanWaypoints[segmentIndex + 1]
        val currentX = lerp(start.xFraction, end.xFraction, easedProgress)
        val currentY = lerp(start.yFraction, end.yFraction, easedProgress)
        val zoomPhase = ((phase * 0.45f) % 1f)
        val currentScale = 0.94f + (0.12f * zoomInOut(zoomPhase))
        val horizontalTravel = maxWidth * 0.36f
        val verticalTravel = maxHeight * 0.18f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(cardShape)
                .background(Color(0xFF0E1210))
                .border(2.dp, Color(0xFF223327), cardShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clampedProgress)
                    .background(Color(0xFF1A4E2F).copy(alpha = 0.82f))
            )

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clampedProgress.coerceAtLeast(0.001f))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF2ECC71).copy(alpha = 0.20f),
                                Color(0xFF2ECC71).copy(alpha = 0.0f)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .padding(start = 28.dp, top = 26.dp)
                    .size(width = 44.dp, height = 28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF718774).copy(alpha = 0.14f))
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 24.dp, top = 24.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color(0xFF6E7D70).copy(alpha = 0.18f), CircleShape)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 28.dp, bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 84.dp, height = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF718774).copy(alpha = 0.14f))
                )
                Box(
                    modifier = Modifier
                        .size(width = 60.dp, height = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF718774).copy(alpha = 0.12f))
                )
            }
        }

        Box(
            modifier = Modifier
                .size(104.dp)
                .graphicsLayer {
                    translationX = currentX * horizontalTravel.toPx()
                    translationY = currentY * verticalTravel.toPx()
                    scaleX = currentScale
                    scaleY = currentScale
                }
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF2ECC71).copy(alpha = 0.18f),
                    spotColor = Color(0xFF2ECC71).copy(alpha = 0.18f)
                )
                .clip(CircleShape)
                .background(Color(0xFF101614).copy(alpha = 0.92f))
                .border(1.dp, Color(0xFF2ECC71).copy(alpha = 0.20f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Color(0xFF54E98A),
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

private data class OffsetFraction(
    val xFraction: Float,
    val yFraction: Float
)

private fun lerp(start: Float, end: Float, fraction: Float): Float {
    return start + (end - start) * fraction
}

private fun zoomInOut(phase: Float): Float {
    return if (phase < 0.5f) {
        phase / 0.5f
    } else {
        (1f - phase) / 0.5f
    }
}

private fun formatRangeDate(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}

@Preview(showBackground = true, backgroundColor = 0xFF131313)
@Composable
private fun SmsScanLoaderIllustrationPreview() {
    Column(
        modifier = Modifier
            .background(Color(0xFF131313))
            .padding(24.dp)
    ) {
        SmsScanLoaderIllustration(
            progress = 0.35f,
            phase = 0.4f,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF131313, heightDp = 760)
@Composable
private fun SyncingViewPreview() {
    SyncingView(
        PermissionUiState.Loading(
            current = 420,
            total = 1200,
            message = "Processed 420/1200 messages"
        )
    )
}

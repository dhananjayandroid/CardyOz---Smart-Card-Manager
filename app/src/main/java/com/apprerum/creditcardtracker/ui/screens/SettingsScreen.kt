package com.apprerum.creditcardtracker.ui.screens

import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Help
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.ArrowBackIosNew

import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email

import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import com.apprerum.creditcardtracker.ui.navigation.Screen
import com.apprerum.creditcardtracker.ui.theme.ThemeMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.apprerum.creditcardtracker.BuildConfig
import com.apprerum.creditcardtracker.ui.components.AppBar
import com.apprerum.creditcardtracker.ui.theme.BackgroundDark

import com.apprerum.creditcardtracker.ui.components.CommonCard
import com.apprerum.creditcardtracker.ui.theme.TextSecondary
import com.apprerum.creditcardtracker.ui.viewmodel.DebugImportUiState
import com.apprerum.creditcardtracker.ui.viewmodel.SettingsViewModel

@Suppress("DEPRECATION")
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val debugImportState by viewModel.debugImportState.collectAsState()
    var showPremiumDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showComingSoonDialog by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(debugImportState) {
        when (val state = debugImportState) {
            is DebugImportUiState.Success -> {
                android.widget.Toast.makeText(
                    context,
                    "Imported ${state.total} fixture SMS, ${state.statements} statements, ${state.payments} payments",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                viewModel.resetDebugImportState()
            }
            is DebugImportUiState.Error -> {
                android.widget.Toast.makeText(
                    context,
                    state.message,
                    android.widget.Toast.LENGTH_LONG
                ).show()
                viewModel.resetDebugImportState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Settings",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Free",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Upgrade Card
            CommonCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showPremiumDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFC107))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Upgrade to Premium",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Unlock AI insights & Remove Ads",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // General Settings
            Text(
                text = "General",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )
            SettingsCard {
                SettingsItem(
                    icon = Icons.Default.Palette,
                    title = "Theme",
                    subtitle = when(themeMode) {
                        ThemeMode.NEON -> "Neon"
                        ThemeMode.SYSTEM_DARK -> "System Dark"
                        ThemeMode.SYSTEM_LIGHT -> "System Light"
                    },
                    onClick = { showThemeDialog = true }
                )
                SettingsItem(
                    icon = Icons.Default.AccountBalance,
                    title = "Manage Banks",
                    subtitle = "Add or remove banks",
                    onClick = { navController.navigate(Screen.BankManagement.route) }
                )
                SettingsItem(
                    icon = Icons.Default.CreditCard,
                    title = "Manage Cards",
                    subtitle = "Add or remove credit cards",
                    onClick = { navController.navigate(Screen.CardManagement.route) }
                )
                SettingsItem(
                    icon = Icons.Default.Link,
                    title = "Unlinked Payments",
                    subtitle = "Manage payments not linked to statements",
                    onClick = { navController.navigate(Screen.UnlinkedPayments.route) }
                )
                SettingsItem(
                    icon = Icons.Default.AirplanemodeActive,
                    title = "Offline Mode",
                    subtitle = "Use app without internet",
                    trailing = {
                        Switch(
                            checked = isOfflineMode,
                            onCheckedChange = { 
                                // Offline mode is a premium feature
                                showPremiumDialog = true 
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.surface,
                                uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Support
            Text(
                text = "Support",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )
            SettingsCard {
                SettingsItem(
                    icon = Icons.Default.Help,
                    title = "Help & Support",
                    onClick = { showSupportDialog = true }
                )
                SettingsItem(
                    icon = Icons.Default.Share,
                    title = "Share App",
                    onClick = { shareApp(context) }
                )
                SettingsItem(
                    icon = Icons.Default.Star,
                    title = "Rate Us",
                    onClick = { openUrl(context, "https://play.google.com/store/apps/details?id=com.djay.cardyoz") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // About
            Text(
                text = "About",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )
            SettingsCard {
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "Version",
                    subtitle = com.apprerum.creditcardtracker.BuildConfig.VERSION_NAME
                )
                SettingsItem(
                    icon = Icons.Default.Description,
                    title = "Privacy Policy",
                    onClick = {
                        val url = "https://cardyoz.site/privacy-policy"
                        val encodedUrl = java.net.URLEncoder.encode(url, java.nio.charset.StandardCharsets.UTF_8.toString())
                        navController.navigate(Screen.WebView.createRoute(encodedUrl, "Privacy Policy"))
                    }
                )
                SettingsItem(
                    icon = Icons.Default.Security,
                    title = "Terms of Service",
                    onClick = {
                        val url = "https://cardyoz.site/terms-conditions"
                        val encodedUrl = java.net.URLEncoder.encode(url, java.nio.charset.StandardCharsets.UTF_8.toString())
                        navController.navigate(Screen.WebView.createRoute(encodedUrl, "Terms of Service"))
                    }
                )
            }

            if (BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Debug Tools",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
                SettingsCard {
                    SettingsItem(
                        icon = Icons.Default.Storage,
                        title = "Import SMS Fixture",
                        subtitle = when (debugImportState) {
                            DebugImportUiState.Importing -> "Rebuilding database from bundled real-SMS fixture..."
                            else -> "Reset the local database and seed it from the captured SMS corpus."
                        },
                        trailing = {
                            if (debugImportState is DebugImportUiState.Importing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    Icons.Default.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        onClick = {
                            if (debugImportState !is DebugImportUiState.Importing) {
                                viewModel.importDebugSmsFixture()
                            }
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPremiumDialog) {
        PremiumDialog(
            onDismiss = { showPremiumDialog = false },
            onComingSoon = { plan ->
                showPremiumDialog = false
                showComingSoonDialog = plan
            }
        )
    }

    if (showSupportDialog) {
        SupportDialog(
            onDismiss = { showSupportDialog = false },
            onEmail = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:support@apprerum.com")
                    putExtra(Intent.EXTRA_SUBJECT, "Support Request - CardyOz")
                }
                context.startActivity(Intent.createChooser(intent, "Send Email"))
            },
            onWebsite = { openUrl(context, "https://cardyoz.site/contact") }
        )
    }

    if (showComingSoonDialog != null) {
        AlertDialog(
            onDismissRequest = { showComingSoonDialog = null },
            title = { Text("Coming Soon", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("$showComingSoonDialog is currently under development and will be available in the next update!", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { showComingSoonDialog = null }) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = themeMode,
            onDismiss = { showThemeDialog = false },
            onThemeSelected = { mode ->
                viewModel.setThemeMode(mode)
                showThemeDialog = false
            }
        )
    }
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: ThemeMode,
    onDismiss: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Theme", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                ThemeMode.values().forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeSelected(mode) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.RadioButton(
                            selected = mode == currentTheme,
                            onClick = { onThemeSelected(mode) },
                            colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when(mode) {
                                ThemeMode.NEON -> "Neon"
                                ThemeMode.SYSTEM_DARK -> "System Dark"
                                ThemeMode.SYSTEM_LIGHT -> "System Light"
                            },
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun SettingsCard(content: @Composable () -> Unit) {
    CommonCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null, onClick = onClick ?: {})
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) {
                Text(text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun PremiumDialog(
    onDismiss: () -> Unit,
    onComingSoon: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFFFFC107))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upgrade to Premium", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        text = {
            Column {
                Text("Choose your plan:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                
                // Option 1
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Remove Ads", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("₹499", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("One-time payment for ad-free experience", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onComingSoon("Premium Plan") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Coming Soon")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Option 2
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("AI & Smart Features", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                        }
                        Text("Recurring membership for advanced AI insights", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onComingSoon("AI Membership") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107), contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Coming Soon")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun SupportDialog(
    onDismiss: () -> Unit,
    onEmail: () -> Unit,
    onWebsite: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Help & Support", color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEmail)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Email Support", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("support@apprerum.com", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onWebsite)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Visit Website", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("cardyoz.site/contact", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun shareApp(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out CardyOz - The Smart Credit Card Manager! 💳\n\nTrack your spending, manage bills, and never miss a payment.\n\nDownload now: https://play.google.com/store/apps/details?id=com.djay.cardyoz")
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

package com.example.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.ui.components.GlassmorphicCard
import com.example.ui.viewmodel.DualAppsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: DualAppsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    val themeMode by viewModel.themeMode.collectAsState()
    val dynamicColors by viewModel.dynamicColors.collectAsState()
    val animationsEnabled by viewModel.animationsEnabled.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    var showLanguageMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("App Preferences", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Mode Preference
            item {
                Text(
                    text = "Aesthetic Styles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                GlassmorphicCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Display Theme", fontWeight = FontWeight.Bold)
                            }

                            var expandedTheme by remember { mutableStateOf(false) }
                            Box {
                                TextButton(onClick = { expandedTheme = true }) {
                                    Text(
                                        text = when (themeMode) {
                                            "dark" -> "Dark Mode"
                                            "light" -> "Light Mode"
                                            else -> "Follow System"
                                        }
                                    )
                                }
                                DropdownMenu(expanded = expandedTheme, onDismissRequest = { expandedTheme = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Follow System Default") },
                                        onClick = {
                                            viewModel.setThemeMode("system")
                                            expandedTheme = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Light Mode") },
                                        onClick = {
                                            viewModel.setThemeMode("light")
                                            expandedTheme = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Dark Mode") },
                                        onClick = {
                                            viewModel.setThemeMode("dark")
                                            expandedTheme = false
                                        }
                                    )
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Dynamic Color Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(imageVector = Icons.Default.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Dynamic Material You Color", fontWeight = FontWeight.Bold)
                                    Text("Extract colors dynamically from device wallpaper.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = dynamicColors,
                                onCheckedChange = { viewModel.setDynamicColors(it) }
                            )
                        }

                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Animations Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(imageVector = Icons.Default.Animation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Interface Animations", fontWeight = FontWeight.Bold)
                                    Text("Enable responsive UI transitions and fades.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = animationsEnabled,
                                onCheckedChange = { viewModel.setAnimationsEnabled(it) }
                            )
                        }
                    }
                }
            }

            // Language Preference
            item {
                Text(
                    text = "System Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                GlassmorphicCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Language Selector", fontWeight = FontWeight.Bold)
                            }

                            Box {
                                TextButton(onClick = { showLanguageMenu = true }) {
                                    Text(
                                        text = when (appLanguage) {
                                            "en" -> "English"
                                            "es" -> "Español"
                                            "de" -> "Deutsch"
                                            "fr" -> "Français"
                                            "ar" -> "العربية"
                                            else -> "System Default"
                                        }
                                    )
                                }
                                DropdownMenu(expanded = showLanguageMenu, onDismissRequest = { showLanguageMenu = false }) {
                                    DropdownMenuItem(text = { Text("Follow System Default") }, onClick = { viewModel.setAppLanguage("system"); showLanguageMenu = false })
                                    DropdownMenuItem(text = { Text("English") }, onClick = { viewModel.setAppLanguage("en"); showLanguageMenu = false })
                                    DropdownMenuItem(text = { Text("Español") }, onClick = { viewModel.setAppLanguage("es"); showLanguageMenu = false })
                                    DropdownMenuItem(text = { Text("Deutsch") }, onClick = { viewModel.setAppLanguage("de"); showLanguageMenu = false })
                                    DropdownMenuItem(text = { Text("Français") }, onClick = { viewModel.setAppLanguage("fr"); showLanguageMenu = false })
                                    DropdownMenuItem(text = { Text("العربية") }, onClick = { viewModel.setAppLanguage("ar"); showLanguageMenu = false })
                                }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Notifications toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Security Notifications", fontWeight = FontWeight.Bold)
                                    Text("Alert when profile settings alter or dual clones install.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                            )
                        }
                    }
                }
            }

            // Security / Privacy Panel
            item {
                Text(
                    text = "Security & Assurance",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                GlassmorphicCard(borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text("No Data Collection Policy", fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Dual Apps Manager Pro runs 100% offline-first. Your favorites lists, logs, and Web Sandbox configs are encrypted locally inside DataStore/Room. No background analytics or telemetries exist.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // About section
            item {
                GlassmorphicCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Dual Apps Manager Pro", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("v1.0 (Build 2026)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Fully compliant with Google Play Store Security standards. Powered by standard Kotlin Coroutines, Jetpack Compose, and Room Persistence.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

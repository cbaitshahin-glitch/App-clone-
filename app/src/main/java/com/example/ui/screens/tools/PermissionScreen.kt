package com.example.ui.screens.tools

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppItem
import com.example.ui.components.AppIconLoader
import com.example.ui.components.GlassmorphicCard
import com.example.ui.viewmodel.DualAppsViewModel

data class PermissionGroup(
    val name: String,
    val description: String,
    val manifestString: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionScreen(
    viewModel: DualAppsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAppDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val appsList by viewModel.rawInstalledApps.collectAsState()

    // Major system permissions we want to inspect
    val permissionGroups = remember {
        listOf(
            PermissionGroup("Camera Access", "Allows apps to capture pictures and record videos.", "android.permission.CAMERA", Icons.Default.CameraAlt, Color(0xFFE91E63)),
            PermissionGroup("Location Tracking", "Allows precise GPS tracking or approximate cellular location.", "android.permission.ACCESS_FINE_LOCATION", Icons.Default.LocationOn, Color(0xFF4CAF50)),
            PermissionGroup("Contacts Access", "Allows apps to view, search, or edit address book listings.", "android.permission.READ_CONTACTS", Icons.Default.Contacts, Color(0xFF2196F3)),
            PermissionGroup("External Storage", "Allows reading images, documents, or private device files.", "android.permission.READ_EXTERNAL_STORAGE", Icons.Default.FolderOpen, Color(0xFFFF9800)),
            PermissionGroup("Phone State", "Allows reading phone numbers, network stats, or call details.", "android.permission.READ_PHONE_STATE", Icons.Default.PhoneInTalk, Color(0xFF9C27B0)),
            PermissionGroup("Notifications", "Allows background services to push status alerts or alerts.", "android.permission.POST_NOTIFICATIONS", Icons.Default.Notifications, Color(0xFF00BCD4))
        )
    }

    // Map each permission group to the list of apps requesting it
    val categorizedApps = remember(appsList) {
        val pm = context.packageManager
        permissionGroups.associateWith { group ->
            appsList.filter { app ->
                try {
                    val pkgInfo = pm.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
                    pkgInfo.requestedPermissions?.contains(group.manifestString) == true
                } catch (e: Exception) {
                    false
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Permission audit", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassmorphicCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) {
                    Text(
                        text = "Security Inspection Audit",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Review which applications request critical hardware and privacy access on your system. Tap any permission row to expand.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(permissionGroups) { group ->
                val matchingApps = categorizedApps[group] ?: emptyList()
                PermissionGroupRow(
                    group = group,
                    apps = matchingApps,
                    onNavigateToAppDetail = onNavigateToAppDetail
                )
            }
        }
    }
}

@Composable
fun PermissionGroupRow(
    group: PermissionGroup,
    apps: List<AppItem>,
    onNavigateToAppDetail: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (expanded) 0.5f else 0.25f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (expanded) group.color.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(group.color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = group.icon,
                        contentDescription = null,
                        tint = group.color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = group.description,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Badge(
                    containerColor = group.color.copy(alpha = 0.2f),
                    contentColor = group.color
                ) {
                    Text(
                        text = "${apps.size} apps",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    if (apps.isEmpty()) {
                        Text(
                            text = "No packages currently request this capability.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        apps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateToAppDetail(app.packageName) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppIconLoader(packageName = app.packageName, size = 32)
                                Column {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

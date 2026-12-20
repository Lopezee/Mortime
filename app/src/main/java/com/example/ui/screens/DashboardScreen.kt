package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.DeviceServiceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DeviceServiceViewModel,
    onNavigateToApps: () -> Unit,
    onNavigateToShield: () -> Unit,
    onNavigateToService: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val shieldedCount = state.apps.count { it.isShielded }
    val totalApps = state.apps.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.isShieldActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.isShieldActive) Icons.Default.Security else Icons.Default.Warning,
                            contentDescription = "Shield Status",
                            tint = if (state.isShieldActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = if (state.isShieldActive) "Device Shield Active" else "Shield Disarmed",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Switch(
                        checked = state.isShieldActive,
                        onCheckedChange = { viewModel.toggleMasterShield() },
                        modifier = Modifier.testTag("master_shield_switch")
                    )
                }

                Text(
                    text = if (state.isShieldActive)
                        "Blocking full-screen alerts, popups, and maintaining hardened background persistence."
                    else
                        "Warning: Device is vulnerable to system popups and alerts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick Stats Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Total Apps",
                value = "$totalApps",
                icon = Icons.Default.Apps,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToApps
            )
            StatCard(
                title = "Popups Blocked",
                value = "${state.blockedAlertsCount}",
                icon = Icons.Default.Block,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToShield
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Protected Apps",
                value = "$shieldedCount/$totalApps",
                icon = Icons.Default.Shield,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToApps
            )
            StatCard(
                title = "Background Service",
                value = if (state.isBackgroundServiceRunning) "Running Hard" else "Paused",
                icon = Icons.Default.Memory,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToService
            )
        }

        // Quick Actions Section
        Text(
            text = "Advanced Controls",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                NavigationListItem(
                    icon = Icons.Default.AppBlocking,
                    title = "Popup & Alert Blocker",
                    subtitle = "Manage full-screen alerts and popup rules",
                    onClick = onNavigateToShield
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                NavigationListItem(
                    icon = Icons.Default.ListAlt,
                    title = "App List & Service Manager",
                    subtitle = "View system apps, user apps, and Device Service App",
                    onClick = onNavigateToApps
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                NavigationListItem(
                    icon = Icons.Default.Power,
                    title = "Background Persistence",
                    subtitle = "Ensure unstopped background operation",
                    onClick = onNavigateToService
                )
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun NavigationListItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

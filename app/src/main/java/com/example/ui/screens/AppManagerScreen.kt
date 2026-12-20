package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppItem
import com.example.viewmodel.AppFilter
import com.example.viewmodel.DeviceServiceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppManagerScreen(viewModel: DeviceServiceViewModel) {
    val state by viewModel.uiState.collectAsState()
    var selectedAppForDetail by remember { mutableStateOf<AppItem?>(null) }

    val filteredApps = state.apps.filter { app ->
        val matchesSearch = app.appName.contains(state.searchQuery, ignoreCase = true) ||
                app.packageName.contains(state.searchQuery, ignoreCase = true)

        val matchesFilter = when (state.selectedFilter) {
            AppFilter.ALL -> true
            AppFilter.USER -> !app.isSystem && !app.isDeviceServiceApp
            AppFilter.SYSTEM -> app.isSystem || app.isDeviceServiceApp
            AppFilter.SHIELDED -> app.isShielded
            AppFilter.POPUP_BLOCKED -> app.isPopupBlocked
        }

        matchesSearch && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("app_search_input"),
            placeholder = { Text("Search all system & user apps...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        // Filter Chips Row
        ScrollableTabRow(
            selectedTabIndex = AppFilter.values().indexOf(state.selectedFilter),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            AppFilter.values().forEach { filter ->
                Tab(
                    selected = state.selectedFilter == filter,
                    onClick = { viewModel.setFilter(filter) },
                    text = {
                        Text(
                            text = when (filter) {
                                AppFilter.ALL -> "All (${state.apps.size})"
                                AppFilter.USER -> "User Apps"
                                AppFilter.SYSTEM -> "System & Service"
                                AppFilter.SHIELDED -> "Shielded"
                                AppFilter.POPUP_BLOCKED -> "Popups Blocked"
                            }
                        )
                    }
                )
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (filteredApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No apps found matching criteria.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    AppItemCard(
                        app = app,
                        onShieldToggle = { viewModel.toggleShield(app.packageName) },
                        onPopupBlockToggle = { viewModel.togglePopupBlock(app.packageName) },
                        onClick = { selectedAppForDetail = app }
                    )
                }
            }
        }
    }

    // App Detail Bottom Sheet
    selectedAppForDetail?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedAppForDetail = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = app.appName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(text = app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (app.isDeviceServiceApp) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("Core Service", modifier = Modifier.padding(4.dp))
                        }
                    } else if (app.isSystem) {
                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                            Text("System", modifier = Modifier.padding(4.dp))
                        }
                    }
                }

                Divider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Version", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${app.versionName} (${app.versionCode})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Category", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(app.category, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("App Shield", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("Protect against unauthorized access", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = app.isShielded,
                        onCheckedChange = { viewModel.toggleShield(app.packageName) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Block Popups & Alerts", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("Suppress intrusive full-screen alerts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = app.isPopupBlocked,
                        onCheckedChange = { viewModel.togglePopupBlock(app.packageName) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun AppItemCard(
    app: AppItem,
    onShieldToggle: () -> Unit,
    onPopupBlockToggle: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (app.isDeviceServiceApp) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (app.isDeviceServiceApp) Icons.Default.AdminPanelSettings
                    else if (app.isSystem) Icons.Default.SettingsSystemDaydream
                    else Icons.Default.Android,
                    contentDescription = app.appName,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    if (app.isDeviceServiceApp) {
                        Badge(containerColor = MaterialTheme.colorScheme.primary) {
                            Text("Service", modifier = Modifier.padding(2.dp))
                        }
                    }
                }
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onShieldToggle) {
                    Icon(
                        imageVector = if (app.isShielded) Icons.Default.Shield else Icons.Default.Security,
                        contentDescription = "Shield",
                        tint = if (app.isShielded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onPopupBlockToggle) {
                    Icon(
                        imageVector = if (app.isPopupBlocked) Icons.Default.Block else Icons.Default.CheckCircleOutline,
                        contentDescription = "Popup Blocker",
                        tint = if (app.isPopupBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

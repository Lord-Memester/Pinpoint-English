package com.pocketeverything.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketeverything.app.BuildConfig
import com.pocketeverything.app.data.AppSettings
import com.pocketeverything.app.data.ChangelogState
import com.pocketeverything.app.data.ReleaseUpdateInfo
import com.pocketeverything.app.data.UpdateCheckState
import com.pocketeverything.app.data.UpdateChecker
import com.pocketeverything.app.filter.FilterConfig
import com.pocketeverything.app.filter.RootDataScope
import com.pocketeverything.app.filter.Tier2PriorityEntry
import com.pocketeverything.app.fs.ModeAvailability
import com.pocketeverything.app.indexer.IndexProgressState
import com.pocketeverything.app.indexer.Tier1Phase
import com.pocketeverything.app.indexer.Tier2Phase
import com.pocketeverything.app.search.AccessMode
import com.pocketeverything.app.ui.components.BrandMarkIcon
import com.pocketeverything.app.ui.components.DocSizeSliderScale
import com.pocketeverything.app.ui.components.MagneticSnapSlider
import com.pocketeverything.app.ui.components.SliderQuickNode
import com.pocketeverything.app.ui.theme.Amber400
import com.pocketeverything.app.ui.theme.Emerald400
import com.pocketeverything.app.ui.theme.LocalCardOpacity
import com.pocketeverything.app.ui.theme.LocalHasCustomBg
import com.pocketeverything.app.ui.theme.Rose400
import com.pocketeverything.app.ui.theme.groupedBackdrop
import com.pocketeverything.app.ui.theme.groupedCard
import com.pocketeverything.app.ui.theme.lowOpacityCardBorder
import com.pocketeverything.app.ui.theme.rememberAppHaptics

private enum class DirPickTarget {
    EXCLUDE,
    INCLUDE,
    TIER2_ALLOW
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    modeStatuses: Map<AccessMode, ModeAvailability>,
    indexProgress: IndexProgressState,
    updateState: UpdateCheckState,
    onBack: () -> Unit,
    onSelectMode: (AccessMode) -> Unit,
    onSetClearIndexOnModeSwitch: (Boolean) -> Unit,
    onSetShowRetainedModeRecords: (Boolean) -> Unit,
    onOpenThemeSettings: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onOpenShizukuGuide: () -> Unit,
    onRefreshModes: () -> Unit,
    onUpdateFilterConfig: (FilterConfig) -> Unit,
    onBrowseDirectories: suspend (String) -> List<String> = { emptyList() },
    onSetShowRecentOnEmpty: (Boolean) -> Unit,
    onSetPreviewPreference: (Boolean) -> Unit,
    onSetSystemFilePickerEnabled: (Boolean) -> Unit = {},
    onSetRealtimeMonitor: (Boolean) -> Unit,
    onQuickSync: () -> Unit,
    onFullRebuild: () -> Unit,
    onCancelScan: () -> Unit,
    onDismissScanError: () -> Unit,
    onSetReceiveStableUpdates: (Boolean) -> Unit,
    onSetReceiveBetaUpdates: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenChangelog: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopyUrl: (String) -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val cfg = settings.filterConfig
    var maxTxtMbDraft by remember(cfg.maxTxtMdBytes) {
        mutableIntStateOf((cfg.maxTxtMdBytes / (1024L * 1024L)).toInt())
    }
    var maxDocxMbDraft by remember(cfg.maxDocxBytes) {
        mutableIntStateOf((cfg.maxDocxBytes / (1024L * 1024L)).toInt())
    }
    var maxPdfMbDraft by remember(cfg.maxPdfBytes) {
        mutableIntStateOf((cfg.maxPdfBytes / (1024L * 1024L)).toInt())
    }
    var editWhitelist by remember { mutableStateOf(true) }
    var expandModes by remember { mutableStateOf(false) }
    var dirPickTarget by remember { mutableStateOf<DirPickTarget?>(null) }
    var exactLimitTarget by remember { mutableStateOf<Triple<String, Int, (Int) -> Unit>?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onSetRealtimeMonitor(true)
    }

    val haptics = rememberAppHaptics()
    val hasCustomBg = LocalHasCustomBg.current
    val cardAlpha = LocalCardOpacity.current
    val pageBackdrop = if (hasCustomBg) Color.Transparent else MaterialTheme.colorScheme.groupedBackdrop
    val cardColor = MaterialTheme.colorScheme.groupedCard.copy(alpha = cardAlpha)

    Scaffold(
        containerColor = pageBackdrop,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = pageBackdrop,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = {
                        haptics.tick()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(shape = RoundedCornerShape(20.dp), color = cardColor,
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BrandMarkIcon(size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pinpoint",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} · #${BuildConfig.VERSION_CODE}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val statusText: Pair<String, Color>? = when (updateState) {
                                is UpdateCheckState.UpToDate -> "You are up to date" to Emerald400
                                is UpdateCheckState.Available -> "New version available: ${updateState.info.tagName}" to MaterialTheme.colorScheme.primary
                                is UpdateCheckState.Error -> "Update check failed: ${updateState.message}" to Rose400
                                else -> null
                            }
                            if (statusText != null) {
                                Text(
                                    text = statusText.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusText.second,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onCheckUpdates,
                            enabled = updateState !is UpdateCheckState.Checking,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            if (updateState is UpdateCheckState.Checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("Checking…", style = MaterialTheme.typography.labelMedium)
                            } else {
                                Text("Check for updates", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    SettingsDivider()
                    val channelIndex = when {
                        settings.receiveBetaUpdates -> 2
                        settings.receiveStableUpdates -> 1
                        else -> 0
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Update channel",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically).padding(end = 12.dp)
                        )
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        Surface(
                            modifier = Modifier.align(Alignment.CenterVertically),
                            shape = RoundedCornerShape(9.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf("Stable" to 1, "Include beta releases" to 2, "Close" to 0).forEach { (label, idx) ->
                                    val selected = channelIndex == idx
                                    Surface(
                                        onClick = {
                                            haptics.tick()
                                            when (idx) {
                                                0 -> {
                                                    onSetReceiveStableUpdates(false)
                                                    onSetReceiveBetaUpdates(false)
                                                }
                                                1 -> {
                                                    onSetReceiveStableUpdates(true)
                                                    onSetReceiveBetaUpdates(false)
                                                }
                                                2 -> {
                                                    onSetReceiveStableUpdates(true)
                                                    onSetReceiveBetaUpdates(true)
                                                }
                                            }
                                        },
                                        modifier = Modifier.heightIn(min = 32.dp),
                                        shape = RoundedCornerShape(7.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.heightIn(min = 32.dp).wrapContentHeight(Alignment.CenterVertically)
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }

            // 1. Access Mode & Permissions (collapsed by default; shows current active mode only)
            SettingsSection(title = "Access modes & permissions", cardColor = cardColor) {
                val activeMode = settings.accessMode
                val activeStatus = modeStatuses[activeMode]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.tick()
                            expandModes = !expandModes
                            if (expandModes) onRefreshModes()
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeMode.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = modeScopeDescription(activeMode),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    ModeStatusChip(activeStatus, isActive = true)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (expandModes) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expandModes) "Collapse mode selection" else "Switch access mode",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = expandModes) {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        AccessMode.entries.forEach { mode ->
                            SettingsDivider()
                            val status = modeStatuses[mode]
                            val selected = settings.accessMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptics.tick()
                                        onSelectMode(mode)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = {
                                        haptics.tick()
                                        onSelectMode(mode)
                                    }
                                )
                                Spacer(Modifier.width(4.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mode.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = modeScopeDescription(mode),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    mode == AccessMode.NORMAL && status is ModeAvailability.NeedsPermission -> {
                                        TextButton(
                                            onClick = onRequestStoragePermission,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Grant access", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    mode == AccessMode.SHIZUKU -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                onClick = onOpenShizukuGuide,
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Guide", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                        contentDescription = "Shizuku guide",
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            ModeStatusChip(status, isActive = selected)
                                        }
                                    }
                                    else -> ModeStatusChip(status, isActive = selected)
                                }
                            }
                        }

                        SettingsDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onRefreshModes() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Recheck mode and permission status", style = MaterialTheme.typography.bodyMedium)
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                SettingsDivider()
                ToggleRow(title = "Clear index when switching modes",
                    subtitle = "When off, records and extracted text from other modes are retained. When on, they are cleared after scanning completes.",
                    checked = settings.clearIndexOnModeSwitch,
                    onCheckedChange = onSetClearIndexOnModeSwitch)
                SettingsDivider()
                ToggleRow(title = "Show records retained from other modes",
                    subtitle = "Show records left by higher-privilege modes in Search and Storage Analyzer.",
                    checked = settings.showRetainedModeRecords,
                    onCheckedChange = onSetShowRetainedModeRecords)
            }

            // 3. Index & Sync Management (with live progress, go-home shortcut & explicit errors)
            SettingsSection(title = "Indexing & synchronization", cardColor = cardColor) {
                val stats = indexProgress.stats
                val tier1Busy = indexProgress.tier1Phase != Tier1Phase.IDLE
                val tier2Busy = indexProgress.tier2Phase != Tier2Phase.IDLE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetricColumn(label = "Total items", value = "${stats.totalEntries}", modifier = Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(28.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    MetricColumn(label = "Extracted text", value = "${stats.indexedDocs}", modifier = Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(28.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    MetricColumn(label = "Pending extraction", value = "${stats.pendingDocs}", modifier = Modifier.weight(1f))
                    VerticalDivider(modifier = Modifier.height(28.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    MetricColumn(label = "Index size", value = FormatUtils.formatBytes(stats.dbSizeBytes), modifier = Modifier.weight(1f))
                }

                if (tier1Busy || tier2Busy) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(CircleShape),
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (tier1Busy) {
                                indexProgress.statusMessage
                            } else {
                                "Extracting document contents in the background · ${indexProgress.tier2ProcessedCount} processed / ${indexProgress.tier2PendingCount} remaining"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onBack,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) { Text("View progress on Home", style = MaterialTheme.typography.labelSmall) }
                        if (tier1Busy) {
                            TextButton(
                                onClick = onCancelScan,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) { Text("Cancel", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                } else if (!indexProgress.errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = indexProgress.errorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onDismissScanError,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) { Text("Got it", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                } else {
                    Text(
                        text = indexProgress.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onQuickSync,
                        enabled = !tier1Busy,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Incremental sync")
                    }
                    Button(
                        onClick = onFullRebuild,
                        enabled = !tier1Busy,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (tier1Busy) "Rebuilding…" else "Rebuild full index")
                    }
                }

                SettingsDivider()
                ToggleRow(
                    title = "Background real-time monitoring",
                    checked = settings.realtimeMonitorEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSetRealtimeMonitor(wantEnable)
                        }
                    }
                )
            }

            // 4. Appearance, Search & Preview Behavior
            SettingsSection(title = "Appearance & search", cardColor = cardColor) {
                val themeSummary = buildString {
                    append(settings.themeMode.label)
                    append(" · ")
                    when {
                        hasCustomBg && settings.extractColorFromBg && settings.customBgSeedArgb != 0 -> append("Background image colors")
                        settings.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> append("System dynamic colors")
                        else -> append(settings.themeAccent.label)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.click()
                            onOpenThemeSettings()
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Theme & Appearance", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    TwoToneSwatchDot(
                        primary = MaterialTheme.colorScheme.primary,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        isSelected = true
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = themeSummary,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open theme settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                SettingsDivider()
                ToggleRow(
                    title = "Prefer built-in preview when tapping files",
                    checked = settings.openContentHitsInPreview,
                    onCheckedChange = onSetPreviewPreference
                )
                SettingsDivider()
                ToggleRow(
                    title = "Show recent files when the search is empty",
                    checked = settings.showRecentOnEmptyQuery,
                    onCheckedChange = onSetShowRecentOnEmpty
                )
                SettingsDivider()
                ToggleRow(
                    title = "System file picker integration",
                    subtitle = "Show Pinpoint when selecting files from external apps such as WeChat and browsers.",
                    checked = settings.systemFilePickerEnabled,
                    onCheckedChange = onSetSystemFilePickerEnabled
                )
                SettingsDivider()
                NavigationRow(
                    title = "Show the welcome guide again",
                    onClick = onReplayOnboarding
                )
            }

            // 5. Directory Scope & Exclusions
            val hasCustomFilterSettings = cfg.skipNoiseCaches != true ||
                FilterConfig.normalizePaths(cfg.customExcludedPaths) != FilterConfig.DEFAULT_EXCLUDED_PATHS ||
                cfg.customIncludedPaths.isNotEmpty()
            SettingsSection(
                title = "Directory rules",
                cardColor = cardColor,
                trailingAction = if (hasCustomFilterSettings) {
                    {
                        Text(
                            text = "Restore defaults",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    haptics.click()
                                    onUpdateFilterConfig(
                                        cfg.copy(
                                            skipNoiseCaches = true,
                                            deduplicateMounts = true,
                                            customExcludedPaths = FilterConfig.DEFAULT_EXCLUDED_PATHS,
                                            customIncludedPaths = emptyList()
                                        )
                                    )
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else null
            ) {
                if (settings.accessMode == AccessMode.ROOT) {
                    val currentRootScope = cfg.rootDataScope()
                    Text(
                        text = "Root /data scope",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RootDataScope.entries.forEach { scope ->
                            FilterChipPill(
                                label = scope.label,
                                selected = currentRootScope == scope,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.tick()
                                    onUpdateFilterConfig(cfg.withRootDataScope(scope))
                                }
                            )
                        }
                    }
                    val rootScopeHint = when (currentRootScope) {
                        RootDataScope.EXCLUDE_ALL -> "Skip the entire /data partition for the fastest scan and minimal system interference."
                        RootDataScope.EXCLUDE_PRIVATE -> "Exclude app-private directories such as /data/data while keeping other system data."
                        RootDataScope.INCLUDE_ALL -> "Include all /data directories, including app-private data."
                        null -> "The /data scan scope is customized using the exclusion list below."
                    }
                    Text(
                        text = rootScopeHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    SettingsDivider()
                }

                ToggleRow(
                    title = "Automatically skip cache and thumbnail directories",
                    checked = cfg.skipNoiseCaches,
                    onCheckedChange = {
                        onUpdateFilterConfig(cfg.copy(skipNoiseCaches = it, deduplicateMounts = true))
                    }
                )
                SettingsDivider()

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipPill(label = "Allowlist (${cfg.customIncludedPaths.size})", selected = editWhitelist,
                        modifier = Modifier.weight(1f), onClick = { editWhitelist = true; haptics.tick() })
                    FilterChipPill(label = "Blocklist (${cfg.customExcludedPaths.size})", selected = !editWhitelist,
                        modifier = Modifier.weight(1f), onClick = { editWhitelist = false; haptics.tick() })
                }
                Text(text = if (editWhitelist) "Index only allowlisted directories. An empty allowlist means no restriction. The blocklist always takes precedence."
                        else "Skip blocklisted directories and all their subdirectories. Both rules apply simultaneously.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 10.dp))
                val rulePaths = if (editWhitelist) cfg.customIncludedPaths else cfg.customExcludedPaths
                rulePaths.forEach { path ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp))
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(path.substringAfterLast('/').ifEmpty { "Root directory" }, style = MaterialTheme.typography.bodyMedium)
                            Text(path, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = {
                            val paths = rulePaths.filterNot { it == path }
                            onUpdateFilterConfig(if (editWhitelist) cfg.copy(customIncludedPaths = paths)
                                else cfg.copy(customExcludedPaths = paths))
                        }) { Text("Remove") }
                    }
                }
                if (rulePaths.isEmpty()) {
                    Text(if (editWhitelist) "No directory restrictions" else "No directories excluded",
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 10.dp))
                }
                if (cfg.customIncludedPaths.any { included -> cfg.customExcludedPaths.any { excluded ->
                    excluded == "/" || included == excluded || included.startsWith("$excluded/")
                } }) {
                    Text("Some allowlisted directories are excluded by the blocklist or Root /data scope. Resolve the conflicting rules.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                FilledTonalButton(onClick = {
                    haptics.click()
                    dirPickTarget = if (editWhitelist) DirPickTarget.INCLUDE else DirPickTarget.EXCLUDE
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (editWhitelist) "Add allowlist directory" else "Add blocklist directory")
                }
            }

            // 6. Document Content Extraction Scope, Caps & Priority
            val defaultAllowedNorm = FilterConfig.normalizeTier2AllowedPrefixes(FilterConfig.DEFAULT_TIER2_ALLOWED_PREFIXES)
            val currentAllowedNorm = FilterConfig.normalizeTier2AllowedPrefixes(cfg.tier2AllowedPrefixes)
            val isStorageScope = currentAllowedNorm == defaultAllowedNorm
            val isAllScope = currentAllowedNorm.isEmpty() || currentAllowedNorm == listOf("/")
            val isCustomScope = !isStorageScope && !isAllScope
            val hasCustomTier2Settings = !isStorageScope ||
                cfg.maxTxtMdBytes != 10L * 1024L * 1024L ||
                cfg.maxDocxBytes != 30L * 1024L * 1024L ||
                cfg.maxPdfBytes != 50L * 1024L * 1024L ||
                cfg.tier2PriorityOrder != FilterConfig.DEFAULT_TIER2_PRIORITY_ORDER

            SettingsSection(
                title = "Document content indexing",
                cardColor = cardColor,
                trailingAction = if (hasCustomTier2Settings) {
                    {
                        Text(
                            text = "Restore defaults",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    haptics.click()
                                    val def = FilterConfig()
                                    maxTxtMbDraft = 10
                                    maxDocxMbDraft = 30
                                    maxPdfMbDraft = 50
                                    onUpdateFilterConfig(
                                        cfg.copy(
                                            tier2AllowedPrefixes = def.tier2AllowedPrefixes,
                                            tier2PriorityOrder = def.tier2PriorityOrder,
                                            maxTxtMdBytes = def.maxTxtMdBytes,
                                            maxDocxBytes = def.maxDocxBytes,
                                            maxPdfBytes = def.maxPdfBytes
                                        )
                                    )
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Content extraction directories",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCustomScope) {
                        FilledTonalButton(
                            onClick = {
                                haptics.click()
                                dirPickTarget = DirPickTarget.TIER2_ALLOW
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Add", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChipPill(
                        label = "Choose directories",
                        selected = isCustomScope,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptics.tick()
                            dirPickTarget = DirPickTarget.TIER2_ALLOW
                        }
                    )
                    FilterChipPill(
                        label = "User storage",
                        selected = isStorageScope,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptics.tick()
                            onUpdateFilterConfig(cfg.copy(tier2AllowedPrefixes = FilterConfig.DEFAULT_TIER2_ALLOWED_PREFIXES))
                        }
                    )
                    FilterChipPill(
                        label = "All partitions",
                        selected = isAllScope,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            haptics.tick()
                            onUpdateFilterConfig(cfg.copy(tier2AllowedPrefixes = emptyList()))
                        }
                    )
                }
                val tier2ScopeHint = when {
                    isCustomScope -> "Extract document contents only from the directories added below."
                    isStorageScope -> "Extract document contents only from internal storage and external SD cards (/storage/...). Skip system partitions."
                    else -> "No directory restriction. Extract contents from supported documents in all indexed partitions."
                }
                Text(
                    text = tier2ScopeHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )

                if (isCustomScope) {
                    Spacer(Modifier.height(8.dp))
                    RemovablePathChipFlow(
                        paths = cfg.tier2AllowedPrefixes,
                        onRemove = { target ->
                            haptics.tick()
                            val cleanTarget = if (target.length > 1) target.trimEnd('/') else target
                            val remaining = cfg.tier2AllowedPrefixes.filterNot {
                                (if (it.length > 1) it.trimEnd('/') else it) == cleanTarget
                            }
                            onUpdateFilterConfig(
                                cfg.copy(
                                    tier2AllowedPrefixes = remaining.ifEmpty { FilterConfig.DEFAULT_TIER2_ALLOWED_PREFIXES }
                                )
                            )
                        }
                    )
                }

                SettingsDivider()

                DocSizeLimitSlider(
                    title = "TXT / MD size limit",
                    currentMb = maxTxtMbDraft,
                    onDraftChange = { maxTxtMbDraft = it },
                    onCommitMb = { mb ->
                        onUpdateFilterConfig(cfg.copy(maxTxtMdBytes = mb.toLong() * 1024L * 1024L))
                    },
                    onOpenExactInput = {
                        exactLimitTarget = Triple("TXT / MD limit (MB)", maxTxtMbDraft) { mb ->
                            maxTxtMbDraft = mb
                            onUpdateFilterConfig(cfg.copy(maxTxtMdBytes = mb.toLong() * 1024L * 1024L))
                        }
                    },
                    onSnapHaptic = { haptics.tick() }
                )

                DocSizeLimitSlider(
                    title = "Word (.docx) size limit",
                    currentMb = maxDocxMbDraft,
                    onDraftChange = { maxDocxMbDraft = it },
                    onCommitMb = { mb ->
                        onUpdateFilterConfig(cfg.copy(maxDocxBytes = mb.toLong() * 1024L * 1024L))
                    },
                    onOpenExactInput = {
                        exactLimitTarget = Triple("Word (.docx) limit (MB)", maxDocxMbDraft) { mb ->
                            maxDocxMbDraft = mb
                            onUpdateFilterConfig(cfg.copy(maxDocxBytes = mb.toLong() * 1024L * 1024L))
                        }
                    },
                    onSnapHaptic = { haptics.tick() }
                )

                DocSizeLimitSlider(
                    title = "PDF size limit",
                    currentMb = maxPdfMbDraft,
                    onDraftChange = { maxPdfMbDraft = it },
                    onCommitMb = { mb ->
                        onUpdateFilterConfig(cfg.copy(maxPdfBytes = mb.toLong() * 1024L * 1024L))
                    },
                    onOpenExactInput = {
                        exactLimitTarget = Triple("PDF limit (MB)", maxPdfMbDraft) { mb ->
                            maxPdfMbDraft = mb
                            onUpdateFilterConfig(cfg.copy(maxPdfBytes = mb.toLong() * 1024L * 1024L))
                        }
                    },
                    onSnapHaptic = { haptics.tick() }
                )

                SettingsDivider()

                Text(
                    text = "Extraction priority",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
                Tier2PriorityList(
                    entries = cfg.tier2PriorityOrder,
                    onMove = { idx, delta ->
                        haptics.tick()
                        val list = cfg.tier2PriorityOrder.toMutableList()
                        val target = idx + delta
                        if (idx in list.indices && target in list.indices) {
                            val item = list.removeAt(idx)
                            list.add(target, item)
                            onUpdateFilterConfig(cfg.copy(tier2PriorityOrder = list))
                        }
                    },
                    onToggle = { idx, enabled ->
                        haptics.click()
                        val list = cfg.tier2PriorityOrder.toMutableList()
                        if (idx in list.indices) {
                            list[idx] = list[idx].copy(enabled = enabled)
                            onUpdateFilterConfig(cfg.copy(tier2PriorityOrder = list))
                        }
                    }
                )
            }

            if (dirPickTarget != null) {
                val targetType = dirPickTarget!!
                val initialRoot = if (settings.accessMode == AccessMode.ROOT) "/" else "/storage/emulated/0"
                DirectoryPickerDialog(
                    title = when (targetType) {
                        DirPickTarget.EXCLUDE -> "Add blocklist directory"
                        DirPickTarget.INCLUDE -> "Add allowlist directory"
                        DirPickTarget.TIER2_ALLOW -> "Choose content extraction directories"
                    },
                    initialPath = initialRoot,
                    allowRootLevel = settings.accessMode == AccessMode.ROOT,
                    onBrowse = onBrowseDirectories,
                    onSelectPath = { chosenPath ->
                        val clean = if (chosenPath.length > 1) chosenPath.trimEnd('/') else chosenPath
                        dirPickTarget = null
                        if (clean.isEmpty()) return@DirectoryPickerDialog
                        when (targetType) {
                            DirPickTarget.EXCLUDE -> {
                                val updated = FilterConfig.normalizePaths(cfg.customExcludedPaths + clean)
                                onUpdateFilterConfig(cfg.copy(customExcludedPaths = updated))
                            }
                            DirPickTarget.INCLUDE -> {
                                onUpdateFilterConfig(cfg.copy(customIncludedPaths = FilterConfig.normalizePaths(cfg.customIncludedPaths + clean)))
                            }
                            DirPickTarget.TIER2_ALLOW -> {
                                val base = if (isCustomScope) cfg.tier2AllowedPrefixes else emptyList()
                                val updated = FilterConfig.normalizePaths(base + clean)
                                onUpdateFilterConfig(cfg.copy(tier2AllowedPrefixes = updated))
                            }
                        }
                    },
                    onDismiss = { dirPickTarget = null }
                )
            }

            if (exactLimitTarget != null) {
                val (label, currentMb, onConfirmMb) = exactLimitTarget!!
                ExactSizeInputDialog(
                    title = label,
                    initialMb = currentMb,
                    onConfirmMb = { mb ->
                        exactLimitTarget = null
                        onConfirmMb(mb)
                    },
                    onDismiss = { exactLimitTarget = null }
                )
            }

            // 6. Updates, About & Open Source (consolidated at bottom for a clean first screen)
            SettingsSection(title = "About & updates", cardColor = cardColor) {
                NavigationRow(
                    title = "Release notes",
                    onClick = onOpenChangelog
                )
                SettingsDivider()
                NavigationRow(
                    title = "Release page (Releases)",
                    onClick = { onOpenUrl("${BuildConfig.GITHUB_URL}/releases") }
                )
                SettingsDivider()
                InfoRow("Developer", BuildConfig.DEVELOPER_NAME)
                SettingsDivider()
                InfoRow("Build date", "${BuildConfig.BUILD_DATE} (${BuildConfig.GIT_HASH})")
                SettingsDivider()
                InfoRow("Open-source license", "GNU GPLv3")
                SettingsDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenUrl(BuildConfig.GITHUB_URL) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GitHub repository", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            BuildConfig.GITHUB_REPO,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { onCopyUrl(BuildConfig.GITHUB_URL) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy repository URL",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open repository",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
fun UpdateAvailableDialog(
    info: ReleaseUpdateInfo,
    includeBetaUpdates: Boolean = true,
    onDownloadApk: () -> Unit,
    onOpenBrowser: () -> Unit,
    onIgnoreVersion: () -> Unit,
    onDismissLater: () -> Unit
) {
    var ignoreChecked by remember(info.tagName) { mutableStateOf(false) }
    val headingColor = MaterialTheme.colorScheme.onSurface
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.primary
    val renderedNotes = remember(info.releaseNotes, headingColor, codeBg, codeFg) {
        FormatUtils.renderMarkdown(
            markdown = info.releaseNotes.ifBlank { "Includes performance improvements and bug fixes." },
            headingColor = headingColor,
            codeBg = codeBg,
            codeFg = codeFg
        )
    }

    val canOfferApk = info.apkDownloadUrl != null && (!info.isPrerelease || includeBetaUpdates)

    AlertDialog(
        onDismissRequest = onDismissLater,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "New version available: ${info.tagName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (info.isPrerelease) {
                    ChangelogBadge(
                        text = "Beta",
                        bg = MaterialTheme.colorScheme.surfaceContainerHigh,
                        fg = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (info.apkSizeBytes > 0L) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = FormatUtils.formatBytes(info.apkSizeBytes),
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = renderedNotes,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { ignoreChecked = !ignoreChecked }
                            .padding(vertical = 3.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = ignoreChecked,
                            onCheckedChange = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Ignore this version",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenBrowser)
                            .padding(vertical = 3.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Open in browser",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open in browser",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissLater) {
                Text("Not now")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        ignoreChecked -> onIgnoreVersion()
                        canOfferApk -> onDownloadApk()
                        else -> onOpenBrowser()
                    }
                }
            ) {
                Text(
                    when {
                        ignoreChecked -> "Confirm ignore"
                        canOfferApk -> "Update now"
                        else -> "Go to download"
                    }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangelogSheet(
    changelogState: ChangelogState,
    currentVersionName: String,
    currentVersionCode: Int,
    buildDate: String,
    gitHash: String,
    receiveStableUpdates: Boolean = true,
    receiveBetaUpdates: Boolean = false,
    onRefresh: () -> Unit,
    onDownloadApk: (ReleaseUpdateInfo) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val headingColor = MaterialTheme.colorScheme.onSurface
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Release notes", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Installed version: v$currentVersionName (#$currentVersionCode)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh release notes")
                }
                TextButton(onClick = { onOpenUrl("${BuildConfig.GITHUB_URL}/releases") }) {
                    Text("All releases")
                }
            }

            Spacer(Modifier.height(10.dp))

            when (changelogState) {
                is ChangelogState.Idle, is ChangelogState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is ChangelogState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Pinpoint v$currentVersionName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Build #$currentVersionCode · Date $buildDate ($gitHash)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Unable to retrieve the full history from GitHub (${changelogState.message}). Retry or open the page in a browser.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onRefresh) { Text("Retry") }
                                Button(onClick = { onOpenUrl("${BuildConfig.GITHUB_URL}/releases") }) {
                                    Text("View in browser")
                                }
                            }
                        }
                    }
                }
                is ChangelogState.Loaded -> {
                    val list = changelogState.releases
                    if (list.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No release history available", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 520.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(list, key = { it.tagName }) { rel ->
                                val isCurrent = UpdateChecker.isSameVersion(currentVersionName, rel.tagName)
                                val isNewer = UpdateChecker.isNewerVersion(currentVersionName, rel.tagName)
                                val channelAllowed = (!rel.isPrerelease && receiveStableUpdates) ||
                                    (rel.isPrerelease && receiveBetaUpdates)
                                val canUpgrade = isNewer && channelAllowed
                                val notes = remember(rel.releaseNotes, headingColor, codeBg, codeFg) {
                                    FormatUtils.renderMarkdown(
                                        markdown = rel.releaseNotes.ifBlank { "General updates and bug fixes." },
                                        headingColor = headingColor,
                                        codeBg = codeBg,
                                        codeFg = codeFg
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = if (isCurrent) {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                    } else {
                                        null
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = rel.tagName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (rel.publishedDate.isNotBlank()) {
                                                Text(
                                                    text = rel.publishedDate,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (rel.isPrerelease) {
                                                ChangelogBadge("Beta", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            when {
                                                isCurrent -> ChangelogBadge("Current", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                                canUpgrade -> ChangelogBadge("Update available", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                            }
                                        }
                                        Text(
                                            text = notes,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            TextButton(
                                                onClick = { onOpenUrl(rel.releaseUrl.ifBlank { "${BuildConfig.GITHUB_URL}/releases" }) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text("Release page", style = MaterialTheme.typography.labelMedium)
                                            }
                                            if (canUpgrade && rel.apkDownloadUrl != null) {
                                                Spacer(Modifier.width(6.dp))
                                                FilledTonalButton(
                                                    onClick = { onDownloadApk(rel) },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                ) {
                                                    Text("Update now", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangelogBadge(text: String, bg: Color, fg: Color) {
    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 4.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NavigationRow(
    title: String,
    trailingValue: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (trailingValue != null) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    cardColor: Color,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val hasCustomBg = LocalHasCustomBg.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    shadow = if (hasCustomBg) {
                        Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(0f, 1f), blurRadius = 4f)
                    } else null
                ),
                color = if (hasCustomBg) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            trailingAction?.invoke()
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = cardColor,
            border = lowOpacityCardBorder(hasCustomBg = hasCustomBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = if (selected) {
            BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
        } else null,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemovablePathChipFlow(
    paths: List<String>,
    onRemove: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        paths.forEach { path ->
            Surface(
                onClick = { onRemove(path) },
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = FormatUtils.shortenPath(path, emptyList()).first,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "×",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun DocSizeLimitSlider(
    title: String,
    currentMb: Int,
    onDraftChange: (Int) -> Unit,
    onCommitMb: (Int) -> Unit,
    onOpenExactInput: () -> Unit,
    onSnapHaptic: () -> Unit
) {
    val snapNodes = remember {
        listOf(10, 50, 100, 200, 500, 1024, DocSizeSliderScale.UNLIMITED_MB)
            .map { DocSizeSliderScale.mbToFraction(it) }
    }
    val quickNodes = remember {
        listOf(
            SliderQuickNode(DocSizeSliderScale.mbToFraction(10), "10M"),
            SliderQuickNode(DocSizeSliderScale.mbToFraction(50), "50M"),
            SliderQuickNode(DocSizeSliderScale.mbToFraction(100), "100M"),
            SliderQuickNode(DocSizeSliderScale.mbToFraction(200), "200M"),
            SliderQuickNode(DocSizeSliderScale.mbToFraction(500), "500M"),
            SliderQuickNode(DocSizeSliderScale.UNLIMITED_FRACTION, "Unlimited")
        )
    }
    val fraction = DocSizeSliderScale.mbToFraction(currentMb)
    MagneticSnapSlider(
        title = title,
        valueText = "${DocSizeSliderScale.formatMbLabel(currentMb)} ▾",
        value = fraction,
        valueRange = 0f..1f,
        snapNodes = snapNodes,
        snapRadius = 0.016f,
        quantizeStep = 0f,
        quickNodes = quickNodes,
        onNodeSnapHaptic = { onSnapHaptic() },
        onValueBadgeClick = onOpenExactInput,
        onValueChange = { f -> onDraftChange(DocSizeSliderScale.fractionToMb(f)) },
        onValueChangeFinished = { committedFraction ->
            val committedMb = DocSizeSliderScale.fractionToMb(committedFraction)
            onDraftChange(committedMb)
            onCommitMb(committedMb)
        }
    )
}

@Composable
private fun Tier2PriorityList(
    entries: List<Tier2PriorityEntry>,
    onMove: (index: Int, delta: Int) -> Unit,
    onToggle: (index: Int, enabled: Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        entries.forEachIndexed { index, entry ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                    alpha = if (entry.enabled) 0.9f else 0.45f
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(index, !entry.enabled) }
                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (entry.enabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                color = if (entry.enabled) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.rule.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (entry.enabled) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        enabled = index > 0,
                        onClick = { onMove(index, -1) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowUp,
                            contentDescription = "Move up",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        enabled = index < entries.lastIndex,
                        onClick = { onMove(index, 1) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Move down",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Checkbox(
                        checked = entry.enabled,
                        onCheckedChange = { onToggle(index, it) },
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectoryPickerDialog(
    title: String,
    initialPath: String,
    allowRootLevel: Boolean,
    onBrowse: suspend (String) -> List<String>,
    onSelectPath: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var currentDir by remember(initialPath) { mutableStateOf(initialPath) }
    var children by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var manualPath by remember { mutableStateOf("") }

    LaunchedEffect(currentDir) {
        loading = true
        children = runCatching { onBrowse(currentDir) }.getOrDefault(emptyList())
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = FormatUtils.shortenPath(currentDir, emptyList()).first,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    val canGoUp = if (allowRootLevel) {
                        currentDir != "/"
                    } else {
                        currentDir != "/" && currentDir != "/storage" && currentDir != "/storage/emulated"
                    }
                    if (canGoUp) {
                        TextButton(
                            onClick = {
                                val parent = currentDir.substringBeforeLast('/', "").ifEmpty { "/" }
                                currentDir = if (!allowRootLevel && parent == "/storage/emulated") "/" else parent
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) { Text("Parent", style = MaterialTheme.typography.labelMedium) }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    when {
                        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        }
                        children.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No subdirectories", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        else -> LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                            items(children, key = { it }) { dirPath ->
                                val dirName = if (dirPath == "/storage/emulated/0") "Internal storage" else dirPath.substringAfterLast('/').ifEmpty { dirPath }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { currentDir = dirPath }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = dirName,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = { onSelectPath(dirPath) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) { Text("Select", style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = manualPath,
                    onValueChange = { manualPath = it },
                    placeholder = { Text("Or enter a directory path") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = manualPath.trim().ifEmpty { currentDir }
                    onSelectPath(chosen)
                }
            ) {
                Text(if (manualPath.isNotBlank()) "Add entered path" else "Select current directory")
            }
        }
    )
}

@Composable
private fun ExactSizeInputDialog(
    title: String,
    initialMb: Int,
    onConfirmMb: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(initialMb) { mutableStateOf(if (initialMb <= 0) "" else initialMb.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it.isDigit() }) {
                        text = input
                    }
                },
                placeholder = { Text("Leave blank or enter 0 for unlimited (1–1024)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            TextButton(onClick = { onConfirmMb(DocSizeSliderScale.UNLIMITED_MB) }) {
                Text("Unlimited")
            }
        },
        confirmButton = {
            Button(
                enabled = text.isNotBlank(),
                onClick = {
                    val parsed = text.trim().toIntOrNull() ?: 0
                    val clamped = if (parsed <= 0) 0 else parsed.coerceIn(1, FilterConfig.MAX_FINITE_MB)
                    onConfirmMb(clamped)
                }
            ) { Text("OK") }
        }
    )
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    subtitle: String? = null,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptics = rememberAppHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                haptics.click()
                onCheckedChange(!checked)
            }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.85f else 0.55f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        ThumbSwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = {
                haptics.click()
                onCheckedChange(it)
            }
        )
    }
}

private fun modeScopeDescription(mode: AccessMode): String = when (mode) {
    AccessMode.NORMAL -> "Shared storage"
    AccessMode.SHIZUKU -> "Includes Android/data · obb"
    AccessMode.ROOT -> "Entire device root /"
}

@Composable
fun ModeSwitchConfirmDialog(
    pending: PendingModeSwitch,
    clearIndex: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Switch to ${pending.targetMode.label}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = if (clearIndex) "${modeScopeDescription(pending.targetMode)} will be synchronized. After success, old records outside this scope will be removed. Only index entries are removed; files are not deleted."
                    else "Keep existing records and extracted text, and synchronize ${modeScopeDescription(pending.targetMode)} in the background.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Switch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ModeStatusChip(status: ModeAvailability?, isActive: Boolean = false) {
    val (bg, fg, label) = when (status) {
        is ModeAvailability.Ready -> if (isActive) {
            Triple(
                Emerald400.copy(alpha = 0.16f),
                Emerald400,
                "Active"
            )
        } else {
            Triple(
                MaterialTheme.colorScheme.surfaceContainerHighest,
                MaterialTheme.colorScheme.onSurfaceVariant,
                "Ready"
            )
        }
        is ModeAvailability.NeedsPermission -> Triple(
            Amber400.copy(alpha = 0.14f),
            Amber400,
            "Awaiting authorization"
        )
        is ModeAvailability.Unavailable -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Not ready"
        )
        null -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Checking…"
        )
    }
    Surface(shape = CircleShape, color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

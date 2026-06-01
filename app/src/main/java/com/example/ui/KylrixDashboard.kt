package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LogEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun KylrixDashboard(
    viewModel: KylrixViewModel,
    modifier: Modifier = Modifier
) {
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val terminalOutput by viewModel.terminalOutput.collectAsStateWithLifecycle()
    val memoryUtilized by viewModel.memoryUtilized.collectAsStateWithLifecycle()
    val totalMemory by viewModel.totalMemory.collectAsStateWithLifecycle()
    val activeFilter by viewModel.activeFilter.collectAsStateWithLifecycle()

    var selectedLog by remember { mutableStateOf<LogEntity?>(null) }

    val filteredLogs = remember(allLogs, activeFilter) {
        if (activeFilter == "ALL") {
            allLogs
        } else {
            allLogs.filter { it.actionName == activeFilter }
        }
    }

    KylrixBackgroundGradient(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // Elegant Header
            HeaderBlock(isLoading)

            Spacer(modifier = Modifier.height(12.dp))

            // Radar Scan Canvas Panel
            RadarDiagnosticScanSpec()

            Spacer(modifier = Modifier.height(12.dp))

            // Main system parameters indicators
            SystemHeapIndicator(utilizedMb = memoryUtilized, totalMb = totalMemory)

            Spacer(modifier = Modifier.height(12.dp))

            // Embedded mono interactive terminal CLI
            DeveloperConsoleShell(outputLines = terminalOutput)

            Spacer(modifier = Modifier.height(14.dp))

            // System command actions row
            Text(
                text = "EXECUTE WORKSPACE RUNTIME OPERATIONS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = GrayMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            CommandButtonGrid(
                onHeapVerify = { viewModel.triggerMemoryDiagnostic() },
                onIoVerify = { viewModel.triggerDatabaseDiagnostic() },
                onVaultVerify = { viewModel.triggerVaultDiagnostic() },
                onClear = { viewModel.triggerClearLogs() },
                disabled = isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Historic records section
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DIAGNOSTIC ARCHIVE LOGS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = CyberTeal,
                        letterSpacing = 1.sp
                    )
                    
                    Text(
                        text = "Count: ${filteredLogs.size}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GrayMuted
                    )
                }

                // Segmented Filters bar
                FilterSelectorTabs(
                    activeFilter = activeFilter,
                    onFilterSet = { viewModel.setFilter(it) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // DB Logs rendering List
            Box(modifier = Modifier.weight(1f)) {
                if (filteredLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceDarkCard.copy(alpha = 0.3f))
                            .border(1.dp, GrayMuted.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "No Logs Available",
                                tint = GrayMuted.copy(alpha = 0.6f),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Awaiting virtual developer shell triggers. Diagnostics historical records are serialized using Android Room.",
                                color = GrayMuted,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 16.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(filteredLogs, key = { it.id }) { log ->
                            LogItemRender(
                                log = log,
                                isSelected = selectedLog?.id == log.id,
                                onClick = {
                                    selectedLog = if (selectedLog?.id == log.id) null else log
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderBlock(isLoading: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "KYLRIX",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(CobaltBlue)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "NATIVE",
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Text(
                text = "Multiplatform DevCore Diagnostics & Sandbox Environment",
                fontSize = 11.sp,
                color = GrayMuted,
                fontWeight = FontWeight.Normal
            )
        }

        // Live connection pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(if (isLoading) CobaltBlue.copy(alpha = 0.2f) else GlowGreen.copy(alpha = 0.15f))
                .border(
                    1.dp,
                    if (isLoading) CobaltBlue else GlowGreen.copy(alpha = 0.6f),
                    RoundedCornerShape(30.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isLoading) CyberTeal else GlowGreen)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isLoading) "PROCESSING" else "STANDBY",
                color = if (isLoading) CyberTeal else GlowGreen,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CommandButtonGrid(
    onHeapVerify: () -> Unit,
    onIoVerify: () -> Unit,
    onVaultVerify: () -> Unit,
    onClear: () -> Unit,
    disabled: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CommandUnitButton(
            text = "HEAP",
            icon = Icons.Default.Build,
            onClick = onHeapVerify,
            enabled = !disabled,
            accentColor = CyberTeal,
            modifier = Modifier.weight(1f).testTag("heap_test_btn")
        )
        CommandUnitButton(
            text = "IO SPEED",
            icon = Icons.Default.PlayArrow,
            onClick = onIoVerify,
            enabled = !disabled,
            accentColor = CobaltBlue,
            modifier = Modifier.weight(1f).testTag("io_test_btn")
        )
        CommandUnitButton(
            text = "VAULT",
            icon = Icons.Default.Lock,
            onClick = onVaultVerify,
            enabled = !disabled,
            accentColor = LaserViolet,
            modifier = Modifier.weight(1f).testTag("vault_test_btn")
        )
        CommandUnitButton(
            text = "PURGE",
            icon = Icons.Default.Delete,
            onClick = onClear,
            enabled = !disabled,
            accentColor = Color.Red,
            modifier = Modifier.weight(1f).testTag("purge_test_btn")
        )
    }
}

@Composable
fun CommandUnitButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (enabled) SurfaceDarkCard else SurfaceDarkCard.copy(alpha = 0.4f))
            .border(
                1.dp,
                if (enabled) accentColor.copy(alpha = 0.4f) else GrayMuted.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = if (enabled) accentColor else GrayMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                color = if (enabled) Color.White else GrayMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun FilterSelectorTabs(
    activeFilter: String,
    onFilterSet: (String) -> Unit
) {
    val filters = listOf(
        "ALL" to "ALL",
        "SYS_MONITOR" to "MONITOR",
        "DB_DIAGNOSTIC" to "SQL DB",
        "VAULT_CHECK" to "VAULT"
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { (id, label) ->
            val isSelected = activeFilter == id
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) CobaltBlue.copy(alpha = 0.3f) else SurfaceDarkCard)
                    .border(
                        1.dp,
                        if (isSelected) CobaltBlue else GrayMuted.copy(alpha = 0.2f),
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { onFilterSet(id) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = label,
                    color = if (isSelected) CyberTeal else Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun LogItemRender(
    log: LogEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.US) }
    val formattedTime = remember(log.timestamp) { formatter.format(Date(log.timestamp)) }

    val statusColor = when (log.status) {
        "SUCCESS" -> GlowGreen
        "FAILURE" -> Color.Red
        else -> CyberTeal
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceDarkCard)
            .border(
                1.dp,
                if (isSelected) CobaltBlue.copy(alpha = 0.5f) else GrayMuted.copy(alpha = 0.15f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (log.actionName) {
                        "SYS_MONITOR" -> Icons.Default.Build
                        "DB_DIAGNOSTIC" -> Icons.Default.PlayArrow
                        "VAULT_CHECK" -> Icons.Default.Lock
                        else -> Icons.Default.Info
                    },
                    contentDescription = log.actionName,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = log.actionName,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${log.durationMs} ms",
                    color = statusColor,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (isSelected) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = GrayMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .border(1.dp, GrayMuted.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                    .background(SpaceDarkBg)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TIMESTAMP: $formattedTime",
                        color = GrayMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "STATE: ${log.status}",
                        color = statusColor,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = log.details,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

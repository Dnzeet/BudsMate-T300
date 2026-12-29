package id.budsmate.t300.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NoiseControlOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SpatialAudio
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.budsmate.t300.data.AncMode
import id.budsmate.t300.data.AppThemeMode
import id.budsmate.t300.data.BatteryPart
import id.budsmate.t300.data.BudsState
import id.budsmate.t300.data.ConnectionState
import id.budsmate.t300.data.CustomEqPreset
import id.budsmate.t300.data.EqPreset
import id.budsmate.t300.data.GestureEntry
import kotlin.math.roundToInt

@Composable
fun BudsDashboard(
    state: BudsState,
    hasPermission: Boolean,
    themeMode: AppThemeMode,
    popupEnabled: Boolean,
    onCycleThemeMode: () -> Unit,
    onTogglePopupEnabled: (Boolean) -> Unit,
    onPreviewPopup: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenDevicePicker: () -> Unit,
    onConnectDevice: (String, String) -> Unit,
    onDisconnect: () -> Unit,
    onRefresh: () -> Unit,
    onSetAnc: (AncMode) -> Unit,
    onSetBuiltInEq: (Int) -> Unit,
    onSaveCustomEq: (CustomEqPreset) -> Unit,
    onCreateCustomEq: (String, List<Int>) -> Unit,
    onDeleteCustomEq: (Int) -> Unit,
    onSetGameMode: (Boolean) -> Unit,
    onSetSpatialAudio: (Boolean) -> Unit,
    onSetFindMyBuds: (Boolean) -> Unit,
    onUpdateGesture: (GestureEntry, Int) -> Unit,
    onClearLogs: () -> Unit
) {
    val palette = LocalBudsPalette.current
    var showDeviceDialog by remember { mutableStateOf(false) }
    var showLogsDialog by remember { mutableStateOf(false) }
    var showCreateEqDialog by remember { mutableStateOf(false) }
    var editingGesture by remember { mutableStateOf<GestureEntry?>(null) }

    val isConnected = state.connectionState == ConnectionState.CONNECTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.cardSubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.deviceName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val dotColor = when (state.connectionState) {
                        ConnectionState.CONNECTED -> palette.statusConnected
                        ConnectionState.CONNECTING -> palette.textPrimary
                        ConnectionState.ERROR -> palette.statusDanger
                        ConnectionState.DISCONNECTED -> palette.textSecondary
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = state.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onCycleThemeMode) {
                val themeIcon = when (themeMode) {
                    AppThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                    AppThemeMode.LIGHT -> Icons.Rounded.LightMode
                    AppThemeMode.DARK -> Icons.Rounded.DarkMode
                }
                Icon(themeIcon, contentDescription = "Tema: ${themeMode.label}", tint = palette.textSecondary)
            }
            IconButton(onClick = { showLogsDialog = true }) {
                Icon(Icons.Rounded.Terminal, contentDescription = "Log Protokol", tint = palette.textSecondary)
            }
            IconButton(
                onClick = {
                    if (isConnected) onRefresh() else {
                        onOpenDevicePicker()
                        showDeviceDialog = true
                    }
                }
            ) {
                Icon(
                    if (isConnected) Icons.Rounded.Refresh else Icons.Rounded.Bluetooth,
                    contentDescription = "Refresh / Pilih Perangkat",
                    tint = palette.textPrimary
                )
            }
        }

        // Permission / Connect Banner
        if (!hasPermission) {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Izin Bluetooth Diperlukan",
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                    Text(
                        "Izinkan akses Perangkat di Sekitar agar aplikasi bisa terhubung ke TWS.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Izinkan Bluetooth", fontWeight = FontWeight.Medium)
                    }
                }
            }
        } else if (!isConnected) {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Hubungkan ke TWS",
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        Text(
                            "Tutup aplikasi realme Link agar koneksi tidak bentrok.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            onOpenDevicePicker()
                            showDeviceDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Pilih", fontWeight = FontWeight.Medium)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val fwText = buildString {
                    if (state.firmwareLeft != null) append("FW L:${state.firmwareLeft}")
                    if (state.firmwareRight != null) {
                        if (isNotEmpty()) append(" · ")
                        append("R:${state.firmwareRight}")
                    }
                    if (isEmpty()) append("OPOv1 · ID ${state.productIdHex ?: "062412"}")
                }
                Text(
                    text = fwText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Text(
                    text = "Putuskan",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.statusDanger,
                    modifier = Modifier.clickable { onDisconnect() }
                )
            }
        }

        // Battery Card
        SectionCard {
            SectionTitle(icon = Icons.Rounded.BatteryChargingFull, title = "Baterai")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BatteryMiniCard(label = "Kiri", part = state.battery.left, modifier = Modifier.weight(1f))
                BatteryMiniCard(label = "Kanan", part = state.battery.right, modifier = Modifier.weight(1f))
                BatteryMiniCard(label = "Case", part = state.battery.case, modifier = Modifier.weight(1f))
            }
        }

        // ANC Card (clean segmented control)
        SectionCard {
            SectionTitle(icon = Icons.Rounded.Hearing, title = "Kontrol Kebisingan")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.cardSubtle)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AncMode.entries.forEach { mode ->
                    val selected = state.ancMode == mode
                    val icon = when (mode) {
                        AncMode.OFF -> Icons.Rounded.NoiseControlOff
                        AncMode.TRANSPARENCY -> Icons.Rounded.VolumeUp
                        AncMode.ANC -> Icons.Rounded.Hearing
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = isConnected) { onSetAnc(mode) },
                        color = if (selected) palette.card else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        shadowElevation = if (selected && !palette.isDark) 2.dp else 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                tint = if (selected) palette.textPrimary else palette.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) palette.textPrimary else palette.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Equalizer Card
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionTitle(icon = Icons.Rounded.Equalizer, title = "Equalizer")
                TextButton(
                    onClick = { showCreateEqDialog = true },
                    enabled = isConnected
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom", fontSize = 12.sp, color = palette.textPrimary)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EqPreset.entries.chunked(2).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val selected = state.currentEqId == preset.id &&
                                state.customEqPresets.none { it.selected }
                            FilterChip(
                                selected = selected,
                                onClick = { if (isConnected) onSetBuiltInEq(preset.id) },
                                enabled = isConnected,
                                label = {
                                    Text(
                                        preset.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.accent,
                                    selectedLabelColor = palette.onAccent,
                                    labelColor = palette.textPrimary
                                )
                            )
                        }
                    }
                }
            }

            if (state.customEqPresets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = palette.border)
                Spacer(modifier = Modifier.height(10.dp))

                state.customEqPresets.forEach { custom ->
                    CustomEqEditorCard(
                        preset = custom,
                        enabled = isConnected,
                        onSave = onSaveCustomEq,
                        onDelete = { onDeleteCustomEq(custom.id) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Quick Controls Card
        SectionCard {
            SectionTitle(icon = Icons.Rounded.SportsEsports, title = "Kontrol Cepat")
            Spacer(modifier = Modifier.height(8.dp))

            ToggleRow(
                icon = Icons.Rounded.SportsEsports,
                title = "Game Mode (Low Latency)",
                subtitle = "Kurangi jeda audio saat bermain game",
                checked = state.gameModeEnabled,
                enabled = isConnected,
                onCheckedChange = onSetGameMode
            )
            HorizontalDivider(color = palette.border, modifier = Modifier.padding(vertical = 8.dp))

            ToggleRow(
                icon = Icons.Rounded.SpatialAudio,
                title = "Audio Spasial / 3D",
                subtitle = "Jika didukung firmware perangkat",
                checked = state.spatialAudioEnabled,
                enabled = isConnected,
                onCheckedChange = onSetSpatialAudio
            )
            HorizontalDivider(color = palette.border, modifier = Modifier.padding(vertical = 8.dp))

            ToggleRow(
                icon = Icons.Rounded.NotificationsActive,
                title = "Cari Earbuds",
                subtitle = "Bunyikan suara pelacakan di TWS",
                checked = state.findMyBudsActive,
                enabled = isConnected,
                onCheckedChange = onSetFindMyBuds
            )
        }

        // Pop-up & Appearance Settings Card
        SectionCard {
            SectionTitle(icon = Icons.Rounded.OpenInNew, title = "Pop-up & Tampilan")
            Spacer(modifier = Modifier.height(8.dp))

            ToggleRow(
                icon = Icons.Rounded.Headphones,
                title = "Pop-up otomatis ala AirPods",
                subtitle = "Muncul saat TWS terhubung lewat Bluetooth",
                checked = popupEnabled,
                enabled = true,
                onCheckedChange = onTogglePopupEnabled
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPreviewPopup,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text("Tes Pop-up", color = palette.textPrimary)
                }
                OutlinedButton(
                    onClick = onCycleThemeMode,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text("Tema: ${themeMode.label}", color = palette.textPrimary)
                }
            }
        }

        // Touch Gestures Card
        SectionCard {
            SectionTitle(icon = Icons.Rounded.TouchApp, title = "Kontrol Sentuh")
            Spacer(modifier = Modifier.height(8.dp))
            if (state.gestures.isEmpty()) {
                Text(
                    text = if (isConnected) "Data gesture belum diterima dari TWS." else "Hubungkan TWS untuk melihat dan mengatur gesture.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            } else {
                state.gestures.filter { !it.isCallGroup }.forEachIndexed { index, entry ->
                    if (index > 0) {
                        HorizontalDivider(color = palette.border, modifier = Modifier.padding(vertical = 6.dp))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = isConnected) { editingGesture = entry }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${entry.deviceLabel} · ${entry.actionLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = GestureEntry.functionLabel(entry.functionId),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Device Picker Dialog
    if (showDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showDeviceDialog = false },
            containerColor = palette.card,
            title = { Text("Pilih Perangkat Bluetooth", color = palette.textPrimary) },
            text = {
                if (state.pairedDevices.isEmpty()) {
                    Text(
                        "Tidak ada perangkat yang dipasangkan. Pasangkan TWS di pengaturan Bluetooth HP dulu.",
                        color = palette.textSecondary
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(state.pairedDevices) { dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showDeviceDialog = false
                                        onConnectDevice(dev.address, dev.name)
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = if (dev.isLikelyRealme) palette.textPrimary else palette.textSecondary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(dev.name, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                                    Text(dev.address, color = palette.textSecondary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDeviceDialog = false }) {
                    Text("Tutup", color = palette.textPrimary)
                }
            }
        )
    }

    // Create Custom EQ Dialog
    if (showCreateEqDialog) {
        var name by remember { mutableStateOf("My EQ") }
        AlertDialog(
            onDismissRequest = { showCreateEqDialog = false },
            containerColor = palette.card,
            title = { Text("Buat Preset Custom EQ", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    label = { Text("Nama preset (maks 20 karakter)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateEqDialog = false
                        onCreateCustomEq(name.ifBlank { "My EQ" }, listOf(0, 0, 0, 0, 0, 0))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    )
                ) {
                    Text("Buat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateEqDialog = false }) {
                    Text("Batal", color = palette.textSecondary)
                }
            }
        )
    }

    // Gesture Function Picker Dialog
    editingGesture?.let { target ->
        AlertDialog(
            onDismissRequest = { editingGesture = null },
            containerColor = palette.card,
            title = {
                Text("${target.deviceLabel} · ${target.actionLabel}", color = palette.textPrimary)
            },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(GestureEntry.COMMON_FUNCTIONS) { fnId ->
                        val isCurrent = fnId == target.functionId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) palette.accentContainer else Color.Transparent)
                                .clickable {
                                    onUpdateGesture(target, fnId)
                                    editingGesture = null
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = GestureEntry.functionLabel(fnId),
                                color = palette.textPrimary,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingGesture = null }) {
                    Text("Tutup", color = palette.textPrimary)
                }
            }
        )
    }

    // Protocol Log Dialog
    if (showLogsDialog) {
        AlertDialog(
            onDismissRequest = { showLogsDialog = false },
            containerColor = palette.card,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Log Protokol", color = palette.textPrimary)
                    TextButton(onClick = onClearLogs) {
                        Text("Bersihkan", color = palette.statusDanger)
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    items(state.logs.reversed()) { log ->
                        val color = when (log.direction) {
                            "TX" -> palette.textPrimary
                            "RX" -> palette.statusConnected
                            "ERR" -> palette.statusDanger
                            else -> palette.textSecondary
                        }
                        Text(
                            text = "[${log.direction}] ${log.text}",
                            color = color,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLogsDialog = false }) {
                    Text("Tutup", color = palette.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    val palette = LocalBudsPalette.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
    val palette = LocalBudsPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun BatteryMiniCard(label: String, part: BatteryPart?, modifier: Modifier = Modifier) {
    val palette = LocalBudsPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = palette.cardSubtle
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            Text(
                text = part?.let { "${it.level}%${if (it.charging) " ⚡" else ""}" } ?: "--%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (part != null && part.level <= 20) palette.statusDanger else palette.textPrimary
            )
            LinearProgressIndicator(
                progress = { (part?.level ?: 0) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = when {
                    part == null -> palette.track
                    part.level <= 20 -> palette.statusDanger
                    part.charging -> palette.statusConnected
                    else -> palette.accent
                },
                trackColor = palette.track
            )
        }
    }
}

@Composable
private fun CustomEqEditorCard(
    preset: CustomEqPreset,
    enabled: Boolean,
    onSave: (CustomEqPreset) -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalBudsPalette.current
    val draftBands = remember(preset.id, preset.bands) {
        mutableStateListOf<Int>().apply {
            val padded = preset.bands.toMutableList()
            while (padded.size < 6) padded.add(0)
            addAll(padded.take(6).map { it.coerceIn(preset.minGain, preset.maxGain) })
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.cardSubtle,
        border = BorderStroke(1.dp, if (preset.selected) palette.accent else palette.border)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.name + if (preset.selected) " (Aktif)" else "",
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
                IconButton(onClick = onDelete, enabled = enabled, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = palette.statusDanger, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            CustomEqPreset.BAND_LABELS.forEachIndexed { idx, freq ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${freq}Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        modifier = Modifier.width(42.dp)
                    )
                    Slider(
                        value = draftBands[idx].toFloat(),
                        onValueChange = { draftBands[idx] = it.roundToInt().coerceIn(preset.minGain, preset.maxGain) },
                        valueRange = preset.minGain.toFloat()..preset.maxGain.toFloat(),
                        steps = (preset.maxGain - preset.minGain - 1).coerceAtLeast(0),
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.accent,
                            inactiveTrackColor = palette.track
                        )
                    )
                    Text(
                        text = "${if (draftBands[idx] > 0) "+" else ""}${draftBands[idx]}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        modifier = Modifier.width(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        for (i in 0 until draftBands.size) draftBands[i] = 0
                    },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text("Reset", color = palette.textPrimary)
                }
                Button(
                    onClick = { onSave(preset.copy(bands = draftBands.toList(), selected = true)) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    )
                ) {
                    Text("Terapkan", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalBudsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (checked) palette.textPrimary else palette.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                uncheckedTrackColor = palette.cardSubtle
            )
        )
    }
}

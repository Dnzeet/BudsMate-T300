package id.budsmate.t300.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NoiseControlOff
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.budsmate.t300.BuildConfig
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
    autoConnectEnabled: Boolean,
    showInAppPopup: Boolean,
    onDismissPopup: () -> Unit,
    onPreviewPopup: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onTogglePopupEnabled: (Boolean) -> Unit,
    onToggleAutoConnect: (Boolean) -> Unit,
    onOpenAppSystemSettings: () -> Unit,
    onClearCache: () -> Unit,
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
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showGesturesDialog by remember { mutableStateOf(false) }
    var showDeviceDialog by remember { mutableStateOf(false) }
    var showLogsDialog by remember { mutableStateOf(false) }
    var showCreateEqDialog by remember { mutableStateOf(false) }
    var showAncHelpDialog by remember { mutableStateOf(false) }
    var editingGesture by remember { mutableStateOf<GestureEntry?>(null) }

    val isConnected = state.connectionState == ConnectionState.CONNECTED

    val activeEqName = remember(state.currentEqId, state.customEqPresets) {
        state.customEqPresets.firstOrNull { it.selected }?.name
            ?: EqPreset.fromId(state.currentEqId)?.label
            ?: "Seimbang"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top bar (realme Link clean header)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.deviceAddress != null) state.deviceName else "BudsMate",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when (state.connectionState) {
                                        ConnectionState.CONNECTED -> palette.statusConnected
                                        ConnectionState.CONNECTING -> palette.activeBlue
                                        ConnectionState.ERROR -> palette.statusDanger
                                        ConnectionState.DISCONNECTED -> palette.textSecondary
                                    }
                                )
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
                IconButton(
                    onClick = {
                        if (isConnected) onRefresh() else {
                            onOpenDevicePicker()
                            showDeviceDialog = true
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isConnected) Icons.Rounded.Refresh else Icons.Rounded.Bluetooth,
                        contentDescription = "Hubungkan / Refresh",
                        tint = palette.textPrimary
                    )
                }
                IconButton(onClick = { showSettingsDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Pengaturan",
                        tint = palette.textPrimary
                    )
                }
            }

            // Hero area: minimalist TWS illustration + inline L / R / Case battery
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EarbudsHeroIllustration(isConnected = isConnected)

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(0.86f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InlineBatteryBadge(badge = "L", part = state.battery.left)
                    InlineBatteryBadge(badge = "R", part = state.battery.right)
                    InlineBatteryBadge(badge = "C", part = state.battery.case, isCase = true)
                }

                if (!hasPermission) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.activeBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Izinkan Bluetooth")
                    }
                } else if (!isConnected) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onOpenDevicePicker()
                            showDeviceDialog = true
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.activeBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Pilih Perangkat TWS")
                    }
                }
            }

            // Card 1: Kontrol bising (exact realme Link circular style)
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kontrol bising",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary
                    )
                    IconButton(
                        onClick = { showAncHelpDialog = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Info kontrol bising",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AncCircleButton(
                        label = "Peredaman\nbising",
                        icon = Icons.Rounded.Hearing,
                        selected = state.ancMode == AncMode.ANC,
                        enabled = isConnected,
                        onClick = { onSetAnc(AncMode.ANC) }
                    )
                    AncCircleButton(
                        label = "Mati",
                        icon = Icons.Rounded.NoiseControlOff,
                        selected = state.ancMode == AncMode.OFF,
                        enabled = isConnected,
                        onClick = { onSetAnc(AncMode.OFF) }
                    )
                    AncCircleButton(
                        label = "Transparansi",
                        icon = Icons.Rounded.VolumeUp,
                        selected = state.ancMode == AncMode.TRANSPARENCY,
                        enabled = isConnected,
                        onClick = { onSetAnc(AncMode.TRANSPARENCY) }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Card 2: Efek suara (list style matching realme Link)
            SectionCard {
                Text(
                    text = "Efek suara",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                LinkListRow(
                    title = "Mode EQ",
                    subtitle = activeEqName,
                    subtitleColor = palette.activeBlue,
                    onClick = { showEqDialog = true }
                )

                HorizontalDivider(
                    color = palette.border.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Audio Spasial",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Pengalaman suara surround imersif 360° jika didukung firmware.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.spatialAudioEnabled,
                        onCheckedChange = onSetSpatialAudio,
                        enabled = isConnected,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.activeBlue
                        )
                    )
                }
            }

            // Card 3: Lainnya
            SectionCard {
                Text(
                    text = "Lainnya",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Game Mode",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Kurangi jeda audio saat bermain game",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Switch(
                        checked = state.gameModeEnabled,
                        onCheckedChange = onSetGameMode,
                        enabled = isConnected,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.activeBlue
                        )
                    )
                }

                HorizontalDivider(
                    color = palette.border.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cari Earbuds",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Bunyikan suara pelacakan di TWS",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Switch(
                        checked = state.findMyBudsActive,
                        onCheckedChange = onSetFindMyBuds,
                        enabled = isConnected,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = palette.activeBlue
                        )
                    )
                }

                HorizontalDivider(
                    color = palette.border.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                LinkListRow(
                    title = "Kontrol Sentuh",
                    subtitle = if (state.gestures.isNotEmpty()) "${state.gestures.count { !it.isCallGroup }} gestur terbaca" else "Atur ketuk & tahan",
                    onClick = { showGesturesDialog = true }
                )

                HorizontalDivider(
                    color = palette.border.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                LinkListRow(
                    title = "Pilih Perangkat",
                    subtitle = state.deviceAddress ?: "Ketuk untuk memilih TWS",
                    onClick = {
                        onOpenDevicePicker()
                        showDeviceDialog = true
                    }
                )

                if (isConnected) {
                    HorizontalDivider(
                        color = palette.border.copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    Text(
                        text = "Putuskan Koneksi",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.statusDanger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDisconnect() }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        // In-App AirPods-Style Pop-up Overlay (ONLY shown inside BudsMate)
        if (showInAppPopup) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.38f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismissPopup() },
                contentAlignment = Alignment.BottomCenter
            ) {
                AnimatedVisibility(
                    visible = showInAppPopup,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 18.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { /* consume tap inside card */ },
                        shape = RoundedCornerShape(28.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        shadowElevation = 14.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.deviceName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = if (isConnected) "Terhubung" else "Status terakhir tersimpan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                                IconButton(
                                    onClick = onDismissPopup,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(palette.cardSubtle)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Tutup",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            EarbudsHeroIllustration(isConnected = isConnected)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                InlineBatteryBadge(badge = "L", part = state.battery.left)
                                InlineBatteryBadge(badge = "R", part = state.battery.right)
                                InlineBatteryBadge(badge = "C", part = state.battery.case, isCase = true)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = onDismissPopup,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.activeBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Selesai", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }

    // ---- Dialogs ----

    // Mode EQ Dialog (Built-in presets + Custom EQ 6-band)
    if (showEqDialog) {
        AlertDialog(
            onDismissRequest = { showEqDialog = false },
            containerColor = palette.card,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mode EQ", color = palette.textPrimary)
                    TextButton(
                        onClick = { showCreateEqDialog = true },
                        enabled = isConnected
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EqPreset.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { preset ->
                                val selected = state.currentEqId == preset.id &&
                                    state.customEqPresets.none { it.selected }
                                FilterChip(
                                    selected = selected,
                                    onClick = { if (isConnected) onSetBuiltInEq(preset.id) },
                                    enabled = isConnected,
                                    label = { Text(preset.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.activeBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    if (state.customEqPresets.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = palette.border)
                        Spacer(modifier = Modifier.height(6.dp))
                        state.customEqPresets.forEach { custom ->
                            CustomEqEditorCard(
                                preset = custom,
                                enabled = isConnected,
                                onSave = onSaveCustomEq,
                                onDelete = { onDeleteCustomEq(custom.id) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEqDialog = false }) {
                    Text("Tutup", color = palette.activeBlue)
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
            title = { Text("Buat Custom EQ", color = palette.textPrimary) },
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
                    colors = ButtonDefaults.buttonColors(containerColor = palette.activeBlue)
                ) {
                    Text("Buat", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateEqDialog = false }) {
                    Text("Batal", color = palette.textSecondary)
                }
            }
        )
    }

    // Gestures Dialog
    if (showGesturesDialog) {
        AlertDialog(
            onDismissRequest = { showGesturesDialog = false },
            containerColor = palette.card,
            title = { Text("Kontrol Sentuh", color = palette.textPrimary) },
            text = {
                val mainGestures = state.gestures.filter { !it.isCallGroup }
                if (mainGestures.isEmpty()) {
                    Text(
                        if (isConnected) "Data kontrol sentuh belum diterima dari TWS." else "Hubungkan TWS terlebih dahulu.",
                        color = palette.textSecondary
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(mainGestures) { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = isConnected) { editingGesture = entry }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${entry.deviceLabel} · ${entry.actionLabel}", color = palette.textPrimary)
                                Text(
                                    GestureEntry.functionLabel(entry.functionId),
                                    color = palette.activeBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGesturesDialog = false }) {
                    Text("Tutup", color = palette.activeBlue)
                }
            }
        )
    }

    // Edit Single Gesture Dialog
    editingGesture?.let { target ->
        AlertDialog(
            onDismissRequest = { editingGesture = null },
            containerColor = palette.card,
            title = { Text("${target.deviceLabel} · ${target.actionLabel}", color = palette.textPrimary) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(GestureEntry.COMMON_FUNCTIONS) { fnId ->
                        val isCurrent = fnId == target.functionId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) palette.activeBlue.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable {
                                    onUpdateGesture(target, fnId)
                                    editingGesture = null
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                GestureEntry.functionLabel(fnId),
                                color = if (isCurrent) palette.activeBlue else palette.textPrimary,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editingGesture = null }) {
                    Text("Tutup", color = palette.activeBlue)
                }
            }
        )
    }

    // Paired Device Picker Dialog
    if (showDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showDeviceDialog = false },
            containerColor = palette.card,
            title = { Text("Pilih Perangkat TWS", color = palette.textPrimary) },
            text = {
                if (state.pairedDevices.isEmpty()) {
                    Text(
                        "Belum ada perangkat yang dipasangkan. Pasangkan TWS realme/OPPO/OnePlus di pengaturan Bluetooth HP dulu.",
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
                                    tint = if (dev.isLikelyRealme) palette.activeBlue else palette.textSecondary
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
                    Text("Tutup", color = palette.activeBlue)
                }
            }
        )
    }

    // App Settings Dialog (Theme, In-app popup, Permissions, Build Info, Tools)
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = palette.card,
            title = { Text("Pengaturan BudsMate", color = palette.textPrimary) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Tema
                    Text("Tema Tampilan", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(mode.label, fontSize = 12.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.activeBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = palette.border)

                    // Pop-up & Koneksi Otomatis
                    Text("Perilaku Aplikasi", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    SettingsToggleRow(
                        title = "Pop-up dalam aplikasi",
                        subtitle = "Tampilkan kartu saat TWS terhubung di aplikasi",
                        checked = popupEnabled,
                        onCheckedChange = onTogglePopupEnabled
                    )
                    SettingsToggleRow(
                        title = "Koneksi otomatis",
                        subtitle = "Langsung hubungkan ke TWS terakhir saat dibuka",
                        checked = autoConnectEnabled,
                        onCheckedChange = onToggleAutoConnect
                    )
                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            onPreviewPopup()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tes Pop-up", color = palette.textPrimary)
                    }

                    HorizontalDivider(color = palette.border)

                    // Izin
                    Text("Izin Aplikasi", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Text(
                        text = if (hasPermission) "Bluetooth: Diizinkan" else "Bluetooth: Belum diizinkan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasPermission) palette.statusConnected else palette.statusDanger
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!hasPermission) {
                            OutlinedButton(
                                onClick = onRequestPermission,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Minta Izin")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAppSystemSettings,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Info Izin HP", color = palette.textPrimary)
                        }
                    }

                    HorizontalDivider(color = palette.border)

                    // Info Build & Perangkat
                    Text("Informasi Build & Perangkat", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    InfoLine("Aplikasi", "BudsMate v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    InfoLine("Tipe Build", if (BuildConfig.DEBUG) "Debug" else "Release")
                    InfoLine("Protokol", "OPOv1 (RFCOMM/SPP)")
                    InfoLine("Perangkat", state.deviceName)
                    InfoLine("Product ID", state.productIdHex ?: "-")
                    InfoLine(
                        "Firmware",
                        buildString {
                            if (state.firmwareLeft != null) append("L:${state.firmwareLeft}")
                            if (state.firmwareRight != null) {
                                if (isNotEmpty()) append(" · ")
                                append("R:${state.firmwareRight}")
                            }
                            if (isEmpty()) append("-")
                        }
                    )

                    HorizontalDivider(color = palette.border)

                    // Alat bantu
                    Text("Alat Bantu", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                showSettingsDialog = false
                                showLogsDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Log Protokol", color = palette.textPrimary)
                        }
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset Cache", color = palette.statusDanger)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Selesai", color = palette.activeBlue)
                }
            }
        )
    }

    // ANC Help Dialog
    if (showAncHelpDialog) {
        AlertDialog(
            onDismissRequest = { showAncHelpDialog = false },
            containerColor = palette.card,
            title = { Text("Kontrol Bising", color = palette.textPrimary) },
            text = {
                Text(
                    "• Peredaman bising: mengurangi suara sekitar (mesin, angin, keramaian).\n" +
                        "• Mati: menonaktifkan peredaman untuk hemat baterai.\n" +
                        "• Transparansi: suara sekitar tetap terdengar jelas tanpa melepas TWS.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAncHelpDialog = false }) {
                    Text("Mengerti", color = palette.activeBlue)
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
                            "TX" -> palette.activeBlue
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
                    Text("Tutup", color = palette.activeBlue)
                }
            }
        )
    }
}

@Composable
private fun EarbudsHeroIllustration(isConnected: Boolean) {
    val palette = LocalBudsPalette.current
    val caseBodyColor = if (palette.isDark) Color(0xFF2B313C) else Color(0xFFFFFFFF)
    val caseLidInner = if (palette.isDark) Color(0xFF1F242D) else Color(0xFFE6EAEF)
    val budColor = if (palette.isDark) Color(0xFFE5E9F0) else Color(0xFFF9FAFB)
    val budShadow = if (palette.isDark) Color(0xFF14181F) else Color(0xFFCFD6DF)
    val ledColor = if (isConnected) palette.statusConnected else palette.textSecondary.copy(alpha = 0.4f)

    Canvas(modifier = Modifier.size(width = 160.dp, height = 128.dp)) {
        val w = size.width
        val h = size.height

        // Subtle base shadow
        drawOval(
            color = Color.Black.copy(alpha = if (palette.isDark) 0.35f else 0.10f),
            topLeft = Offset(w * 0.18f, h * 0.88f),
            size = Size(w * 0.64f, h * 0.08f)
        )

        // Open case lid (back)
        drawRoundRect(
            color = caseBodyColor,
            topLeft = Offset(w * 0.17f, h * 0.16f),
            size = Size(w * 0.66f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
        drawRoundRect(
            color = caseLidInner,
            topLeft = Offset(w * 0.21f, h * 0.24f),
            size = Size(w * 0.58f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        // Left earbud (inside)
        drawCircle(
            color = budColor,
            radius = w * 0.11f,
            center = Offset(w * 0.35f, h * 0.42f)
        )
        drawCircle(
            color = budShadow,
            radius = w * 0.045f,
            center = Offset(w * 0.31f, h * 0.44f)
        )

        // Right earbud (slightly lifted for dynamic realme-Link look)
        drawRoundRect(
            color = budColor,
            topLeft = Offset(w * 0.60f, h * 0.24f),
            size = Size(w * 0.09f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawCircle(
            color = budColor,
            radius = w * 0.115f,
            center = Offset(w * 0.62f, h * 0.22f)
        )
        drawCircle(
            color = budShadow,
            radius = w * 0.048f,
            center = Offset(w * 0.56f, h * 0.24f)
        )

        // Lower charging case body
        drawRoundRect(
            color = caseBodyColor,
            topLeft = Offset(w * 0.15f, h * 0.46f),
            size = Size(w * 0.70f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )

        // Status LED dot
        drawCircle(
            color = ledColor,
            radius = w * 0.022f,
            center = Offset(w * 0.50f, h * 0.76f)
        )
    }
}

@Composable
private fun InlineBatteryBadge(badge: String, part: BatteryPart?, isCase: Boolean = false) {
    val palette = LocalBudsPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(palette.border),
            contentAlignment = Alignment.Center
        ) {
            if (isCase) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Case",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(13.dp)
                )
            } else {
                Text(
                    text = badge,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (part?.charging == true) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                contentDescription = null,
                tint = when {
                    part == null -> palette.textSecondary.copy(alpha = 0.5f)
                    part.level <= 20 -> palette.statusDanger
                    part.charging -> palette.statusConnected
                    else -> palette.textPrimary
                },
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = part?.let { "${it.level}%" } ?: "--%",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
private fun AncCircleButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalBudsPalette.current
    Column(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (selected) palette.activeBlue else palette.cardSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else palette.textSecondary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) palette.textPrimary else palette.textSecondary,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
    }
}

@Composable
private fun LinkListRow(
    title: String,
    subtitle: String? = null,
    subtitleColor: Color? = null,
    onClick: () -> Unit
) {
    val palette = LocalBudsPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor ?: palette.textSecondary
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textSecondary
        )
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    val palette = LocalBudsPalette.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalBudsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.activeBlue
            )
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    val palette = LocalBudsPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, fontWeight = FontWeight.Medium)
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
        border = BorderStroke(1.dp, if (preset.selected) palette.activeBlue else palette.border)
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
            Spacer(modifier = Modifier.height(4.dp))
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
                            thumbColor = palette.activeBlue,
                            activeTrackColor = palette.activeBlue,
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
                    onClick = { for (i in 0 until draftBands.size) draftBands[i] = 0 },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Reset", color = palette.textPrimary)
                }
                Button(
                    onClick = { onSave(preset.copy(bands = draftBands.toList(), selected = true)) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.activeBlue)
                ) {
                    Text("Terapkan", color = Color.White)
                }
            }
        }
    }
}

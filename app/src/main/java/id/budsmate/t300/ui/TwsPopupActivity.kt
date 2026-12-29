package id.budsmate.t300.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.budsmate.t300.MainActivity
import id.budsmate.t300.bluetooth.BudsBluetoothManager
import id.budsmate.t300.data.AncMode
import id.budsmate.t300.data.BatteryPart
import id.budsmate.t300.data.ConnectionState
import id.budsmate.t300.data.WidgetCache
import kotlinx.coroutines.delay

class TwsPopupActivity : ComponentActivity() {

    private lateinit var btManager: BudsBluetoothManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        btManager = BudsBluetoothManager.getInstance(this)

        val deviceAddress = intent?.getStringExtra(EXTRA_DEVICE_ADDRESS)
        val deviceName = intent?.getStringExtra(EXTRA_DEVICE_NAME)
        val themeMode = WidgetCache.getThemeMode(this)
        val cachedSnapshot = WidgetCache.loadSnapshot(this)

        if (!deviceAddress.isNullOrBlank()) {
            btManager.connect(deviceAddress, deviceName)
        } else {
            btManager.autoConnectIfPossible()
        }

        setContent {
            BudsMateTheme(themeMode = themeMode) {
                val state by btManager.state.collectAsState()
                val left = state.battery.left ?: cachedSnapshot.left
                val right = state.battery.right ?: cachedSnapshot.right
                val caseBat = state.battery.case ?: cachedSnapshot.case
                val isConnected = state.connectionState == ConnectionState.CONNECTED
                val displayName = deviceName ?: state.deviceName.ifBlank { cachedSnapshot.deviceName }
                val activeAnc = if (isConnected) state.ancMode else cachedSnapshot.ancMode

                AirPodsPopupOverlay(
                    deviceName = displayName,
                    isConnected = isConnected,
                    statusText = when (state.connectionState) {
                        ConnectionState.CONNECTED -> "Terhubung"
                        ConnectionState.CONNECTING -> "Menghubungkan..."
                        else -> "TWS terdeteksi"
                    },
                    left = left,
                    right = right,
                    caseBat = caseBat,
                    ancMode = activeAnc,
                    onSelectAnc = { if (isConnected) btManager.setAncMode(it) },
                    onOpenApp = {
                        startActivity(
                            Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                        )
                        finish()
                        @Suppress("DEPRECATION")
                        overridePendingTransition(0, android.R.anim.fade_out)
                    },
                    onDismiss = {
                        finish()
                        @Suppress("DEPRECATION")
                        overridePendingTransition(0, android.R.anim.fade_out)
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_DEVICE_ADDRESS = "extra_device_address"
        const val EXTRA_DEVICE_NAME = "extra_device_name"
    }
}

@Composable
private fun AirPodsPopupOverlay(
    deviceName: String,
    isConnected: Boolean,
    statusText: String,
    left: BatteryPart?,
    right: BatteryPart?,
    caseBat: BatteryPart?,
    ancMode: AncMode,
    onSelectAnc: (AncMode) -> Unit,
    onOpenApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBudsPalette.current
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }
    LaunchedEffect(closing) {
        if (closing) {
            visible = false
            delay(200)
            onDismiss()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.40f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { closing = true },
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = visible,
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
                    ) { /* swallow click inside card */ },
                shape = RoundedCornerShape(30.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                shadowElevation = 18.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = deviceName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        IconButton(
                            onClick = { closing = true },
                            modifier = Modifier
                                .size(34.dp)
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
                        InlineBatteryBadge(badge = "L", part = left)
                        InlineBatteryBadge(badge = "R", part = right)
                        InlineBatteryBadge(badge = "C", part = caseBat, isCase = true)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSubtle)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            AncMode.ANC to "Peredaman",
                            AncMode.OFF to "Mati",
                            AncMode.TRANSPARENCY to "Transparan"
                        ).forEach { (mode, label) ->
                            val selected = ancMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) palette.activeBlue else Color.Transparent)
                                    .clickable(enabled = isConnected) { onSelectAnc(mode) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) Color.White else palette.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { closing = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text("Selesai", color = palette.textPrimary)
                        }
                        Button(
                            onClick = onOpenApp,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.activeBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Buka BudsMate", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

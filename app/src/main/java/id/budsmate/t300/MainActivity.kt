package id.budsmate.t300

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import id.budsmate.t300.bluetooth.BudsBluetoothManager
import id.budsmate.t300.data.AppThemeMode
import id.budsmate.t300.data.WidgetCache
import id.budsmate.t300.ui.BudsDashboard
import id.budsmate.t300.ui.BudsMateTheme
import id.budsmate.t300.ui.TwsPopupActivity

class MainActivity : ComponentActivity() {

    private lateinit var btManager: BudsBluetoothManager
    private var hasBtPermission by mutableStateOf(false)
    private var themeMode by mutableStateOf(AppThemeMode.SYSTEM)
    private var popupEnabled by mutableStateOf(true)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasBtPermission = grants.values.all { it }
        if (hasBtPermission) {
            btManager.refreshPairedDevices()
            btManager.autoConnectIfPossible()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        btManager = BudsBluetoothManager.getInstance(this)
        themeMode = WidgetCache.getThemeMode(this)
        popupEnabled = WidgetCache.isPopupEnabled(this)
        hasBtPermission = checkBluetoothPermissions()

        if (hasBtPermission) {
            btManager.refreshPairedDevices()
            btManager.autoConnectIfPossible()
        }

        setContent {
            BudsMateTheme(themeMode = themeMode) {
                val state by btManager.state.collectAsState()
                BudsDashboard(
                    state = state,
                    hasPermission = hasBtPermission,
                    themeMode = themeMode,
                    popupEnabled = popupEnabled,
                    onCycleThemeMode = {
                        val next = themeMode.next()
                        themeMode = next
                        WidgetCache.setThemeMode(this, next)
                    },
                    onTogglePopupEnabled = { enabled ->
                        popupEnabled = enabled
                        WidgetCache.setPopupEnabled(this, enabled)
                    },
                    onPreviewPopup = {
                        startActivity(
                            Intent(this, TwsPopupActivity::class.java).apply {
                                state.deviceAddress?.let { putExtra(TwsPopupActivity.EXTRA_DEVICE_ADDRESS, it) }
                                putExtra(TwsPopupActivity.EXTRA_DEVICE_NAME, state.deviceName)
                            }
                        )
                    },
                    onRequestPermission = { requestBluetoothPermissions() },
                    onOpenDevicePicker = { btManager.refreshPairedDevices() },
                    onConnectDevice = { addr, name -> btManager.connect(addr, name) },
                    onDisconnect = { btManager.disconnect() },
                    onRefresh = { btManager.refreshAllState() },
                    onSetAnc = { btManager.setAncMode(it) },
                    onSetBuiltInEq = { btManager.setBuiltInEq(it) },
                    onSaveCustomEq = { btManager.saveCustomEq(it) },
                    onCreateCustomEq = { name, bands -> btManager.createCustomEq(name, bands) },
                    onDeleteCustomEq = { btManager.deleteCustomEq(it) },
                    onSetGameMode = { btManager.setGameMode(it) },
                    onSetSpatialAudio = { btManager.setSpatialAudio(it) },
                    onSetFindMyBuds = { btManager.setFindMyBuds(it) },
                    onUpdateGesture = { entry, fnId -> btManager.updateGesture(entry, fnId) },
                    onClearLogs = { btManager.clearLogs() }
                )
            }
        }
    }

    private fun requiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }

    private fun checkBluetoothPermissions(): Boolean =
        requiredPermissions().all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

    private fun requestBluetoothPermissions() {
        permissionLauncher.launch(requiredPermissions())
    }
}

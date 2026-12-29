package id.budsmate.t300

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
    private var hasOverlayPermission by mutableStateOf(false)
    private var themeMode by mutableStateOf(AppThemeMode.SYSTEM)
    private var popupEnabled by mutableStateOf(true)
    private var autoConnectEnabled by mutableStateOf(true)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasBtPermission = grants.values.all { it }
        if (hasBtPermission) {
            btManager.refreshPairedDevices()
            if (autoConnectEnabled) btManager.autoConnectIfPossible()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        btManager = BudsBluetoothManager.getInstance(this)
        themeMode = WidgetCache.getThemeMode(this)
        popupEnabled = WidgetCache.isPopupEnabled(this)
        autoConnectEnabled = WidgetCache.isAutoConnectEnabled(this)
        hasBtPermission = checkBluetoothPermissions()
        hasOverlayPermission = checkOverlayPermission()

        if (hasBtPermission) {
            btManager.refreshPairedDevices()
            if (autoConnectEnabled) btManager.autoConnectIfPossible()
        }

        setContent {
            BudsMateTheme(themeMode = themeMode) {
                val state by btManager.state.collectAsState()

                BudsDashboard(
                    state = state,
                    hasPermission = hasBtPermission,
                    hasOverlayPermission = hasOverlayPermission,
                    themeMode = themeMode,
                    popupEnabled = popupEnabled,
                    autoConnectEnabled = autoConnectEnabled,
                    onPreviewPopup = {
                        startActivity(
                            Intent(this, TwsPopupActivity::class.java).apply {
                                state.deviceAddress?.let { putExtra(TwsPopupActivity.EXTRA_DEVICE_ADDRESS, it) }
                                putExtra(TwsPopupActivity.EXTRA_DEVICE_NAME, state.deviceName)
                            }
                        )
                    },
                    onSetThemeMode = { mode ->
                        themeMode = mode
                        WidgetCache.setThemeMode(this, mode)
                    },
                    onTogglePopupEnabled = { enabled ->
                        popupEnabled = enabled
                        WidgetCache.setPopupEnabled(this, enabled)
                    },
                    onToggleAutoConnect = { enabled ->
                        autoConnectEnabled = enabled
                        WidgetCache.setAutoConnectEnabled(this, enabled)
                    },
                    onRequestOverlayPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        }
                    },
                    onOpenAppSystemSettings = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", packageName, null)
                        }
                        startActivity(intent)
                    },
                    onClearCache = {
                        WidgetCache.clearDeviceCache(this)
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

    override fun onResume() {
        super.onResume()
        hasBtPermission = checkBluetoothPermissions()
        hasOverlayPermission = checkOverlayPermission()
    }

    private fun checkOverlayPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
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

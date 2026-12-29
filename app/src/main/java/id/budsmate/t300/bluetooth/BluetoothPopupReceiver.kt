package id.budsmate.t300.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import id.budsmate.t300.data.WidgetCache
import id.budsmate.t300.ui.TwsPopupActivity

class BluetoothPopupReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        if (!WidgetCache.isPopupEnabled(context)) return

        val action = intent.action ?: return
        val device = extractDevice(intent) ?: return

        val shouldShow = when (action) {
            BluetoothDevice.ACTION_ACL_CONNECTED -> true
            BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED -> {
                val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1)
                state == BluetoothProfile.STATE_CONNECTED
            }
            else -> false
        }
        if (!shouldShow) return

        val name = try { device.name ?: "" } catch (_: SecurityException) { "" }
        val address = device.address ?: return
        val lastAddr = WidgetCache.getLastDeviceAddress(context)
        val lower = name.lowercase()

        val matchesBuds = (lastAddr != null && lastAddr.equals(address, ignoreCase = true)) ||
            lower.contains("t300") ||
            lower.contains("realme buds") ||
            lower.contains("oppo enco") ||
            lower.contains("oneplus buds")

        if (!matchesBuds) return

        // Simple debounce so ACL + A2DP events don't open two popups back-to-back
        val now = System.currentTimeMillis()
        if (now - lastPopupTimeMs < 6_000L && lastPopupAddress == address) return
        lastPopupTimeMs = now
        lastPopupAddress = address

        val popupIntent = Intent(context, TwsPopupActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TwsPopupActivity.EXTRA_DEVICE_ADDRESS, address)
            if (name.isNotBlank()) putExtra(TwsPopupActivity.EXTRA_DEVICE_NAME, name)
        }
        try {
            context.startActivity(popupIntent)
        } catch (_: Exception) {
            // Android 10+ may restrict background activity launches depending on system policy
        }
    }

    private fun extractDevice(intent: Intent): BluetoothDevice? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }

    companion object {
        @Volatile
        private var lastPopupTimeMs: Long = 0L

        @Volatile
        private var lastPopupAddress: String? = null
    }
}

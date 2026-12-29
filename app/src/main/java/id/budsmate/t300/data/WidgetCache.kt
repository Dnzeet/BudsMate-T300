package id.budsmate.t300.data

import android.content.Context
import id.budsmate.t300.widget.BudsAppWidgetProvider

enum class AppThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Terang"),
    DARK("Gelap");

    fun next(): AppThemeMode = when (this) {
        SYSTEM -> LIGHT
        LIGHT -> DARK
        DARK -> SYSTEM
    }

    companion object {
        fun fromName(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

object WidgetCache {
    private const val PREFS = "budsmate_cache"
    private const val KEY_DEVICE_ADDR = "last_device_addr"
    private const val KEY_DEVICE_NAME = "last_device_name"
    private const val KEY_LEFT = "bat_left"
    private const val KEY_RIGHT = "bat_right"
    private const val KEY_CASE = "bat_case"
    private const val KEY_LEFT_CHG = "bat_left_chg"
    private const val KEY_RIGHT_CHG = "bat_right_chg"
    private const val KEY_CASE_CHG = "bat_case_chg"
    private const val KEY_ANC = "anc_mode"
    private const val KEY_CONNECTED = "connected"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_POPUP_ENABLED = "popup_enabled"
    private const val KEY_AUTO_CONNECT = "auto_connect"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun saveLastDevice(context: Context, name: String, address: String) {
        prefs(context).edit()
            .putString(KEY_DEVICE_NAME, name)
            .putString(KEY_DEVICE_ADDR, address)
            .apply()
    }

    fun getLastDeviceAddress(context: Context): String? =
        prefs(context).getString(KEY_DEVICE_ADDR, null)

    fun getLastDeviceName(context: Context): String =
        prefs(context).getString(KEY_DEVICE_NAME, "BudsMate") ?: "BudsMate"

    fun getThemeMode(context: Context): AppThemeMode =
        AppThemeMode.fromName(prefs(context).getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name))

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        prefs(context).edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun isPopupEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_POPUP_ENABLED, true)

    fun setPopupEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_POPUP_ENABLED, enabled).apply()
    }

    fun isAutoConnectEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_CONNECT, true)

    fun setAutoConnectEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_CONNECT, enabled).apply()
    }

    fun clearDeviceCache(context: Context) {
        prefs(context).edit()
            .remove(KEY_LEFT)
            .remove(KEY_RIGHT)
            .remove(KEY_CASE)
            .remove(KEY_LEFT_CHG)
            .remove(KEY_RIGHT_CHG)
            .remove(KEY_CASE_CHG)
            .remove(KEY_CONNECTED)
            .apply()
        BudsAppWidgetProvider.updateAllWidgets(context)
    }

    fun saveState(context: Context, state: BudsState) {
        prefs(context).edit()
            .putString(KEY_DEVICE_NAME, state.deviceName)
            .putBoolean(KEY_CONNECTED, state.connectionState == ConnectionState.CONNECTED)
            .putInt(KEY_LEFT, state.battery.left?.level ?: -1)
            .putInt(KEY_RIGHT, state.battery.right?.level ?: -1)
            .putInt(KEY_CASE, state.battery.case?.level ?: -1)
            .putBoolean(KEY_LEFT_CHG, state.battery.left?.charging == true)
            .putBoolean(KEY_RIGHT_CHG, state.battery.right?.charging == true)
            .putBoolean(KEY_CASE_CHG, state.battery.case?.charging == true)
            .putInt(KEY_ANC, state.ancMode.mask)
            .apply()
        BudsAppWidgetProvider.updateAllWidgets(context)
    }

    data class Snapshot(
        val deviceName: String,
        val connected: Boolean,
        val left: BatteryPart?,
        val right: BatteryPart?,
        val case: BatteryPart?,
        val ancMode: AncMode
    )

    fun loadSnapshot(context: Context): Snapshot {
        val p = prefs(context)
        val l = p.getInt(KEY_LEFT, -1)
        val r = p.getInt(KEY_RIGHT, -1)
        val c = p.getInt(KEY_CASE, -1)
        val ancMask = p.getInt(KEY_ANC, AncMode.OFF.mask)
        return Snapshot(
            deviceName = p.getString(KEY_DEVICE_NAME, "BudsMate") ?: "BudsMate",
            connected = p.getBoolean(KEY_CONNECTED, false),
            left = if (l in 1..100) BatteryPart(l, p.getBoolean(KEY_LEFT_CHG, false)) else null,
            right = if (r in 1..100) BatteryPart(r, p.getBoolean(KEY_RIGHT_CHG, false)) else null,
            case = if (c in 1..100) BatteryPart(c, p.getBoolean(KEY_CASE_CHG, false)) else null,
            ancMode = AncMode.fromMask(ancMask) ?: AncMode.OFF
        )
    }
}

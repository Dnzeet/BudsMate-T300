package id.budsmate.t300.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import id.budsmate.t300.MainActivity
import id.budsmate.t300.R
import id.budsmate.t300.bluetooth.BudsBluetoothManager
import id.budsmate.t300.data.WidgetCache

class BudsAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            renderWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_CYCLE_ANC) {
            val manager = BudsBluetoothManager.getInstance(context)
            manager.cycleAncMode()
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_CYCLE_ANC = "id.budsmate.t300.ACTION_CYCLE_ANC"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, BudsAppWidgetProvider::class.java))
            for (id in ids) {
                renderWidget(context, manager, id)
            }
        }

        private fun renderWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val snap = WidgetCache.loadSnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_buds)

            views.setTextViewText(R.id.widget_title, snap.deviceName)
            views.setTextViewText(R.id.widget_anc_button, "ANC: ${snap.ancMode.label}")
            views.setTextViewText(
                R.id.widget_bat_left,
                snap.left?.let { "${it.level}%${if (it.charging) "⚡" else ""}" } ?: "--%"
            )
            views.setTextViewText(
                R.id.widget_bat_right,
                snap.right?.let { "${it.level}%${if (it.charging) "⚡" else ""}" } ?: "--%"
            )
            views.setTextViewText(
                R.id.widget_bat_case,
                snap.case?.let { "${it.level}%${if (it.charging) "⚡" else ""}" } ?: "--%"
            )

            // Tap card to open app
            val openAppIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            // Tap ANC pill to cycle ANC mode
            val cycleIntent = Intent(context, BudsAppWidgetProvider::class.java).apply {
                action = ACTION_CYCLE_ANC
            }
            val cyclePending = PendingIntent.getBroadcast(
                context,
                1,
                cycleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_anc_button, cyclePending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

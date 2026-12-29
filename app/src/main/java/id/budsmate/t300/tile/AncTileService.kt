package id.budsmate.t300.tile

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import id.budsmate.t300.bluetooth.BudsBluetoothManager
import id.budsmate.t300.data.AncMode
import id.budsmate.t300.data.WidgetCache

class AncTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val manager = BudsBluetoothManager.getInstance(this)
        manager.cycleAncMode()
        syncTile()
    }

    private fun syncTile() {
        val tile = qsTile ?: return
        val snap = WidgetCache.loadSnapshot(this)
        tile.label = "ANC: ${snap.ancMode.label}"
        tile.state = when {
            !snap.connected -> Tile.STATE_INACTIVE
            snap.ancMode == AncMode.OFF -> Tile.STATE_INACTIVE
            else -> Tile.STATE_ACTIVE
        }
        tile.updateTile()
    }
}

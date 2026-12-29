package id.budsmate.t300.data

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

enum class AncMode(val label: String, val mask: Int) {
    OFF("Off", 0x01),
    TRANSPARENCY("Transparan", 0x02),
    ANC("ANC", 0x08);

    fun next(): AncMode = when (this) {
        OFF -> TRANSPARENCY
        TRANSPARENCY -> ANC
        ANC -> OFF
    }

    companion object {
        fun fromMask(mask: Int): AncMode? = when {
            (mask and 0x08) != 0 -> ANC
            (mask and 0x02) != 0 || (mask and 0x04) != 0 || (mask and 0x100) != 0 -> TRANSPARENCY
            (mask and 0x01) != 0 -> OFF
            else -> null
        }
    }
}

enum class EqPreset(val id: Int, val label: String, val subtitle: String) {
    NATURE_BALANCE(0, "Seimbang", "Nature Balance"),
    BASS_BOOST(1, "Bass Boost", "Bass lebih tebal"),
    CLEAR_VOCALS(2, "Vokal Jernih", "Clear Vocals"),
    CLEAR_BASS(3, "Clear Bass", "Bass dalam & bersih");

    companion object {
        fun fromId(id: Int): EqPreset? = entries.firstOrNull { it.id == id }
    }
}

data class CustomEqPreset(
    val id: Int,
    val name: String,
    val selected: Boolean,
    val minGain: Int = -6,
    val maxGain: Int = 6,
    val bands: List<Int> = listOf(0, 0, 0, 0, 0, 0)
) {
    companion object {
        val BAND_LABELS = listOf("62", "250", "1k", "4k", "8k", "16k")
    }
}

data class BatteryPart(
    val level: Int,
    val charging: Boolean
)

data class BatteryState(
    val left: BatteryPart? = null,
    val right: BatteryPart? = null,
    val case: BatteryPart? = null
)

data class GestureEntry(
    val device: Int,   // 01 left, 02 right, 04 both
    val button: Int,   // 01 main, 06 call
    val action: Int,   // 01 single, 02 double, 03 triple, 04 hold, 06 long hold
    val functionId: Int
) {
    val deviceLabel: String
        get() = when (device) {
            0x01 -> "Kiri"
            0x02 -> "Kanan"
            0x04 -> "Keduanya"
            else -> "Dev $device"
        }

    val actionLabel: String
        get() = when (action) {
            0x01 -> "Ketuk 1x"
            0x02 -> "Ketuk 2x"
            0x03 -> "Ketuk 3x"
            0x04 -> "Tahan"
            0x05 -> "Geser"
            0x06 -> "Tahan Lama"
            else -> "Aksi $action"
        }

    val isCallGroup: Boolean get() = button == 0x06

    companion object {
        fun functionLabel(fn: Int): String = when (fn) {
            0x00 -> "Nonaktif"
            0x01 -> "Putar / Jeda"
            0x03 -> "Asisten Suara"
            0x05 -> "Lagu Sebelumnya"
            0x06 -> "Lagu Berikutnya"
            0x08 -> "Ganti Mode ANC"
            0x0B -> "Volume +"
            0x0C -> "Volume -"
            0x11 -> "Game Mode"
            0x1C -> "Tolak Panggilan"
            0x1D -> "Angkat / Akhiri"
            else -> "Kode 0x${fn.toString(16).uppercase().padStart(2, '0')}"
        }

        val COMMON_FUNCTIONS = listOf(
            0x00, 0x01, 0x05, 0x06, 0x08, 0x03, 0x11, 0x0B, 0x0C
        )
    }
}

data class ProtocolLogEntry(
    val direction: String, // TX / RX / INFO / ERR
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class PairedDeviceInfo(
    val name: String,
    val address: String,
    val isLikelyRealme: Boolean
)

data class BudsState(
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val statusMessage: String = "Belum terhubung",
    val deviceName: String = "realme Buds T300",
    val deviceAddress: String? = null,
    val productIdHex: String? = null,
    val firmwareLeft: String? = null,
    val firmwareRight: String? = null,
    val battery: BatteryState = BatteryState(),
    val ancMode: AncMode = AncMode.OFF,
    val currentEqId: Int = 0,
    val customEqPresets: List<CustomEqPreset> = emptyList(),
    val gameModeEnabled: Boolean = false,
    val spatialAudioEnabled: Boolean = false,
    val findMyBudsActive: Boolean = false,
    val gestures: List<GestureEntry> = emptyList(),
    val supportedCommands: Set<Int> = emptySet(),
    val logs: List<ProtocolLogEntry> = emptyList(),
    val pairedDevices: List<PairedDeviceInfo> = emptyList()
)

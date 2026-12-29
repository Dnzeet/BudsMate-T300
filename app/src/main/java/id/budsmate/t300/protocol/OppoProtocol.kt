package id.budsmate.t300.protocol

import id.budsmate.t300.data.AncMode
import id.budsmate.t300.data.BatteryPart
import id.budsmate.t300.data.BatteryState
import id.budsmate.t300.data.CustomEqPreset
import id.budsmate.t300.data.GestureEntry
import java.io.ByteArrayOutputStream
import java.util.UUID

/**
 * OPOv1 RFCOMM/SPP wire protocol for OPPO / OnePlus / realme TWS earbuds (incl. realme Buds T300).
 *
 * Frame format:
 *   AA <TotalLen LEB128> <Slice=00> <00> <Cmd u16 LE> <Seq u8> <PayLen u16 LE> <Payload...>
 *
 * Verified against QuickBuds docs/OPPO-PROTOCOL.md.
 */
object OppoProtocol {
    val UUID_OPPO_VENDOR: UUID = UUID.fromString("0000079A-D102-11E1-9B23-00025B00A5A5")
    val UUID_ALT_VENDOR: UUID = UUID.fromString("00001107-D102-11E1-9B23-00025B00A5A5")
    val UUID_SPP: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // Queries (0x01xx) -> Reply is 0x81xx
    const val CMD_HANDSHAKE = 0x0100
    const val CMD_PRODUCT_ID = 0x0103
    const val CMD_FIRMWARE = 0x0105
    const val CMD_BATTERY = 0x0106
    const val CMD_GESTURES = 0x0108
    const val CMD_ANC_QUERY = 0x010C
    const val CMD_STATUS_QUERY = 0x010D
    const val CMD_CURRENT_EQ = 0x010F
    const val CMD_VOLUME_ENHANCER_GET = 0x0110
    const val CMD_CUSTOM_EQ_LIST = 0x0122

    // Subscriptions & Pushes (0x02xx)
    const val CMD_QUERY_EVENTS = 0x0200
    const val CMD_SUBSCRIBE_ONE = 0x0201
    const val CMD_PUSH = 0x0204
    const val CMD_SUBSCRIBE = 0x0205

    // Writes (0x04xx) -> Reply is 0x84xx
    const val CMD_FIND_BUDS = 0x0400
    const val CMD_GESTURE_SET = 0x0401
    const val CMD_FEATURE_SET = 0x0403
    const val CMD_ANC_SET = 0x0404
    const val CMD_EQ_SET = 0x0406
    const val CMD_CUSTOM_EQ_SET = 0x0418

    // Push event codes inside CMD_PUSH (0x0204)
    const val PUSH_BATTERY = 0x01
    const val PUSH_WEARING = 0x02
    const val PUSH_ANC = 0x03

    // Feature switch IDs (0x010D / 0x0403)
    const val FEATURE_WEAR_DETECTION = 0x04
    const val FEATURE_UNKNOWN_FIRST = 0x05
    const val FEATURE_GAME_MODE = 0x06
    const val FEATURE_DUAL_CONNECTION = 0x11
    const val FEATURE_SPATIAL_AUDIO = 0x1B

    // Standard T300 status query IDs (safe subset)
    val DEFAULT_STATUS_QUERY_IDS = byteArrayOf(
        FEATURE_UNKNOWN_FIRST.toByte(),
        FEATURE_GAME_MODE.toByte(),
        FEATURE_WEAR_DETECTION.toByte(),
        FEATURE_DUAL_CONNECTION.toByte(),
        FEATURE_SPATIAL_AUDIO.toByte()
    )

    data class Frame(
        val cmd: Int,
        val seq: Int,
        val payload: ByteArray
    ) {
        val isReply: Boolean get() = (cmd and 0x8000) != 0
        val baseCmd: Int get() = cmd and 0x7FFF

        override fun equals(other: Any?): Boolean =
            other is Frame && cmd == other.cmd && seq == other.seq && payload.contentEquals(other.payload)

        override fun hashCode(): Int = (31 * cmd + seq) * 31 + payload.contentHashCode()
    }

    /** Encodes a whole (non-sliced) OPOv1 message frame. */
    fun encode(cmd: Int, seq: Int, payload: ByteArray = ByteArray(0)): ByteArray {
        val bodyLen = 2 + 2 + 1 + 2 + payload.size // slice(1) + zero(1) + cmd(2) + seq(1) + payLen(2) + payload
        val out = ByteArrayOutputStream(bodyLen + 4)
        out.write(0xAA)
        writeLeb128(out, bodyLen)
        out.write(0x00) // slice = whole message
        out.write(0x00) // reserved zero
        out.write(cmd and 0xFF)
        out.write((cmd shr 8) and 0xFF)
        out.write(seq and 0xFF)
        out.write(payload.size and 0xFF)
        out.write((payload.size shr 8) and 0xFF)
        if (payload.isNotEmpty()) {
            out.write(payload)
        }
        return out.toByteArray()
    }

    private fun writeLeb128(out: ByteArrayOutputStream, value: Int) {
        var v = value
        do {
            var b = v and 0x7F
            v = v ushr 7
            if (v != 0) b = b or 0x80
            out.write(b)
        } while (v != 0)
    }

    // ---- Command payload builders ----

    fun buildAncQuery(): ByteArray = byteArrayOf(0x01, 0x01)

    fun buildAncSet(mode: AncMode): ByteArray = byteArrayOf(0x01, 0x01, mode.mask.toByte())

    fun buildEqSet(eqId: Int): ByteArray = byteArrayOf(eqId.toByte())

    fun buildFeatureSet(featureId: Int, enabled: Boolean): ByteArray =
        byteArrayOf(featureId.toByte(), if (enabled) 0x01 else 0x00)

    fun buildStatusQuery(ids: ByteArray = DEFAULT_STATUS_QUERY_IDS): ByteArray {
        val out = ByteArray(1 + ids.size)
        out[0] = ids.size.toByte()
        System.arraycopy(ids, 0, out, 1, ids.size)
        return out
    }

    fun buildSubscribe(codes: ByteArray): ByteArray {
        val out = ByteArray(1 + codes.size)
        out[0] = codes.size.toByte()
        System.arraycopy(codes, 0, out, 1, codes.size)
        return out
    }

    fun buildFindBuds(enabled: Boolean): ByteArray = byteArrayOf(if (enabled) 0x01 else 0x00)

    fun buildGestureWrite(entries: List<GestureEntry>): ByteArray {
        val out = ByteArray(1 + entries.size * 4)
        out[0] = entries.size.toByte()
        entries.forEachIndexed { idx, e ->
            val o = 1 + idx * 4
            out[o] = e.device.toByte()
            out[o + 1] = e.button.toByte()
            out[o + 2] = e.action.toByte()
            out[o + 3] = e.functionId.toByte()
        }
        return out
    }

    /**
     * Custom EQ 0x0418 actions:
     *   0x01 create (id = 0x00)
     *   0x02 save & select (full preset)
     *   0x03 delete (id)
     */
    fun buildCustomEqCreate(name: String, bands: List<Int>): ByteArray =
        buildCustomEqPayload(action = 0x01, id = 0x00, name = name, bands = bands)

    fun buildCustomEqSave(preset: CustomEqPreset): ByteArray =
        buildCustomEqPayload(action = 0x02, id = preset.id, name = preset.name, bands = preset.bands)

    fun buildCustomEqDelete(id: Int): ByteArray =
        byteArrayOf(0x03, id.toByte())

    private fun buildCustomEqPayload(
        action: Int,
        id: Int,
        name: String,
        bands: List<Int>
    ): ByteArray {
        val nameBytes = name.toByteArray(Charsets.UTF_8).take(20).toByteArray()
        val out = ByteArrayOutputStream()
        out.write(action)
        out.write(0xFA) // min gain tag (-6 signed)
        out.write(0x06) // max gain (+6)
        out.write(id)
        out.write(nameBytes.size)
        out.write(nameBytes)
        out.write(bands.size)
        bands.forEach { g ->
            val clamped = g.coerceIn(-6, 6)
            out.write(clamped and 0xFF)
        }
        return out.toByteArray()
    }

    // ---- Parsers ----

    /** Parses battery payload starting at offset 0 (for push) or 1 (for reply after status byte). */
    fun parseBattery(data: ByteArray, hasStatusByte: Boolean, previous: BatteryState): BatteryState {
        val start = if (hasStatusByte) 1 else 0
        if (hasStatusByte && (data.isEmpty() || data[0].toInt() != 0x00)) return previous
        if (data.size <= start) return previous
        val count = data[start].toInt() and 0xFF
        if (count == 0 || start + 1 + count * 2 > data.size) return previous

        var left = previous.left
        var right = previous.right
        var caseBat = previous.case

        for (i in 0 until count) {
            val part = data[start + 1 + i * 2].toInt() and 0xFF
            val raw = data[start + 2 + i * 2].toInt() and 0xFF
            val level = raw and 0x7F
            val charging = (raw and 0x80) != 0
            // Per spec: 0 or >100 means "not known"
            val parsed = if (level in 1..100) BatteryPart(level, charging) else null
            if (parsed != null) {
                when (part) {
                    0x01 -> left = parsed
                    0x02 -> right = parsed
                    0x03 -> caseBat = parsed
                }
            }
        }
        return BatteryState(left = left, right = right, case = caseBat)
    }

    /**
     * Parses 0x8105 firmware version reply.
     * Wire format: 00 <count> followed by UTF-8 comma-separated triples:
     *   deviceType,versionType,version[,deviceType,versionType,version...]
     * Device types: 1=left, 2=right, 3=case.
     */
    fun parseFirmware(data: ByteArray): Pair<String?, String?> {
        if (data.size < 2 || data[0].toInt() != 0x00) return null to null
        val text = try {
            String(data, 2, data.size - 2, Charsets.UTF_8).trim('\u0000', ' ', ',')
        } catch (_: Exception) {
            ""
        }
        val tokens = text.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        if (tokens.size >= 3 && tokens[0].all { it.isDigit() }) {
            var left: String? = null
            var right: String? = null
            var i = 0
            while (i + 2 < tokens.size) {
                val devType = tokens[i]
                val verType = tokens[i + 1]
                val ver = tokens[i + 2]
                // Prefer versionType 2 (main firmware), fallback to any version
                when (devType) {
                    "1" -> if (left == null || verType == "2") left = ver
                    "2" -> if (right == null || verType == "2") right = ver
                    else -> if (left == null) left = ver
                }
                i += 3
            }
            if (left != null || right != null) return left to right
        }

        // Fallback if a model sends raw numeric bytes
        val count = data[1].toInt() and 0xFF
        var idx = 2
        var left: String? = null
        var right: String? = null
        for (i in 0 until count) {
            if (idx + 4 > data.size) break
            val part = data[idx].toInt() and 0xFF
            val ver = "${data[idx + 1].toInt() and 0xFF}.${data[idx + 2].toInt() and 0xFF}.${data[idx + 3].toInt() and 0xFF}"
            when (part) {
                0x01 -> left = ver
                0x02 -> right = ver
                else -> if (left == null) left = ver
            }
            idx += 4
        }
        return left to right
    }

    /** Parses 0x8103 product ID: 00 <3 bytes LE> */
    fun parseProductId(data: ByteArray): String? {
        if (data.size < 4 || data[0].toInt() != 0x00) return null
        return "%02X%02X%02X".format(
            data[3].toInt() and 0xFF,
            data[2].toInt() and 0xFF,
            data[1].toInt() and 0xFF
        )
    }

    /** Parses 0x810C ANC reply (00 01 01 <mask...>) or push 03 (01 01 <mask...>). */
    fun parseAncMode(data: ByteArray, hasStatusByte: Boolean): AncMode? {
        val offset = if (hasStatusByte) 1 else 0
        if (hasStatusByte && (data.isEmpty() || data[0].toInt() != 0x00)) return null
        if (data.size < offset + 3) return null
        val what = data[offset].toInt() and 0xFF
        val arg = data[offset + 1].toInt() and 0xFF
        if (what != 0x01 || arg != 0x01) return null
        var mask = 0
        val maskBytes = (data.size - (offset + 2)).coerceAtMost(4)
        for (i in 0 until maskBytes) {
            mask = mask or ((data[offset + 2 + i].toInt() and 0xFF) shl (8 * i))
        }
        return AncMode.fromMask(mask)
    }

    /** Parses 0x810D status switches: 00 <count> [<id> <val>...] */
    fun parseFeatureSwitches(data: ByteArray): Map<Int, Boolean> {
        if (data.size < 2 || data[0].toInt() != 0x00) return emptyMap()
        val count = data[1].toInt() and 0xFF
        val result = mutableMapOf<Int, Boolean>()
        var idx = 2
        for (i in 0 until count) {
            if (idx + 2 > data.size) break
            val id = data[idx].toInt() and 0xFF
            val value = (data[idx + 1].toInt() and 0xFF) != 0
            result[id] = value
            idx += 2
        }
        return result
    }

    /** Parses 0x8108 gesture table: 00 <count> [<dev> <btn> <act> <fn>...] */
    fun parseGestures(data: ByteArray): List<GestureEntry> {
        if (data.size < 2 || data[0].toInt() != 0x00) return emptyList()
        val count = data[1].toInt() and 0xFF
        val list = ArrayList<GestureEntry>(count)
        var idx = 2
        for (i in 0 until count) {
            if (idx + 4 > data.size) break
            list.add(
                GestureEntry(
                    device = data[idx].toInt() and 0xFF,
                    button = data[idx + 1].toInt() and 0xFF,
                    action = data[idx + 2].toInt() and 0xFF,
                    functionId = data[idx + 3].toInt() and 0xFF
                )
            )
            idx += 4
        }
        return list
    }

    /**
     * Parses 0x8122 custom EQ preset list:
     *   00 <count> [<selected> <min> <max> <id> <nameLen> <name> <bandCount> <bands...>]
     */
    fun parseCustomEqList(data: ByteArray): List<CustomEqPreset> {
        if (data.size < 2 || data[0].toInt() != 0x00) return emptyList()
        val count = data[1].toInt() and 0xFF
        val list = ArrayList<CustomEqPreset>(count)
        var idx = 2
        for (i in 0 until count) {
            if (idx + 5 > data.size) break
            val selected = (data[idx].toInt() and 0xFF) != 0
            val minGain = data[idx + 1].toInt() // signed byte, e.g. 0xFA = -6
            val maxGain = data[idx + 2].toInt() // e.g. 0x06 = +6
            val id = data[idx + 3].toInt() and 0xFF
            val nameLen = data[idx + 4].toInt() and 0xFF
            idx += 5
            if (idx + nameLen + 1 > data.size) break
            val name = String(data, idx, nameLen, Charsets.UTF_8)
            idx += nameLen
            val bandCount = data[idx].toInt() and 0xFF
            idx += 1
            if (idx + bandCount > data.size) break
            val bands = ArrayList<Int>(bandCount)
            val safeMin = if (minGain in -12..0) minGain else -6
            val safeMax = if (maxGain in 1..12) maxGain else 6
            for (b in 0 until bandCount) {
                // Clamp signed byte gain safely into [safeMin, safeMax] so UI sliders never overflow
                val rawGain = data[idx + b].toInt()
                bands.add(if (rawGain in safeMin..safeMax) rawGain else 0)
            }
            idx += bandCount
            list.add(
                CustomEqPreset(
                    id = id,
                    name = name.ifBlank { "Custom $id" },
                    selected = selected,
                    minGain = safeMin,
                    maxGain = safeMax,
                    bands = bands
                )
            )
        }
        return list
    }

    /** Formats bytes as space-separated hex for the protocol log. */
    fun toHex(bytes: ByteArray): String =
        bytes.joinToString(" ") { "%02X".format(it.toInt() and 0xFF) }
}

/**
 * Streaming decoder for OPOv1 RFCOMM byte chunks.
 * Safely reassembles partial frames and skips stray bytes before 0xAA.
 */
class OppoFrameDecoder {
    private val buffer = ArrayList<Byte>(256)

    fun feed(chunk: ByteArray, length: Int): List<OppoProtocol.Frame> {
        for (i in 0 until length) {
            buffer.add(chunk[i])
        }
        val frames = ArrayList<OppoProtocol.Frame>()
        while (true) {
            // Find SOF 0xAA
            val startIdx = buffer.indexOfFirst { (it.toInt() and 0xFF) == 0xAA }
            if (startIdx < 0) {
                buffer.clear()
                break
            }
            if (startIdx > 0) {
                repeat(startIdx) { buffer.removeAt(0) }
            }
            // Need at least AA + 1 byte length
            if (buffer.size < 2) break

            // Read LEB128 total length
            var totalLen = 0
            var shift = 0
            var pos = 1
            var lenComplete = false
            while (pos < buffer.size && pos <= 4) {
                val b = buffer[pos].toInt() and 0xFF
                totalLen = totalLen or ((b and 0x7F) shl shift)
                pos++
                if ((b and 0x80) == 0) {
                    lenComplete = true
                    break
                }
                shift += 7
            }
            if (!lenComplete) {
                if (pos > 4) {
                    buffer.removeAt(0) // corrupt length, resync
                    continue
                }
                break
            }

            // Wait for complete frame
            if (buffer.size < pos + totalLen) break

            val frameBytes = ByteArray(totalLen)
            for (i in 0 until totalLen) {
                frameBytes[i] = buffer[pos + i]
            }
            repeat(pos + totalLen) { buffer.removeAt(0) }

            // Parse whole message (slice == 0x00)
            if (frameBytes.size >= 7) {
                val slice = frameBytes[0].toInt() and 0xFF
                val headerOffset = if (slice == 0x00) 2 else 3 // skip optional Fsn on sliced frames
                if (frameBytes.size >= headerOffset + 5) {
                    val cmd = (frameBytes[headerOffset].toInt() and 0xFF) or
                        ((frameBytes[headerOffset + 1].toInt() and 0xFF) shl 8)
                    val seq = frameBytes[headerOffset + 2].toInt() and 0xFF
                    val payLen = (frameBytes[headerOffset + 3].toInt() and 0xFF) or
                        ((frameBytes[headerOffset + 4].toInt() and 0xFF) shl 8)
                    val payStart = headerOffset + 5
                    val safeLen = payLen.coerceAtMost((frameBytes.size - payStart).coerceAtLeast(0))
                    val payload = ByteArray(safeLen)
                    if (safeLen > 0) {
                        System.arraycopy(frameBytes, payStart, payload, 0, safeLen)
                    }
                    frames.add(OppoProtocol.Frame(cmd, seq, payload))
                }
            }
        }
        return frames
    }

    fun reset() {
        buffer.clear()
    }
}

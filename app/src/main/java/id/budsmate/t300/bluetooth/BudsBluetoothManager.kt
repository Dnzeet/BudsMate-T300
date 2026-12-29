package id.budsmate.t300.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import id.budsmate.t300.data.AncMode
import id.budsmate.t300.data.BudsState
import id.budsmate.t300.data.ConnectionState
import id.budsmate.t300.data.CustomEqPreset
import id.budsmate.t300.data.GestureEntry
import id.budsmate.t300.data.PairedDeviceInfo
import id.budsmate.t300.data.ProtocolLogEntry
import id.budsmate.t300.data.WidgetCache
import id.budsmate.t300.protocol.OppoFrameDecoder
import id.budsmate.t300.protocol.OppoProtocol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

@SuppressLint("MissingPermission")
class BudsBluetoothManager private constructor(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val seqCounter = AtomicInteger(0xC0)

    private val _state = MutableStateFlow(BudsState())
    val state: StateFlow<BudsState> = _state.asStateFlow()

    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var readerJob: Job? = null
    private var connectJob: Job? = null

    private val bluetoothAdapter: BluetoothAdapter?
        get() = (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    fun refreshPairedDevices(): List<PairedDeviceInfo> {
        val adapter = bluetoothAdapter ?: return emptyList()
        val list = try {
            adapter.bondedDevices
                ?.map { dev ->
                    val name = dev.name ?: "Perangkat Bluetooth"
                    val lower = name.lowercase()
                    val isLikely = lower.contains("realme") ||
                        lower.contains("t300") ||
                        lower.contains("buds") ||
                        lower.contains("oppo") ||
                        lower.contains("enco") ||
                        lower.contains("oneplus")
                    PairedDeviceInfo(name = name, address = dev.address, isLikelyRealme = isLikely)
                }
                ?.sortedWith(compareByDescending<PairedDeviceInfo> { it.isLikelyRealme }.thenBy { it.name })
                ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
        _state.update { it.copy(pairedDevices = list) }
        return list
    }

    fun autoConnectIfPossible() {
        if (_state.value.connectionState == ConnectionState.CONNECTED ||
            _state.value.connectionState == ConnectionState.CONNECTING
        ) return

        val paired = refreshPairedDevices()
        val lastAddr = WidgetCache.getLastDeviceAddress(appContext)
        val target = paired.firstOrNull { it.address == lastAddr }
            ?: paired.firstOrNull { it.name.lowercase().contains("t300") }
            ?: paired.firstOrNull { it.isLikelyRealme }

        if (target != null) {
            connect(target.address, target.name)
        }
    }

    fun connect(address: String, displayName: String? = null) {
        connectJob?.cancel()
        disconnectInternal(keepMessage = true)

        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _state.update {
                it.copy(
                    connectionState = ConnectionState.ERROR,
                    statusMessage = "Bluetooth belum aktif"
                )
            }
            return
        }

        val device = try {
            adapter.getRemoteDevice(address)
        } catch (e: IllegalArgumentException) {
            _state.update {
                it.copy(
                    connectionState = ConnectionState.ERROR,
                    statusMessage = "Alamat Bluetooth tidak valid"
                )
            }
            return
        }

        val resolvedName = displayName ?: try { device.name } catch (_: SecurityException) { null } ?: "realme Buds T300"
        WidgetCache.saveLastDevice(appContext, resolvedName, address)

        _state.update {
            it.copy(
                connectionState = ConnectionState.CONNECTING,
                statusMessage = "Menghubungkan ke $resolvedName...",
                deviceName = resolvedName,
                deviceAddress = address
            )
        }

        connectJob = scope.launch {
            val connectedSocket = openRfcommSocket(device)
            if (connectedSocket == null) {
                log("ERR", "Gagal membuka koneksi RFCOMM ke $address")
                _state.update {
                    it.copy(
                        connectionState = ConnectionState.ERROR,
                        statusMessage = "Gagal terhubung. Pastikan TWS aktif & tidak dipegang realme Link."
                    )
                }
                return@launch
            }

            socket = connectedSocket
            outputStream = connectedSocket.outputStream
            log("INFO", "Terhubung RFCOMM ke $resolvedName")

            _state.update {
                it.copy(
                    connectionState = ConnectionState.CONNECTED,
                    statusMessage = "Terhubung",
                    deviceName = resolvedName,
                    deviceAddress = address
                )
            }
            WidgetCache.saveState(appContext, _state.value)

            startReaderLoop(connectedSocket.inputStream)
            runInitSequence()
        }
    }

    fun disconnect() {
        connectJob?.cancel()
        disconnectInternal(keepMessage = false)
    }

    private fun disconnectInternal(keepMessage: Boolean) {
        readerJob?.cancel()
        readerJob = null
        try {
            outputStream?.close()
        } catch (_: IOException) { }
        try {
            socket?.close()
        } catch (_: IOException) { }
        outputStream = null
        socket = null
        if (!keepMessage) {
            _state.update {
                it.copy(
                    connectionState = ConnectionState.DISCONNECTED,
                    statusMessage = "Terputus"
                )
            }
            WidgetCache.saveState(appContext, _state.value)
        }
    }

    private fun openRfcommSocket(device: BluetoothDevice): BluetoothSocket? {
        val adapter = bluetoothAdapter
        try { adapter?.cancelDiscovery() } catch (_: SecurityException) { }

        val attempts: List<Pair<String, () -> BluetoothSocket?>> = listOf(
            "079A secure" to { device.createRfcommSocketToServiceRecord(OppoProtocol.UUID_OPPO_VENDOR) },
            "1107 secure" to { device.createRfcommSocketToServiceRecord(OppoProtocol.UUID_ALT_VENDOR) },
            "079A insecure" to { device.createInsecureRfcommSocketToServiceRecord(OppoProtocol.UUID_OPPO_VENDOR) },
            "1107 insecure" to { device.createInsecureRfcommSocketToServiceRecord(OppoProtocol.UUID_ALT_VENDOR) },
            "SPP 1101 secure" to { device.createRfcommSocketToServiceRecord(OppoProtocol.UUID_SPP) },
            "SPP 1101 insecure" to { device.createInsecureRfcommSocketToServiceRecord(OppoProtocol.UUID_SPP) },
            "RFCOMM ch15" to {
                val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                method.invoke(device, 15) as? BluetoothSocket
            }
        )

        for ((label, factory) in attempts) {
            var candidate: BluetoothSocket? = null
            try {
                log("INFO", "Coba socket: $label")
                candidate = factory() ?: continue
                candidate.connect()
                log("INFO", "Socket berhasil: $label")
                return candidate
            } catch (e: Exception) {
                log("INFO", "$label gagal: ${e.message ?: e.javaClass.simpleName}")
                try { candidate?.close() } catch (_: IOException) { }
            }
        }
        return null
    }

    private fun startReaderLoop(input: InputStream) {
        readerJob?.cancel()
        readerJob = scope.launch {
            val decoder = OppoFrameDecoder()
            val buf = ByteArray(1024)
            try {
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    val frames = decoder.feed(buf, read)
                    for (frame in frames) {
                        handleFrame(frame)
                    }
                }
            } catch (e: IOException) {
                log("INFO", "Koneksi terputus: ${e.message}")
            } finally {
                _state.update {
                    it.copy(
                        connectionState = ConnectionState.DISCONNECTED,
                        statusMessage = "Koneksi terputus"
                    )
                }
                WidgetCache.saveState(appContext, _state.value)
            }
        }
    }

    private suspend fun runInitSequence() {
        // 1. Handshake & basic device info
        sendCommand(OppoProtocol.CMD_HANDSHAKE)
        delay(120)
        sendCommand(OppoProtocol.CMD_PRODUCT_ID)
        delay(80)
        sendCommand(OppoProtocol.CMD_FIRMWARE)
        delay(80)
        // 2. Query push events & subscribe battery(01), wear(02), ANC(03)
        sendCommand(OppoProtocol.CMD_QUERY_EVENTS)
        delay(80)
        sendCommand(OppoProtocol.CMD_SUBSCRIBE, OppoProtocol.buildSubscribe(byteArrayOf(0x01, 0x02, 0x03)))
        delay(100)
        // 3. Read current telemetry & states
        refreshAllState()
    }

    fun refreshAllState() {
        scope.launch {
            sendCommand(OppoProtocol.CMD_BATTERY)
            delay(80)
            sendCommand(OppoProtocol.CMD_ANC_QUERY, OppoProtocol.buildAncQuery())
            delay(80)
            sendCommand(OppoProtocol.CMD_CURRENT_EQ)
            delay(80)
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_LIST)
            delay(80)
            sendCommand(OppoProtocol.CMD_STATUS_QUERY, OppoProtocol.buildStatusQuery())
            delay(80)
            sendCommand(OppoProtocol.CMD_GESTURES)
        }
    }

    private fun nextSeq(): Int {
        val v = seqCounter.getAndIncrement()
        if (v > 0xDF) {
            seqCounter.set(0xC0)
            return 0xC0
        }
        return v
    }

    private suspend fun sendCommand(cmd: Int, payload: ByteArray = ByteArray(0), seq: Int = nextSeq()) {
        withContext(Dispatchers.IO) {
            val os = outputStream ?: return@withContext
            val frame = OppoProtocol.encode(cmd, seq, payload)
            try {
                os.write(frame)
                os.flush()
                log("TX", "cmd=0x${cmd.toString(16).uppercase().padStart(4, '0')} ${OppoProtocol.toHex(payload)}")
            } catch (e: IOException) {
                log("ERR", "Gagal kirim 0x${cmd.toString(16).uppercase()}: ${e.message}")
            }
        }
    }

    private fun handleFrame(frame: OppoProtocol.Frame) {
        log(
            "RX",
            "cmd=0x${frame.cmd.toString(16).uppercase().padStart(4, '0')} ${OppoProtocol.toHex(frame.payload)}"
        )

        when (frame.baseCmd) {
            OppoProtocol.CMD_PRODUCT_ID -> {
                val pid = OppoProtocol.parseProductId(frame.payload)
                if (pid != null) _state.update { it.copy(productIdHex = pid) }
            }

            OppoProtocol.CMD_FIRMWARE -> {
                val (l, r) = OppoProtocol.parseFirmware(frame.payload)
                if (l != null || r != null) {
                    _state.update { it.copy(firmwareLeft = l ?: it.firmwareLeft, firmwareRight = r ?: it.firmwareRight) }
                }
            }

            OppoProtocol.CMD_BATTERY -> {
                _state.update {
                    it.copy(
                        battery = OppoProtocol.parseBattery(frame.payload, hasStatusByte = true, previous = it.battery)
                    )
                }
                WidgetCache.saveState(appContext, _state.value)
            }

            OppoProtocol.CMD_ANC_QUERY -> {
                val mode = OppoProtocol.parseAncMode(frame.payload, hasStatusByte = true)
                if (mode != null) {
                    _state.update { it.copy(ancMode = mode) }
                    WidgetCache.saveState(appContext, _state.value)
                }
            }

            OppoProtocol.CMD_CURRENT_EQ -> {
                if (frame.payload.size >= 2 && frame.payload[0].toInt() == 0x00) {
                    val eqId = frame.payload[1].toInt() and 0xFF
                    _state.update { it.copy(currentEqId = eqId) }
                }
            }

            OppoProtocol.CMD_CUSTOM_EQ_LIST -> {
                val presets = OppoProtocol.parseCustomEqList(frame.payload)
                val selectedCustom = presets.firstOrNull { it.selected }
                _state.update {
                    it.copy(
                        customEqPresets = presets,
                        currentEqId = selectedCustom?.id ?: it.currentEqId
                    )
                }
            }

            OppoProtocol.CMD_STATUS_QUERY -> {
                val map = OppoProtocol.parseFeatureSwitches(frame.payload)
                _state.update { cur ->
                    cur.copy(
                        gameModeEnabled = map[OppoProtocol.FEATURE_GAME_MODE] ?: cur.gameModeEnabled,
                        spatialAudioEnabled = map[OppoProtocol.FEATURE_SPATIAL_AUDIO] ?: cur.spatialAudioEnabled
                    )
                }
            }

            OppoProtocol.CMD_GESTURES -> {
                val list = OppoProtocol.parseGestures(frame.payload)
                if (list.isNotEmpty()) {
                    _state.update { it.copy(gestures = list) }
                }
            }

            OppoProtocol.CMD_PUSH -> {
                if (frame.payload.isEmpty()) return
                val eventCode = frame.payload[0].toInt() and 0xFF
                val body = frame.payload.copyOfRange(1, frame.payload.size)
                when (eventCode) {
                    OppoProtocol.PUSH_BATTERY -> {
                        _state.update {
                            it.copy(
                                battery = OppoProtocol.parseBattery(body, hasStatusByte = false, previous = it.battery)
                            )
                        }
                        WidgetCache.saveState(appContext, _state.value)
                    }

                    OppoProtocol.PUSH_ANC -> {
                        val mode = OppoProtocol.parseAncMode(body, hasStatusByte = false)
                        if (mode != null) {
                            _state.update { it.copy(ancMode = mode) }
                            WidgetCache.saveState(appContext, _state.value)
                        }
                    }
                }
            }
        }
    }

    // ---- Public control actions ----

    fun setAncMode(mode: AncMode) {
        _state.update { it.copy(ancMode = mode) }
        WidgetCache.saveState(appContext, _state.value)
        scope.launch {
            sendCommand(OppoProtocol.CMD_ANC_SET, OppoProtocol.buildAncSet(mode))
            delay(250)
            sendCommand(OppoProtocol.CMD_ANC_QUERY, OppoProtocol.buildAncQuery())
        }
    }

    fun cycleAncMode() {
        val next = _state.value.ancMode.next()
        setAncMode(next)
    }

    fun setBuiltInEq(eqId: Int) {
        _state.update {
            it.copy(
                currentEqId = eqId,
                customEqPresets = it.customEqPresets.map { p -> p.copy(selected = false) }
            )
        }
        scope.launch {
            sendCommand(OppoProtocol.CMD_EQ_SET, OppoProtocol.buildEqSet(eqId))
            delay(180)
            sendCommand(OppoProtocol.CMD_CURRENT_EQ)
        }
    }

    fun saveCustomEq(preset: CustomEqPreset) {
        _state.update { cur ->
            cur.copy(
                currentEqId = preset.id,
                customEqPresets = cur.customEqPresets.map {
                    if (it.id == preset.id) preset.copy(selected = true) else it.copy(selected = false)
                }
            )
        }
        scope.launch {
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_SET, OppoProtocol.buildCustomEqSave(preset))
            delay(200)
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_LIST)
        }
    }

    fun createCustomEq(name: String, bands: List<Int> = listOf(0, 0, 0, 0, 0, 0)) {
        scope.launch {
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_SET, OppoProtocol.buildCustomEqCreate(name, bands))
            delay(250)
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_LIST)
        }
    }

    fun deleteCustomEq(presetId: Int) {
        scope.launch {
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_SET, OppoProtocol.buildCustomEqDelete(presetId))
            delay(250)
            sendCommand(OppoProtocol.CMD_CUSTOM_EQ_LIST)
            delay(100)
            sendCommand(OppoProtocol.CMD_CURRENT_EQ)
        }
    }

    fun setGameMode(enabled: Boolean) {
        _state.update { it.copy(gameModeEnabled = enabled) }
        scope.launch {
            sendCommand(
                OppoProtocol.CMD_FEATURE_SET,
                OppoProtocol.buildFeatureSet(OppoProtocol.FEATURE_GAME_MODE, enabled)
            )
        }
    }

    fun setSpatialAudio(enabled: Boolean) {
        _state.update { it.copy(spatialAudioEnabled = enabled) }
        scope.launch {
            sendCommand(
                OppoProtocol.CMD_FEATURE_SET,
                OppoProtocol.buildFeatureSet(OppoProtocol.FEATURE_SPATIAL_AUDIO, enabled)
            )
        }
    }

    fun setFindMyBuds(enabled: Boolean) {
        _state.update { it.copy(findMyBudsActive = enabled) }
        scope.launch {
            sendCommand(OppoProtocol.CMD_FIND_BUDS, OppoProtocol.buildFindBuds(enabled))
        }
    }

    fun updateGesture(target: GestureEntry, newFunctionId: Int) {
        val current = _state.value.gestures
        if (current.isEmpty()) return
        val updated = current.map { entry ->
            if (entry.device == target.device && entry.button == target.button && entry.action == target.action) {
                entry.copy(functionId = newFunctionId)
            } else {
                entry
            }
        }
        _state.update { it.copy(gestures = updated) }
        scope.launch {
            sendCommand(OppoProtocol.CMD_GESTURE_SET, OppoProtocol.buildGestureWrite(updated))
            delay(250)
            sendCommand(OppoProtocol.CMD_GESTURES)
        }
    }

    fun clearLogs() {
        _state.update { it.copy(logs = emptyList()) }
    }

    private fun log(direction: String, text: String) {
        _state.update { cur ->
            val next = (cur.logs + ProtocolLogEntry(direction, text)).takeLast(120)
            cur.copy(logs = next)
        }
    }

    companion object {
        @Volatile
        private var instance: BudsBluetoothManager? = null

        fun getInstance(context: Context): BudsBluetoothManager =
            instance ?: synchronized(this) {
                instance ?: BudsBluetoothManager(context.applicationContext).also { instance = it }
            }
    }
}

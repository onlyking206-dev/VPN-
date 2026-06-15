package com.example.vpnapi

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class VpnViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("vpn_client_prefs", Context.MODE_PRIVATE)

    // State definitions
    private val _connectionState = MutableStateFlow(VpnState.DISCONNECTED)
    val connectionState: StateFlow<VpnState> = _connectionState.asStateFlow()

    private val _selectedServer = MutableStateFlow(VpnServer.DEFAULT_SERVERS.first())
    val selectedServer: StateFlow<VpnServer> = _selectedServer.asStateFlow()

    private val _protocol = MutableStateFlow(VpnProtocol.WIREGUARD)
    val protocol: StateFlow<VpnProtocol> = _protocol.asStateFlow()

    private val _durationSeconds = MutableStateFlow(0L)
    val durationSeconds: StateFlow<Long> = _durationSeconds.asStateFlow()

    private val _downloadSpeedMbps = MutableStateFlow(0f)
    val downloadSpeedMbps: StateFlow<Float> = _downloadSpeedMbps.asStateFlow()

    private val _uploadSpeedMbps = MutableStateFlow(0f)
    val uploadSpeedMbps: StateFlow<Float> = _uploadSpeedMbps.asStateFlow()

    private val _totalBytesDownloaded = MutableStateFlow(0L)
    val totalBytesDownloaded: StateFlow<Long> = _totalBytesDownloaded.asStateFlow()

    private val _totalBytesUploaded = MutableStateFlow(0L)
    val totalBytesUploaded: StateFlow<Long> = _totalBytesUploaded.asStateFlow()

    private val _currentPing = MutableStateFlow(0)
    val currentPing: StateFlow<Int> = _currentPing.asStateFlow()

    // Real-time speed history for drawing the canvas line chart (holds last 15 ticks)
    private val _speedHistory = MutableStateFlow<List<Float>>(List(15) { 0f })
    val speedHistory: StateFlow<List<Float>> = _speedHistory.asStateFlow()

    private var connectionTimerJob: Job? = null
    private var simulationMetricsJob: Job? = null

    init {
        // Load saved state from SharedPrefs
        val savedServerId = sharedPrefs.getString("selected_server_id", "us_ny")
        val savedServer = VpnServer.DEFAULT_SERVERS.find { it.id == savedServerId } ?: VpnServer.DEFAULT_SERVERS.first()
        _selectedServer.value = savedServer

        val savedProtocolName = sharedPrefs.getString("selected_protocol_name", VpnProtocol.WIREGUARD.name)
        val savedProtocol = try {
            VpnProtocol.valueOf(savedProtocolName ?: "")
        } catch (e: Exception) {
            VpnProtocol.WIREGUARD
        }
        _protocol.value = savedProtocol
        _currentPing.value = savedServer.basePing
    }

    fun selectServer(server: VpnServer) {
        _selectedServer.value = server
        _currentPing.value = server.getRandomPing()
        
        sharedPrefs.edit().putString("selected_server_id", server.id).apply()

        // If currently connected, perform a swift seamless reconnection simulation
        if (_connectionState.value == VpnState.CONNECTED) {
            reconnectToNewServer()
        }
    }

    fun selectProtocol(newProtocol: VpnProtocol) {
        _protocol.value = newProtocol
        sharedPrefs.edit().putString("selected_protocol_name", newProtocol.name).apply()

        // Soft disconnect cycle simulation to match actual VPN protocol negotiation changes
        if (_connectionState.value == VpnState.CONNECTED) {
            reconnectToNewServer()
        }
    }

    private fun reconnectToNewServer() {
        viewModelScope.launch {
            stopSimulationJobs()
            _connectionState.value = VpnState.CONNECTING
            _downloadSpeedMbps.value = 0f
            _uploadSpeedMbps.value = 0f
            delay(1200) // simulated clean reconnect handshake delay
            _connectionState.value = VpnState.CONNECTED
            startSimulationJobs()
        }
    }

    fun toggleConnection() {
        when (_connectionState.value) {
            VpnState.DISCONNECTED -> startConnection()
            VpnState.CONNECTING -> cancelConnecting()
            VpnState.CONNECTED -> stopConnection()
        }
    }

    private fun startConnection() {
        viewModelScope.launch {
            _connectionState.value = VpnState.CONNECTING
            _durationSeconds.value = 0L
            _downloadSpeedMbps.value = 0f
            _uploadSpeedMbps.value = 0f

            // Clean previous metrics
            _totalBytesDownloaded.value = 0L
            _totalBytesUploaded.value = 0L
            _speedHistory.value = List(15) { 0f }

            // 1.8s realistic handshake animation
            delay(1800)

            _connectionState.value = VpnState.CONNECTED
            startSimulationJobs()
        }
    }

    private fun cancelConnecting() {
        _connectionState.value = VpnState.DISCONNECTED
        stopSimulationJobs()
    }

    private fun stopConnection() {
        _connectionState.value = VpnState.DISCONNECTED
        stopSimulationJobs()
        _downloadSpeedMbps.value = 0f
        _uploadSpeedMbps.value = 0f
    }

    private fun startSimulationJobs() {
        stopSimulationJobs() // safety clearance

        // Timer counter job
        connectionTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _durationSeconds.value += 1
            }
        }

        // Speed/data simulation metrics job
        simulationMetricsJob = viewModelScope.launch {
            while (true) {
                val server = _selectedServer.value
                val baseSpeed = when (server.id) {
                    "us_ny", "us_sf" -> 64.0f
                    "uk_lon" -> 58.0f
                    "nl_ams" -> 55.0f
                    "de_fra" -> 52.0f
                    "sg_sin" -> 46.0f
                    else -> 35.0f
                }

                // Inject fluctuation curves depending on mock loads
                val loadModifier = (1.0f - (server.loadPercent / 200.0f)) // higher load -> lower speeds
                val randomFlucDown = Random.nextFloat() * 15.0f - 7.5f
                val dSpeed = (baseSpeed * loadModifier + randomFlucDown).coerceAtLeast(5.0f)
                val uSpeed = (dSpeed * 0.35f + Random.nextFloat() * 3.0f - 1.5f).coerceAtLeast(2.0f)

                _downloadSpeedMbps.value = dSpeed
                _uploadSpeedMbps.value = uSpeed

                // Calculate cumulative data bandwidth used (MB)
                // dSpeed (Megabits per sec) / 8 = Megabytes per sec, approx.
                val addedDownBytes = ((dSpeed / 8.0f) * 1024 * 1024).toLong()
                val addedUpBytes = ((uSpeed / 8.0f) * 1024 * 1024).toLong()
                _totalBytesDownloaded.value += addedDownBytes
                _totalBytesUploaded.value += addedUpBytes

                // Ping fluctuates slightly
                _currentPing.value = server.getRandomPing()

                // Update Speed graph history
                val history = _speedHistory.value.toMutableList()
                if (history.isNotEmpty()) {
                    history.removeAt(0)
                }
                history.add(dSpeed)
                _speedHistory.value = history

                delay(1000)
            }
        }
    }

    private fun stopSimulationJobs() {
        connectionTimerJob?.cancel()
        simulationMetricsJob?.cancel()
        connectionTimerJob = null
        simulationMetricsJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopSimulationJobs()
    }
}

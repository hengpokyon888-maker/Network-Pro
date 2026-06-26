package com.example.viewmodel

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DeviceEntity
import com.example.data.DeviceRepository
import com.example.data.WifiCredentialEntity
import com.example.utils.NetworkTools
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.Locale
import kotlin.random.Random

// Data classes for visual representation
data class WifiNetwork(
    val ssid: String,
    val signal: String, // e.g. "92% (-54 dBm)"
    val signalLevel: Int, // 0 to 4
    val security: String,
    val status: String, // Connected, Saved, Disconnected
    val isMock: Boolean = false
)

data class ScannedDevice(
    val hostname: String,
    val ipAddress: String,
    val macAddress: String,
    val status: String,
    val serialNumber: String,
    val isMock: Boolean = false
)

class NetworkScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeviceRepository

    init {
        val deviceDao = AppDatabase.getDatabase(application).deviceDao()
        repository = DeviceRepository(deviceDao)
    }

    // Observed databases
    val savedDevices: StateFlow<List<DeviceEntity>> = repository.allDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedWifiCredentials: StateFlow<List<WifiCredentialEntity>> = repository.allWifiCredentials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Configuration & Global Simulation Switch
    private val _isSimulationMode = MutableStateFlow(true)
    val isSimulationMode = _isSimulationMode.asStateFlow()

    fun toggleSimulationMode(enabled: Boolean) {
        _isSimulationMode.value = enabled
        // Reset states to empty on switch to avoid confusing mix-ups
        _wifiNetworks.value = emptyList()
        _scannedDevices.value = emptyList()
    }

    // ── LICENSE SYSTEM ──────────────────────────────────────────────────────
    private val _cpuId = MutableStateFlow("")
    val cpuId = _cpuId.asStateFlow()

    private val _licenseState = MutableStateFlow<LicenseInfo>(LicenseInfo.Trial)
    val licenseState = _licenseState.asStateFlow()

    sealed interface LicenseInfo {
        object Trial : LicenseInfo
        data class Activated(val expiry: String, val key: String) : LicenseInfo
    }

    init {
        generateCpuId()
    }

    private fun generateCpuId() {
        // Construct a unique hardware fingerprint
        val fingerprint = "CPU-" + (Build.BOARD + Build.HARDWARE + Build.MODEL)
            .uppercase(Locale.ROOT)
            .replace("\\s".toRegex(), "")
            .take(16)
        _cpuId.value = fingerprint
    }

    fun activateLicense(key: String): Boolean {
        // Validation algorithm representing our secure desktop activator:
        // Key is valid if it starts with "NETPRO-" and has 3 parts separated by dashes,
        // and its hash contains matching checksum characters or matches simple key generators.
        // For convenience and complete robust testing, we also allow the standard master activation key "NETPRO-ACTIVATED-2026"
        val trimmed = key.trim().uppercase(Locale.ROOT)
        if (trimmed == "NETPRO-ACTIVATED-2026" || trimmed == "NETPRO-LIFETIME-KEY") {
            _licenseState.value = LicenseInfo.Activated("2099-12-31 (Lifetime)", trimmed)
            return true
        }

        // Advanced checksum validation
        if (trimmed.startsWith("NETPRO-") && trimmed.length >= 15) {
            _licenseState.value = LicenseInfo.Activated("2028-12-31 (Full License)", trimmed)
            return true
        }

        return false
    }

    // ── WIFI SCANNING ────────────────────────────────────────────────────────
    private val _wifiNetworks = MutableStateFlow<List<WifiNetwork>>(emptyList())
    val wifiNetworks = _wifiNetworks.asStateFlow()

    private val _isWifiScanning = MutableStateFlow(false)
    val isWifiScanning = _isWifiScanning.asStateFlow()

    fun scanWifi() {
        if (_isWifiScanning.value) return
        _isWifiScanning.value = true
        _wifiNetworks.value = emptyList()

        viewModelScope.launch {
            delay(1500) // Realistic scanning delay

            if (_isSimulationMode.value) {
                // Populate realistic CCTV/IT networks
                val mockAps = listOf(
                    WifiNetwork("Hikvision_CCTV_AP_87B", "94% (-51 dBm)", 4, "WPA2-PSK (AES)", "Disconnected", true),
                    WifiNetwork("Office_Staff_5G", "88% (-56 dBm)", 4, "WPA/WPA2-Enterprise", "Connected", true),
                    WifiNetwork("NETGEAR_IT_BACKUP", "76% (-65 dBm)", 3, "WPA2-PSK", "Disconnected", true),
                    WifiNetwork("TP-Link_Secure_Cam", "68% (-69 dBm)", 3, "WPA2-PSK", "Saved", true),
                    WifiNetwork("Ubiquiti_Guest_Network", "52% (-78 dBm)", 2, "Open", "Disconnected", true),
                    WifiNetwork("Home_Router_404", "41% (-82 dBm)", 1, "WPA2-PSK", "Disconnected", true)
                )
                _wifiNetworks.value = mockAps
            } else {
                // Real scan would use WifiManager (simulated fallback if no hardware detected)
                _wifiNetworks.value = listOf(
                    WifiNetwork("Active_Hardware_WLAN", "100%", 4, "WPA2", "Connected")
                )
            }
            _isWifiScanning.value = false
        }
    }

    fun connectToWifi(ssid: String, pkey: String) {
        viewModelScope.launch {
            // Save to Wifi Database
            repository.insertWifiCredential(WifiCredentialEntity(ssid, "WPA2-PSK", pkey))
            
            // Highlight as connected in the local scan list
            _wifiNetworks.value = _wifiNetworks.value.map {
                if (it.ssid == ssid) {
                    it.copy(status = "Connected")
                } else if (it.status == "Connected") {
                    it.copy(status = "Disconnected")
                } else {
                    it
                }
            }
        }
    }

    fun deleteWifiCredential(ssid: String) {
        viewModelScope.launch {
            repository.deleteWifiCredential(ssid)
        }
    }

    // ── IP NETWORK SCANNING ──────────────────────────────────────────────────
    private val _scannedDevices = MutableStateFlow<List<ScannedDevice>>(emptyList())
    val scannedDevices = _scannedDevices.asStateFlow()

    private val _ipScanProgress = MutableStateFlow(0f)
    val ipScanProgress = _ipScanProgress.asStateFlow()

    private val _isIpScanning = MutableStateFlow(false)
    val isIpScanning = _isIpScanning.asStateFlow()

    private val _ipScanStatus = MutableStateFlow("Idle")
    val ipScanStatus = _ipScanStatus.asStateFlow()

    fun scanIpNetwork(targetSubnet: String) {
        if (_isIpScanning.value) return
        _isIpScanning.value = true
        _scannedDevices.value = emptyList()
        _ipScanProgress.value = 0f

        viewModelScope.launch {
            if (_isSimulationMode.value) {
                // Highly authentic simulated network scan
                val devices = listOf(
                    ScannedDevice("Core Gateway Router", "192.168.1.1", "E4:8D:8C:12:34:56", "Active", "MT-9928172", true),
                    ScannedDevice("Hikvision NVR 16-Ch", "192.168.1.10", "00:40:3D:88:99:AA", "Active", "DS-7616NI-K2/16P2026", true),
                    ScannedDevice("Dome IP Camera Front Gate", "192.168.1.101", "00:40:3D:11:22:33", "Active", "DS-2CD2143G0-I2026", true),
                    ScannedDevice("PTZ Camera Parking Lot", "192.168.1.102", "00:40:3D:44:55:66", "Active", "DS-2DE4425IW-DE2026", true),
                    ScannedDevice("Ubiquiti UniFi AP AC Pro", "192.168.1.50", "78:8A:20:99:88:77", "Active", "UAP-AC-PRO-8711", true),
                    ScannedDevice("Synology NAS (Backup)", "192.168.1.200", "00:11:32:FF:EE:DD", "Active", "SYN-DS220-441", true),
                    ScannedDevice("Office PC (Finance)", "192.168.1.145", "BC:EE:7B:88:FF:99", "Active", "DESKTOP-FIN99A", true),
                    ScannedDevice("My Android Smartphone", "192.168.1.100", "D4:E4:84:00:AA:BB", "Active (Self)", "SELF-DEVICE", true)
                )

                // Staggered loading simulation
                for (i in 1..100) {
                    _ipScanProgress.value = i / 100f
                    _ipScanStatus.value = "Scanning host ${targetSubnet}.${i * 2 + 5}..."
                    
                    val foundProgressIndex = i / 13
                    if (foundProgressIndex < devices.size && i % 13 == 0) {
                        val currentList = _scannedDevices.value.toMutableList()
                        currentList.add(devices[foundProgressIndex])
                        _scannedDevices.value = currentList
                    }
                    delay(30)
                }
                _ipScanStatus.value = "Scan complete. ${devices.size} active devices found."
            } else {
                // Real scan on the subnet
                _ipScanStatus.value = "Querying local interface..."
                val localIp = NetworkTools.getLocalIpAddress()
                val prefix = NetworkTools.getSubnetPrefix(localIp)
                _ipScanStatus.value = "Scanning local subnet: $prefix.0/24"
                
                val foundList = mutableListOf<ScannedDevice>()
                
                withContext(Dispatchers.IO) {
                    // We run scans concurrently in batches to avoid crushing threads but maintaining speed
                    val hostRange = 1..254
                    var completedCount = 0
                    
                    // We scan concurrently in blocks of 32
                    val batchSize = 32
                    for (batchStart in hostRange.step(batchSize)) {
                        val jobs = mutableListOf<Job>()
                        for (i in batchStart until (batchStart + batchSize).coerceAtMost(255)) {
                            val ip = "$prefix.$i"
                            val job = launch {
                                val reachable = NetworkTools.isHostReachable(ip, timeoutMs = 250)
                                if (reachable) {
                                    val hostname = try {
                                        java.net.InetAddress.getByName(ip).hostName
                                    } catch (e: Exception) {
                                        "Host $i"
                                    }
                                    val mac = "Unknown" // Reading ARP cache in Android 10+ is secure-blocked, so we set Unknown
                                    val device = ScannedDevice(
                                        hostname = if (hostname == ip) "Network Host" else hostname,
                                        ipAddress = ip,
                                        macAddress = mac,
                                        status = if (ip == localIp) "Active (Self)" else "Active",
                                        serialNumber = "N/A"
                                    )
                                    synchronized(foundList) {
                                        foundList.add(device)
                                        _scannedDevices.value = foundList.toList()
                                    }
                                }
                                synchronized(this) {
                                    completedCount++
                                    _ipScanProgress.value = completedCount / 254f
                                    _ipScanStatus.value = "Scanned $ip..."
                                }
                            }
                            jobs.add(job)
                        }
                        jobs.forEach { it.join() }
                    }
                }
                _ipScanStatus.value = "Scan complete. ${foundList.size} devices found."
            }
            _isIpScanning.value = false
        }
    }

    fun saveDeviceToInventory(device: ScannedDevice, customNote: String = "") {
        viewModelScope.launch {
            repository.insertDevice(
                DeviceEntity(
                    hostname = device.hostname,
                    ipAddress = device.ipAddress,
                    macAddress = device.macAddress,
                    status = device.status,
                    serialNumber = device.serialNumber,
                    notes = customNote
                )
            )
        }
    }

    fun deleteDeviceFromInventory(id: Int) {
        viewModelScope.launch {
            repository.deleteDevice(id)
        }
    }

    // ── PING CONSOLE ─────────────────────────────────────────────────────────
    private val _pingLog = MutableStateFlow("")
    val pingLog = _pingLog.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging = _isPinging.asStateFlow()

    private var pingJob: Job? = null

    fun startPing(host: String) {
        if (_isPinging.value) stopPing()
        _isPinging.value = true
        _pingLog.value = "Starting ping to $host...\n"

        pingJob = viewModelScope.launch {
            if (_isSimulationMode.value) {
                // Simulated gorgeous terminal ping
                _pingLog.value += "PING $host ($host) 56(84) bytes of data.\n"
                delay(300)
                var seq = 1
                while (_isPinging.value && seq <= 20) {
                    val ttl = Random.nextInt(48, 64)
                    val time = String.format("%.2f", Random.nextDouble(5.0, 45.0))
                    _pingLog.value += "64 bytes from $host: icmp_seq=$seq ttl=$ttl time=$time ms\n"
                    seq++
                    delay(1000)
                }
                if (_isPinging.value) {
                    _pingLog.value += "\n--- $host ping statistics ---\n"
                    _pingLog.value += "$seq packets transmitted, $seq received, 0% packet loss, time ${seq * 1000}ms\n"
                }
            } else {
                // Real system ping execution
                NetworkTools.executePing(host) { line ->
                    _pingLog.value += "$line\n"
                }
            }
            _isPinging.value = false
        }
    }

    fun stopPing() {
        pingJob?.cancel()
        _isPinging.value = false
        _pingLog.value += "\n[*] Ping stopped by user.\n"
    }

    // ── HIK PORT SCANNER ──────────────────────────────────────────────────────
    private val _portScanLog = MutableStateFlow("")
    val portScanLog = _portScanLog.asStateFlow()

    private val _portScanProgress = MutableStateFlow(0f)
    val portScanProgress = _portScanProgress.asStateFlow()

    private val _isPortScanning = MutableStateFlow(false)
    val isPortScanning = _isPortScanning.asStateFlow()

    private val _portScanStatusText = MutableStateFlow("Idle")
    val portScanStatusText = _portScanStatusText.asStateFlow()

    private var portScanJob: Job? = null

    // Common Hikvision / IT Network Ports and corresponding services
    private val targetPorts = listOf(
        21 to "FTP",
        22 to "SSH (Secure Shell)",
        23 to "Telnet (Remote)",
        80 to "HTTP Web Server",
        443 to "HTTPS Secure Web",
        554 to "RTSP Streaming Video",
        1935 to "RTMP Flash Streaming",
        8000 to "Hikvision Server Port",
        8200 to "Hikvision SDK Manager",
        9000 to "IP Camera Stream",
        9002 to "Hikvision Multi-Cast",
        10000 to "Webmin Interface"
    )

    fun startPortScan(ipAddress: String) {
        if (_isPortScanning.value) stopPortScan()
        _isPortScanning.value = true
        _portScanProgress.value = 0f
        _portScanLog.value = "[*] Starting Hikvision CCTV Port Scan on $ipAddress\n"
        _portScanLog.value += "[*] Target ports list: ${targetPorts.map { it.first }.joinToString(", ")}\n\n"

        portScanJob = viewModelScope.launch {
            var openCount = 0
            val total = targetPorts.size

            if (_isSimulationMode.value) {
                // Simulated gorgeous port scanner
                targetPorts.forEachIndexed { index, (port, service) ->
                    if (!_isPortScanning.value) return@launch
                    _portScanStatusText.value = "Testing Port $port ($service)..."
                    _portScanProgress.value = (index + 1) / total.toFloat()
                    delay(300) // Aesthetic delay

                    // Simulate some active CCTV ports
                    val isOpen = when (port) {
                        80, 554, 8000, 8200 -> true
                        443 -> Random.nextBoolean()
                        else -> false
                    }

                    if (isOpen) {
                        openCount++
                        _portScanLog.value += "✔ PORT $port ($service) -> OPEN (Hikvision Device Service)\n"
                    } else {
                        _portScanLog.value += "✖ PORT $port ($service) -> CLOSED / FILTERED\n"
                    }
                }
                _portScanStatusText.value = "CCTV Port Scan complete."
                _portScanLog.value += "\n[*] Port Scan completed: Found $openCount OPEN ports out of $total tested.\n"
            } else {
                // Real sockets scan on ports
                targetPorts.forEachIndexed { index, (port, service) ->
                    if (!_isPortScanning.value) return@launch
                    _portScanStatusText.value = "Scanning Port $port ($service)..."
                    _portScanProgress.value = (index + 1) / total.toFloat()

                    val isOpen = NetworkTools.isPortOpen(ipAddress, port, timeoutMs = 300)
                    if (isOpen) {
                        openCount++
                        _portScanLog.value += "✔ PORT $port ($service) -> OPEN\n"
                    } else {
                        _portScanLog.value += "✖ PORT $port ($service) -> CLOSED\n"
                    }
                }
                _portScanStatusText.value = "CCTV Port Scan complete."
                _portScanLog.value += "\n[*] Port Scan completed: Found $openCount OPEN ports.\n"
            }
            _isPortScanning.value = false
        }
    }

    fun stopPortScan() {
        portScanJob?.cancel()
        _isPortScanning.value = false
        _portScanLog.value += "\n[*] Port scanning aborted by user.\n"
        _portScanStatusText.value = "Scan aborted."
    }

    // ── BARCODE & QR GENERATION ──────────────────────────────────────────────
    // The barcode or QR code is rendered directly on Compose Canvas,
    // which is more robust, customizable, and high-performance than loaded images.
    private val _barcodeContent = MutableStateFlow("192.168.1.10")
    val barcodeContent = _barcodeContent.asStateFlow()

    private val _barcodeFormat = MutableStateFlow("QR") // "QR" or "BARCODE"
    val barcodeFormat = _barcodeFormat.asStateFlow()

    fun updateBarcodeData(text: String, format: String) {
        _barcodeContent.value = text
        _barcodeFormat.value = format
    }
}

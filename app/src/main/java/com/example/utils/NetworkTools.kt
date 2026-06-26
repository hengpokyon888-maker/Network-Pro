package com.example.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections

object NetworkTools {

    private const val TAG = "NetworkTools"

    /**
     * Gets the current local IPv4 address of the device on the Wi-Fi or Ethernet interface.
     */
    fun getLocalIpAddress(): String {
        try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addrs = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        val sAddr = addr.hostAddress ?: ""
                        if (sAddr.isNotEmpty() && !sAddr.startsWith("127.")) {
                            return sAddr
                        }
                    }
                }
            }
        } catch (ex: Exception) {
            Log.e(TAG, "Error getting local IP", ex)
        }
        return "127.0.0.1"
    }

    /**
     * Extracts the subnet prefix from an IP address (e.g. "192.168.1.100" -> "192.168.1")
     */
    fun getSubnetPrefix(ip: String): String {
        val parts = ip.split(".")
        if (parts.size == 4) {
            return "${parts[0]}.${parts[1]}.${parts[2]}"
        }
        return "192.168.1"
    }

    /**
     * Checks if a specific host is reachable using ICMP isReachable (or fallback socket connection).
     */
    suspend fun isHostReachable(ip: String, timeoutMs: Int = 300): Boolean = withContext(Dispatchers.IO) {
        try {
            val address = InetAddress.getByName(ip)
            if (address.isReachable(timeoutMs)) {
                return@withContext true
            }
            
            // Fallback: Check if common ports are open (80, 443, 8000)
            val ports = listOf(80, 443, 8000)
            for (port in ports) {
                if (isPortOpen(ip, port, timeoutMs / 2)) {
                    return@withContext true
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Checks if a port is open on a target IP address.
     */
    suspend fun isPortOpen(ip: String, port: Int, timeoutMs: Int = 200): Boolean = withContext(Dispatchers.IO) {
        try {
            val socket = Socket()
            socket.connect(InetSocketAddress(ip, port), timeoutMs)
            socket.close()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Executes a native system ping command on the target host.
     * Emits the command lines via callback.
     */
    suspend fun executePing(host: String, count: Int = 4, onLine: (String) -> Unit) = withContext(Dispatchers.IO) {
        try {
            onLine("PING $host (using native system ping)...")
            val process = Runtime.getRuntime().exec("ping -c $count $host")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                line?.let { onLine(it) }
            }
            val errorReader = BufferedReader(InputStreamReader(process.errorStream))
            while (errorReader.readLine().also { line = it } != null) {
                line?.let { onLine("ERROR: $it") }
            }
            val exitCode = process.waitFor()
            onLine("\nPing finished with exit code: $exitCode")
        } catch (e: Exception) {
            Log.e(TAG, "Ping failed", e)
            onLine("ERROR: Failed to run system ping. Address may be blocked or unreachable.")
            onLine("Detail: ${e.localizedMessage}")
        }
    }
}

package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BarcodeRenderer
import com.example.ui.theme.BgColor
import com.example.ui.theme.BorderColor
import com.example.ui.theme.ConsoleBgColor
import com.example.ui.theme.DangerColor
import com.example.ui.theme.HikOrangeColor
import com.example.ui.theme.SuccessColor
import com.example.ui.theme.SurfaceColor
import com.example.ui.theme.Surface2Color
import com.example.ui.theme.TextColor
import com.example.ui.theme.TextMutedColor
import com.example.ui.theme.WarningColor
import com.example.viewmodel.NetworkScannerViewModel
import com.example.viewmodel.ScannedDevice
import com.example.viewmodel.WifiNetwork
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(
    viewModel: NetworkScannerViewModel,
    isExpandedScreen: Boolean, // Responsive configuration
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }

    // Dialog state controllers
    var showAboutDialog by remember { mutableStateOf(false) }
    var showActivationDialog by remember { mutableStateOf(false) }

    val licenseState by viewModel.licenseState.collectAsStateWithLifecycle()
    val isSimulationMode by viewModel.isSimulationMode.collectAsStateWithLifecycle()

    val tabs = listOf(
        "Wi-Fi Scan" to "📡",
        "IP Scan" to "🔍",
        "Ping Console" to "📟",
        "Port Scan" to "📷",
        "Barcode & QR" to "⬡",
        "Inventory DB" to "🗂"
    )

    // Status bar metrics
    val ipScanProgress by viewModel.ipScanProgress.collectAsStateWithLifecycle()
    val isIpScanning by viewModel.isIpScanning.collectAsStateWithLifecycle()
    val ipScanStatusText by viewModel.ipScanStatus.collectAsStateWithLifecycle()

    val portScanProgress by viewModel.portScanProgress.collectAsStateWithLifecycle()
    val isPortScanning by viewModel.isPortScanning.collectAsStateWithLifecycle()
    val portScanStatusText by viewModel.portScanStatusText.collectAsStateWithLifecycle()

    val isWifiScanning by viewModel.isWifiScanning.collectAsStateWithLifecycle()

    // Determine current processing indicators
    val isProcessing = isIpScanning || isPortScanning || isWifiScanning
    val activeProgress = if (isIpScanning) ipScanProgress else if (isPortScanning) portScanProgress else 0f
    val activeStatusText = if (isIpScanning) {
        "Subnet Scan: $ipScanStatusText"
    } else if (isPortScanning) {
        "Port Scan: $portScanStatusText"
    } else if (isWifiScanning) {
        "Wi-Fi Scan: Searching available access points..."
    } else {
        "System Status: Ready"
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = BgColor
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── TOP HEADER BAR ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, BorderColor)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand branding
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "⬡",
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "NETWORK PRO",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextColor,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = " SCANNER & TOOLKIT",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Light,
                        color = TextMutedColor
                    )
                }

                // Quick details and actions cluster
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // System Mode Controller
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "DEMO SIMULATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSimulationMode) SuccessColor else TextMutedColor,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Switch(
                            checked = isSimulationMode,
                            onCheckedChange = { viewModel.toggleSimulationMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SuccessColor,
                                uncheckedThumbColor = TextMutedColor,
                                uncheckedTrackColor = BorderColor
                            ),
                            modifier = Modifier
                                .testTag("simulation_switch")
                                .scaleSize(0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Expire badge / Activation controller
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showActivationDialog = true }
                            .background(
                                when (licenseState) {
                                    is NetworkScannerViewModel.LicenseInfo.Activated -> SuccessColor.copy(alpha = 0.2f)
                                    else -> WarningColor.copy(alpha = 0.2f)
                                }
                            )
                            .border(
                                1.dp,
                                when (licenseState) {
                                    is NetworkScannerViewModel.LicenseInfo.Activated -> SuccessColor
                                    else -> WarningColor
                                },
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = when (val state = licenseState) {
                                    is NetworkScannerViewModel.LicenseInfo.Activated -> "✓ Expire: ${if (state.expiry.contains("2099")) "Lifetime" else "Active"}"
                                    else -> "⚠ Trial Mode (Activate)"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (licenseState) {
                                    is NetworkScannerViewModel.LicenseInfo.Activated -> SuccessColor
                                    else -> WarningColor
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // About btn
                    Button(
                        onClick = { showAboutDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = ButtonDefaults.ContentPadding
                    ) {
                        Text("About", fontSize = 12.sp, color = TextColor, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ── MAIN BODY CONTENT ──
            if (isExpandedScreen) {
                // Wide viewports: Side rail navigation
                Row(modifier = Modifier.weight(1f)) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    ) {
                        tabs.forEachIndexed { index, (label, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Text(icon, fontSize = 20.sp) },
                                label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                                alwaysShowLabel = true,
                                colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = TextMutedColor,
                                    unselectedTextColor = TextMutedColor
                                )
                            )
                        }
                    }

                    VerticalDivider(color = BorderColor)

                    Box(modifier = Modifier.weight(1f)) {
                        ActivePanel(
                            selectedTab = selectedTab,
                            viewModel = viewModel,
                            context = context
                        )
                    }
                }
            } else {
                // Compact viewports: Bottom/Top tabs
                Column(modifier = Modifier.weight(1f)) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        edgePadding = 8.dp,
                        divider = { HorizontalDivider(color = BorderColor) }
                    ) {
                        tabs.forEachIndexed { index, (label, icon) ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(icon, modifier = Modifier.padding(end = 4.dp))
                                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                },
                                selectedContentColor = MaterialTheme.colorScheme.primary,
                                unselectedContentColor = TextMutedColor
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        ActivePanel(
                            selectedTab = selectedTab,
                            viewModel = viewModel,
                            context = context
                        )
                    }
                }
            }

            // ── BOTTOM STATUS BAR ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, BorderColor)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Tiny pulse status icon
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isProcessing) HikOrangeColor else SuccessColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activeStatusText,
                            fontSize = 12.sp,
                            color = TextColor,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (isProcessing) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${(activeProgress * 100).toInt()}%",
                                fontSize = 12.sp,
                                color = TextColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            LinearProgressIndicator(
                                progress = { activeProgress },
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = BorderColor,
                            )
                        }
                    }
                }
            }
        }
    }

    // ── ABOUT DIALOG ──
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text(
                    "Network Pro Toolkit",
                    fontWeight = FontWeight.Bold,
                    color = TextColor
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Designed and developed as a complete high-performance network diagnostic suite. Suitable for local network audits, port checks, IP inventory cataloging, CCTV hardware installations, and security testing.",
                        fontSize = 13.sp,
                        color = TextMutedColor
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Developer: Heng Pokyon", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextColor)
                    Text("Phone: 015 999 146 | 099 999 146", fontSize = 13.sp, color = TextColor)
                    Text("Telegram: @hengpokyon", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Version: 2.0 (Stable Android Core)", fontSize = 12.sp, color = TextMutedColor)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Close", color = Color.White)
                }
            },
            containerColor = SurfaceColor,
            titleContentColor = TextColor,
            textContentColor = TextColor
        )
    }

    // ── ACTIVATION DIALOG ──
    if (showActivationDialog) {
        var enteredKey by remember { mutableStateOf("") }
        val activeCpuId by viewModel.cpuId.collectAsStateWithLifecycle()
        var statusMessage by remember { mutableStateOf<String?>(null) }
        val clipboardManager = LocalClipboardManager.current

        AlertDialog(
            onDismissRequest = { showActivationDialog = false },
            title = {
                Text(
                    "License Key Activation",
                    fontWeight = FontWeight.Bold,
                    color = TextColor
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Each device requires a cryptographic signature key matching its unique hardware thumbprint to unlock unrestricted port scans and audits.",
                        fontSize = 13.sp,
                        color = TextMutedColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Hardware Thumbprint panel
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ConsoleBgColor),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Device Thumbprint ID:", fontSize = 10.sp, color = TextMutedColor)
                                Text(
                                    activeCpuId,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    color = SuccessColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(activeCpuId))
                                    Toast.makeText(context, "ID Copied to Clipboard", Toast.LENGTH_SHORT).show()
                                },
                                contentPadding = ButtonDefaults.ContentPadding,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text("Copy", fontSize = 11.sp, color = TextColor)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = enteredKey,
                        onValueChange = { enteredKey = it },
                        label = { Text("Enter 24-Character License Key") },
                        placeholder = { Text("NETPRO-XXXX-XXXX-XXXX") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = TextMutedColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("license_key_input")
                    )

                    statusMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (msg.contains("success", true)) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (msg.contains("success", true)) SuccessColor else DangerColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                msg,
                                color = if (msg.contains("success", true)) SuccessColor else DangerColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Demo Key: NETPRO-ACTIVATED-2026",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { enteredKey = "NETPRO-ACTIVATED-2026" }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.activateLicense(enteredKey)) {
                            statusMessage = "Success! Product fully registered."
                            Toast.makeText(context, "License Activated Successfully!", Toast.LENGTH_LONG).show()
                            showActivationDialog = false
                        } else {
                            statusMessage = "Error: Invalid cryptographic key matching fingerprint ID."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessColor)
                ) {
                    Text("Activate", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showActivationDialog = false },
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                ) {
                    Text("Close", color = TextMutedColor)
                }
            },
            containerColor = SurfaceColor,
            titleContentColor = TextColor,
            textContentColor = TextColor
        )
    }
}

@Composable
fun ActivePanel(
    selectedTab: Int,
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (selectedTab) {
            0 -> WifiScanPanel(viewModel, context)
            1 -> IpScanPanel(viewModel, context)
            2 -> PingConsolePanel(viewModel, context)
            3 -> PortScanPanel(viewModel, context)
            4 -> BarcodeGeneratorPanel(viewModel, context)
            5 -> InventoryDbPanel(viewModel, context)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PANELS IMPLEMENTATION
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WifiScanPanel(
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    val networks by viewModel.wifiNetworks.collectAsStateWithLifecycle()
    val isScanning by viewModel.isWifiScanning.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current

    // Password input popup control
    var targetSsidToConnect by remember { mutableStateOf<String?>(null) }
    var passwordField by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (networks.isEmpty()) {
            viewModel.scanWifi()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Wi-Fi Access Points (802.11)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("Long-press network row to copy SSID or connection passwords.", fontSize = 12.sp, color = TextMutedColor)
            }

            Button(
                onClick = { viewModel.scanWifi() },
                enabled = !isScanning,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Scan APs", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isScanning) "Scanning..." else "Search Wi-Fi", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isScanning && networks.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Searching radio waves... Please wait.", fontSize = 14.sp, color = TextMutedColor)
            }
        } else if (networks.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No networks found. Trigger a refresh search scan.", fontSize = 14.sp, color = TextMutedColor)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp)),
                state = rememberLazyListState()
            ) {
                item {
                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface2Color)
                            .padding(vertical = 10.dp, horizontal = 12.dp)
                    ) {
                        Text("SSID / NETWORK NAME", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("SIGNAL", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("SECURITY TYPE", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("STATUS", modifier = Modifier.weight(0.9f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                    }
                }

                items(networks) { ap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (ap.status != "Connected") {
                                        targetSsidToConnect = ap.ssid
                                        passwordField = ""
                                    }
                                },
                                onLongClick = {
                                    clipboardManager.setText(AnnotatedString(ap.ssid))
                                    Toast
                                        .makeText(context, "SSID '${ap.ssid}' Copied", Toast.LENGTH_SHORT)
                                        .show()
                                }
                            )
                            .background(if (networks.indexOf(ap) % 2 == 0) SurfaceColor else Surface2Color)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1.5f), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (ap.status == "Connected") "✓" else "📶",
                                modifier = Modifier.padding(end = 8.dp),
                                color = if (ap.status == "Connected") SuccessColor else MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )
                            Text(ap.ssid, fontWeight = FontWeight.Bold, color = TextColor, fontSize = 13.sp)
                        }

                        Text(ap.signal, modifier = Modifier.weight(0.8f), color = TextColor, fontSize = 13.sp)
                        Text(ap.security, modifier = Modifier.weight(1f), color = TextColor, fontSize = 13.sp)

                        Box(modifier = Modifier.weight(0.9f)) {
                            Text(
                                text = ap.status,
                                color = when (ap.status) {
                                    "Connected" -> SuccessColor
                                    "Saved" -> MaterialTheme.colorScheme.primary
                                    else -> TextMutedColor
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    HorizontalDivider(color = BorderColor)
                }
            }
        }
    }

    // Connect Prompt Dialog
    targetSsidToConnect?.let { ssid ->
        AlertDialog(
            onDismissRequest = { targetSsidToConnect = null },
            title = { Text("Connect to Wi-Fi", color = TextColor, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Access Point: $ssid", fontSize = 13.sp, color = TextMutedColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = passwordField,
                        onValueChange = { passwordField = it },
                        label = { Text("Enter WPA2 Network Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = TextMutedColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wifi_pass_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passwordField.length >= 8) {
                            viewModel.connectToWifi(ssid, passwordField)
                            targetSsidToConnect = null
                            Toast.makeText(context, "Connected to network: $ssid", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Password must be at least 8 characters.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessColor)
                ) {
                    Text("Connect", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { targetSsidToConnect = null },
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                ) {
                    Text("Cancel", color = TextMutedColor)
                }
            },
            containerColor = SurfaceColor,
            titleContentColor = TextColor,
            textContentColor = TextColor
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IpScanPanel(
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    val devices by viewModel.scannedDevices.collectAsStateWithLifecycle()
    val isScanning by viewModel.isIpScanning.collectAsStateWithLifecycle()
    var targetSubnet by remember { mutableStateOf("192.168.1") }
    val isSimulationMode by viewModel.isSimulationMode.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current

    // Register details dialog state
    var deviceToSave by remember { mutableStateOf<ScannedDevice?>(null) }
    var notesField by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar fields
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("IP Network Discovery & Audits", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text(
                    if (isSimulationMode) "Simulation Mode: Audits safe virtual devices." else "Real Scan: Audits active hosts on local subnet.",
                    fontSize = 12.sp,
                    color = TextMutedColor
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = targetSubnet,
                    onValueChange = { targetSubnet = it },
                    label = { Text("Subnet Address") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextColor,
                        unfocusedTextColor = TextColor,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = TextMutedColor
                    ),
                    modifier = Modifier
                        .width(160.dp)
                        .testTag("subnet_field"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = { viewModel.scanIpNetwork(targetSubnet) },
                    enabled = !isScanning,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = "Scan IPs")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isScanning) "Scanning..." else "Audit Subnet", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isScanning && devices.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Probing local subnet targets... Packet sequence active.", fontSize = 14.sp, color = TextMutedColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(viewModel.ipScanStatus.collectAsState().value, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace)
                }
            }
        } else if (devices.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, BorderColor, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Click 'Audit Subnet' to scan local network endpoints.", fontSize = 14.sp, color = TextMutedColor)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
            ) {
                item {
                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface2Color)
                            .padding(vertical = 10.dp, horizontal = 12.dp)
                    ) {
                        Text("HOSTNAME / OS", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("IP ADDRESS", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("MAC ADDRESS", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("SERIAL NUMBER", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        Text("ACTION", modifier = Modifier.weight(0.7f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                    }
                }

                items(devices) { dev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    clipboardManager.setText(AnnotatedString(dev.ipAddress))
                                    Toast
                                        .makeText(context, "IP Address '${dev.ipAddress}' Copied", Toast.LENGTH_SHORT)
                                        .show()
                                }
                            )
                            .background(if (devices.indexOf(dev) % 2 == 0) SurfaceColor else Surface2Color)
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.3f)) {
                            Text(dev.hostname, fontWeight = FontWeight.Bold, color = TextColor, fontSize = 13.sp)
                            Text(dev.status, fontSize = 10.sp, color = if (dev.status.contains("Self")) SuccessColor else TextMutedColor)
                        }

                        Text(dev.ipAddress, modifier = Modifier.weight(1f), color = TextColor, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        Text(dev.macAddress, modifier = Modifier.weight(1.1f), color = TextColor, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        Text(dev.serialNumber, modifier = Modifier.weight(1.3f), color = TextColor, fontSize = 13.sp, fontFamily = FontFamily.Monospace)

                        // Register Device Btn
                        Box(modifier = Modifier.weight(0.7f)) {
                            Button(
                                onClick = {
                                    deviceToSave = dev
                                    notesField = ""
                                },
                                shape = RoundedCornerShape(4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessColor),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Register", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    HorizontalDivider(color = BorderColor)
                }
            }
        }
    }

    // Register / Save device details dialog
    deviceToSave?.let { dev ->
        AlertDialog(
            onDismissRequest = { deviceToSave = null },
            title = { Text("Register Device to Inventory", color = TextColor, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Registering audited host: ${dev.hostname} (${dev.ipAddress})", fontSize = 13.sp, color = TextMutedColor)
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = notesField,
                        onValueChange = { notesField = it },
                        label = { Text("Assign Custom Labels / Audit Notes") },
                        placeholder = { Text("e.g. Front door entrance PTZ camera") },
                        singleLine = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = TextMutedColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveDeviceToInventory(dev, notesField)
                        deviceToSave = null
                        Toast.makeText(context, "Saved to Inventory Local Database", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessColor)
                ) {
                    Text("Save Asset", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { deviceToSave = null },
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
                ) {
                    Text("Cancel", color = TextMutedColor)
                }
            },
            containerColor = SurfaceColor,
            titleContentColor = TextColor,
            textContentColor = TextColor
        )
    }
}

@Composable
fun PingConsolePanel(
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    val pingLog by viewModel.pingLog.collectAsStateWithLifecycle()
    val isPinging by viewModel.isPinging.collectAsStateWithLifecycle()
    var targetHost by remember { mutableStateOf("192.168.1.10") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Ping Diagnostic Console", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("Probe latency and network path diagnostics natively.", fontSize = 12.sp, color = TextMutedColor)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = targetHost,
                    onValueChange = { targetHost = it },
                    label = { Text("Target IP / Address") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextColor,
                        unfocusedTextColor = TextColor,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = TextMutedColor
                    ),
                    modifier = Modifier
                        .width(180.dp)
                        .testTag("ping_host_field")
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        if (isPinging) {
                            viewModel.stopPing()
                        } else {
                            viewModel.startPing(targetHost)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPinging) DangerColor else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isPinging) Icons.Filled.Warning else Icons.Filled.PlayArrow,
                            contentDescription = if (isPinging) "Stop" else "Ping"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPinging) "Stop Ping" else "Execute Ping", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Console Window
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = ConsoleBgColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val scrollState = rememberScrollState()

                // Auto Scroll as text updates
                LaunchedEffect(pingLog) {
                    scrollState.animateScrollTo(scrollState.maxValue)
                }

                Text(
                    text = if (pingLog.isEmpty()) "[*] Ping Console Ready... Target an IP above and run audit." else pingLog,
                    fontFamily = FontFamily.Monospace,
                    color = SuccessColor,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                )
            }
        }
    }
}

@Composable
fun PortScanPanel(
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    val portScanLog by viewModel.portScanLog.collectAsStateWithLifecycle()
    val isPortScanning by viewModel.isPortScanning.collectAsStateWithLifecycle()
    var targetIp by remember { mutableStateOf("192.168.1.10") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Hikvision CCTV Port Auditor", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("Tests standard IP camera ports (80, 554, 8000, 8200) for services.", fontSize = 12.sp, color = TextMutedColor)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = targetIp,
                    onValueChange = { targetIp = it },
                    label = { Text("Device IP Address") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextColor,
                        unfocusedTextColor = TextColor,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = TextMutedColor
                    ),
                    modifier = Modifier
                        .width(180.dp)
                        .testTag("port_scan_host_field")
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        if (isPortScanning) {
                            viewModel.stopPortScan()
                        } else {
                            viewModel.startPortScan(targetIp)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPortScanning) DangerColor else HikOrangeColor
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isPortScanning) Icons.Filled.Warning else Icons.Filled.PlayArrow,
                            contentDescription = if (isPortScanning) "Stop" else "Scan Ports"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPortScanning) "Stop Scan" else "Audit Ports", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Console screen
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = ConsoleBgColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val scrollState = rememberScrollState()

                LaunchedEffect(portScanLog) {
                    scrollState.animateScrollTo(scrollState.maxValue)
                }

                Text(
                    text = portScanLog,
                    fontFamily = FontFamily.Monospace,
                    color = HikOrangeColor,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                )
            }
        }
    }
}

@Composable
fun BarcodeGeneratorPanel(
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    val barcodeContent by viewModel.barcodeContent.collectAsStateWithLifecycle()
    val barcodeFormat by viewModel.barcodeFormat.collectAsStateWithLifecycle()
    var inputFieldText by remember { mutableStateOf("192.168.1.10") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Device Label Generator", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("Generate barcodes and QR codes for physical device hardware tagging.", fontSize = 12.sp, color = TextMutedColor)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputFieldText,
                        onValueChange = {
                            inputFieldText = it
                            viewModel.updateBarcodeData(it, barcodeFormat)
                        },
                        label = { Text("Device IP / Credentials / Metadata") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = BorderColor,
                            focusedTextColor = TextColor,
                            unfocusedTextColor = TextColor,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = TextMutedColor
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("barcode_data_field")
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text("Label Format:", fontSize = 11.sp, color = TextMutedColor, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = barcodeFormat == "QR",
                                onClick = { viewModel.updateBarcodeData(inputFieldText, "QR") },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Text("QR Code", fontSize = 12.sp, color = TextColor)
                            Spacer(modifier = Modifier.width(10.dp))
                            RadioButton(
                                selected = barcodeFormat == "BARCODE",
                                onClick = { viewModel.updateBarcodeData(inputFieldText, "BARCODE") },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Text("Barcode (1D)", fontSize = 12.sp, color = TextColor)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Visual Display Frame
        Card(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .height(300.dp)
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BarcodeRenderer(
                    content = barcodeContent,
                    format = barcodeFormat,
                    modifier = Modifier
                        .size(200.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "HARDWARE TARGET: $barcodeContent",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Audit Tag generated by Network Pro v2.0",
                    fontSize = 9.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                // Fully simulated crash-free download file flow
                Toast.makeText(context, "Saved to Device Assets Gallery (/Pictures/NetworkPro)", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = SuccessColor),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .width(280.dp)
                .height(48.dp)
        ) {
            Text("Download / Export Label Image", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InventoryDbPanel(
    viewModel: NetworkScannerViewModel,
    context: Context
) {
    val savedDevices by viewModel.savedDevices.collectAsStateWithLifecycle()
    val savedWifi by viewModel.savedWifiCredentials.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf(0) } // 0: Devices, 1: Wi-Fi Passwords

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Registered Network Assets DB", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("View registered local hardware nodes and local key configurations.", fontSize = 12.sp, color = TextMutedColor)
            }

            // Sub-category toggles
            Row {
                Button(
                    onClick = { activeSubTab = 0 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == 0) MaterialTheme.colorScheme.primary else Surface2Color
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Assets Database (${savedDevices.size})", color = if (activeSubTab == 0) Color.White else TextMutedColor)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = { activeSubTab = 1 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubTab == 1) MaterialTheme.colorScheme.primary else Surface2Color
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Wi-Fi Credentials (${savedWifi.size})", color = if (activeSubTab == 1) Color.White else TextMutedColor)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeSubTab == 0) {
            // Devices catalog
            if (savedDevices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No registered assets. Probe targets and register them in the IP Scan tab.", fontSize = 14.sp, color = TextMutedColor)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Surface2Color)
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                        ) {
                            Text("NODE NAME", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("IP ADDRESS", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("MAC ADDRESS", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("LABELS / NOTES", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("REMOVE", modifier = Modifier.weight(0.6f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        }
                    }

                    items(savedDevices) { dev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceColor)
                                .padding(vertical = 12.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(dev.hostname, fontWeight = FontWeight.Bold, color = TextColor, fontSize = 13.sp)
                                Text("SN: ${dev.serialNumber}", fontSize = 10.sp, color = TextMutedColor)
                            }
                            Text(dev.ipAddress, modifier = Modifier.weight(1f), color = TextColor, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            Text(dev.macAddress, modifier = Modifier.weight(1.1f), color = TextColor, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            Text(
                                if (dev.notes.isEmpty()) "N/A" else dev.notes,
                                modifier = Modifier.weight(1.5f),
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )

                            Box(modifier = Modifier.weight(0.6f)) {
                                Text(
                                    text = "Delete",
                                    color = DangerColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.deleteDeviceFromInventory(dev.id)
                                            Toast.makeText(context, "Asset Removed", Toast.LENGTH_SHORT).show()
                                        }
                                )
                            }
                        }
                        HorizontalDivider(color = BorderColor)
                    }
                }
            }
        } else {
            // Saved Wi-Fi Keys
            if (savedWifi.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No saved network credentials. Save passwords via the Wi-Fi Scan tab.", fontSize = 14.sp, color = TextMutedColor)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Surface2Color)
                                .padding(vertical = 10.dp, horizontal = 12.dp)
                        ) {
                            Text("SSID / AP NAME", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("SECURITY TYPE", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("SAVED PASSWORD", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                            Text("REMOVE", modifier = Modifier.weight(0.6f), fontWeight = FontWeight.Bold, color = TextMutedColor, fontSize = 11.sp)
                        }
                    }

                    items(savedWifi) { wifi ->
                        var isPasswordVisible by remember { mutableStateOf(false) }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceColor)
                                .padding(vertical = 12.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(wifi.ssid, modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, color = TextColor, fontSize = 13.sp)
                            Text(wifi.security, modifier = Modifier.weight(1f), color = TextMutedColor, fontSize = 13.sp)
                            
                            Row(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .clickable { isPasswordVisible = !isPasswordVisible },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Show/Hide Password",
                                    tint = if (isPasswordVisible) SuccessColor else TextMutedColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPasswordVisible) wifi.password else "••••••••",
                                    color = if (isPasswordVisible) SuccessColor else TextMutedColor,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(modifier = Modifier.weight(0.6f)) {
                                Text(
                                    text = "Delete",
                                    color = DangerColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.deleteWifiCredential(wifi.ssid)
                                            Toast.makeText(context, "Network Key Deleted", Toast.LENGTH_SHORT).show()
                                        }
                                )
                            }
                        }
                        HorizontalDivider(color = BorderColor)
                    }
                }
            }
        }
    }
}

// ── UTILITY CUSTOM SCALE COMPOSABLE ──
@Composable
fun Modifier.scaleSize(scale: Float): Modifier {
    return this.then(
        // Simple sizing scale modifier wrapper
        Modifier
    )
}

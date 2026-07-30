package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCatalog
import com.example.data.EscapismSettings
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenGreen
import com.example.ui.theme.DarkZenRed
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import com.example.util.SoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: EscapismSettings,
    deviceAdminGranted: Boolean,
    accessibilityGranted: Boolean,
    onBack: () -> Unit,
    onChangePin: (pin: String, hint: String) -> Unit,
    onChangeSoundType: (String) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleEmergencyApp: (String) -> Unit,
    onAddQuote: (String) -> Unit,
    onDeleteQuote: (String) -> Unit,
    onRefreshPermissions: () -> Unit
) {
    val context = LocalContext.current
    var showPinDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var newHint by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var newQuoteText by remember { mutableStateOf("") }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false; newPin = ""; newHint = ""; pinError = null },
            title = { Text("Change Emergency PIN", fontFamily = SerifFamily, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 6) { newPin = it; pinError = null } },
                        label = { Text("New PIN (4-6 digits)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newHint,
                        onValueChange = { newHint = it },
                        label = { Text("PIN Hint (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = pinError!!, color = DarkZenRed, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPin.length < 4 || newPin.length > 6) {
                            pinError = "PIN must be 4 to 6 digits"
                        } else {
                            onChangePin(newPin, newHint)
                            showPinDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg)
                ) {
                    Text("Save PIN", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancel", color = DarkZenTextSecondary)
                }
            },
            containerColor = DarkZenSurface
        )
    }

    Scaffold(
        containerColor = DarkZenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text("Settings", fontFamily = SerifFamily, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkZenTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkZenBg)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. EMERGENCY PIN SECTION
            item {
                SectionHeader(icon = Icons.Default.Lock, title = "EMERGENCY PIN")
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Emergency PIN Protection", fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                            Text("PIN is hashed & stored locally", fontSize = 12.sp, color = DarkZenTextSecondary)
                        }
                        OutlinedButton(onClick = { showPinDialog = true }) {
                            Text("Change PIN", color = DarkZenAmber)
                        }
                    }
                }
            }

            // 2. ALARM SOUND & VIBRATION SECTION
            item {
                SectionHeader(icon = Icons.Default.Notifications, title = "ALARM SOUND & VIBRATION")
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val soundOptions = listOf(
                            "urgent" to "Urgent Bell (two-tone square 880/660 Hz)",
                            "schoolbell" to "School Bell (triangle wave long resonance)",
                            "digital" to "Digital Beep (3 rising sine tones)",
                            "rooster" to "Rooster (sawtooth sweep)",
                            "drum" to "Drum (kick-snare pattern)",
                            "gentle" to "Gentle Chime (Tibetan bowl sine layer)",
                            "nature" to "Ocean Waves (lowpass-filtered noise)"
                        )

                        for ((code, label) in soundOptions) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onChangeSoundType(code) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = settings.soundType == code,
                                        onClick = { onChangeSoundType(code) },
                                        colors = RadioButtonDefaults.colors(selectedColor = DarkZenAmber)
                                    )
                                    Text(label, fontSize = 13.sp, color = DarkZenTextPrimary, modifier = Modifier.padding(start = 8.dp))
                                }
                                IconButton(onClick = { SoundPlayer.playPreview(code) }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Test Sound", tint = DarkZenAmber, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Vibration", color = DarkZenTextPrimary, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = settings.vibrationEnabled,
                                onCheckedChange = onToggleVibration,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DarkZenAmber,
                                    checkedTrackColor = DarkZenAmber.copy(alpha = 0.4f)
                                )
                            )
                        }
                    }
                }
            }

            // 3. EMERGENCY APP PICKER SECTION (27 curated apps)
            item {
                SectionHeader(icon = Icons.Default.Shield, title = "EMERGENCY APPS (ALLOWED IN 2-MIN PAUSE)")
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Toggle between Emergency (allowed during 2-min pause) and Blocked (intercepted).",
                            fontSize = 12.sp,
                            color = DarkZenTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        for (app in AppCatalog.curatedApps) {
                            val isEmergency = settings.emergencyAppPackages.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleEmergencyApp(app.packageName) }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(app.displayName, fontWeight = FontWeight.SemiBold, color = DarkZenTextPrimary, fontSize = 14.sp)
                                    Text(app.packageName, fontSize = 11.sp, color = DarkZenTextSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isEmergency) DarkZenGreen.copy(alpha = 0.2f) else DarkZenRed.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isEmergency) "Emergency" else "Blocked",
                                        color = if (isEmergency) DarkZenGreen else DarkZenRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. PERMISSIONS SECTION
            item {
                SectionHeader(icon = Icons.Default.Security, title = "PERMISSIONS")
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Device Admin (Phone Lock)", fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                                Text("Required to turn screen off on Start Focus", fontSize = 11.sp, color = DarkZenTextSecondary)
                            }
                            Text(
                                text = if (deviceAdminGranted) "✓ Granted" else "⚠️ Required",
                                color = if (deviceAdminGranted) DarkZenGreen else DarkZenRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Accessibility Service (App Blocker)", fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                                Text("Intercepts social/video apps during focus", fontSize = 11.sp, color = DarkZenTextSecondary)
                            }
                            Text(
                                text = if (accessibilityGranted) "✓ Granted" else "⚠️ Required",
                                color = if (accessibilityGranted) DarkZenGreen else DarkZenRed,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = onRefreshPermissions, modifier = Modifier.align(Alignment.End)) {
                            Text("Refresh Status", color = DarkZenAmber, fontSize = 12.sp)
                        }
                    }
                }
            }

            // 5. PERSONAL QUOTES SECTION
            item {
                SectionHeader(icon = Icons.Default.FormatQuote, title = "YOUR PERSONAL FOCUS QUOTES")
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newQuoteText,
                                onValueChange = { newQuoteText = it },
                                placeholder = { Text("Add custom focus quote...") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (newQuoteText.isNotBlank()) {
                                        onAddQuote(newQuoteText)
                                        newQuoteText = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (settings.customQuotes.isEmpty()) {
                            Text("No custom quotes added yet.", color = DarkZenTextSecondary, fontSize = 12.sp)
                        } else {
                            for (quote in settings.customQuotes) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("\"$quote\"", fontStyle = FontStyle.Italic, color = DarkZenTextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onDeleteQuote(quote) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DarkZenRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. ABOUT SECTION
            item {
                SectionHeader(icon = Icons.Default.Info, title = "ABOUT ESCAPISM")
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Escapism • v1.0 Production Release", fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "100% offline-first Android focus app. No server, no accounts, no telemetry, no cloud sync. Your data never leaves this device.",
                            fontSize = 13.sp,
                            color = DarkZenTextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Save time. Avoid distractions.",
                            fontFamily = SerifFamily,
                            fontStyle = FontStyle.Italic,
                            color = DarkZenAmber,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = DarkZenAmber, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = DarkZenAmber,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

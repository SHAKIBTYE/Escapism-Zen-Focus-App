package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCatalog
import com.example.service.FocusSession
import com.example.service.FocusState
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenRed
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import com.example.util.Quotes
import com.example.util.TimeUtil
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(
    session: FocusSession?,
    customQuotes: Set<String>,
    onPauseEmergencyApp: (String) -> Unit,
    onEmergencyUnlock: (pin: String, reason: String) -> Unit,
    verifyPin: (String) -> Boolean,
    pinHint: String
) {
    // Strictly intercept system back button during active focus session!
    BackHandler(enabled = true) {
        // Do nothing! The user must use emergency unlock or wait out the timer.
    }

    var showEmergencyAppDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var unlockReasonInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var wrongAttempts by remember { mutableStateOf(0) }

    // Blinking sequential motivating focus quote every 5 mins (12 quotes in 60 mins)
    var quoteIndex by remember { mutableStateOf(0) }
    var currentQuote by remember { mutableStateOf(Quotes.getSequentialFocusQuote(quoteIndex)) }
    var emergencyTimeRemainingSec by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            val pausedUntil = FocusState.pausedUntilMillis
            val now = System.currentTimeMillis()
            if (now < pausedUntil) {
                emergencyTimeRemainingSec = (pausedUntil - now) / 1000L
            } else {
                emergencyTimeRemainingSec = 0L
            }
            delay(1000L)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(300000L) // 5 minutes (300,000 ms = 12 quotes per 60 min session)
            quoteIndex = (quoteIndex + 1) % 12
            currentQuote = Quotes.getSequentialFocusQuote(quoteIndex)
        }
    }

    val totalSec = ((session?.totalDurationMin ?: 30) * 60).coerceAtLeast(1).toFloat()
    val remainingSec = (session?.remainingSeconds ?: 1800L).coerceAtLeast(0L)
    val progress = remainingSec / totalSec

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(1000),
        label = "timerProgress"
    )

    if (showEmergencyAppDialog) {
        AlertDialog(
            onDismissRequest = { showEmergencyAppDialog = false },
            title = {
                Text("Emergency Apps (In-App Access)", fontFamily = SerifFamily, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
            },
            text = {
                val emergencyPkgs = session?.emergencyApps ?: emptySet()
                val emergencyAppsList = AppCatalog.curatedApps.filter { emergencyPkgs.contains(it.packageName) }
                val used = session?.emergencyAppsUsedCount ?: 0
                val allowed = session?.emergencyAppsAllowedCount ?: 3
                Column {
                    Text("Select an emergency app to open it directly from within Escapism without a 2-minute timer limit. Opening emergency apps directly from your launcher will remain blocked.", fontSize = 13.sp, color = DarkZenTextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Emergency windows used this session: $used / $allowed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (used >= allowed) DarkZenAmber else DarkZenTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (emergencyAppsList.isEmpty()) {
                        Text("No emergency apps configured in Settings.", color = DarkZenTextSecondary)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(emergencyAppsList) { app ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showEmergencyAppDialog = false
                                            onPauseEmergencyApp(app.packageName)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Shield, contentDescription = null, tint = DarkZenAmber, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(app.displayName, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmergencyAppDialog = false }) {
                    Text("Close", color = DarkZenAmber)
                }
            },
            containerColor = DarkZenSurface
        )
    }

    if (showPinDialog) {
        val unlockQuote = remember { Quotes.getRandomQuote("unlock") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false; pinInput = ""; pinError = null },
            title = {
                Text("Emergency Unlock (Ends Task)", fontFamily = SerifFamily, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
            },
            text = {
                Column {
                    Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurfaceHigh)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "\"${unlockQuote.text}\"",
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp,
                                color = DarkZenTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("— ${unlockQuote.author}", fontSize = 11.sp, color = DarkZenAmber)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Entering your PIN quits the task and excludes this session from your streak.",
                        fontSize = 12.sp,
                        color = DarkZenTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it; pinError = null },
                        label = { Text("Enter Emergency PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkZenTextPrimary,
                            unfocusedTextColor = DarkZenTextPrimary,
                            focusedBorderColor = DarkZenAmber,
                            unfocusedBorderColor = DarkZenSurfaceHigh
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = unlockReasonInput,
                        onValueChange = { unlockReasonInput = it },
                        label = { Text("Why are you quitting early?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkZenTextPrimary,
                            unfocusedTextColor = DarkZenTextPrimary,
                            focusedBorderColor = DarkZenAmber,
                            unfocusedBorderColor = DarkZenSurfaceHigh
                        )
                    )
                    if (pinError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = pinError!!, color = DarkZenRed, fontSize = 13.sp)
                    }
                    if (wrongAttempts >= 5 && pinHint.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Hint: $pinHint", color = DarkZenAmber, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (verifyPin(pinInput)) {
                            val reason = if (unlockReasonInput.isNotBlank()) unlockReasonInput else "Emergency PIN Override"
                            onEmergencyUnlock(pinInput, reason)
                            showPinDialog = false
                        } else {
                            wrongAttempts++
                            pinError = "Incorrect PIN. Try again."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenRed, contentColor = DarkZenTextPrimary)
                ) {
                    Text("Unlock & Quit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false; pinInput = ""; pinError = null }) {
                    Text("Stay in Focus", color = DarkZenAmber)
                }
            },
            containerColor = DarkZenSurface
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkZenBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Indicator
            val isEmergencyActive = emergencyTimeRemainingSec > 0L
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isEmergencyActive) DarkZenRed.copy(alpha = 0.2f) else DarkZenSurface)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isEmergencyActive) DarkZenRed else DarkZenAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEmergencyActive) {
                        "⚠️ Emergency Window Active • ${TimeUtil.formatSecondsToMmSs(emergencyTimeRemainingSec)} left"
                    } else {
                        "Phone locked • Emergency apps ready"
                    },
                    fontSize = 12.sp,
                    color = if (isEmergencyActive) DarkZenRed else DarkZenAmber,
                    fontWeight = FontWeight.Bold
                )
            }

            // Center Circular Countdown Timer (240dp)
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(240.dp),
                    color = DarkZenSurfaceHigh,
                    strokeWidth = 6.dp
                )
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(240.dp),
                    color = DarkZenAmber,
                    strokeWidth = 6.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = TimeUtil.formatSecondsToMmSs(remainingSec),
                        fontFamily = SerifFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = DarkZenTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = session?.taskTitle ?: "Focus Session",
                        fontFamily = SerifFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = DarkZenAmber,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Text(
                        text = "${session?.totalDurationMin ?: 30} min session",
                        fontSize = 13.sp,
                        color = DarkZenTextSecondary
                    )
                }
            }

            // Rotating Quote Card
            Crossfade(targetState = currentQuote, label = "quoteCrossfade", animationSpec = tween(800)) { quote ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "\"${quote.text}\"",
                            fontFamily = SerifFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp,
                            color = DarkZenTextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "— ${quote.author}",
                            fontSize = 11.sp,
                            color = DarkZenAmber,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Bottom Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedButton(
                    onClick = { showEmergencyAppDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkZenAmber),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkZenAmber),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open emergency app (no timer)", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showPinDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkZenRed),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkZenRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Emergency unlock (ends task)", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Use emergency unlock only for real emergencies. Skipping breaks your streak.",
                    fontSize = 11.sp,
                    color = DarkZenTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

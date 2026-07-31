package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCatalog
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenAmberDark
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenGreen
import com.example.ui.theme.DarkZenRed
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily

@Composable
fun OnboardingScreen(
    deviceAdminGranted: Boolean,
    accessibilityGranted: Boolean,
    dndGranted: Boolean,
    onRefreshPermissions: () -> Unit,
    onCompleteOnboarding: (username: String, pin: String, hint: String, emergencyPackages: Set<String>, blockedPackages: Set<String>) -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(1) } // 1 to 5

    var username by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinHint by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var emergencyPackages by remember { mutableStateOf(AppCatalog.getDefaultEmergencyPackages()) }
    var blockedPackages by remember { mutableStateOf(AppCatalog.getDefaultBlockedPackages()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkZenBg)
            .padding(24.dp)
    ) {
        // Progress Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            for (step in 1..5) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (step == currentStep) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (step == currentStep) DarkZenAmber else DarkZenSurfaceHigh)
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                1 -> StepWelcome()
                2 -> StepPermissions(
                    deviceAdminGranted = deviceAdminGranted,
                    accessibilityGranted = accessibilityGranted,
                    dndGranted = dndGranted,
                    onEnableDeviceAdmin = {
                        val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    },
                    onEnableAccessibility = {
                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    },
                    onEnableDnd = {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                            val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        }
                    },
                    onRefresh = onRefreshPermissions
                )
                3 -> StepUsername(
                    username = username,
                    onUsernameChange = { username = it }
                )
                4 -> StepPin(
                    pin = pin,
                    confirmPin = confirmPin,
                    pinHint = pinHint,
                    pinError = pinError,
                    onPinChange = { pin = it; pinError = null },
                    onConfirmPinChange = { confirmPin = it; pinError = null },
                    onHintChange = { pinHint = it }
                )
                5 -> StepEmergencyApps(
                    emergencyPackages = emergencyPackages,
                    blockedPackages = blockedPackages,
                    onToggleApp = { pkg ->
                        if (emergencyPackages.contains(pkg)) {
                            emergencyPackages = emergencyPackages - pkg
                            blockedPackages = blockedPackages + pkg
                        } else {
                            blockedPackages = blockedPackages - pkg
                            emergencyPackages = emergencyPackages + pkg
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                when (currentStep) {
                    1, 2 -> currentStep++
                    3 -> if (username.isNotBlank()) currentStep++
                    4 -> {
                        if (pin.length < 4 || pin.length > 6) {
                            pinError = "PIN must be 4 to 6 digits"
                        } else if (pin != confirmPin) {
                            pinError = "PINs do not match"
                        } else {
                            currentStep++
                        }
                    }
                    5 -> {
                        onCompleteOnboarding(
                            username,
                            pin,
                            pinHint,
                            emergencyPackages,
                            blockedPackages
                        )
                    }
                }
            },
            enabled = when (currentStep) {
                3 -> username.isNotBlank()
                else -> true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkZenAmber,
                contentColor = DarkZenBg,
                disabledContainerColor = DarkZenSurfaceHigh,
                disabledContentColor = DarkZenTextSecondary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (currentStep == 5) "Finish Setup & Start Focusing" else "Continue",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun StepWelcome() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to Escapism",
            fontFamily = SerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DarkZenTextPrimary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tonight you decide who you want to be tomorrow; tomorrow Escapism makes sure you actually show up.",
            color = DarkZenTextSecondary,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "THE CORE RITUAL",
                    color = DarkZenAmber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("1. Plan Tonight: Schedule your most important task or reading goal.", color = DarkZenTextPrimary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("2. Ring Tomorrow: An exact alarm wakes you and demands attention.", color = DarkZenTextPrimary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("3. Lock & Focus: Your phone locks itself. Distracting apps are blocked.", color = DarkZenTextPrimary, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun StepPermissions(
    deviceAdminGranted: Boolean,
    accessibilityGranted: Boolean,
    dndGranted: Boolean,
    onEnableDeviceAdmin: () -> Unit,
    onEnableAccessibility: () -> Unit,
    onEnableDnd: () -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Required Permissions",
            fontFamily = SerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DarkZenTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "To lock your phone and block distracting apps, Escapism requires three system permissions.",
            color = DarkZenTextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Device Admin Card
        PermissionCard(
            title = "1. Device Admin (Phone Lock)",
            description = "Allows Escapism to lock your screen when you tap 'Start Focus'. Requesting force-lock only.",
            granted = deviceAdminGranted,
            onEnable = onEnableDeviceAdmin
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Accessibility Service Card
        PermissionCard(
            title = "2. Accessibility Service (App Blocker)",
            description = "Intercepts distracting app launches (Instagram, YouTube) and returns you to focus. Never reads text or screen content.",
            granted = accessibilityGranted,
            onEnable = onEnableAccessibility
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Do Not Disturb Card
        PermissionCard(
            title = "3. Do Not Disturb (Focus Mode)",
            description = "Allows Escapism to silence calls and notifications while you are focused.",
            granted = dndGranted,
            onEnable = onEnableDnd
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRefresh,
            colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh, contentColor = DarkZenTextPrimary),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refresh Permission Status")
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
    onEnable: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary, fontSize = 16.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (granted) DarkZenGreen.copy(alpha = 0.2f) else DarkZenRed.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (granted) "Granted" else "Required",
                        color = if (granted) DarkZenGreen else DarkZenRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, color = DarkZenTextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(12.dp))
            if (!granted) {
                Button(
                    onClick = onEnable,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Enable in Android Settings", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StepUsername(
    username: String,
    onUsernameChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "What should we call you?",
            fontFamily = SerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = DarkZenTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Used for time-of-day greetings and personal focus stats.",
            color = DarkZenTextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text("Your First Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkZenTextPrimary,
                unfocusedTextColor = DarkZenTextPrimary,
                focusedBorderColor = DarkZenAmber,
                unfocusedBorderColor = DarkZenSurfaceHigh
            )
        )
    }
}

@Composable
private fun StepPin(
    pin: String,
    confirmPin: String,
    pinHint: String,
    pinError: String?,
    onPinChange: (String) -> Unit,
    onConfirmPinChange: (String) -> Unit,
    onHintChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Set Emergency PIN",
            fontFamily = SerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DarkZenTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "A 4-6 digit PIN required if you ever need to unlock your phone early. Typing it forces deliberate reflection.",
            color = DarkZenTextSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = pin,
            onValueChange = { if (it.length <= 6) onPinChange(it) },
            label = { Text("PIN (4-6 digits)") },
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
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPin,
            onValueChange = { if (it.length <= 6) onConfirmPinChange(it) },
            label = { Text("Confirm PIN") },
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
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = pinHint,
            onValueChange = onHintChange,
            label = { Text("PIN Hint (Optional, shown after 5 wrong tries)") },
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
            Text(text = pinError, color = DarkZenRed, fontSize = 13.sp)
        }
    }
}

@Composable
private fun StepEmergencyApps(
    emergencyPackages: Set<String>,
    blockedPackages: Set<String>,
    onToggleApp: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Emergency App Picker",
            fontFamily = SerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = DarkZenTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Toggle apps between 'Emergency' (allowed during 2-min pause) and 'Blocked' (intercepted during focus).",
            color = DarkZenTextSecondary,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AppCatalog.curatedApps) { app ->
                val isEmergency = emergencyPackages.contains(app.packageName)
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleApp(app.packageName) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = app.displayName, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                            Text(text = app.packageName, fontSize = 11.sp, color = DarkZenTextSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isEmergency) DarkZenGreen.copy(alpha = 0.2f) else DarkZenRed.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isEmergency) "Emergency" else "Blocked",
                                color = if (isEmergency) DarkZenGreen else DarkZenRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

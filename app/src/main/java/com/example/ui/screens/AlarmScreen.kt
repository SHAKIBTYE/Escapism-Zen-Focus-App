package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenRed
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import com.example.util.Quotes

@Composable
fun AlarmScreen(
    taskTitle: String,
    durationMin: Int,
    onStartFocus: () -> Unit,
    onSkipTask: (reason: String) -> Unit
) {
    val quote = remember { Quotes.getRandomQuote("alarm") }
    var showSkipDialog by remember { mutableStateOf(false) }
    var skipReasonText by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "alarmRing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRing"
    )

    if (showSkipDialog) {
        AlertDialog(
            onDismissRequest = { showSkipDialog = false },
            title = {
                Text(
                    text = "Skip this task?",
                    fontFamily = SerifFamily,
                    fontWeight = FontWeight.Bold,
                    color = DarkZenTextPrimary
                )
            },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = DarkZenAmber)
                        Text(
                            text = "You decided last night this mattered. Skipping teaches your brain that your own plans are optional.",
                            color = DarkZenTextSecondary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = skipReasonText,
                        onValueChange = { skipReasonText = it },
                        label = { Text("Reason for skipping") },
                        placeholder = { Text("Type non-empty reason to confirm") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkZenTextPrimary,
                            unfocusedTextColor = DarkZenTextPrimary,
                            focusedBorderColor = DarkZenAmber,
                            unfocusedBorderColor = DarkZenSurfaceHigh
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (skipReasonText.isNotBlank()) {
                            onSkipTask(skipReasonText)
                            showSkipDialog = false
                        }
                    },
                    enabled = skipReasonText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenRed, contentColor = DarkZenTextPrimary)
                ) {
                    Text("Confirm Skip")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSkipDialog = false }) {
                    Text("Keep Task", color = DarkZenAmber)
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
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Pulsing Radial Ring & Shaking Logo
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .border(3.dp, DarkZenAmber.copy(alpha = 0.5f), CircleShape)
                    .background(DarkZenAmber.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_escapism_logo),
                    contentDescription = "Escapism Logo",
                    modifier = Modifier.size(90.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "ALARM RINGING",
                color = DarkZenAmber,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = taskTitle,
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = DarkZenTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Planned duration: $durationMin minutes",
                fontSize = 14.sp,
                color = DarkZenTextSecondary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Alarm Quote Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "\"${quote.text}\"",
                        fontFamily = SerifFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.sp,
                        color = DarkZenTextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "— ${quote.author}",
                        fontSize = 12.sp,
                        color = DarkZenAmber,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Main Action Buttons
            Button(
                onClick = onStartFocus,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start focus — lock my phone", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { showSkipDialog = true }) {
                Text("Skip this task", fontSize = 14.sp, color = DarkZenTextSecondary)
            }
        }
    }
}

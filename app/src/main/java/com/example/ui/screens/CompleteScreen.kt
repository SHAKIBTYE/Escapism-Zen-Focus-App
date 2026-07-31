package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenGreen
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import com.example.util.Quotes
import com.example.util.TimeUtil

@Composable
fun CompleteScreen(
    taskTitle: String,
    durationMin: Int,
    totalFocusMin: Int,
    streak: Int,
    onBackToHome: () -> Unit,
    onAddExtraTime: ((Int) -> Unit)? = null
) {
    val quote = remember { Quotes.getRandomQuote("completion") }
    var visible by remember { mutableStateOf(false) }
    var showExtraTimeOptions by remember { mutableStateOf(false) }
    var taskMarkedDone by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "checkScale"
    )

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkZenBg, DarkZenBg, DarkZenAmber.copy(alpha = 0.12f))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // 110dp Green Circle with Check Icon
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(DarkZenGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = DarkZenBg,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Done.",
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = DarkZenTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "You said NO to distractions for ${durationMin}m. That's a feat.",
                color = DarkZenTextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Stat Cards in Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = DarkZenAmber)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${streak}d",
                            fontFamily = SerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = DarkZenTextPrimary
                        )
                        Text("Current Streak", fontSize = 12.sp, color = DarkZenTextSecondary)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = DarkZenAmber)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = TimeUtil.formatMinutesToDuration(totalFocusMin),
                            fontFamily = SerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = DarkZenTextPrimary
                        )
                        Text("Total Focus Time", fontSize = 12.sp, color = DarkZenTextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Task Verification & Add Extra Time Section
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkZenSurfaceHigh),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Is '${taskTitle}' fully completed?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DarkZenTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (!taskMarkedDone) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { taskMarkedDone = true; showExtraTimeOptions = false },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DarkZenGreen,
                                    contentColor = DarkZenBg
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("✅ Completed", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            OutlinedButton(
                                onClick = { showExtraTimeOptions = !showExtraTimeOptions },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("➕ Need Extra Time", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkZenAmber)
                            }
                        }

                        if (showExtraTimeOptions) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Select extra time to add & resume Zen Focus:",
                                fontSize = 12.sp,
                                color = DarkZenTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf(15, 30, 60).forEach { addMins ->
                                    Button(
                                        onClick = { onAddExtraTime?.invoke(addMins) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DarkZenAmber,
                                            contentColor = DarkZenBg
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+${addMins}m", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "🎉 Awesome! Task marked completed.",
                            color = DarkZenGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Completion Quote
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "\"${quote.text}\"",
                        fontFamily = SerifFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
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

            Spacer(modifier = Modifier.height(40.dp))

            // Back to Focus / Home Button
            Button(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back to Focus Home", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

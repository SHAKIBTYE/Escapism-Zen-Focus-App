package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenBlue
import com.example.ui.theme.DarkZenRed
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onBack: () -> Unit,
    onSaveTask: (title: String, time: String, durationMin: Int, priority: String, isToday: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var isToday by remember { mutableStateOf(false) } // Default tomorrow for night-before planning ritual
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var durationMin by remember { mutableIntStateOf(30) }
    var priority by remember { mutableStateOf("medium") } // high, medium, low

    val readingPresetGoals = listOf(
        "Read 20 pages of Atomic Habits",
        "Read 30 mins (Offline Reading Goal)",
        "Deep Study Session — No Phone",
        "Complete 1 Chapter of Textbook",
        "Offline Sketching & Creative Work",
        "Write Journal / Essay for 45 mins"
    )

    Scaffold(
        containerColor = DarkZenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Schedule Focus Task",
                        fontFamily = SerifFamily,
                        fontWeight = FontWeight.Bold,
                        color = DarkZenTextPrimary
                    )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Main Form Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Title section
                    Text(text = "TASK TITLE / READING GOAL", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 140) title = it },
                        placeholder = { Text("e.g. Read 20 pages of Atomic Habits") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task_title_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkZenTextPrimary,
                            unfocusedTextColor = DarkZenTextPrimary,
                            focusedBorderColor = DarkZenAmber,
                            unfocusedBorderColor = DarkZenSurfaceHigh
                        ),
                        maxLines = 3
                    )
                    Text(
                        text = "${title.length}/140",
                        fontSize = 11.sp,
                        color = DarkZenTextSecondary,
                        modifier = Modifier.align(Alignment.End)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "QUICK OFFLINE / READING PRESETS", color = DarkZenTextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(readingPresetGoals) { preset ->
                            FilterChip(
                                selected = title == preset,
                                onClick = { title = preset },
                                label = { Text(preset, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DarkZenAmber,
                                    selectedLabelColor = DarkZenBg,
                                    containerColor = DarkZenSurfaceHigh,
                                    labelColor = DarkZenTextPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // When Section
                    Text(text = "WHEN", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = isToday,
                            onClick = { isToday = true },
                            label = { Text("Today") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkZenAmber,
                                selectedLabelColor = DarkZenBg,
                                containerColor = DarkZenSurfaceHigh,
                                labelColor = DarkZenTextPrimary
                            )
                        )
                        FilterChip(
                            selected = !isToday,
                            onClick = { isToday = false },
                            label = { Text("Tomorrow (Night-Before Plan)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkZenAmber,
                                selectedLabelColor = DarkZenBg,
                                containerColor = DarkZenSurfaceHigh,
                                labelColor = DarkZenTextPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Time Section
                    Text(text = "ALARM TIME (24-HOUR)", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hour chip selector
                        Column {
                            Text("Hour", fontSize = 11.sp, color = DarkZenTextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { hour = (hour - 1 + 24) % 24 },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh)
                                ) { Text("-") }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DarkZenBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format("%02d", hour),
                                        fontFamily = SerifFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = DarkZenTextPrimary
                                    )
                                }
                                Button(
                                    onClick = { hour = (hour + 1) % 24 },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh)
                                ) { Text("+") }
                            }
                        }

                        Text(":", fontSize = 24.sp, color = DarkZenTextPrimary)

                        // Minute chip selector
                        Column {
                            Text("Minute", fontSize = 11.sp, color = DarkZenTextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { minute = (minute - 15 + 60) % 60 },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh)
                                ) { Text("-15") }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DarkZenBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format("%02d", minute),
                                        fontFamily = SerifFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = DarkZenTextPrimary
                                    )
                                }
                                Button(
                                    onClick = { minute = (minute + 15) % 60 },
                                    colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh)
                                ) { Text("+15") }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Duration Section (6 chips in 3x2 grid: 15, 30, 45, 60, 90, 120)
                    Text(text = "DURATION (MINUTES)", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    val durations = listOf(15, 30, 45, 60, 90, 120)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            for (d in durations.take(3)) {
                                FilterChip(
                                    selected = durationMin == d,
                                    onClick = { durationMin = d },
                                    label = { Text("$d min", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DarkZenAmber,
                                        selectedLabelColor = DarkZenBg,
                                        containerColor = DarkZenSurfaceHigh,
                                        labelColor = DarkZenTextPrimary
                                    )
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            for (d in durations.drop(3)) {
                                FilterChip(
                                    selected = durationMin == d,
                                    onClick = { durationMin = d },
                                    label = { Text("$d min", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DarkZenAmber,
                                        selectedLabelColor = DarkZenBg,
                                        containerColor = DarkZenSurfaceHigh,
                                        labelColor = DarkZenTextPrimary
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Priority Section
                    Text(text = "PRIORITY", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        val priorities = listOf(
                            "high" to DarkZenRed,
                            "medium" to DarkZenAmber,
                            "low" to DarkZenBlue
                        )
                        for ((p, color) in priorities) {
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.uppercase(), modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color,
                                    selectedLabelColor = DarkZenBg,
                                    containerColor = DarkZenSurfaceHigh,
                                    labelColor = color
                                )
                            )
                        }
                    }
                }
            }

            // Tip Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkZenAmber.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = DarkZenAmber,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Be specific. 'Read 20 pages of Atomic Habits' beats 'Read'. The clearer the task, the easier it is to start when the alarm rings.",
                        color = DarkZenTextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // Save Button
            Button(
                onClick = {
                    val formattedTime = String.format("%02d:%02d", hour, minute)
                    val finalTitle = if (title.isBlank()) "Offline Focus / Reading Goal" else title
                    onSaveTask(finalTitle, formattedTime, durationMin, priority, isToday)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_task_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkZenAmber,
                    contentColor = DarkZenBg
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Schedule Focus Alarm", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

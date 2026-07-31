package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogApp
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenBlue
import com.example.ui.theme.DarkZenGreen
import com.example.ui.theme.DarkZenRed
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import com.example.util.TimeUtil
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onBack: () -> Unit,
    installedApps: List<CatalogApp> = emptyList(),
    initialDate: String? = null,
    onSaveTask: (title: String, time: String, durationMin: Int, priority: String, date: String, isOnline: Boolean, onlineAllowedApps: Set<String>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(initialDate ?: TimeUtil.getTomorrowString()) }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var durationMin by remember { mutableIntStateOf(30) }
    var priority by remember { mutableStateOf("medium") } // high, medium, low

    // Online vs Offline Mode
    var isOnline by remember { mutableStateOf(false) }
    var selectedOnlineApps by remember { mutableStateOf(setOf<String>()) }
    var appSearchQuery by remember { mutableStateOf("") }

    // Calendar state for month picker
    var calendarYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var calendarMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) } // 0-11
    val todayStr = remember { TimeUtil.getTodayString() }

    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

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
                    Text(text = "TASK TITLE / FOCUS GOAL", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    Text(text = "QUICK PRESETS", color = DarkZenTextSecondary, fontSize = 11.sp)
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

                    // Task Mode Section: Offline vs Online
                    Text(text = "TASK MODE & LOCKING BEHAVIOR", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = !isOnline,
                            onClick = { isOnline = false },
                            label = { Text("Offline (Phone Locked)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkZenAmber,
                                selectedLabelColor = DarkZenBg,
                                containerColor = DarkZenSurfaceHigh,
                                labelColor = DarkZenTextPrimary
                            )
                        )
                        FilterChip(
                            selected = isOnline,
                            onClick = { isOnline = true },
                            label = { Text("Online (Allowed Apps Only)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkZenGreen,
                                selectedLabelColor = DarkZenBg,
                                containerColor = DarkZenSurfaceHigh,
                                labelColor = DarkZenTextPrimary
                            )
                        )
                    }
                    Text(
                        text = if (isOnline) {
                            "Screen stays unlocked. Only apps selected below + emergency apps can be opened."
                        } else {
                            "Screen will be fully locked. Only emergency apps configured in Settings can be opened."
                        },
                        fontSize = 11.sp,
                        color = DarkZenTextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // Online Mode Allowlist Picker
                    AnimatedVisibility(visible = isOnline) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .background(DarkZenBg, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "SELECT ALLOWED APPS FOR THIS TASK (${selectedOnlineApps.size} selected)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkZenGreen
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = appSearchQuery,
                                onValueChange = { appSearchQuery = it },
                                placeholder = { Text("Search installed apps...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = DarkZenTextPrimary,
                                    unfocusedTextColor = DarkZenTextPrimary,
                                    focusedBorderColor = DarkZenGreen,
                                    unfocusedBorderColor = DarkZenSurfaceHigh
                                ),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val filteredApps = remember(installedApps, appSearchQuery) {
                                if (appSearchQuery.isBlank()) {
                                    installedApps.take(15)
                                } else {
                                    installedApps.filter {
                                        it.displayName.contains(appSearchQuery, ignoreCase = true) ||
                                                it.packageName.contains(appSearchQuery, ignoreCase = true)
                                    }.take(15)
                                }
                            }
                            if (filteredApps.isEmpty()) {
                                Text("No apps found matching search.", fontSize = 12.sp, color = DarkZenTextSecondary)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (app in filteredApps) {
                                        val selected = selectedOnlineApps.contains(app.packageName)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) DarkZenGreen.copy(alpha = 0.2f) else DarkZenSurfaceHigh)
                                                .clickable {
                                                    selectedOnlineApps = if (selected) {
                                                        selectedOnlineApps - app.packageName
                                                    } else {
                                                        selectedOnlineApps + app.packageName
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(app.displayName, fontSize = 13.sp, color = DarkZenTextPrimary)
                                            if (selected) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = DarkZenGreen, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Date Section: Full Month Calendar Picker
                    Text(text = "DATE: ${formatSelectedDate(selectedDate)}", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkZenBg, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (calendarMonth == 0) {
                                    calendarMonth = 11
                                    calendarYear -= 1
                                } else {
                                    calendarMonth -= 1
                                }
                            }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Month", tint = DarkZenTextPrimary)
                            }
                            Text(
                                text = "${monthNames[calendarMonth]} $calendarYear",
                                fontFamily = SerifFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DarkZenTextPrimary
                            )
                            IconButton(onClick = {
                                if (calendarMonth == 11) {
                                    calendarMonth = 0
                                    calendarYear += 1
                                } else {
                                    calendarMonth += 1
                                }
                            }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = DarkZenTextPrimary)
                            }
                        }

                        // Day of week header
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                            for (day in daysOfWeek) {
                                Text(
                                    text = day,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkZenTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Month Day Grid
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, calendarYear)
                            set(Calendar.MONTH, calendarMonth)
                            set(Calendar.DAY_OF_MONTH, 1)
                        }
                        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun
                        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                        val totalCells = ((firstDayOfWeek + maxDays + 6) / 7) * 7

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (week in 0 until (totalCells / 7)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    for (dayIdx in 0 until 7) {
                                        val cellIdx = week * 7 + dayIdx
                                        val dayNum = cellIdx - firstDayOfWeek + 1
                                        if (dayNum in 1..maxDays) {
                                            val dateStr = String.format(Locale.US, "%04d-%02d-%02d", calendarYear, calendarMonth + 1, dayNum)
                                            val isSelected = dateStr == selectedDate
                                            val isToday = dateStr == todayStr

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                                    .padding(2.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (isSelected) DarkZenAmber else if (isToday) DarkZenSurfaceHigh else DarkZenSurface
                                                    )
                                                    .clickable { selectedDate = dateStr },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) DarkZenBg else DarkZenTextPrimary
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Time Section: Exact Time Picker (any minute 0-59)
                    Text(text = "EXACT TIME (24-HOUR): ${String.format("%02d:%02d", hour, minute)}", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkZenBg, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Hour selector
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hour (00-23)", fontSize = 11.sp, color = DarkZenTextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = { hour = (hour - 1 + 24) % 24 },
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh)
                                    ) { Text("-1") }
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DarkZenSurface),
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
                                    ) { Text("+1") }
                                }
                            }

                            // Minute selector (Exact 0-59 with +/-1 and +/-5)
                            Column(modifier = Modifier.weight(1.3f)) {
                                Text("Minute (00-59)", fontSize = 11.sp, color = DarkZenTextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Button(
                                            onClick = { minute = (minute - 5 + 60) % 60 },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh),
                                            modifier = Modifier.height(24.dp)
                                        ) { Text("-5", fontSize = 10.sp) }
                                        Button(
                                            onClick = { minute = (minute - 1 + 60) % 60 },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh),
                                            modifier = Modifier.height(24.dp)
                                        ) { Text("-1", fontSize = 10.sp) }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DarkZenSurface),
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
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Button(
                                            onClick = { minute = (minute + 1) % 60 },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh),
                                            modifier = Modifier.height(24.dp)
                                        ) { Text("+1", fontSize = 10.sp) }
                                        Button(
                                            onClick = { minute = (minute + 5) % 60 },
                                            colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh),
                                            modifier = Modifier.height(24.dp)
                                        ) { Text("+5", fontSize = 10.sp) }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Duration Section (Slider + Preset Chips)
                    Text(text = "DURATION: $durationMin MINUTES", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Slider(
                        value = durationMin.toFloat(),
                        onValueChange = { durationMin = it.toInt() },
                        valueRange = 5f..240f,
                        steps = 46,
                        colors = SliderDefaults.colors(
                            thumbColor = DarkZenAmber,
                            activeTrackColor = DarkZenAmber,
                            inactiveTrackColor = DarkZenSurfaceHigh
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val durations = listOf(15, 30, 45, 60, 90, 120)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            for (d in durations.take(3)) {
                                FilterChip(
                                    selected = durationMin == d,
                                    onClick = { durationMin = d },
                                    label = { Text("$d min", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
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
                                    label = { Text("$d min", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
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
                                label = { Text(p.uppercase(), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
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
                    val formattedTime = String.format(Locale.US, "%02d:%02d", hour, minute)
                    val finalTitle = if (title.isBlank()) "Focus Task" else title
                    onSaveTask(finalTitle, formattedTime, durationMin, priority, selectedDate, isOnline, selectedOnlineApps)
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

private fun formatSelectedDate(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateStr)
        val formatter = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.US)
        if (date != null) formatter.format(date) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}

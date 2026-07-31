package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TaskEntity
import com.example.data.SessionEntity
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
import com.example.util.Quote
import com.example.util.Quotes
import com.example.util.TimeUtil

@Composable
fun HomeScreen(
    username: String,
    streak: Int,
    timeSavedMin: Int,
    tasksDoneCount: Int,
    todayTasks: List<TaskEntity>,
    tomorrowTasks: List<TaskEntity>,
    allTasks: List<TaskEntity>,
    onAddTaskClick: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onStartNowClick: (TaskEntity) -> Unit,
    onCompleteEarlyClick: (TaskEntity) -> Unit,
    onSkipTaskClick: (TaskEntity, String) -> Unit,
    onBannerPermissionClick: () -> Unit,
    showPermissionWarning: Boolean,
    recentSessions: List<SessionEntity> = emptyList(),
    onCalendarClick: () -> Unit = {}
) {
    val dailyQuote = remember { Quotes.getRandomQuote("focus") }
    var taskToSkip by remember { mutableStateOf<TaskEntity?>(null) }
    var skipReasonText by remember { mutableStateOf("") }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var currentTime24h by remember { mutableStateOf("") }
    var currentDateCal by remember { mutableStateOf("") }
    var selectedHour24 by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val dateFormat = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault())
        while (true) {
            val now = Date()
            currentTime24h = timeFormat.format(now)
            currentDateCal = dateFormat.format(now)
            delay(1000L)
        }
    }

    if (taskToSkip != null) {
        AlertDialog(
            onDismissRequest = { taskToSkip = null; skipReasonText = "" },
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
                    Text(
                        text = "You decided last night this mattered. Skipping teaches your brain that your own plans are optional.",
                        color = DarkZenTextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = skipReasonText,
                        onValueChange = { skipReasonText = it },
                        label = { Text("Why are you skipping?") },
                        placeholder = { Text("e.g., Unforeseen emergency...") },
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
                        val target = taskToSkip
                        if (target != null && skipReasonText.isNotBlank()) {
                            onSkipTaskClick(target, skipReasonText)
                            taskToSkip = null
                            skipReasonText = ""
                        }
                    },
                    enabled = skipReasonText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkZenRed,
                        contentColor = DarkZenTextPrimary
                    )
                ) {
                    Text("Confirm Skip")
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToSkip = null; skipReasonText = "" }) {
                    Text("Keep Task", color = DarkZenAmber)
                }
            },
            containerColor = DarkZenSurface
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DarkZenSurface,
                modifier = Modifier.width(320.dp)
            ) {
                HistorySidebar(
                    allTasks = allTasks,
                    onClose = { coroutineScope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Scaffold(
        containerColor = DarkZenBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTaskClick,
                containerColor = DarkZenAmber,
                contentColor = DarkZenBg,
                shape = CircleShape,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_escapism_logo),
                            contentDescription = "Escapism Logo",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = TimeUtil.getGreeting(username),
                                fontFamily = SerifFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = DarkZenTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Save time. Avoid distractions.",
                                fontSize = 12.sp,
                                color = DarkZenTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }, modifier = Modifier.testTag("history_button")) {
                            Icon(Icons.Default.History, contentDescription = "History", tint = DarkZenTextSecondary)
                        }
                        IconButton(onClick = onCalendarClick, modifier = Modifier.testTag("calendar_button")) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Calendar", tint = DarkZenTextSecondary)
                        }
                        IconButton(onClick = onStatsClick, modifier = Modifier.testTag("stats_button")) {
                            Icon(Icons.Default.BarChart, contentDescription = "Stats", tint = DarkZenTextSecondary)
                        }
                        IconButton(onClick = onSettingsClick, modifier = Modifier.testTag("settings_button")) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = DarkZenTextSecondary)
                        }
                    }
                }
            }

            // 24-Hour Live Clock & Calendar Planner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DarkZenAmber.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccessTime,
                                    contentDescription = "24hr Clock",
                                    tint = DarkZenAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (currentTime24h.isNotEmpty()) currentTime24h else "00:00:00",
                                    fontFamily = SerifFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = DarkZenTextPrimary
                                )
                                Text(
                                    text = "24-HR",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkZenAmber,
                                    modifier = Modifier
                                        .border(1.dp, DarkZenAmber, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = "Calendar",
                                    tint = DarkZenTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (currentDateCal.isNotEmpty()) currentDateCal else "Today",
                                    fontSize = 13.sp,
                                    color = DarkZenTextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Text(
                            text = "PLAN YOUR DAY: Select an hour (00-23) to see your scheduled tasks & lock focus:",
                            fontSize = 11.sp,
                            color = DarkZenTextSecondary
                        )

                        // 24-Hour Timeline Bar
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                val isAllSelected = selectedHour24 == null
                                Box(
                                    modifier = Modifier
                                        .clickable { selectedHour24 = null }
                                        .border(
                                            width = if (isAllSelected) 1.5.dp else 1.dp,
                                            color = if (isAllSelected) DarkZenAmber else DarkZenSurfaceHigh,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .background(
                                            color = if (isAllSelected) DarkZenAmber.copy(alpha = 0.2f) else DarkZenSurface,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "All Day",
                                        fontSize = 12.sp,
                                        fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isAllSelected) DarkZenAmber else DarkZenTextSecondary
                                    )
                                }
                            }
                            items((0..23).toList()) { hr ->
                                val isSelected = selectedHour24 == hr
                                val hasTaskAtHr = todayTasks.any { task ->
                                    task.time.split(":").firstOrNull()?.toIntOrNull() == hr
                                }
                                Box(
                                    modifier = Modifier
                                        .clickable { selectedHour24 = if (selectedHour24 == hr) null else hr }
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) DarkZenAmber else if (hasTaskAtHr) DarkZenGreen else DarkZenSurfaceHigh,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .background(
                                            color = if (isSelected) DarkZenAmber.copy(alpha = 0.2f)
                                                    else if (hasTaskAtHr) DarkZenGreen.copy(alpha = 0.15f)
                                                    else DarkZenSurface,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = String.format("%02d:00", hr),
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected || hasTaskAtHr) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) DarkZenAmber else if (hasTaskAtHr) DarkZenGreen else DarkZenTextPrimary
                                        )
                                        if (hasTaskAtHr) {
                                            Text(
                                                text = "• task",
                                                fontSize = 9.sp,
                                                color = DarkZenGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Permission Warning Banner if Device Admin / Accessibility disabled
            if (showPermissionWarning) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkZenRed.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBannerPermissionClick() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚠️ Focus enforcement is disabled! Tap to re-enable Device Admin & Accessibility.",
                                color = DarkZenTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 3-column Stat Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Streak",
                        value = "${streak}d",
                        icon = Icons.Default.LocalFireDepartment,
                        iconTint = DarkZenAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Time Saved",
                        value = TimeUtil.formatMinutesToDuration(timeSavedMin),
                        icon = Icons.Default.Schedule,
                        iconTint = DarkZenAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Tasks Done",
                        value = "$tasksDoneCount",
                        icon = Icons.Default.EmojiEvents,
                        iconTint = DarkZenGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Day's Focus Sessions Summary (Completed vs. Abandoned from Room DB)
            item {
                DailyFocusSessionSummaryCard(recentSessions = recentSessions)
            }

            // Today Section
            val filteredTodayTasks = if (selectedHour24 != null) {
                todayTasks.filter { task ->
                    task.time.split(":").firstOrNull()?.toIntOrNull() == selectedHour24
                }
            } else {
                todayTasks
            }
            val activeTodayTasks = filteredTodayTasks.filter { !it.completed && !it.skipped }
            val completedTodayTasks = filteredTodayTasks.filter { it.completed }

            if (activeTodayTasks.isNotEmpty() || completedTodayTasks.isNotEmpty()) {
                item {
                    Text(
                        text = if (selectedHour24 != null) "TASKS FOR ${String.format("%02d:00 - %02d:59", selectedHour24, selectedHour24)}" else "TODAY'S TASKS & READING GOALS",
                        color = DarkZenAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(activeTodayTasks) { task ->
                    TaskCard(
                        task = task,
                        onStartNow = { onStartNowClick(task) },
                        onCompleteEarly = { onCompleteEarlyClick(task) },
                        onSkip = { taskToSkip = task }
                    )
                }
                items(completedTodayTasks) { task ->
                    TaskCard(
                        task = task,
                        onStartNow = {},
                        onCompleteEarly = {},
                        onSkip = {}
                    )
                }
            }

            // Tomorrow / Plan Ahead Section
            item {
                Text(
                    text = "TOMORROW / PLAN AHEAD",
                    color = DarkZenAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            val tomorrowActive = tomorrowTasks.filter { !it.completed && !it.skipped }
            if (tomorrowActive.isEmpty() && activeTodayTasks.isEmpty()) {
                item {
                    EmptyPlanAheadCard(onAddTaskClick = onAddTaskClick)
                }
            } else {
                items(tomorrowActive) { task ->
                    TaskCard(
                        task = task,
                        onStartNow = { onStartNowClick(task) },
                        onCompleteEarly = { onCompleteEarlyClick(task) },
                        onSkip = { taskToSkip = task }
                    )
                }
            }

            // Daily Quote Card
            item {
                QuoteCard(quote = dailyQuote)
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkZenTextPrimary
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = DarkZenTextSecondary
            )
        }
    }
}

@Composable
fun TaskCard(
    task: TaskEntity,
    onStartNow: () -> Unit,
    onCompleteEarly: () -> Unit,
    onSkip: () -> Unit
) {
    val priorityTint = when (task.priority) {
        "high" -> DarkZenRed
        "low" -> DarkZenBlue
        else -> DarkZenAmber
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (task.completed) DarkZenSurface.copy(alpha = 0.5f) else DarkZenSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Circular completion radio
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (task.completed) DarkZenGreen else DarkZenSurfaceHigh)
                            .clickable(enabled = !task.completed && !task.skipped) { onCompleteEarly() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.completed) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = DarkZenBg, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = task.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (task.completed) DarkZenTextSecondary else DarkZenTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val timeUntil = remember(task.date, task.time) {
                                TimeUtil.getTimeUntilString(task.date, task.time)
                            }
                            val timeText = if (timeUntil.isNotBlank() && !task.completed && !task.skipped) {
                                "⏰ Alarm ${task.time} (${timeUntil}) • ${task.durationMin} min"
                            } else {
                                "⏰ ${task.time} • ${task.durationMin} min"
                            }
                            Text(
                                text = timeText,
                                fontSize = 12.sp,
                                color = if (timeUntil.isNotBlank() && !task.completed && !task.skipped) DarkZenAmber else DarkZenTextSecondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(priorityTint.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = task.priority.uppercase(),
                                    fontSize = 10.sp,
                                    color = priorityTint,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (!task.completed && !task.skipped) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onSkip) {
                        Text("Skip task", fontSize = 12.sp, color = DarkZenTextSecondary)
                    }
                    Button(
                        onClick = onStartNow,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("start_now_${task.id}")
                    ) {
                        Text("Start Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPlanAheadCard(onAddTaskClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAddTaskClick() }
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🌙 Plan tomorrow's focus tonight",
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkZenTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Schedule a key deep work or reading goal before bed. Tomorrow, Escapism will ring and lock distracting apps.",
                color = DarkZenTextSecondary,
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddTaskClick,
                colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg)
            ) {
                Text("Schedule Tomorrow's Task", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuoteCard(quote: Quote) {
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
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "— ${quote.author}",
                fontSize = 12.sp,
                color = DarkZenAmber,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DailyFocusSessionSummaryCard(recentSessions: List<SessionEntity>) {
    val todaySessions = remember(recentSessions) {
        recentSessions.filter { TimeUtil.isToday(it.startedAt) }
    }
    val completedCount = todaySessions.count { !it.earlyUnlock }
    val abandonedCount = todaySessions.count { it.earlyUnlock }
    val totalToday = todaySessions.size
    val consistencyRate = if (totalToday > 0) (completedCount * 100) / totalToday else 0

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = "Session Summary",
                        tint = DarkZenAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "TODAY'S FOCUS CONSISTENCY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkZenAmber
                    )
                }
                Text(
                    text = if (totalToday > 0) "$consistencyRate% Consistent" else "No Sessions Yet",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (consistencyRate >= 80) DarkZenGreen else if (totalToday == 0) DarkZenTextSecondary else DarkZenAmber
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Completed Sessions Pill/Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenGreen.copy(alpha = 0.15f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = DarkZenGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "$completedCount Completed",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkZenTextPrimary
                            )
                            Text(
                                text = "Full focus goals",
                                fontSize = 10.sp,
                                color = DarkZenTextSecondary
                            )
                        }
                    }
                }

                // Abandoned Sessions Pill/Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (abandonedCount > 0) DarkZenRed.copy(alpha = 0.15f) else DarkZenSurfaceHigh
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Cancel,
                            contentDescription = "Abandoned",
                            tint = if (abandonedCount > 0) DarkZenRed else DarkZenTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "$abandonedCount Abandoned",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkZenTextPrimary
                            )
                            Text(
                                text = "Early termination",
                                fontSize = 10.sp,
                                color = DarkZenTextSecondary
                            )
                        }
                    }
                }
            }

            if (totalToday > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = when {
                        abandonedCount == 0 && completedCount > 0 -> "🔥 Zero abandoned sessions today! Pristine discipline."
                        consistencyRate >= 80 -> "✨ Strong focus rhythm today. Stay consistent!"
                        else -> "💡 Try shorter sessions to reduce early terminations."
                    },
                    fontSize = 11.sp,
                    color = DarkZenTextSecondary
                )
            }
        }
    }
}


@Composable
fun HistorySidebar(allTasks: List<TaskEntity>, onClose: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    
    val doneTasks = remember(allTasks) {
        allTasks.filter { it.completed || it.skipped }
    }
    
    val filteredTasks = remember(doneTasks, searchQuery) {
        if (searchQuery.isBlank()) doneTasks
        else doneTasks.filter { it.date.contains(searchQuery, ignoreCase = true) || it.title.contains(searchQuery, ignoreCase = true) }
    }
    
    val groupedTasks = remember(filteredTasks) {
        filteredTasks.groupBy { it.date }.toSortedMap(reverseOrder())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Task History",
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = DarkZenTextPrimary
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Cancel, contentDescription = "Close", tint = DarkZenTextSecondary)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by date (YYYY-MM-DD) or title", fontSize = 13.sp) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkZenTextPrimary,
                unfocusedTextColor = DarkZenTextPrimary,
                focusedBorderColor = DarkZenAmber,
                unfocusedBorderColor = DarkZenSurfaceHigh
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = DarkZenSurfaceHigh)
        Spacer(modifier = Modifier.height(8.dp))

        if (groupedTasks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No history found.",
                    color = DarkZenTextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                groupedTasks.forEach { (date, tasks) ->
                    item {
                        Text(
                            text = date,
                            fontWeight = FontWeight.Bold,
                            color = DarkZenAmber,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    items(tasks) { task ->
                        HistoryTaskItem(task = task)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryTaskItem(task: TaskEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurfaceHigh),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (task.completed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = if (task.completed) "Completed" else "Skipped",
                tint = if (task.completed) DarkZenGreen else DarkZenRed,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DarkZenTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${task.time} • ${task.durationMin} min",
                    fontSize = 12.sp,
                    color = DarkZenTextSecondary
                )
            }
        }
    }
}

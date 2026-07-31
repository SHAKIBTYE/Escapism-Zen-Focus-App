package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskEntity
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenSurface
import com.example.ui.theme.DarkZenSurfaceHigh
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import com.example.util.TimeUtil
import com.example.viewmodel.EscapismViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    viewModel: EscapismViewModel,
    onStartNowClick: (TaskEntity) -> Unit,
    onCompleteEarlyClick: (TaskEntity) -> Unit,
    onSkipTaskClick: (TaskEntity, String) -> Unit,
    onAddTaskForDate: (String) -> Unit
) {
    var calendarYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var calendarMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) } // 0-11
    val todayStr = remember { TimeUtil.getTodayString() }
    var selectedDateStr by remember { mutableStateOf(todayStr) }
    var taskToSkip by remember { mutableStateOf<TaskEntity?>(null) }
    var skipReasonText by remember { mutableStateOf("") }

    val startOfMonthStr = String.format(Locale.US, "%04d-%02d-01", calendarYear, calendarMonth + 1)
    val endOfMonthStr = String.format(Locale.US, "%04d-%02d-31", calendarYear, calendarMonth + 1)

    val tasksInMonth by viewModel.getTasksBetweenDatesFlow(startOfMonthStr, endOfMonthStr)
        .collectAsState(initial = emptyList())

    val selectedDayTasks = tasksInMonth.filter { it.date == selectedDateStr }
        .sortedBy { it.time }

    val taskCountByDate = remember(tasksInMonth) {
        tasksInMonth.groupingBy { it.date }.eachCount()
    }

    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    Scaffold(
        containerColor = DarkZenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Focus Calendar",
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddTaskForDate(selectedDateStr) },
                containerColor = DarkZenAmber,
                contentColor = DarkZenBg,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task for Date")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Month navigation header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                    shape = RoundedCornerShape(16.dp),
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
                            IconButton(onClick = {
                                if (calendarMonth == 0) {
                                    calendarMonth = 11
                                    calendarYear -= 1
                                } else {
                                    calendarMonth -= 1
                                }
                            }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = DarkZenTextPrimary)
                            }

                            Text(
                                text = "${monthNames[calendarMonth]} $calendarYear",
                                fontFamily = SerifFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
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

                        Spacer(modifier = Modifier.height(12.dp))

                        // Day of week header
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                            for (day in daysOfWeek) {
                                Text(
                                    text = day,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkZenTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Month Day Grid
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, calendarYear)
                            set(Calendar.MONTH, calendarMonth)
                            set(Calendar.DAY_OF_MONTH, 1)
                        }
                        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun
                        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

                        val totalCells = ((firstDayOfWeek + maxDays + 6) / 7) * 7

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (week in 0 until (totalCells / 7)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    for (dayIdx in 0 until 7) {
                                        val cellIdx = week * 7 + dayIdx
                                        val dayNum = cellIdx - firstDayOfWeek + 1
                                        if (dayNum in 1..maxDays) {
                                            val dateStr = String.format(Locale.US, "%04d-%02d-%02d", calendarYear, calendarMonth + 1, dayNum)
                                            val isSelected = dateStr == selectedDateStr
                                            val isToday = dateStr == todayStr
                                            val count = taskCountByDate[dateStr] ?: 0

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .padding(2.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) DarkZenAmber else if (isToday) DarkZenSurfaceHigh else DarkZenSurface
                                                    )
                                                    .border(
                                                        width = if (isToday && !isSelected) 1.dp else 0.dp,
                                                        color = if (isToday && !isSelected) DarkZenAmber else DarkZenSurface,
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { selectedDateStr = dateStr },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = dayNum.toString(),
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) DarkZenBg else DarkZenTextPrimary
                                                    )
                                                    if (count > 0) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) DarkZenBg else DarkZenAmber
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Header
            item {
                Text(
                    text = formatReadableDate(selectedDateStr),
                    fontFamily = SerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkZenAmber
                )
            }

            // Tasks for selected day
            if (selectedDayTasks.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No tasks scheduled for this date.\nTap + to add a focus task.",
                                textAlign = TextAlign.Center,
                                color = DarkZenTextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                items(selectedDayTasks) { task ->
                    TaskCard(
                        task = task,
                        onStartNow = { onStartNowClick(task) },
                        onCompleteEarly = { onCompleteEarlyClick(task) },
                        onSkip = { taskToSkip = task }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        if (taskToSkip != null) {
            AlertDialog(
                onDismissRequest = { taskToSkip = null },
                containerColor = DarkZenSurface,
                titleContentColor = DarkZenAmber,
                textContentColor = DarkZenTextPrimary,
                title = { Text("Skip Focus Session?", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(
                            text = "You scheduled this focus session. Why are you skipping?",
                            color = DarkZenTextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = skipReasonText,
                            onValueChange = { skipReasonText = it },
                            label = { Text("Reason for skipping") },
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
                        colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg)
                    ) {
                        Text("Confirm Skip", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { taskToSkip = null },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkZenSurfaceHigh, contentColor = DarkZenTextPrimary)
                    ) {
                        Text("Keep Task")
                    }
                }
            )
        }
    }
}

private fun formatReadableDate(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateStr)
        val formatter = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.US)
        if (date != null) formatter.format(date) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}

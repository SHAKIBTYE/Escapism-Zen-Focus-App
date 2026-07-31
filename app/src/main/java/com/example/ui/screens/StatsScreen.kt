package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JournalEntity
import com.example.data.SessionEntity
import com.example.data.TaskEntity
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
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
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    streak: Int,
    totalFocusMin: Int,
    tasksDoneCount: Int,
    timeSavedMin: Int,
    recentSessions: List<SessionEntity>,
    allTasks: List<TaskEntity>,
    todayJournal: JournalEntity?,
    onBack: () -> Unit,
    onSaveJournal: (text: String, rating: Int) -> Unit
) {
    var journalText by remember(todayJournal) { mutableStateOf(todayJournal?.text ?: "") }
    var rating by remember(todayJournal) { mutableIntStateOf(todayJournal?.rating ?: 5) }

    Scaffold(
        containerColor = DarkZenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text("Focus Stats & Reading Log", fontFamily = SerifFamily, fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 4 Big-Stat Cards in 2x2 Grid
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox(
                            title = "Current Streak",
                            value = "${streak}d",
                            subtitle = "Consecutive days",
                            icon = Icons.Default.LocalFireDepartment,
                            iconTint = DarkZenAmber,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            title = "Total Focused",
                            value = TimeUtil.formatMinutesToDuration(totalFocusMin),
                            subtitle = "Actual session time",
                            icon = Icons.Default.Schedule,
                            iconTint = DarkZenAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox(
                            title = "Tasks / Reading Goals Done",
                            value = "$tasksDoneCount",
                            subtitle = "Completed tasks",
                            icon = Icons.Default.EmojiEvents,
                            iconTint = DarkZenGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            title = "Time Saved",
                            value = TimeUtil.formatMinutesToDuration(timeSavedMin),
                            subtitle = "2x focus multiplier",
                            icon = Icons.Default.CheckCircle,
                            iconTint = DarkZenGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 7-Day Bar Chart
            item {
                Text("7-DAY FOCUS CHART (MINUTES)", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Compute daily focus minutes over last 7 days
                        val days = (6 downTo 0).map { TimeUtil.getDateStringOffset(-it) }
                        val dailyTotals = days.map { dateStr ->
                            val totalMin = recentSessions
                                .filter { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it.endedAt)) == dateStr && !it.earlyUnlock }
                                .sumOf { it.actualMin }
                            dateStr to totalMin
                        }
                        val maxVal = (dailyTotals.maxOfOrNull { it.second } ?: 60).coerceAtLeast(30)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            for ((dateStr, min) in dailyTotals) {
                                val dayLabel = try {
                                    val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr)
                                    SimpleDateFormat("EEE", Locale.US).format(d ?: Date())
                                } catch (e: Exception) {
                                    dateStr.takeLast(2)
                                }
                                val barHeightRatio = (min.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${min}m",
                                        fontSize = 10.sp,
                                        color = if (min > 0) DarkZenTextPrimary else DarkZenTextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height((100 * barHeightRatio).dp)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(if (min > 0) DarkZenAmber else DarkZenSurfaceHigh)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = dayLabel,
                                        fontSize = 11.sp,
                                        color = DarkZenTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Weekly Task Trend Chart
            item {
                Spacer(modifier = Modifier.height(16.dp))
                WeeklyTrendChart(allTasks)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Nightly Reflection Journal
            item {
                Text("NIGHTLY REFLECTION JOURNAL", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("How was your focus & offline reading today?", fontWeight = FontWeight.Bold, color = DarkZenTextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (star in 1..5) {
                                IconButton(
                                    onClick = { rating = star },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "$star stars",
                                        tint = if (star <= rating) DarkZenAmber else DarkZenSurfaceHigh,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = journalText,
                            onValueChange = { journalText = it },
                            placeholder = { Text("Write one line about today's wins or reading progress...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = DarkZenTextPrimary,
                                unfocusedTextColor = DarkZenTextPrimary,
                                focusedBorderColor = DarkZenAmber,
                                unfocusedBorderColor = DarkZenSurfaceHigh
                            ),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onSaveJournal(journalText, rating) },
                            modifier = Modifier.align(Alignment.End),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkZenAmber, contentColor = DarkZenBg),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Entry", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Recent Sessions List (last 50 sessions)
            item {
                Text("RECENT SESSIONS LOG", color = DarkZenAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (recentSessions.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = DarkZenSurface), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No focus sessions completed yet. Start your first session from Home!",
                            color = DarkZenTextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(recentSessions) { s ->
                    val dStr = remember(s.endedAt) {
                        SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(Date(s.endedAt))
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.taskTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkZenTextPrimary,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$dStr • ${s.actualMin}m focused",
                                    fontSize = 12.sp,
                                    color = DarkZenTextSecondary
                                )
                            }
                            if (s.earlyUnlock) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DarkZenRed.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Early Unlock", color = DarkZenRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DarkZenGreen.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Completed", color = DarkZenGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun StatBox(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, color = DarkZenTextSecondary, fontWeight = FontWeight.Medium)
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = DarkZenTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = DarkZenTextSecondary
            )
        }
    }
}

@Composable
private fun WeeklyTrendChart(allTasks: List<TaskEntity>) {
    // Generate the last 7 days
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val displayFormat = SimpleDateFormat("EE", Locale.getDefault())
    
    val days = (6 downTo 0).map { i ->
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -i)
        val dateStr = dateFormat.format(cal.time)
        val displayStr = displayFormat.format(cal.time)
        
        // Calculate completed tasks for that day
        val completedMin = allTasks.filter { it.date == dateStr && it.completed }.sumOf { it.durationMin }
        Pair(displayStr, completedMin)
    }
    
    val maxMin = days.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkZenSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "WEEKLY PRODUCTIVITY",
                color = DarkZenAmber,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { (dayStr, mins) ->
                    val heightFactor = mins.toFloat() / maxMin.toFloat()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (mins > 0) "${mins}m" else "",
                            fontSize = 10.sp,
                            color = DarkZenTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .fillMaxHeight(heightFactor)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (mins > 0) DarkZenAmber else DarkZenSurfaceHigh)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dayStr.take(2),
                            fontSize = 10.sp,
                            color = DarkZenTextPrimary
                        )
                    }
                }
            }
        }
    }
}

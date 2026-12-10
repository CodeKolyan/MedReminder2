package com.example.medreminder.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.*
import com.example.medreminder.R
import com.example.medreminder.DateUtils.getDayStatus
import com.example.medreminder.DateUtils.isSameDay
import com.example.medreminder.DateUtils.calculateStreak
import com.example.medreminder.ui.components.HistoryCalendarDialog
import com.example.medreminder.ui.components.LargeHeader
import com.example.medreminder.ui.components.ProgressSummary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PlanScreen(reminders: List<Reminder>, history: List<ReminderHistoryEntity>) {
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    val days = remember { (-14..14).map { (Calendar.getInstance().clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, it) } } }
    val initialIndex = 14 
    val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex.coerceAtLeast(0))

    var showFullCalendar by remember { mutableStateOf(false) }

    if (showFullCalendar) {
        HistoryCalendarDialog(
            initialDate = selectedDate,
            reminders = reminders,
            history = history,
            onDateSelected = { 
                selectedDate = it
                showFullCalendar = false
            },
            onDismiss = { showFullCalendar = false }
        )
    }

    val streakCount = remember(history) {
        calculateStreak(history)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item { 
                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LargeHeader(stringResource(R.string.header_schedule))
                    IconButton(
                        onClick = { showFullCalendar = true },
                        modifier = Modifier.padding(top = 24.dp).background(colorResource(id = R.color.primaryLight).copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.DateRange, stringResource(R.string.calendar), tint = colorResource(id = R.color.primaryMain))
                    }
                }
            }
            item {
                LazyRow(
                    state = lazyListState,
                    contentPadding = PaddingValues(horizontal = 24.dp), 
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(days) { date ->
                        val isSelected = isSameDay(date, selectedDate)
                        
                        val dayStatus = remember(date, reminders, history) {
                            getDayStatus(date, reminders, history)
                        }

                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) colorResource(id = R.color.textPrimary) else Color.White)
                                .clickable { selectedDate = date }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val sdf = SimpleDateFormat("EE", Locale("ru"))
                            Text(sdf.format(date.time).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White.copy(alpha = 0.7f) else colorResource(id = R.color.textSecondary))
                            Text(date.get(Calendar.DAY_OF_MONTH).toString(), fontSize = 20.sp, fontWeight = FontWeight.Black, color = if (isSelected) Color.White else colorResource(id = R.color.textPrimary))
                            
                            Spacer(Modifier.height(4.dp))
                            
                            if (dayStatus != null) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(dayStatus, CircleShape)
                                )
                            } else {
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            val filtered = reminders.filter { r -> 
                val createCal = Calendar.getInstance().apply { timeInMillis = r.createdAt }
                createCal.set(Calendar.HOUR_OF_DAY, 0); createCal.set(Calendar.MINUTE, 0); createCal.set(Calendar.SECOND, 0); createCal.set(Calendar.MILLISECOND, 0)
                val targetCal = (selectedDate.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
                
                if (targetCal.before(createCal)) return@filter false
                
                if (!r.isActive) {
                    val hasRecordOnDay = history.any { 
                        it.reminderId == r.id && isSameDay(selectedDate, Calendar.getInstance().apply { timeInMillis = it.timestamp }) 
                    }
                    if (!hasRecordOnDay) return@filter false
                }

                when(r.schedule) {
                    CustomSchedule.EVERY_DAY -> true
                    CustomSchedule.EVERY_OTHER_DAY -> {
                        val epoch = Calendar.getInstance().apply { set(2024, 0, 1) }.timeInMillis
                        val diff = (selectedDate.timeInMillis - epoch) / (86400000)
                        diff % 2 == 0L
                    }
                    CustomSchedule.CUSTOM_DAYS -> r.selectedDays.contains((selectedDate.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1)
                }
            }.flatMap { r -> r.times.map { t -> r to t } }.sortedWith(compareBy({ it.second.hour }, { it.second.minute }))

            item {
                val takenCount = filtered.count { (r, t) -> 
                    history.any { it.reminderId == r.id && it.hour == t.hour && it.minute == t.minute && it.status == "TAKEN" && isSameDay(selectedDate, Calendar.getInstance().apply { timeInMillis = it.timestamp }) }
                }
                if (filtered.isNotEmpty()) {
                    ProgressSummary(takenCount, filtered.size)
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_intakes), color = colorResource(id = R.color.textSecondary), fontSize = 18.sp)
                    }
                }
            } else {
                items(filtered) { (reminder, time) ->
                    val record = history.find { it.reminderId == reminder.id && it.hour == time.hour && it.minute == time.minute && isSameDay(selectedDate, Calendar.getInstance().apply { timeInMillis = it.timestamp }) }
                    val status = record?.status
                    
                    val now = Calendar.getInstance()
                    val isPast = selectedDate.get(Calendar.DAY_OF_YEAR) < now.get(Calendar.DAY_OF_YEAR) || 
                                (isSameDay(selectedDate, now) && (time.hour < now.get(Calendar.HOUR_OF_DAY) || (time.hour == now.get(Calendar.HOUR_OF_DAY) && time.minute < now.get(Calendar.MINUTE))))

                    val displayColors = when {
                        status == "TAKEN" -> Quad(Color(0xFFE8F5E9), Color.White, Color(0xFF43A047), Icons.Default.Check)
                        status == "SKIPPED" -> Quad(Color(0xFFFFF3E0), Color.White, Color(0xFFFB8C00), Icons.Default.Close)
                        isPast -> Quad(Color(0xFFFFEBEE), Color.White, Color(0xFFE53935), Icons.Default.Warning)
                        else -> Quad(Color(0xFFF5F7F9), Color.White, Color(0xFF90A4AE), null)
                    }

                    Surface(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        color = displayColors.first,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .background(displayColors.second, RoundedCornerShape(22.dp))
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val timeText = String.format(Locale.getDefault(), "%02d:%02d", time.hour, time.minute)
                            Text(
                                text = timeText,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = displayColors.third,
                                modifier = Modifier.width(65.dp)
                            )
                            Text(
                                text = reminder.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (status != null || isPast) displayColors.third.copy(alpha = 0.8f) else colorResource(id = R.color.textPrimary),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            (displayColors.fourth as? ImageVector)?.let { icon ->
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = displayColors.third,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(140.dp)) }
        }

        if (streakCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 100.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colorResource(id = R.color.accentWarning),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.streak_label), fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White.copy(alpha = 0.8f))
                        Text("$streakCount", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(stringResource(R.string.days_label), fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}

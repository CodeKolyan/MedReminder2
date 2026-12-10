package com.example.medreminder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.medreminder.*
import com.example.medreminder.DateUtils.getDayStatus
import com.example.medreminder.DateUtils.isSameDay
import com.example.medreminder.R
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryCalendarDialog(
    initialDate: Calendar,
    reminders: List<Reminder>,
    history: List<ReminderHistoryEntity>,
    onDateSelected: (Calendar) -> Unit,
    onDismiss: () -> Unit
) {
    var currentMonth by remember { mutableStateOf(initialDate.clone() as Calendar) }
    var viewMode by remember { mutableStateOf("CALENDAR") } // "CALENDAR" or "YEARS"
    
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.95f).wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.clickable { 
                        viewMode = if(viewMode == "YEARS") "CALENDAR" else "YEARS" 
                    }) {
                        Text(
                            text = SimpleDateFormat("LLLL", Locale("ru")).format(currentMonth.time).replaceFirstChar { it.uppercase() },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = colorResource(id = R.color.textPrimary)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentMonth.get(Calendar.YEAR).toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(id = R.color.primaryMain)
                            )
                            Icon(
                                if(viewMode == "YEARS") Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                                null,
                                tint = colorResource(id = R.color.primaryMain),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    if (viewMode == "CALENDAR") {
                        Row {
                            IconButton(onClick = { 
                                val newMonth = currentMonth.clone() as Calendar
                                newMonth.add(Calendar.MONTH, -1)
                                currentMonth = newMonth
                            }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = { 
                                val newMonth = currentMonth.clone() as Calendar
                                newMonth.add(Calendar.MONTH, 1)
                                currentMonth = newMonth
                            }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(24.dp))
                
                if (viewMode == "YEARS") {
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    val years = remember { (1900..currentYear + 10).toList().reversed() }
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(years) { year ->
                            val isSelected = year == currentMonth.get(Calendar.YEAR)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.surfaceLight))
                                    .clickable { 
                                        val newDate = currentMonth.clone() as Calendar
                                        newDate.set(Calendar.YEAR, year)
                                        currentMonth = newDate
                                        viewMode = "CALENDAR"
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    year.toString(),
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelected) Color.White else colorResource(id = R.color.textPrimary)
                                )
                            }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        val daysLabels = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                        daysLabels.forEach { day ->
                            Text(day, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 12.sp, color = colorResource(id = R.color.textSecondary), fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    
                    val daysInMonth = getDaysInMonth(currentMonth, reminders, history)
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(daysInMonth) { dayInfo ->
                            if (dayInfo == null) {
                                Box(Modifier.aspectRatio(1f))
                            } else {
                                val isSelected = isSameDay(dayInfo.date, initialDate)
                                val statusColor = dayInfo.statusColor
                                
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(statusColor ?: Color.Transparent)
                                        .border(if (isSelected) 3.dp else 0.dp, colorResource(id = R.color.primaryMain), CircleShape)
                                        .clickable { onDateSelected(dayInfo.date) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayInfo.date.get(Calendar.DAY_OF_MONTH).toString(),
                                        fontSize = 16.sp,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                        color = if (statusColor != null) Color.White else colorResource(id = R.color.textPrimary)
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onDismiss, 
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.surfaceLight), contentColor = colorResource(id = R.color.textPrimary))
                ) {
                    Text("ЗАКРЫТЬ", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

data class DayInfo(val date: Calendar, val statusColor: Color?)

fun getDaysInMonth(month: Calendar, reminders: List<Reminder>, history: List<ReminderHistoryEntity>): List<DayInfo?> {
    val result = mutableListOf<DayInfo?>()
    val firstDay = month.clone() as Calendar
    firstDay.set(Calendar.DAY_OF_MONTH, 1)
    
    val firstDayOfWeek = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7
    repeat(firstDayOfWeek) { result.add(null) }
    
    val lastDay = firstDay.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (i in 1..lastDay) {
        val date = firstDay.clone() as Calendar
        date.set(Calendar.DAY_OF_MONTH, i)
        result.add(DayInfo(date, getDayStatus(date, reminders, history)))
    }
    return result
}

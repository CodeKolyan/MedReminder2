package com.example.medreminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.*
import com.example.medreminder.R
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderCard(
    reminder: Reminder,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    val emoji = iconList.find { it.first == reminder.iconType }?.second ?: "💊"
    val dayLabel = getReminderDayLabel(reminder)

    Surface(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .fillMaxWidth(),
        onClick = onEdit,
        shape = RoundedCornerShape(32.dp),
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(colorResource(id = R.color.surfaceLight), CircleShape),
                contentAlignment = Alignment.Center
            ) { 
                Text(
                    text = emoji, 
                    fontSize = 28.sp, 
                    modifier = Modifier.alpha(if (reminder.isActive) 1f else 0.5f)
                ) 
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (reminder.isActive) colorResource(id = R.color.textPrimary) else colorResource(id = R.color.textSecondary).copy(alpha = 0.5f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dayLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.textSecondary).copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(8.dp))
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    reminder.times.forEach { time ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (reminder.isActive) colorResource(id = R.color.primaryLight).copy(alpha = 0.12f) else Color.LightGray.copy(alpha = 0.1f),
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "%02d:%02d", time.hour, time.minute),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = if (reminder.isActive) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.textSecondary).copy(alpha = 0.4f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = reminder.isActive,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colorResource(id = R.color.primaryMain),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.LightGray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.scale(0.8f)
                )
                
                Surface(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFEBEE), 
                    contentColor = Color(0xFFEF5350)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Delete,
                            null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun getReminderDayLabel(reminder: Reminder): String {
    return when (reminder.schedule) {
        CustomSchedule.EVERY_DAY -> stringResource(R.string.every_day)
        CustomSchedule.EVERY_OTHER_DAY -> stringResource(R.string.every_other_day)
        CustomSchedule.CUSTOM_DAYS -> {
            if (reminder.selectedDays.isEmpty()) {
                stringResource(R.string.not_set)
            } else {
                val daysLabels = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                reminder.selectedDays
                    .sorted()
                    .mapNotNull { daysLabels.getOrNull(it - 1) }
                    .joinToString(", ")
            }
        }
    }
}

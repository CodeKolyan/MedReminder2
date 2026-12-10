package com.example.medreminder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.NotificationType
import com.example.medreminder.R
import com.example.medreminder.iconList
import com.example.medreminder.soundList

@Composable
fun IconSelector(selectedIcon: String, onIconSelected: (String) -> Unit) {
    SectionHeader("ИКОНКА ПРЕПАРАТА")
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(iconList) { (type, emoji) ->
            val isSelected = selectedIcon == type
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isSelected) colorResource(id = R.color.primaryMain) 
                        else colorResource(id = R.color.primaryLight).copy(alpha = 0.6f)
                    )
                    .clickable { onIconSelected(type) },
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 34.sp)
            }
        }
    }
}

@Composable
fun NotificationIntensitySelector(notificationType: NotificationType, onTypeSelected: (NotificationType) -> Unit) {
    SectionHeader("ИНТЕНСИВНОСТЬ НАПОМИНАНИЯ")
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NotificationTypeCard(
            title = "Мягкое",
            icon = "☁️",
            desc = "Тихий пуш",
            isSelected = notificationType == NotificationType.NORMAL,
            onClick = { onTypeSelected(NotificationType.NORMAL) },
            modifier = Modifier.weight(1f)
        )
        NotificationTypeCard(
            title = "Громкое",
            icon = "⚡",
            desc = "Будильник",
            isSelected = notificationType == NotificationType.LOUD,
            onClick = { onTypeSelected(NotificationType.LOUD) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SoundSelector(selectedSound: String?, onClick: () -> Unit) {
    SectionHeader("ЗВУК")
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val displaySound = soundList.find { it.first == selectedSound }?.second ?: "🔔 По умолчанию"
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(colorResource(id = R.color.primaryLight).copy(alpha = 0.4f), androidx.compose.foundation.shape.CircleShape), 
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Notifications, null, tint = colorResource(id = R.color.primaryMain), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(16.dp))
            Text(displaySound, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorResource(id = R.color.textPrimary), modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colorResource(id = R.color.textSecondary))
        }
    }
}

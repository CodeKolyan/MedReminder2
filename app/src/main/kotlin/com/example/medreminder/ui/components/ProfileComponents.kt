package com.example.medreminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.R

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Column {
        Text(
            text = label.uppercase(), 
            fontSize = 12.sp, 
            color = colorResource(id = R.color.textSecondary).copy(alpha = 0.5f), 
            fontWeight = FontWeight.Black, 
            letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value.ifBlank { "Не указано" }, 
            fontSize = 20.sp, 
            fontWeight = FontWeight.Bold, 
            color = colorResource(id = R.color.textPrimary)
        )
    }
}

@Composable
fun GenderToggle(selected: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("Мужской", "Женский").forEach { gender ->
            val isSelected = selected == gender
            Surface(
                modifier = Modifier.weight(1f).height(48.dp).clickable { onSelect(gender) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colorResource(id = R.color.primaryMain) else Color.White,
                border = BorderStroke(1.dp, if (isSelected) colorResource(id = R.color.primaryMain) else Color.LightGray.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(gender, color = if (isSelected) Color.White else colorResource(id = R.color.textPrimary), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BloodTypePicker(selected: String, onSelect: (String) -> Unit) {
    val types = listOf("O(I)+", "O(I)-", "A(II)+", "A(II)-", "B(III)+", "B(III)-", "AB(IV)+", "AB(IV)-")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(types) { type ->
            val isSelected = selected == type
            Surface(
                modifier = Modifier.width(80.dp).height(44.dp).clickable { onSelect(type) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colorResource(id = R.color.primaryMain) else Color.White,
                border = BorderStroke(1.dp, if (isSelected) colorResource(id = R.color.primaryMain) else Color.LightGray.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(type, color = if (isSelected) Color.White else colorResource(id = R.color.textPrimary), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun SuggestionRow(suggestions: List<String>, onSelect: (String) -> Unit) {
    LazyRow(
        modifier = Modifier.padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(suggestions) { text ->
            Surface(
                modifier = Modifier.clickable { onSelect(text) },
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
            ) {
                Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 13.sp, color = colorResource(id = R.color.textPrimary))
            }
        }
    }
}

package com.example.medreminder.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.R
import com.example.medreminder.WellBeingEntity
import com.example.medreminder.ui.components.LargeHeader
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WellBeingScreen(entries: List<WellBeingEntity>, onAdd: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(3) }
    var note by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { LargeHeader(stringResource(R.string.header_status), stringResource(R.string.subtitle_diary)) }
        item {
            Surface(
                modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(stringResource(R.string.how_do_you_feel), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("😫", "😕", "😐", "🙂", "😊").forEachIndexed { i, emoji ->
                            val score = i + 1
                            val isSelected = rating == score
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.surfaceLight))
                                    .clickable { rating = score },
                                contentAlignment = Alignment.Center
                            ) { Text(emoji, fontSize = 24.sp) }
                        }
                    }
                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = { Text(stringResource(R.string.note_placeholder)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colorResource(id = R.color.surfaceLight).copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorResource(id = R.color.primaryMain),
                            unfocusedBorderColor = colorResource(id = R.color.primaryMain).copy(alpha = 0.3f),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { onAdd(rating, note); note = ""; rating = 3 },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.textPrimary))
                    ) { Text(stringResource(R.string.btn_save), fontWeight = FontWeight.Bold) }
                }
            }
        }
        item { Text(stringResource(R.string.history_label), fontSize = 13.sp, fontWeight = FontWeight.Black, color = colorResource(id = R.color.textSecondary), modifier = Modifier.padding(start = 28.dp, top = 32.dp, bottom = 12.dp), letterSpacing = 1.5.sp) }
        items(entries.sortedByDescending { it.timestamp }) { entry ->
            WellBeingItem(entry)
        }
        item { Spacer(Modifier.height(140.dp)) }
    }
}

@Composable
fun WellBeingItem(entry: WellBeingEntity) {
    Surface(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = Color.White) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            val emoji = when(entry.rating) { 1->"😫" 2->"😕" 3->"😐" 4->"🙂" else->"😊" }
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(SimpleDateFormat("d MMMM, HH:mm", Locale("ru")).format(Date(entry.timestamp)), fontSize = 12.sp, color = colorResource(id = R.color.textSecondary), fontWeight = FontWeight.Bold)
                if (entry.note.isNotBlank()) Text(entry.note, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = colorResource(id = R.color.textPrimary))
            }
        }
    }
}

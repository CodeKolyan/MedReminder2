package com.example.medreminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.R
import com.example.medreminder.ReminderTime
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.*

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.2.sp,
        color = colorResource(id = R.color.textSecondary),
        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
    )
}

@Composable
fun TimeRow(index: Int, time: ReminderTime, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colorResource(id = R.color.primaryLight).copy(alpha = 0.2f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Прием ${index + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorResource(id = R.color.textSecondary))
            Text(
                text = String.format(Locale.getDefault(), "%02d:%02d", time.hour, time.minute),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = colorResource(id = R.color.primaryMain)
            )
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, null, tint = colorResource(id = R.color.accentError))
        }
    }
}

@Composable
fun PremiumTextField(
    label: String, 
    value: String, 
    placeholder: String = "", 
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = Color.LightGray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colorResource(id = R.color.textPrimary),
            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.8f),
            focusedLabelColor = colorResource(id = R.color.textPrimary),
            unfocusedLabelColor = colorResource(id = R.color.textSecondary).copy(alpha = 0.6f),
            disabledBorderColor = Color.LightGray.copy(alpha = 0.8f),
            disabledLabelColor = colorResource(id = R.color.textSecondary).copy(alpha = 0.6f),
            disabledTextColor = colorResource(id = R.color.textPrimary)
        )
    )
}

@Composable
fun WheelPickerString(options: List<String>, current: String, onValueChange: (String) -> Unit) {
    val state = rememberLazyListState(initialFirstVisibleItemIndex = options.indexOf(current).coerceAtLeast(0))
    LaunchedEffect(state) {
        snapshotFlow { state.firstVisibleItemIndex }
            .map { index -> options.getOrNull(index) ?: options[0] }
            .distinctUntilChanged()
            .collectLatest { newValue -> onValueChange(newValue) }
    }
    Box(
        Modifier.height(110.dp).fillMaxWidth().background(colorResource(id = R.color.surfaceLight).copy(alpha = 0.3f), RoundedCornerShape(14.dp)), 
        contentAlignment = Alignment.Center
    ) {
        Surface(Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(36.dp), color = Color.White, shadowElevation = 1.dp, shape = RoundedCornerShape(8.dp)) {}
        LazyColumn(state = state, flingBehavior = rememberSnapFlingBehavior(lazyListState = state), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 37.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            items(options.size) { index ->
                val v = options[index]
                Box(Modifier.height(36.dp), contentAlignment = Alignment.Center) {
                    Text(v, fontSize = if(v==current) 18.sp else 15.sp, fontWeight = if(v==current) FontWeight.ExtraBold else FontWeight.Medium, color = if(v==current) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.textPrimary).copy(alpha = 0.3f))
                }
            }
        }
    }
}

@Composable
fun NotificationTypeCard(title: String, icon: String, desc: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) colorResource(id = R.color.primaryMain) else Color.White,
        shadowElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(icon, fontSize = 32.sp)
            Spacer(Modifier.height(4.dp))
            Text(title, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (isSelected) Color.White else colorResource(id = R.color.textPrimary))
            Text(desc, fontSize = 11.sp, color = if (isSelected) Color.White.copy(alpha = 0.8f) else colorResource(id = R.color.textSecondary))
        }
    }
}

@Composable
fun <T> SelectionButtons(
    options: List<Pair<T, String>>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { (option, label) ->
            val isSelected = option == selectedOption
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clickable { onOptionSelected(option) },
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) colorResource(id = R.color.primaryMain).copy(alpha = 0.1f) else colorResource(id = R.color.surfaceLight),
                border = if (isSelected) BorderStroke(2.dp, colorResource(id = R.color.primaryMain)) else null
            ) {
                Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        label, 
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = if (isSelected) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.textSecondary)
                    )
                    if (isSelected) {
                        Icon(
                            Icons.Default.Check, 
                            null, 
                            tint = colorResource(id = R.color.primaryMain),
                            modifier = Modifier.align(Alignment.CenterEnd).size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayPicker(selectedDays: List<Int>, onDaysSelected: (List<Int>) -> Unit) {
    val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEachIndexed { index, day ->
            val dayNum = index + 1
            val isSelected = selectedDays.contains(dayNum)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.primaryLight).copy(alpha = 0.3f))
                    .clickable {
                        val newList = if (isSelected) selectedDays - dayNum else selectedDays + dayNum
                        onDaysSelected(newList)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(day, color = if (isSelected) Color.White else colorResource(id = R.color.textPrimary), fontSize = 14.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun TimePickerModern(
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (Int, Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour) }
    var minute by remember { mutableIntStateOf(initialMinute) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("УСТАНОВИТЕ ВРЕМЯ", fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, color = colorResource(id = R.color.textSecondary))
        Spacer(Modifier.height(32.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            NumberWheel(range = 0..23, current = hour, onValueChange = { hour = it })
            Text(":", fontSize = 48.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 12.dp), color = colorResource(id = R.color.primaryMain))
            NumberWheel(range = 0..59, current = minute, onValueChange = { minute = it })
        }
        
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = { onTimeSelected(hour, minute) },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.primaryMain))
        ) {
            Text("ПРИМЕНИТЬ", fontSize = 18.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun NumberWheel(
    range: IntRange,
    current: Int,
    onValueChange: (Int) -> Unit
) {
    val itemsList = remember(range) { range.toList() }
    val size = itemsList.size
    val count = 10000 
    
    val initialIndex = remember {
        val mid = count / 2
        mid - (mid % size) + itemsList.indexOf(current).coerceAtLeast(0)
    }
    
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { index -> itemsList[index % size] }
            .distinctUntilChanged()
            .collectLatest { newValue ->
                onValueChange(newValue)
            }
    }

    Box(modifier = Modifier.height(180.dp).width(120.dp), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(64.dp), 
            color = colorResource(id = R.color.primaryLight).copy(alpha = 0.2f), 
            shape = RoundedCornerShape(16.dp)
        ) {}
        
        LazyColumn(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 58.dp)
        ) {
            items(count) { index ->
                val value = itemsList[index % size]
                val isSelected = value == current

                Box(modifier = Modifier.height(64.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = String.format(Locale.getDefault(), "%02d", value),
                        fontSize = if (isSelected) 36.sp else 24.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = if (isSelected) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.textSecondary).copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressSummary(taken: Int, total: Int) {
    Surface(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp).fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                progress = { if (total > 0) taken.toFloat() / total else 0f },
                modifier = Modifier.size(48.dp),
                color = colorResource(id = R.color.primaryMain),
                strokeWidth = 6.dp,
                trackColor = colorResource(id = R.color.surfaceLight)
            )
            Spacer(Modifier.width(20.dp))
            Column {
                Text(stringResource(R.string.progress_title), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                val statusText = stringResource(R.string.progress_status, taken, total)
                Text(statusText, color = colorResource(id = R.color.textSecondary), fontSize = 14.sp)
            }
        }
    }
}

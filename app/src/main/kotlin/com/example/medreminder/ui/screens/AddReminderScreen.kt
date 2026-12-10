package com.example.medreminder.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.*
import com.example.medreminder.R
import com.example.medreminder.ui.components.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReminderScreen(
    initialReminder: Reminder? = null,
    onSave: (id: Int, name: String, times: List<ReminderTime>, schedule: CustomSchedule, selectedDays: List<Int>, notificationType: NotificationType, soundName: String?, iconType: String, doctorNote: String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialReminder?.name ?: "") }
    var doctorNote by remember { mutableStateOf(initialReminder?.doctorNote ?: "") }
    var selectedIcon by remember { mutableStateOf(initialReminder?.iconType ?: "pill") }
    
    val times = remember { 
        mutableStateListOf<ReminderTime>().apply {
            if (initialReminder != null) addAll(initialReminder.times)
            else add(ReminderTime(0, 8, 0))
        }
    }
    var scheduleType by remember { mutableStateOf(initialReminder?.schedule ?: CustomSchedule.EVERY_DAY) }
    var selectedDays by remember { mutableStateOf(initialReminder?.selectedDays ?: emptyList()) }
    var notificationType by remember { mutableStateOf(initialReminder?.notificationType ?: NotificationType.NORMAL) }
    var selectedSound by remember { mutableStateOf<String?>(initialReminder?.soundName) }
    
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var showSheet by remember { mutableStateOf(false) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var editingTimeIndex by remember { mutableIntStateOf(-1) }
    var nameError by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colorResource(id = R.color.surfaceLight),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (initialReminder == null) "НОВОЕ НАЗНАЧЕНИЕ" else "РЕДАКТИРОВАНИЕ",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = colorResource(id = R.color.textPrimary)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                ),
                modifier = Modifier.shadow(1.dp)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            item {
                IconSelector(selectedIcon = selectedIcon, onIconSelected = { selectedIcon = it })
            }

            item {
                SectionHeader("ЧТО ПРИНИМАЕМ?")
                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        if (it.isNotBlank()) nameError = false
                    },
                    placeholder = { Text("Название (напр. Витамин C)", fontSize = 18.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    isError = nameError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = colorResource(id = R.color.primaryMain),
                        unfocusedBorderColor = Color.Transparent,
                        errorBorderColor = colorResource(id = R.color.accentError)
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
                )
            }

            item {
                SectionHeader("РЕКОМЕНДАЦИЯ / ДОЗИРОВКА")
                PremiumTextField(
                    label = "Заметка", 
                    value = doctorNote,
                    placeholder = "Напр. 1 таб. после еды"
                ) { doctorNote = it }
            }

            item {
                SectionHeader("ПЕРИОДИЧНОСТЬ")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SelectionButtons(
                            options = listOf(
                                CustomSchedule.EVERY_DAY to "Ежедневно",
                                CustomSchedule.EVERY_OTHER_DAY to "Через день",
                                CustomSchedule.CUSTOM_DAYS to "Выбрать дни"
                            ),
                            selectedOption = scheduleType,
                            onOptionSelected = { scheduleType = it }
                        )

                        if (scheduleType == CustomSchedule.CUSTOM_DAYS) {
                            Spacer(Modifier.height(20.dp))
                            DayPicker(
                                selectedDays = selectedDays,
                                onDaysSelected = { selectedDays = it }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader("ГРАФИК ПРИЕМА")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        times.forEachIndexed { index, time ->
                            TimeRow(
                                index = index,
                                time = time,
                                onClick = {
                                    editingTimeIndex = index
                                    showSheet = true
                                },
                                onDelete = {
                                    if (times.size > 1) times.removeAt(index)
                                }
                            )
                        }
                        
                        TextButton(
                            onClick = { 
                                editingTimeIndex = -1
                                showSheet = true
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Добавить время", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            item {
                NotificationIntensitySelector(
                    notificationType = notificationType,
                    onTypeSelected = { notificationType = it }
                )
            }

            if (notificationType == NotificationType.LOUD) {
                item {
                    SoundSelector(selectedSound = selectedSound, onClick = { showSoundDialog = true })
                }
            }

            item {
                Button(
                    onClick = { 
                        if (name.isBlank()) {
                            nameError = true
                            Toast.makeText(context, "Введите название препарата", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (scheduleType == CustomSchedule.CUSTOM_DAYS && selectedDays.isEmpty()) {
                            Toast.makeText(context, "Выберите дни приема", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        
                        onSave(
                            initialReminder?.id ?: 0, 
                            name.trim(), 
                            times.toList(), 
                            scheduleType, 
                            selectedDays, 
                            notificationType, 
                            if (notificationType == NotificationType.LOUD) selectedSound else null, 
                            selectedIcon, 
                            doctorNote.trim()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.primaryMain)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text(if (initialReminder == null) "СОЗДАТЬ НАПОМИНАНИЕ" else "СОХРАНИТЬ ИЗМЕНЕНИЯ", fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
            item { Spacer(Modifier.height(40.dp)) }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            TimePickerModern(
                initialHour = if (editingTimeIndex >= 0) times[editingTimeIndex].hour else 8,
                initialMinute = if (editingTimeIndex >= 0) times[editingTimeIndex].minute else 0,
                onTimeSelected = { h, m ->
                    if (editingTimeIndex >= 0) {
                        times[editingTimeIndex] = ReminderTime(times[editingTimeIndex].id, h, m)
                    } else {
                        times.add(ReminderTime(0, h, m))
                    }
                    scope.launch { sheetState.hide() }.invokeOnCompletion { showSheet = false }
                }
            )
        }
    }

    if (showSoundDialog) {
        SoundSelectionDialog(
            currentSound = selectedSound,
            onSoundSelected = { selectedSound = it },
            onDismiss = { showSoundDialog = false }
        )
    }
}

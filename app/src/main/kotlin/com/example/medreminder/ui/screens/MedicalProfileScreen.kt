package com.example.medreminder.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.*
import com.example.medreminder.R
import com.example.medreminder.ui.components.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MedicalProfileScreen(profile: MedicalProfileEntity?, onUpdate: (MedicalProfileEntity) -> Unit) {
    var isEditing by remember { mutableStateOf(profile == null || profile.fullName.isBlank()) }
    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var birthDate by remember(profile) { mutableStateOf(profile?.birthDate ?: "") }
    var bloodType by remember(profile) { mutableStateOf(profile?.bloodType ?: "O(I)+") }
    var gender by remember(profile) { mutableStateOf(profile?.gender ?: "Мужской") }
    var weight by remember(profile) { mutableStateOf(profile?.weight ?: "70") }
    var height by remember(profile) { mutableStateOf(profile?.height ?: "170") }
    var allergies by remember(profile) { mutableStateOf(profile?.allergies ?: "") }
    var chronicDiseases by remember(profile) { mutableStateOf(profile?.chronicDiseases ?: "") }
    var emergencyContact by remember(profile) { mutableStateOf(profile?.emergencyContact ?: "") }
    var emergencyContactName by remember(profile) { mutableStateOf(profile?.emergencyContactName ?: "") }

    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        HistoryCalendarDialog(
            initialDate = if (birthDate.isNotBlank()) {
                val cal = Calendar.getInstance()
                try {
                    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    cal.time = sdf.parse(birthDate)!!
                    cal
                } catch (_: Exception) { Calendar.getInstance() }
            } else Calendar.getInstance(),
            reminders = emptyList(),
            history = emptyList(),
            onDateSelected = { 
                val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                birthDate = sdf.format(it.time)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { LargeHeader(stringResource(R.string.header_profile)) }

        if (!isEditing && profile != null) {
            item {
                Column(modifier = Modifier.padding(horizontal = 28.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.medical_card_title), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        }
                    }
                    Text(stringResource(R.string.medical_card_subtitle), fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))
                }
            }

            item {
                Surface(
                    modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(28.dp)) {
                        ProfileInfoRow(stringResource(R.string.label_fio), profile.fullName)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 1.dp)
                        ProfileInfoRow(stringResource(R.string.label_birth_date), profile.birthDate)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 1.dp)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) { ProfileInfoRow(stringResource(R.string.label_gender), profile.gender) }
                            Column(Modifier.weight(1f)) { ProfileInfoRow(stringResource(R.string.label_blood_type), profile.bloodType) }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 1.dp)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) { ProfileInfoRow(stringResource(R.string.label_weight), "${profile.weight} кг") }
                            Column(Modifier.weight(1f)) { ProfileInfoRow(stringResource(R.string.label_height), "${profile.height} см") }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                ) {
                    Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(stringResource(R.string.emergency_contact_label), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
                            Text(profile.emergencyContact.ifBlank { stringResource(R.string.not_set) }, fontSize = 24.sp, fontWeight = FontWeight.Black)
                            if(profile.emergencyContactName.isNotBlank()) Text(profile.emergencyContactName, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            if (profile.allergies.isNotBlank() || profile.chronicDiseases.isNotBlank()) {
                item {
                    Column(Modifier.padding(horizontal = 28.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Text("ОСОБЕННОСТИ", fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        if (profile.allergies.isNotBlank()) ProfileInfoRow(stringResource(R.string.label_allergies), profile.allergies)
                        if (profile.chronicDiseases.isNotBlank()) ProfileInfoRow(stringResource(R.string.label_diseases), profile.chronicDiseases)
                    }
                }
            }
        } else {
            item {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(stringResource(R.string.edit_profile_title), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.edit_profile_subtitle), fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))

                    PremiumTextField(stringResource(R.string.label_fio), fullName) { fullName = it }
                    
                    Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                        PremiumTextField(
                            label = stringResource(R.string.label_birth_date),
                            value = birthDate,
                            placeholder = "Выберите дату",
                            onValueChange = {},
                            enabled = false
                        )
                    }

                    Text(stringResource(R.string.label_gender), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    GenderToggle(gender) { gender = it }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.label_weight), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                            WheelPickerString((30..200).map { it.toString() }, weight) { weight = it }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.label_height), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, bottom = 4.dp))
                            WheelPickerString((100..250).map { it.toString() }, height) { height = it }
                        }
                    }

                    Text(stringResource(R.string.label_blood_type), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    BloodTypePicker(bloodType) { bloodType = it }
                    
                    Column {
                        PremiumTextField(stringResource(R.string.label_allergies), allergies) { allergies = it }
                        SuggestionRow(listOf("Нет", "Пыльца", "Домашняя пыль", "Шерсть")) { allergies = if (allergies == "Нет" || allergies.isBlank()) it else "$allergies, $it" }
                    }

                    Column {
                        PremiumTextField(stringResource(R.string.label_diseases), chronicDiseases) { chronicDiseases = it }
                        SuggestionRow(listOf("Нет", "Гипертония", "Сахарный диабет", "Астма")) { chronicDiseases = if (chronicDiseases == "Нет" || chronicDiseases.isBlank()) it else "$chronicDiseases, $it" }
                    }

                    Text(stringResource(R.string.emergency_contact_label), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    PremiumTextField(
                        label = stringResource(R.string.label_phone), 
                        value = emergencyContact, 
                        keyboardType = KeyboardType.Number,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() || char == '+' }) emergencyContact = it 
                        }
                    )
                    PremiumTextField(stringResource(R.string.label_relation), emergencyContactName) { emergencyContactName = it }

                    Button(
                        onClick = {
                            onUpdate(MedicalProfileEntity(id=profile?.id?:1, fullName=fullName, birthDate=birthDate, bloodType=bloodType, allergies=allergies, chronicDiseases=chronicDiseases, weight=weight, height=height, gender=gender, emergencyContact=emergencyContact, emergencyContactName=emergencyContactName))
                            isEditing = false
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(stringResource(R.string.btn_save_profile), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    
                    if (profile != null && profile.fullName.isNotBlank()) {
                        TextButton(onClick = { isEditing = false }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.btn_cancel))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(140.dp)) }
    }
}

package com.example.medreminder.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.*
import com.example.medreminder.R
import com.example.medreminder.ui.components.*

@Composable
fun MainScreen(
    reminders: List<Reminder>,
    medicalProfile: MedicalProfileEntity?,
    wellBeingEntries: List<WellBeingEntity>,
    history: List<ReminderHistoryEntity>,
    onAddReminder: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onDeleteReminder: (Reminder) -> Unit,
    onToggleReminder: (Reminder) -> Unit,
    onUpdateProfile: (MedicalProfileEntity) -> Unit,
    onAddWellBeing: (Int, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = colorResource(id = R.color.surfaceLight),
        bottomBar = {
            MainBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = onAddReminder,
                    containerColor = colorResource(id = R.color.primaryMain),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    elevation = FloatingActionButtonDefaults.elevation(8.dp),
                    modifier = Modifier.padding(bottom = 0.dp).height(64.dp) 
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_add), fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                (fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f)) togetherWith fadeOut(animationSpec = tween(200))
            },
            modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
            label = "tabs"
        ) { targetTab ->
            when (targetTab) {
                0 -> ReminderListTab(
                    reminders = reminders,
                    medicalProfile = medicalProfile,
                    wellBeingEntries = wellBeingEntries,
                    onGoToProfile = { selectedTab = 3 },
                    onEdit = onEditReminder,
                    onDelete = onDeleteReminder,
                    onToggle = onToggleReminder
                )
                1 -> PlanScreen(reminders, history)
                2 -> WellBeingScreen(wellBeingEntries, onAddWellBeing)
                3 -> MedicalProfileScreen(medicalProfile, onUpdateProfile)
            }
        }
    }
}

@Composable
fun ReminderListTab(
    reminders: List<Reminder>,
    medicalProfile: MedicalProfileEntity?,
    wellBeingEntries: List<WellBeingEntity>,
    onGoToProfile: () -> Unit,
    onEdit: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
    onToggle: (Reminder) -> Unit
) {
    val lastWellBeing = wellBeingEntries.sortedByDescending { it.timestamp }.firstOrNull()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { LargeHeader(stringResource(R.string.header_my_meds)) }
        
        item { DailyAdviceCard(medicalProfile, lastWellBeing) }

        if (medicalProfile == null || medicalProfile.fullName.isBlank()) {
            item {
                ProfilePromptCard(onGoToProfile)
            }
        }

        if (reminders.isEmpty()) {
            item { EmptyState() }
        } else {
            items(reminders, key = { it.id }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onEdit = { onEdit(reminder) },
                    onDelete = { onDelete(reminder) },
                    onToggle = { onToggle(reminder) }
                )
            }
        }
        item { Spacer(Modifier.height(140.dp)) }
    }
}

package com.example.medreminder.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

@Composable
fun MainBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Surface(
            modifier = Modifier
                .height(72.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(36.dp),
            color = Color.White.copy(alpha = 0.95f),
            border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.3f)),
            shadowElevation = 15.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val navItems = listOf(
                    Triple(0, Icons.Default.Home, stringResource(R.string.nav_take)),
                    Triple(1, Icons.AutoMirrored.Filled.List, stringResource(R.string.nav_plan)),
                    Triple(2, Icons.Default.Favorite, stringResource(R.string.nav_assess)),
                    Triple(3, Icons.Default.Person, stringResource(R.string.nav_profile))
                )

                navItems.forEach { (index, icon, label) ->
                    val isSelected = selectedTab == index
                    val iconSize by animateDpAsState(if (isSelected) 30.dp else 24.dp, label = "size")
                    
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable { onTabSelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) colorResource(id = R.color.primaryMain) else colorResource(id = R.color.textSecondary).copy(alpha = 0.4f),
                                modifier = Modifier.size(iconSize)
                            )
                            if (isSelected) {
                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colorResource(id = R.color.primaryMain))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilePromptCard(onGoToProfile: () -> Unit) {
    Surface(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colorResource(id = R.color.primaryMain),
        onClick = onGoToProfile
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.fill_profile_title), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fill_profile_subtitle), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
        }
    }
}

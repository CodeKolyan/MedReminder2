package com.example.medreminder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medreminder.AdviceManager
import com.example.medreminder.MedicalProfileEntity
import com.example.medreminder.R
import com.example.medreminder.WellBeingEntity

@Composable
fun LargeHeader(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 40.dp, bottom = 16.dp).statusBarsPadding()) {
        Text(
            text = title,
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            color = colorResource(id = R.color.textPrimary),
            letterSpacing = (-1).sp
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.textSecondary).copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun DailyAdviceCard(profile: MedicalProfileEntity?, lastWellBeing: WellBeingEntity?) {
    val advice = remember(profile, lastWellBeing) {
        AdviceManager.getAdvice(profile, lastWellBeing)
    }

    Surface(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = colorResource(id = R.color.primaryMain),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = stringResource(R.string.advice_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.textPrimary)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = advice,
                    fontSize = 14.sp,
                    color = colorResource(id = R.color.textSecondary),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(colorResource(id = R.color.surfaceLight).copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) { 
            Text("💊", fontSize = 80.sp) 
        }
        Spacer(Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.empty_list),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(id = R.color.textPrimary)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_list_hint),
            fontSize = 16.sp,
            color = colorResource(id = R.color.textSecondary),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}

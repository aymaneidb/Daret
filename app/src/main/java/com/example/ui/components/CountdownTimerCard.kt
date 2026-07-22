package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.EventCountdownCalculator
import com.example.util.UrgencyLevel
import com.example.util.rememberEventCountdown

@Composable
fun CountdownTimerCard(
    eventDate: String, // YYYY-MM-DD
    eventTime: String, // HH:mm
    modifier: Modifier = Modifier
) {
    val countdownState = rememberEventCountdown(eventDate = eventDate, eventTime = eventTime)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = countdownState.containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, countdownState.borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = countdownState.badgeIcon,
                        contentDescription = "Countdown",
                        tint = countdownState.contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Prochain événement :",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = countdownState.contentColor.copy(alpha = 0.8f)
                            )
                        )
                        Text(
                            text = countdownState.badgeLabel,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = countdownState.contentColor
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TimeBox(
                        value = countdownState.days.toString(),
                        label = "J",
                        bgColor = if (countdownState.isUrgentRsvp) TerracottaPrimary else DeepGreenPrimary
                    )
                    Text(":", color = countdownState.contentColor, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterVertically))
                    TimeBox(
                        value = countdownState.hours.toString().padStart(2, '0'),
                        label = "H",
                        bgColor = if (countdownState.isUrgentRsvp) TerracottaPrimary else DeepGreenPrimary
                    )
                    Text(":", color = countdownState.contentColor, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterVertically))
                    TimeBox(
                        value = countdownState.minutes.toString().padStart(2, '0'),
                        label = "M",
                        bgColor = if (countdownState.isUrgentRsvp) TerracottaPrimary else DeepGreenPrimary
                    )
                }
            }

            if (countdownState.isUrgentRsvp) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = countdownState.borderColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🚨 ${countdownState.badgeSubtitle}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = countdownState.contentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeBox(
    value: String,
    label: String,
    bgColor: Color = SaffronGold
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        Text(
            text = label,
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}


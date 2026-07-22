package com.example.util

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

enum class UrgencyLevel {
    CRITICAL_24H, // Within 24 hours (Urgent RSVP, Red/Terracotta)
    URGENT_48H,   // Within 48 hours (Warning RSVP, Saffron/Gold)
    TODAY,        // Occurring today (Green/Primary)
    UPCOMING,     // 3+ days away (Sand/Muted)
    PAST          // Past event
}

data class EventCountdownState(
    val days: Long = 0,
    val hours: Long = 0,
    val minutes: Long = 0,
    val totalHours: Long = 0,
    val totalMinutes: Long = 0,
    val isPast: Boolean = false,
    val isToday: Boolean = false,
    val isWithin48Hours: Boolean = false,
    val isWithin24Hours: Boolean = false,
    val isUrgentRsvp: Boolean = false,
    val urgencyLevel: UrgencyLevel = UrgencyLevel.UPCOMING,
    val badgeLabel: String = "",
    val badgeSubtitle: String = "",
    val badgeIcon: ImageVector = Icons.Default.CalendarToday,
    val containerColor: Color = SandContainer,
    val contentColor: Color = SandOnContainer,
    val borderColor: Color = BorderLight
)

object EventCountdownCalculator {

    fun calculate(eventDate: String, eventTime: String): EventCountdownState {
        try {
            val moroccoTimeZone = TimeZone.getTimeZone("Africa/Casablanca")
            val eventCal = Calendar.getInstance(moroccoTimeZone)
            val dateParts = eventDate.split("-")
            val timeParts = eventTime.split(":")

            if (dateParts.size != 3 || timeParts.size < 2) {
                return EventCountdownState(badgeLabel = "Date non valide")
            }

            val year = dateParts[0].toInt()
            val month = dateParts[1].toInt() - 1
            val day = dateParts[2].toInt()
            val hour = timeParts[0].toInt()
            val minute = timeParts[1].toInt()

            eventCal.set(year, month, day, hour, minute, 0)
            eventCal.set(Calendar.MILLISECOND, 0)

            val nowCal = Calendar.getInstance(moroccoTimeZone)
            val diffMs = eventCal.timeInMillis - nowCal.timeInMillis

            // Today check
            val isToday = nowCal.get(Calendar.YEAR) == year &&
                    nowCal.get(Calendar.DAY_OF_YEAR) == eventCal.get(Calendar.DAY_OF_YEAR)

            if (diffMs <= 0) {
                return EventCountdownState(
                    isPast = true,
                    urgencyLevel = UrgencyLevel.PAST,
                    badgeLabel = "✓ Terminé",
                    badgeSubtitle = "Réception clôturée",
                    badgeIcon = Icons.Default.CheckCircle,
                    containerColor = CreamSurfaceVariant,
                    contentColor = TextMuted,
                    borderColor = BorderLight
                )
            }

            val totalMinutes = diffMs / (1000 * 60)
            val totalHours = diffMs / (1000 * 60 * 60)
            val days = diffMs / (1000 * 60 * 60 * 24)
            val hours = (diffMs / (1000 * 60 * 60)) % 24
            val minutes = (diffMs / (1000 * 60)) % 60

            val isWithin24h = totalHours in 0..23
            val isWithin48h = totalHours in 0..47

            return when {
                isToday -> {
                    val label = if (totalHours > 0) "🟢 Aujourd'hui dans ${totalHours}h${minutes}m" else "🟢 Aujourd'hui à $eventTime !"
                    EventCountdownState(
                        days = 0, hours = hours, minutes = minutes,
                        totalHours = totalHours, totalMinutes = totalMinutes,
                        isToday = true, isWithin48Hours = true, isWithin24Hours = true, isUrgentRsvp = true,
                        urgencyLevel = UrgencyLevel.TODAY,
                        badgeLabel = label,
                        badgeSubtitle = "RSVP URGENT : Le repas a lieu aujourd'hui !",
                        badgeIcon = Icons.Default.Celebration,
                        containerColor = DeepGreenContainer,
                        contentColor = DeepGreenPrimary,
                        borderColor = DeepGreenPrimary
                    )
                }

                isWithin24h -> {
                    EventCountdownState(
                        days = days, hours = hours, minutes = minutes,
                        totalHours = totalHours, totalMinutes = totalMinutes,
                        isWithin48Hours = true, isWithin24Hours = true, isUrgentRsvp = true,
                        urgencyLevel = UrgencyLevel.CRITICAL_24H,
                        badgeLabel = "⚡ RSVP Urgent : Dans ${totalHours}h ${minutes}m",
                        badgeSubtitle = "Moins de 24h restantes pour confirmer votre présence et vos accompagnateurs !",
                        badgeIcon = Icons.Default.PriorityHigh,
                        containerColor = TerracottaContainer,
                        contentColor = TerracottaPrimary,
                        borderColor = TerracottaPrimary
                    )
                }

                isWithin48h -> {
                    EventCountdownState(
                        days = days, hours = hours, minutes = minutes,
                        totalHours = totalHours, totalMinutes = totalMinutes,
                        isWithin48Hours = true, isWithin24Hours = false, isUrgentRsvp = true,
                        urgencyLevel = UrgencyLevel.URGENT_48H,
                        badgeLabel = "⏰ Rappel RSVP : Dans ${days}j ${hours}h",
                        badgeSubtitle = "Repas dans moins de 48 heures. Merci de valider votre statut RSVP.",
                        badgeIcon = Icons.Default.AccessTime,
                        containerColor = SaffronContainer,
                        contentColor = SaffronOnContainer,
                        borderColor = SaffronGold
                    )
                }

                else -> {
                    EventCountdownState(
                        days = days, hours = hours, minutes = minutes,
                        totalHours = totalHours, totalMinutes = totalMinutes,
                        isWithin48Hours = false, isWithin24Hours = false, isUrgentRsvp = false,
                        urgencyLevel = UrgencyLevel.UPCOMING,
                        badgeLabel = "📅 Dans ${days} jours",
                        badgeSubtitle = "Repas programmé pour le $eventDate à $eventTime",
                        badgeIcon = Icons.Default.CalendarToday,
                        containerColor = SandContainer,
                        contentColor = SandOnContainer,
                        borderColor = BorderLight
                    )
                }
            }
        } catch (e: Exception) {
            return EventCountdownState(
                days = 3, hours = 12, minutes = 0, totalHours = 84,
                badgeLabel = "📅 Prochainement",
                badgeSubtitle = "$eventDate à $eventTime"
            )
        }
    }
}

@Composable
fun rememberEventCountdown(eventDate: String, eventTime: String): EventCountdownState {
    var state by remember(eventDate, eventTime) {
        mutableStateOf(EventCountdownCalculator.calculate(eventDate, eventTime))
    }

    LaunchedEffect(eventDate, eventTime) {
        while (true) {
            state = EventCountdownCalculator.calculate(eventDate, eventTime)
            delay(15000L) // Background recalculation loop every 15 seconds
        }
    }

    return state
}

@Composable
fun EventCountdownBadge(
    eventDate: String,
    eventTime: String,
    modifier: Modifier = Modifier,
    showFullSubtitle: Boolean = false,
    compactMode: Boolean = false
) {
    val countdownState = rememberEventCountdown(eventDate = eventDate, eventTime = eventTime)

    // Pulse animation for urgent RSVP (< 48h)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (countdownState.isUrgentRsvp) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    if (compactMode) {
        Surface(
            modifier = modifier.scale(if (countdownState.isUrgentRsvp) scalePulse else 1f),
            shape = RoundedCornerShape(10.dp),
            color = countdownState.containerColor,
            border = androidx.compose.foundation.BorderStroke(1.dp, countdownState.borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = countdownState.badgeIcon,
                    contentDescription = null,
                    tint = countdownState.contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = countdownState.badgeLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = countdownState.contentColor
                )
            }
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .scale(if (countdownState.isUrgentRsvp) scalePulse else 1f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = countdownState.containerColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, countdownState.borderColor)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = countdownState.badgeIcon,
                            contentDescription = null,
                            tint = countdownState.contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = countdownState.badgeLabel,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = countdownState.contentColor
                        )
                    }

                    if (countdownState.isUrgentRsvp) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (countdownState.urgencyLevel == UrgencyLevel.CRITICAL_24H) TerracottaPrimary else SaffronGold
                        ) {
                            Text(
                                text = "RSVP URGENT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (showFullSubtitle && countdownState.badgeSubtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = countdownState.badgeSubtitle,
                        fontSize = 11.sp,
                        color = countdownState.contentColor.copy(alpha = 0.9f),
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun UrgentRsvpBanner(
    eventTitle: String,
    eventDate: String,
    eventTime: String,
    onRsvpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val countdownState = rememberEventCountdown(eventDate = eventDate, eventTime = eventTime)

    // Only display if urgent RSVP (< 48h) or today
    if (!countdownState.isUrgentRsvp && !countdownState.isToday) return

    val infiniteTransition = rememberInfiniteTransition(label = "bannerPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (countdownState.urgencyLevel == UrgencyLevel.CRITICAL_24H || countdownState.urgencyLevel == UrgencyLevel.TODAY)
                TerracottaPrimary.copy(alpha = pulseAlpha)
            else
                SaffronGold.copy(alpha = pulseAlpha)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PriorityHigh,
                    contentDescription = "Urgent RSVP",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = countdownState.badgeLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                    Text(
                        text = "$eventTitle — Confirmez votre présence !",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.95f),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onRsvpClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "RSVP ➔",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (countdownState.urgencyLevel == UrgencyLevel.CRITICAL_24H) TerracottaPrimary else TextDark
                )
            }
        }
    }
}

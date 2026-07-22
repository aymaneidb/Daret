package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Attendance
import com.example.data.model.Event
import com.example.data.model.User
import com.example.ui.theme.*

/**
 * Clean, list-based dashboard component that displays upcoming Moroccan dining gatherings
 * with date, host name, location, and guest status.
 */
@Composable
fun MainEventDashboard(
    events: List<Event>,
    users: List<User>,
    allAttendance: List<Attendance> = emptyList(),
    currentUserId: Long = 1L,
    onToggleRsvp: (eventId: Long, response: String) -> Unit = { _, _ -> },
    onSelectEvent: (Event) -> Unit,
    onShareEvent: (Event) -> Unit,
    onOpenLocation: (Event) -> Unit,
    onScheduleNewEvent: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val upcomingEvents = events
        .filter { it.status == "confirmed" || it.status == "draft" || it.status == "postponed" }
        .sortedBy { it.date }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CreamSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Dashboard Component Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = TerracottaContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.RestaurantMenu,
                                contentDescription = null,
                                tint = TerracottaPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Prochains Rassemblements",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Text(
                            text = "Tables d'hôte & Repas morocains",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                // Count Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepGreenContainer
                ) {
                    Text(
                        text = "${upcomingEvents.size} à venir",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreenPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (upcomingEvents.isEmpty()) {
                // Empty state card when no upcoming events
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SandContainer.copy(alpha = 0.5f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = null,
                            tint = SaffronGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Aucun rassemblement prévu pour l'instant",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextDark
                        )
                        Text(
                            text = "Le prochain hôte dans la rotation peut programmer un repas.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        if (onScheduleNewEvent != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onScheduleNewEvent,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Programmer un repas", fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                // List-based layout for upcoming events
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    upcomingEvents.forEach { event ->
                        val host = users.firstOrNull { it.id == event.hostUserId }
                        val coHost = event.coHostUserId?.let { id -> users.firstOrNull { it.id == id } }
                        GatheringListItem(
                            event = event,
                            host = host,
                            coHost = coHost,
                            allAttendance = allAttendance,
                            currentUserId = currentUserId,
                            onToggleRsvp = onToggleRsvp,
                            onClick = { onSelectEvent(event) },
                            onShare = { onShareEvent(event) },
                            onOpenMap = { onOpenLocation(event) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GatheringListItem(
    event: Event,
    host: User?,
    coHost: User? = null,
    allAttendance: List<Attendance> = emptyList(),
    currentUserId: Long = 1L,
    onToggleRsvp: (eventId: Long, response: String) -> Unit = { _, _ -> },
    onClick: () -> Unit,
    onShare: () -> Unit,
    onOpenMap: () -> Unit
) {
    val eventAttendances = allAttendance.filter { it.eventId == event.id }
    val goingCount = eventAttendances.filter { it.response == "attending" }.sumOf { 1 + it.additionalGuests }
    val notGoingCount = eventAttendances.count { it.response == "declined" }
    val myAttendance = eventAttendances.firstOrNull { it.userId == currentUserId }
    val myResponse = myAttendance?.response

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.8f)),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: Date Pill & Event Type Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Styled Date Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = TerracottaPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${event.date} à ${event.startTime}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TerracottaPrimary
                    )
                }

                // Event Type Tag
                val typeLabel = when (event.eventType) {
                    "dinner" -> "🌙 Dîner"
                    "lunch" -> "☀️ Déjeuner / Couscous"
                    "brunch" -> "🥐 Brunch"
                    "barbecue" -> "🔥 Chwa"
                    "tea" -> "🫖 Thé & Pâtisseries"
                    else -> "🍽️ Repas"
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SandContainer
                ) {
                    Text(
                        text = typeLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Event Title
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Details: Host & Location
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Host info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(DeepGreenPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (host?.fullName ?: "H").take(2).uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        if (coHost != null) {
                            Spacer(modifier = Modifier.width((-6).dp))
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(TerracottaPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = coHost.fullName.take(2).uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = if (coHost != null) "Hôtes (Co-org.)" else "Hôte",
                            fontSize = 9.sp,
                            color = TextMuted
                        )
                        Text(
                            text = if (coHost != null) "${host?.fullName ?: ""} & ${coHost.fullName}" else host?.fullName ?: "Non assigné",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Location info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = DeepGreenSecondary,
                        modifier = Modifier.size(16.dp)
                    )

                    Column {
                        Text(
                            text = "Lieu",
                            fontSize = 9.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "${event.venueName} (${event.address})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // RSVP Section: Live Counts & Toggle Buttons
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SandContainer.copy(alpha = 0.6f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Counts Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HowToReg,
                                contentDescription = null,
                                tint = DeepGreenPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Réponses RSVP :",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }

                        // Counts Badges
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Going Count
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DeepGreenContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = DeepGreenPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "$goingCount Confirmé${if (goingCount > 1) "s" else ""}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepGreenPrimary
                                    )
                                }
                            }

                            // Not Going Count
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TerracottaContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = TerracottaPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "$notGoingCount Décliné${if (notGoingCount > 1) "s" else ""}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TerracottaPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Simple RSVP Toggle Buttons (Going / Not Going)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isAttending = myResponse == "attending"
                        val isDeclined = myResponse == "declined"

                        // Going Button
                        Button(
                            onClick = { onToggleRsvp(event.id, if (isAttending) "pending" else "attending") },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAttending) DeepGreenPrimary else Color.White,
                                contentColor = if (isAttending) Color.White else DeepGreenPrimary
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isAttending) DeepGreenPrimary else DeepGreenPrimary.copy(alpha = 0.4f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAttending) Icons.Default.CheckCircle else Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isAttending) "J'y vais ✓" else "J'y vais",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Not Going Button
                        Button(
                            onClick = { onToggleRsvp(event.id, if (isDeclined) "pending" else "declined") },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDeclined) TerracottaPrimary else Color.White,
                                contentColor = if (isDeclined) Color.White else TerracottaPrimary
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isDeclined) TerracottaPrimary else TerracottaPrimary.copy(alpha = 0.4f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDeclined) Icons.Default.Cancel else Icons.Default.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isDeclined) "Pas disponible ✗" else "Pas disponible",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Voir Détails & RSVP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onOpenMap,
                    modifier = Modifier.wrapContentWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepGreenSecondary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(DeepGreenSecondary)
                    )
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Carte", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.wrapContentWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFFE8F5E9),
                        contentColor = Color(0xFF128C7E)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25D366))
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Partager sur WhatsApp",
                        tint = Color(0xFF25D366),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF128C7E))
                }
            }
        }
    }
}

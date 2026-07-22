package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Event
import com.example.data.model.User
import com.example.util.EventCountdownBadge
import com.example.util.EventCountdownCalculator
import com.example.ui.theme.*

@Composable
fun EventItemCard(
    event: Event,
    host: User?,
    coHost: User? = null,
    dishesNames: List<String>,
    confirmedCount: Int,
    isAdminMode: Boolean,
    onViewInvitation: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onOpenMaps: () -> Unit,
    onEditEvent: () -> Unit,
    onDuplicateEvent: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onDeleteEvent: () -> Unit,
    onSuggestDish: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showMenuDropdown by remember { mutableStateOf(false) }

    val (statusLabel, statusBg, statusFg) = when (event.status) {
        "completed" -> Triple("Terminé", DeepGreenContainer, DeepGreenSecondary)
        "confirmed" -> Triple("Confirmé", TerracottaContainer, TerracottaPrimary)
        "draft" -> Triple("Brouillon", CreamSurfaceVariant, TextMuted)
        "postponed" -> Triple("Reporté", SaffronContainer, SaffronOnContainer)
        "cancelled" -> Triple("Annulé", Color(0xFFFFEBEE), Color(0xFFC62828))
        else -> Triple(event.status, CreamSurfaceVariant, TextDark)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CreamSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Event Header image banner if available
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        color = TerracottaContainer
                    )
            ) {
                // Banner Image
                val imageResId = when (event.coverImage) {
                    "img_moroccan_feast_hero_1784670818414" -> R.drawable.img_moroccan_feast_hero_1784670818414
                    "img_pastilla_poulet_1784670828596" -> R.drawable.img_pastilla_poulet_1784670828596
                    "img_tajine_pruneaux_1784670838866" -> R.drawable.img_tajine_pruneaux_1784670838866
                    else -> R.drawable.img_moroccan_feast_hero_1784670818414
                }

                androidx.compose.foundation.Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = "Event Cover",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark overlay gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )

                // Status & < 48h Urgent Notification Badges Top Left
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusBg
                    ) {
                        Text(
                            text = statusLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    val countdownState = EventCountdownCalculator.calculate(event.date, event.startTime)
                    if (countdownState.isWithin48Hours && !countdownState.isPast && event.status != "completed" && event.status != "cancelled") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = TerracottaPrimary
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PriorityHigh,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "⚡ < 48h RSVP",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Actions Menu Top Right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    IconButton(
                        onClick = { showMenuDropdown = true },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.85f))
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = TextDark)
                    }

                    DropdownMenu(
                        expanded = showMenuDropdown,
                        onDismissRequest = { showMenuDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Voir l'invitation") },
                            onClick = { showMenuDropdown = false; onViewInvitation() },
                            leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Partager sur WhatsApp") },
                            onClick = { showMenuDropdown = false; onShareWhatsApp() },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) }
                        )
                        if (onSuggestDish != null) {
                            DropdownMenuItem(
                                text = { Text("Proposer un plat 💡") },
                                onClick = { showMenuDropdown = false; onSuggestDish() },
                                leadingIcon = { Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = TerracottaPrimary) }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Dupliquer") },
                            onClick = { showMenuDropdown = false; onDuplicateEvent() },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) }
                        )

                        if (isAdminMode) {
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Modifier l'événement") },
                                onClick = { showMenuDropdown = false; onEditEvent() },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                            )
                            if (event.status != "completed") {
                                DropdownMenuItem(
                                    text = { Text("Marquer comme Terminé") },
                                    onClick = { showMenuDropdown = false; onUpdateStatus("completed") },
                                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = DeepGreenSecondary) }
                                )
                            }
                            if (event.status != "postponed") {
                                DropdownMenuItem(
                                    text = { Text("Reporter") },
                                    onClick = { showMenuDropdown = false; onUpdateStatus("postponed") },
                                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = SaffronGold) }
                                )
                            }
                            if (event.status != "cancelled") {
                                DropdownMenuItem(
                                    text = { Text("Annuler") },
                                    onClick = { showMenuDropdown = false; onUpdateStatus("cancelled") },
                                    leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null, tint = Color.Red) }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Supprimer", color = Color.Red) },
                                onClick = { showMenuDropdown = false; onDeleteEvent() },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) }
                            )
                        }
                    }
                }

                // Event Title Bottom Overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Event Details Body
            Column(modifier = Modifier.padding(16.dp)) {
                if (event.status != "completed" && event.status != "cancelled") {
                    EventCountdownBadge(
                        eventDate = event.date,
                        eventTime = event.startTime,
                        compactMode = true,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                // Host & Co-host row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TerracottaContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (host?.fullName ?: "Hôte").take(2).uppercase(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TerracottaPrimary
                            )
                        }

                        if (coHost != null) {
                            Spacer(modifier = Modifier.width((-8).dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(DeepGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = coHost.fullName.take(2).uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepGreenPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        val hostLabel = if (coHost != null) {
                            "Hôtes : ${host?.fullName ?: "Non assigné"} & ${coHost.fullName}"
                        } else {
                            "Hôte : ${host?.fullName ?: "Non assigné"}"
                        }

                        Text(
                            text = hostLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Type : ${event.eventType.replaceFirstChar { it.uppercase() }}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            if (coHost != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DeepGreenContainer
                                ) {
                                    Text(
                                        text = "🤝 Co-organisation",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Date, Time & Venue info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Event, contentDescription = null, tint = TerracottaPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "${event.date} à ${event.startTime}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextDark)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.People, contentDescription = null, tint = DeepGreenSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "$confirmedCount confirmés", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextDark)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${event.venueName} (${event.address})",
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }

                    TextButton(onClick = onOpenMaps) {
                        Icon(Icons.Default.Map, contentDescription = "Maps", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("GPS", fontSize = 11.sp)
                    }
                }

                // Dishes tags preview
                if (dishesNames.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "🍽️ Menu : ${dishesNames.joinToString(", ")}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TerracottaPrimary,
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onViewInvitation,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voir invitation", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onShareWhatsApp,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFE8F5E9),
                            contentColor = Color(0xFF128C7E)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25D366)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Partager sur WhatsApp",
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Partager WhatsApp",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF128C7E)
                        )
                    }
                }

                if (onSuggestDish != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = onSuggestDish,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = SandAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Suggérer un plat marocain à l'hôte 💡", fontSize = 12.sp, color = DeepGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

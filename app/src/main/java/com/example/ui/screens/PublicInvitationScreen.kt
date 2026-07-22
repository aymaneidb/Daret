package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.components.CountdownTimerCard
import com.example.util.EventCountdownBadge
import com.example.util.EventCountdownCalculator
import com.example.ui.theme.*

@Composable
fun PublicInvitationScreen(
    eventSlug: String,
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val event = uiState.selectedEventForInvitation
    val host = uiState.users.firstOrNull { it.id == event?.hostUserId }
    val coHost = event?.coHostUserId?.let { id -> uiState.users.firstOrNull { it.id == id } }
    val selectedDishes = uiState.selectedEventDishes
    val attendances = uiState.selectedEventAttendance

    // Current user's selected response form
    var selectedUserId by remember { mutableLongStateOf(uiState.users.firstOrNull()?.id ?: 1L) }
    var userResponse by remember { mutableStateOf("present") }
    var additionalGuests by remember { mutableIntStateOf(0) }
    var dietaryNote by remember { mutableStateOf("") }
    var guestMessage by remember { mutableStateOf("") }
    var showSuccessToast by remember { mutableStateOf(false) }

    LaunchedEffect(eventSlug) {
        viewModel.loadEventBySlug(eventSlug)
    }

    if (event == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(CreamBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = TerracottaPrimary)
        }
        return
    }

    val presentCount = attendances.count { it.response == "present" }
    val absentCount = attendances.count { it.response == "absent" }
    val maybeCount = attendances.count { it.response == "maybe" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // Hero Celebratory Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_moroccan_feast_hero_1784670818414),
                    contentDescription = "Moroccan Feast",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "✨ DARET FOOD – INVITATION ✨",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = SandAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }

        // Host Invitation Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-20).dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Host & Co-host Avatars
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(TerracottaContainer)
                                .border(3.dp, TerracottaPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (host?.fullName ?: "H").take(2).uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TerracottaPrimary
                                )
                            )
                        }

                        if (coHost != null) {
                            Spacer(modifier = Modifier.width((-16).dp))
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(DeepGreenContainer)
                                    .border(3.dp, DeepGreenPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = coHost.fullName.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DeepGreenPrimary
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Salam les amis 👋",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = SaffronGold,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val hostsText = if (coHost != null) {
                        "C'est au tour de ${host?.fullName ?: ""} & ${coHost.fullName} (Co-organisation) de nous recevoir !"
                    } else {
                        "C'est au tour de ${host?.fullName ?: "notre ami"} de nous recevoir !"
                    }

                    Text(
                        text = hostsText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val countdown = EventCountdownCalculator.calculate(event.date, event.startTime)
                    if (countdown.isWithin48Hours && !countdown.isPast) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = TerracottaContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, TerracottaPrimary)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PriorityHigh,
                                    contentDescription = null,
                                    tint = TerracottaPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "🚨 RAPPEL RSVP IMMINENT (< 48H)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TerracottaPrimary
                                    )
                                    Text(
                                        text = "Ce repas a lieu dans moins de 48 heures. Pensez à valider votre réponse ci-dessous !",
                                        fontSize = 11.sp,
                                        color = TextDark
                                    )
                                }
                            }
                        }
                    }

                    CountdownTimerCard(
                        eventDate = event.date,
                        eventTime = event.startTime
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Date & Location Info Cards
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CreamSurfaceVariant)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Event, contentDescription = null, tint = TerracottaPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Date : ${event.date} à ${event.startTime}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SaffronGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Lieu : ${event.venueName} – ${event.address}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                            )
                        }

                        if (event.dressCode.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Checkroom, contentDescription = null, tint = DeepGreenSecondary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Code vestimentaire : ${event.dressCode}",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextDark)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Open Maps Button
                    Button(
                        onClick = { viewModel.openGoogleMaps(context, event.googleMapsUrl, event.address) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepGreenSecondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ouvrir l'adresse dans Google Maps")
                    }
                }
            }
        }

        // Desert Penalty / Guest Limit Alert Callout Card
        if (event.dessertPenaltyEnabled) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TerracottaContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🍮", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "🚨 Règle Desert Penalty & Extra Hosting",
                                fontWeight = FontWeight.Bold,
                                color = TerracottaPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Avertissement aux invités : Si la liste d'invités est dépassée ou si vous amenez des accompagnateurs (+1), la règle 'Desert Penalty' s'applique (apport d'un dessert extra 🧁 ou participation aux frais).",
                                fontSize = 12.sp,
                                color = TextDark
                            )
                        }
                    }
                }
            }
        }

        // Selected Menu Card
        if (selectedDishes.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = TerracottaPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🍽️ Menu préparé pour la soirée",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        selectedDishes.forEach { dish ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SaffronContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("🍲", fontSize = 16.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(dish.nameFr, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                                    if (dish.nameAr.isNotBlank()) {
                                        Text(dish.nameAr, fontSize = 12.sp, color = TerracottaPrimary, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Attendance Form Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "✍️ Confirmer votre présence",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // User selector
                    Text("Sélectionnez votre nom :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        uiState.users.forEach { u ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedUserId == u.id,
                                    onClick = { selectedUserId = u.id }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(u.fullName, fontSize = 13.sp, fontWeight = if (selectedUserId == u.id) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Response choices
                    Text("Votre réponse :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = userResponse == "present",
                            onClick = { userResponse = "present" },
                            label = { Text("Présent ✅", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = userResponse == "absent",
                            onClick = { userResponse = "absent" },
                            label = { Text("Absent ❌", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = userResponse == "maybe",
                            onClick = { userResponse = "maybe" },
                            label = { Text("Peut-être 🤔", fontSize = 11.sp) }
                        )
                    }

                    if (userResponse == "present") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Accompagnateurs (+ personnes) :", fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (additionalGuests > 0) additionalGuests-- },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("$additionalGuests", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                IconButton(
                                    onClick = { additionalGuests++ },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (additionalGuests > 0 && event.dessertPenaltyEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SandContainer,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🍮", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Desert Penalty activée : +$additionalGuests invité(s) sélectionné(s) ! Vous apportez le dessert extra 🧁 (sauf s'ils rejoignent la boucle).",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SandOnContainer
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = dietaryNote,
                        onValueChange = { dietaryNote = it },
                        label = { Text("Note de régime / allergie spécifique") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = guestMessage,
                        onValueChange = { guestMessage = it },
                        label = { Text("Message à l'hôte (${host?.fullName ?: ""})") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.submitAttendance(
                                eventId = event.id,
                                userId = selectedUserId,
                                response = userResponse,
                                guests = additionalGuests,
                                dietaryNote = dietaryNote,
                                message = guestMessage
                            )
                            showSuccessToast = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Valider ma présence", fontWeight = FontWeight.Bold)
                    }

                    if (showSuccessToast) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✅ Réponse enregistrée ! Merci pour votre confirmation.",
                            color = DeepGreenSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Guest List Summary Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📋 Réponses des invités ($presentCount Présents • $absentCount Absents • $maybeCount Incertains)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    attendances.forEach { att ->
                        val u = uiState.users.firstOrNull { it.id == att.userId }
                        if (u != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${u.fullName}${if (att.additionalGuests > 0) " (+${att.additionalGuests})" else ""}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = TextDark
                                )

                                val (badgeText, badgeColor) = when (att.response) {
                                    "present" -> "Présent" to DeepGreenSecondary
                                    "absent" -> "Absent" to Color.Red
                                    "maybe" -> "Peut-être" to SaffronGold
                                    else -> "Non répondu" to TextMuted
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = badgeColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // WhatsApp Share Banner
        item {
            PaddingValues(16.dp).let {
                Button(
                    onClick = {
                        viewModel.shareEventOnWhatsApp(
                            context = context,
                            event = event,
                            hostName = host?.fullName ?: "",
                            coHostName = coHost?.fullName,
                            dishesNames = selectedDishes.joinToString(", ") { it.nameFr }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepGreenSecondary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Partager l'invitation sur WhatsApp", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

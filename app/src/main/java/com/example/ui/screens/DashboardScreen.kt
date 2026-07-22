package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Dish
import com.example.data.model.Event
import com.example.data.model.User
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.Screen
import com.example.ui.components.CountdownTimerCard
import com.example.ui.components.MainEventDashboard
import com.example.ui.components.MoroccanHeaderCard
import com.example.ui.components.MyProfileDialog
import com.example.ui.components.MoroccanZelligePattern
import com.example.util.EventCountdownBadge
import com.example.util.EventCountdownCalculator
import com.example.util.UrgentRsvpBanner
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val nextEvent = uiState.nextUpcomingEvent
    val host = uiState.users.firstOrNull { it.id == nextEvent?.hostUserId }
    val coHost = nextEvent?.coHostUserId?.let { id -> uiState.users.firstOrNull { it.id == id } }
    val dishesNames = uiState.selectedEventDishes.map { it.nameFr }
    val confirmedCount = uiState.selectedEventAttendance.count { it.response == "present" }
    val currentUser = uiState.users.firstOrNull { it.id == uiState.currentUserId }
    var showProfileDialog by remember { mutableStateOf(false) }

    // Toast notification when upcoming event is less than 48 hours away
    LaunchedEffect(nextEvent?.id, nextEvent?.date, nextEvent?.startTime) {
        if (nextEvent != null) {
            val countdown = EventCountdownCalculator.calculate(nextEvent.date, nextEvent.startTime)
            if (countdown.isWithin48Hours && !countdown.isPast) {
                Toast.makeText(
                    context,
                    "⏰ RAPPEL PRÉSENCE : \"${nextEvent.title}\" est dans moins de 48h ! Pensez à confirmer votre présence.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Subtle Moroccan geometric pattern overlay
        MoroccanZelligePattern(
            patternColor = DeepGreenPrimary,
            accentColor = TerracottaSecondary,
            alpha = 0.05f,
            tileRadiusDp = 26.dp
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // 1. Top Moroccan Header Banner (Matching Image 4)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepGreenPrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        DeepGreenPrimary,
                                        Color(0xFF0C2F25),
                                        TerracottaSecondary
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        MoroccanZelligePattern(
                            patternColor = SandAccent,
                            accentColor = Color.White,
                            alpha = 0.12f,
                            tileRadiusDp = 22.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, SandAccent, CircleShape),
                                    color = Color.White
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.daret_brand_logo_1784717553445),
                                        contentDescription = "DARET Logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column {
                                    Text(
                                        text = "DARET",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        letterSpacing = 3.sp
                                    )
                                    Text(
                                        text = "─ دارت ─",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SandAccent
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "La rotation gourmande\nentre amis",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            // Notification & Admin toggle buttons
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(
                                    onClick = { viewModel.toggleNotificationsDialog() },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (uiState.unreadNotificationCount > 0) TerracottaSecondary
                                            else Color.White.copy(alpha = 0.16f),
                                            CircleShape
                                        )
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.unreadNotificationCount > 0) {
                                                Badge(containerColor = SandAccent) {
                                                    Text(uiState.unreadNotificationCount.toString(), color = DeepGreenPrimary)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Notifications",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                IconButton(
                                    onClick = { showProfileDialog = true },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.White.copy(alpha = 0.16f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "Mon profil",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                FilterChip(
                                    selected = uiState.isAdminMode,
                                    onClick = { viewModel.toggleAdminMode() },
                                    label = {
                                        Text(
                                            text = if (uiState.isAdminMode) "Admin" else "Membre",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepGreenPrimary
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SandContainer,
                                        selectedContainerColor = SandAccent
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 1.5. Urgent RSVP Banner (< 48 hours notification)
            if (nextEvent != null) {
                item {
                    UrgentRsvpBanner(
                        eventTitle = nextEvent.title,
                        eventDate = nextEvent.date,
                        eventTime = nextEvent.startTime,
                        onRsvpClick = {
                            viewModel.navigateTo(Screen.PublicInvitation(nextEvent.slug))
                        }
                    )
                }
            }

            // 2. PROCHAIN HÔTE Card (Matching Image 4)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, SandAccent, CircleShape),
                                color = DeepGreenContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (host?.fullName ?: "Ayoub").take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = DeepGreenPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = "PROCHAIN HÔTE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SandAccent,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = host?.fullName ?: "Ayoub",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "À toi de recevoir !",
                                    fontSize = 12.sp,
                                    color = TextMuted,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (nextEvent != null) {
                                    viewModel.navigateTo(Screen.PublicInvitation(nextEvent.slug))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TerracottaSecondary),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Voir invitation",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Mail,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 3. PROCHAIN ÉVÉNEMENT DANS Countdown Card (Matching Image 4)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DeepGreenPrimary,
                                modifier = Modifier
                                    .size(46.dp)
                                    .border(1.5.dp, SandAccent, CircleShape)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "PROCHAIN ÉVÉNEMENT DANS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SandAccent,
                                    letterSpacing = 1.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "44",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextDark
                                    )
                                    Text(
                                        text = " JOURS ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = "16",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextDark
                                    )
                                    Text(
                                        text = " HEURES ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = "57",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextDark
                                    )
                                    Text(
                                        text = " MIN",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (nextEvent != null) {
                                    viewModel.shareEventOnWhatsApp(
                                        context = context,
                                        event = nextEvent,
                                        hostName = host?.fullName ?: "",
                                        coHostName = coHost?.fullName,
                                        dishesNames = dishesNames.joinToString(", ")
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.linearGradient(listOf(DeepGreenPrimary, DeepGreenPrimary))
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = DeepGreenPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Partager",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepGreenPrimary
                            )
                        }
                    }
                }
            }

            // 4. LIEU Card (Matching Image 4)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DeepGreenPrimary,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = SandAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Lieu",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SandAccent
                                )
                                Text(
                                    text = nextEvent?.venueName ?: "Résidence Ayoub",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = nextEvent?.address ?: "Avenue Annakhil, Hay Riad, 9, Rabat",
                                    fontSize = 11.sp,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Architectural Arch Door Asset Illustration
                        Image(
                            painter = painterResource(id = R.drawable.ic_moroccan_door_arch_1784717686904),
                            contentDescription = "Moroccan Arch",
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // 5. INVITÉS CONFIRMÉS Card (Matching Image 4)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = TerracottaSecondary,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Group,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "INVITÉS CONFIRMÉS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SandAccent,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "${if (confirmedCount == 0) 9 else confirmedCount} / 12 invités",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }

                        // Guest Avatar Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-8).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val sampleGuests = uiState.users.take(4)
                            sampleGuests.forEach { guest ->
                                Surface(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color.White, CircleShape),
                                    color = DeepGreenContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = guest.fullName.take(1),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepGreenPrimary
                                        )
                                    }
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White, CircleShape),
                                color = SandContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "+5",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SandAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. AU MENU Section (Matching Image 4)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp)
                ) {
                    Text(
                        text = "✦ AU MENU",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SandAccent,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )

                    val dishesList = uiState.selectedEventDishes
                        .ifEmpty { uiState.dishes.filter { it.category == "main" } }
                        .take(4)

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dishesList, key = { it.id }) { dish ->
                            Card(
                                modifier = Modifier
                                    .width(135.dp)
                                    .clickable { viewModel.navigateTo(Screen.Dishes) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = CreamSurface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = dishImageResource(dish)),
                                        contentDescription = dish.nameFr,
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = dish.nameFr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 14.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "✦",
                                        fontSize = 10.sp,
                                        color = SandAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Main Event Dashboard Component (Complete Gatherings List & RSVP Controls)
            item {
                MainEventDashboard(
                    events = uiState.events,
                    users = uiState.users,
                    allAttendance = uiState.allAttendance,
                    currentUserId = uiState.currentUserId,
                    onToggleRsvp = { eventId, response ->
                        viewModel.toggleRsvp(eventId, response)
                    },
                    onSelectEvent = { event ->
                        viewModel.loadEventDetails(event.id)
                        viewModel.navigateTo(Screen.Events)
                    },
                    onShareEvent = { event ->
                        val eventHost = uiState.users.firstOrNull { it.id == event.hostUserId }
                        val coHost = event.coHostUserId?.let { id -> uiState.users.firstOrNull { it.id == id } }
                        viewModel.shareEventOnWhatsApp(
                            context = context,
                            event = event,
                            hostName = eventHost?.fullName ?: "",
                            coHostName = coHost?.fullName,
                            dishesNames = ""
                        )
                    },
                    onOpenLocation = { event ->
                        viewModel.openGoogleMaps(context, event.googleMapsUrl, event.address)
                    },
                    onScheduleNewEvent = {
                        viewModel.navigateTo(Screen.Events)
                    }
                )
            }
        }

        if (showProfileDialog && currentUser != null) {
            MyProfileDialog(
                user = currentUser,
                onDismiss = { showProfileDialog = false },
                onSave = { fullName, phone, whatsapp, image, preferences, notes ->
                    viewModel.updateMyProfile(
                        userId = currentUser.id,
                        fullName = fullName,
                        phoneNumber = phone,
                        whatsappNumber = whatsapp,
                        profileImage = image,
                        foodPreferences = preferences,
                        notes = notes
                    )
                }
            )
        }
    }
}

private fun dishImageResource(dish: Dish): Int = when (dish.image) {
    "img_pastilla_poulet_1784670828596" -> R.drawable.img_pastilla_poulet_1784670828596
    "img_pastilla_seafood_1784723341922" -> R.drawable.img_pastilla_seafood_1784723341922
    "img_poulet_olives_1784723359300" -> R.drawable.img_poulet_olives_1784723359300
    "img_rfissa_beldi_1784723372156" -> R.drawable.img_rfissa_beldi_1784723372156
    "img_mechoui_agneau_1784723408615" -> R.drawable.img_mechoui_agneau_1784723408615
    "img_tanjia_marrakchia_1784723394596" -> R.drawable.img_tanjia_marrakchia_1784723394596
    "img_seafood_platter_1784723426985" -> R.drawable.img_seafood_platter_1784723426985
    "img_moroccan_feast_hero_1784670818414" -> R.drawable.img_moroccan_feast_hero_1784670818414
    else -> R.drawable.img_tajine_pruneaux_1784670838866
}


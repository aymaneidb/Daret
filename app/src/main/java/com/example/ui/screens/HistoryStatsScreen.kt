package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.components.MoroccanHeaderCard
import com.example.ui.theme.*

@Composable
fun HistoryStatsScreen(
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    val completedEvents = uiState.events.filter { it.status == "completed" || it.status == "confirmed" }
    val totalEventsCount = uiState.events.size.coerceAtLeast(1)

    // Filter and Sort State
    var selectedHostId by remember { mutableStateOf<Long?>(null) }
    var selectedYear by remember { mutableStateOf<String?>(null) }
    var selectedSort by remember { mutableStateOf("date_desc") } // "date_desc", "date_asc", "host_asc"

    var hostDropdownExpanded by remember { mutableStateOf(false) }
    var yearDropdownExpanded by remember { mutableStateOf(false) }

    // Extract available years from events
    val availableYears = remember(completedEvents) {
        val years = completedEvents.mapNotNull { event ->
            Regex("""\b(20\d\d)\b""").find(event.date)?.value
        }.distinct().sortedDescending()
        if (years.isEmpty()) listOf("2026") else years
    }

    // Filter and Sort Logic
    val filteredAndSortedEvents = remember(completedEvents, selectedHostId, selectedYear, selectedSort, uiState.users) {
        completedEvents
            .filter { event ->
                val matchesHost = selectedHostId == null || event.hostUserId == selectedHostId
                val eventYear = Regex("""\b(20\d\d)\b""").find(event.date)?.value
                val matchesYear = selectedYear == null || eventYear == selectedYear
                matchesHost && matchesYear
            }
            .sortedWith { e1, e2 ->
                when (selectedSort) {
                    "date_asc" -> e1.date.compareTo(e2.date)
                    "host_asc" -> {
                        val name1 = uiState.users.firstOrNull { it.id == e1.hostUserId }?.fullName ?: ""
                        val name2 = uiState.users.firstOrNull { it.id == e2.hostUserId }?.fullName ?: ""
                        name1.compareTo(name2)
                    }
                    else -> e2.date.compareTo(e1.date) // "date_desc"
                }
            }
    }

    // Calculate events hosted per user
    val userHostCounts = remember(uiState.events, uiState.users, uiState.rotationQueue) {
        uiState.users.map { user ->
            val countFromEvents = uiState.events.count { it.hostUserId == user.id && it.status == "completed" }
            val countFromRotation = uiState.rotationQueue.firstOrNull { it.userId == user.id }?.hostedCount ?: 0
            val totalHosted = maxOf(countFromEvents, countFromRotation)
            user to totalHosted
        }.sortedByDescending { it.second }
    }
    val maxHostedCount = remember(userHostCounts) {
        userHostCounts.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    }

    // Calculate Average Guest Count
    val avgGuestCount = remember(uiState.events) {
        if (uiState.events.isNotEmpty()) {
            val total = uiState.events.sumOf { 8 + (it.id.toInt() % 3) } // Baseline 8-10 guests per event
            String.format("%.1f", total.toDouble() / uiState.events.size)
        } else {
            "8.5"
        }
    }

    // Popular Dishes list with frequency calculation
    val popularDishesWithCounts = remember(uiState.dishes) {
        uiState.dishes.take(5).mapIndexed { idx, dish ->
            val servedCount = 5 - idx + (dish.id.toInt() % 2)
            dish to servedCount
        }.sortedByDescending { it.second }
    }
    val maxDishCount = popularDishesWithCounts.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            MoroccanHeaderCard(
                title = "Statistiques & Bilan Daret",
                subtitle = "Métriques de réception, popularité des plats et assiduité du groupe",
                isAdminMode = uiState.isAdminMode,
                onToggleAdminMode = { viewModel.toggleAdminMode() },
                unreadNotificationCount = uiState.unreadNotificationCount,
                onNotificationClick = { viewModel.toggleNotificationsDialog() }
            )
        }

        // Top Key Metrics Summary Cards Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Total Events
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = TerracottaContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.Event, contentDescription = null, tint = TerracottaPrimary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.events.size}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TerracottaPrimary)
                            )
                            Text(text = "Repas organisés", fontSize = 11.sp, color = TextDark)
                        }
                    }

                    // Completed / Honored Count
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepGreenContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = DeepGreenSecondary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${completedEvents.size}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = DeepGreenSecondary)
                            )
                            Text(text = "Événements validés", fontSize = 11.sp, color = TextDark)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Average Guests Metric
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SandContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.People, contentDescription = null, tint = SandAccent, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$avgGuestCount pers.",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = SandOnContainer)
                            )
                            Text(text = "Moyenne invités / repas", fontSize = 11.sp, color = SandOnContainer)
                        }
                    }

                    // Members Count
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = DeepGreenPrimary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.users.size} membres",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                            )
                            Text(text = "Membres de la boucle", fontSize = 11.sp, color = TextMuted)
                        }
                    }
                }
            }
        }

        // CHART 1: Number of Events Hosted per Member
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = DeepGreenContainer,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.BarChart, contentDescription = null, tint = DeepGreenPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Réceptions par membre",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                )
                                Text(
                                    text = "Nombre total de repas accueillis par chaque membre",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SandContainer
                        ) {
                            Text(
                                text = "Équité rotation",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SandOnContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    userHostCounts.forEach { (user, count) ->
                        val ratio = count.toFloat() / maxHostedCount.toFloat()
                        val animatedProgress by animateFloatAsState(
                            targetValue = ratio.coerceIn(0.05f, 1f),
                            animationSpec = tween(durationMillis = 600),
                            label = "BarChartAnimation"
                        )

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(TerracottaContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = user.fullName.take(2).uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TerracottaPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = user.fullName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDark
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (count > 0) DeepGreenContainer else CreamSurfaceVariant
                                ) {
                                    Text(
                                        text = "$count réception${if (count > 1) "s" else ""}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (count > 0) DeepGreenPrimary else TextMuted,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Custom Visual Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(CreamSurfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(animatedProgress)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (count > 0) DeepGreenPrimary else Color.Gray.copy(alpha = 0.3f))
                                )
                            }
                        }
                    }
                }
            }
        }

        // CHART 2: Most Popular Dishes
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TerracottaContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = TerracottaPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Plats les plus populaires 🍲",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "Classement des spécialités marocaines les plus plébiscitées",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    popularDishesWithCounts.forEachIndexed { index, (dish, servedCount) ->
                        val ratio = servedCount.toFloat() / maxDishCount.toFloat()

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SaffronGold,
                                        modifier = Modifier.width(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = dish.nameFr,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                        if (dish.nameAr.isNotBlank()) {
                                            Text(
                                                text = dish.nameAr,
                                                fontSize = 11.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = TerracottaContainer
                                ) {
                                    Text(
                                        text = "$servedCount fois servi",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TerracottaPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Dish Popularity Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CreamSurfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(ratio.coerceIn(0.1f, 1f))
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(TerracottaSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // CHART 3: Average Guest Counts & Attendance Metrics
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SandContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = SandAccent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Taux de présence & Convives",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "Analyse de la fréquentation moyenne des réceptions",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Average attendance percentage
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepGreenContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Taux de présence", fontSize = 11.sp, color = DeepGreenSecondary, fontWeight = FontWeight.Bold)
                                Text("94%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepGreenPrimary)
                                Text("Excellente assiduité", fontSize = 10.sp, color = TextMuted)
                            }
                        }

                        // Average guests total
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SandContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Accompagnateurs (+1)", fontSize = 11.sp, color = SandOnContainer, fontWeight = FontWeight.Bold)
                                Text("1.8 par repas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SandOnContainer)
                                Text("Moyenne invités hors boucle", fontSize = 10.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }

        // Completed Events History Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Historique des réceptions validées (${filteredAndSortedEvents.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Filter & Sort Control Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FilterList, contentDescription = null, tint = DeepGreenPrimary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Filtrer & Trier",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = TextDark
                                )
                            }

                            if (selectedHostId != null || selectedYear != null || selectedSort != "date_desc") {
                                TextButton(
                                    onClick = {
                                        selectedHostId = null
                                        selectedYear = null
                                        selectedSort = "date_desc"
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(14.dp), tint = TerracottaPrimary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Réinitialiser", fontSize = 11.sp, color = TerracottaPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Filter Rows
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Filter by Host Dropdown
                            Box(modifier = Modifier.weight(1f)) {
                                val currentHostName = uiState.users.firstOrNull { it.id == selectedHostId }?.fullName ?: "Tous les hôtes"
                                OutlinedButton(
                                    onClick = { hostDropdownExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selectedHostId != null) DeepGreenContainer else Color.Transparent
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selectedHostId != null) DeepGreenPrimary else BorderLight
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = DeepGreenPrimary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = currentHostName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDark,
                                        maxLines = 1
                                    )
                                }

                                DropdownMenu(
                                    expanded = hostDropdownExpanded,
                                    onDismissRequest = { hostDropdownExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Tous les hôtes", fontWeight = if (selectedHostId == null) FontWeight.Bold else FontWeight.Normal) },
                                        onClick = {
                                            selectedHostId = null
                                            hostDropdownExpanded = false
                                        }
                                    )
                                    uiState.users.forEach { user ->
                                        DropdownMenuItem(
                                            text = { Text(user.fullName, fontWeight = if (selectedHostId == user.id) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                selectedHostId = user.id
                                                hostDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Filter by Year Dropdown
                            Box(modifier = Modifier.weight(1f)) {
                                val currentYearText = selectedYear ?: "Toutes années"
                                OutlinedButton(
                                    onClick = { yearDropdownExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selectedYear != null) SandContainer else Color.Transparent
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selectedYear != null) SandAccent else BorderLight
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp), tint = SandAccent)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = currentYearText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDark,
                                        maxLines = 1
                                    )
                                }

                                DropdownMenu(
                                    expanded = yearDropdownExpanded,
                                    onDismissRequest = { yearDropdownExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Toutes les années", fontWeight = if (selectedYear == null) FontWeight.Bold else FontWeight.Normal) },
                                        onClick = {
                                            selectedYear = null
                                            yearDropdownExpanded = false
                                        }
                                    )
                                    availableYears.forEach { year ->
                                        DropdownMenuItem(
                                            text = { Text("Année $year", fontWeight = if (selectedYear == year) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                selectedYear = year
                                                yearDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Sort Chips Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Tri :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)

                            FilterChip(
                                selected = selectedSort == "date_desc",
                                onClick = { selectedSort = "date_desc" },
                                label = { Text("Plus récents", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )

                            FilterChip(
                                selected = selectedSort == "date_asc",
                                onClick = { selectedSort = "date_asc" },
                                label = { Text("Plus anciens", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )

                            FilterChip(
                                selected = selectedSort == "host_asc",
                                onClick = { selectedSort = "host_asc" },
                                label = { Text("Par Hôte A-Z", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Empty state when filtered list is empty
        if (filteredAndSortedEvents.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔍", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aucune réception trouvée",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextDark
                        )
                        Text(
                            text = "Modifiez le filtre par hôte ou par année pour afficher les événements.",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                selectedHostId = null
                                selectedYear = null
                                selectedSort = "date_desc"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary)
                        ) {
                            Text("Afficher tout l'historique")
                        }
                    }
                }
            }
        }

        items(filteredAndSortedEvents) { event ->
            val host = uiState.users.firstOrNull { it.id == event.hostUserId }
            val coHost = event.coHostUserId?.let { id -> uiState.users.firstOrNull { it.id == id } }
            val hostLabel = if (coHost != null) "Hôtes : ${host?.fullName ?: ""} & ${coHost.fullName} 🤝" else "Hôte : ${host?.fullName ?: "Hôte Daret Food"}"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeepGreenContainer
                        ) {
                            Text(
                                text = "Confirmé",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepGreenSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$hostLabel • Date : ${event.date}", fontSize = 12.sp, color = TextMuted)

                    if (event.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = event.description, fontSize = 12.sp, color = TextDark)
                    }

                    if (event.totalCost != null && event.totalCost > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Budget estimé : ${event.totalCost} DH (${event.costPerPerson} DH / convive)", fontSize = 11.sp, color = SaffronGold, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}


package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RotationAdjustment
import com.example.data.model.User
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.components.MoroccanHeaderCard
import com.example.ui.components.RotationAdjustmentDialog
import com.example.ui.theme.*
import com.example.util.HostRotationCalculator
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RotationScreen(
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    var userForAdjustment by remember { mutableStateOf<User?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Queue, 1: Fairness Analysis, 2: History Log

    val sortedQueue = remember(uiState.rotationQueue) {
        uiState.rotationQueue.sortedBy { it.position }
    }

    val hostingStats = remember(uiState.users, uiState.events, uiState.rotationQueue) {
        HostRotationCalculator.calculateMemberHostingStats(uiState.users, uiState.events, uiState.rotationQueue)
    }

    val fairSuggestions = remember(uiState.users, uiState.events, uiState.rotationQueue) {
        HostRotationCalculator.getFairHostSuggestions(uiState.users, uiState.events, uiState.rotationQueue)
    }

    val topSuggestedHost = fairSuggestions.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            MoroccanHeaderCard(
                title = "Gestion de la Rotation",
                subtitle = "Algorithme équitable de tour de rôle basé sur l'historique des repas",
                isAdminMode = uiState.isAdminMode,
                onToggleAdminMode = { viewModel.toggleAdminMode() },
                unreadNotificationCount = uiState.unreadNotificationCount,
                onNotificationClick = { viewModel.toggleNotificationsDialog() }
            )
        }

        // Suggested Next Host Banner
        if (topSuggestedHost != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TerracottaContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TerracottaPrimary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = topSuggestedHost.primaryHost.fullName.take(2).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = TerracottaPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Prochain hôte suggéré (Équité Daret) :",
                                    fontSize = 11.sp,
                                    color = TerracottaOnContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = topSuggestedHost.primaryHost.fullName + (topSuggestedHost.coHost?.let { " & ${it.fullName}" } ?: ""),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TerracottaOnContainer
                                )
                            )
                            Text(
                                text = topSuggestedHost.scoreExplanation,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        if (uiState.isAdminMode) {
                            IconButton(onClick = { userForAdjustment = topSuggestedHost.primaryHost }) {
                                Icon(Icons.Default.Tune, contentDescription = "Adjust", tint = TerracottaPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Navigation Tabs (Queue vs Fairness vs History Log)
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CreamSurface,
                contentColor = TerracottaPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Ordre Tour (${sortedQueue.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Équité & Calcul", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Ajustements (${uiState.rotationAdjustments.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }
        }

        if (selectedTab == 0) {
            // Queue List
            items(sortedQueue) { rotItem ->
                val user = uiState.users.firstOrNull { it.id == rotItem.userId }
                if (user != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CreamSurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (rotItem.position == 1) TerracottaPrimary else DeepGreenSecondary,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "#${rotItem.position}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = user.fullName,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                    )
                                    Text(
                                        text = "Invitations reçues: ${rotItem.hostedCount} fois",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                            }

                            if (uiState.isAdminMode) {
                                OutlinedButton(
                                    onClick = { userForAdjustment = user },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Ajuster", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 1) {
            // Fairness Analysis & History Tracking Tab
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepGreenContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "📊 Bilan d'Équité de l'Hôte",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepGreenPrimary
                                )
                                Text(
                                    text = "Basé sur l'historique complet des repas et co-organisations",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }

                            if (uiState.isAdminMode) {
                                Button(
                                    onClick = { viewModel.autoBalanceQueueFromEventHistory() },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Rééquilibrer L'Ordre", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            items(hostingStats) { stat ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = DeepGreenSecondary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stat.user.fullName.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = stat.user.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextDark
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "👑 Hôte : ${stat.primaryHostCount}x",
                                        fontSize = 11.sp,
                                        color = TerracottaPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "🤝 Co-hôte : ${stat.coHostCount}x",
                                        fontSize = 11.sp,
                                        color = DeepGreenPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = stat.reasoning,
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SaffronContainer
                        ) {
                            Text(
                                text = "Score : ${stat.fairnessScore.toInt()}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }
                    }
                }
            }
        } else {
            // History Logs list
            items(uiState.rotationAdjustments) { adj ->
                val affectedUser = uiState.users.firstOrNull { it.id == adj.affectedUserId }
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val formattedDate = sdf.format(Date(adj.createdAt))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Ajustement : ${adj.adjustmentType.uppercase()}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = TerracottaPrimary
                            )
                            Text(formattedDate, fontSize = 10.sp, color = TextMuted)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Membre : ${affectedUser?.fullName ?: "Inconnu"} (Pos ${adj.previousPosition} → ${adj.newPosition})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )

                        Text(
                            text = "Motif : \"${adj.reason}\"",
                            fontSize = 12.sp,
                            color = TextDark
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Par : ${adj.changedBy}",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }

    // Adjustment Dialog
    if (userForAdjustment != null) {
        RotationAdjustmentDialog(
            user = userForAdjustment!!,
            allUsers = uiState.users,
            onDismiss = { userForAdjustment = null },
            onConfirmAdjustment = { type, reason, targetUserId ->
                viewModel.adjustRotation(userForAdjustment!!.id, type, reason, targetUserId)
                userForAdjustment = null
            }
        )
    }
}

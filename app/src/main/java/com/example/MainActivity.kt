package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DournaViewModel
import com.example.ui.Screen
import com.example.ui.components.AppPreloader
import com.example.ui.components.MoroccanBorderFrieze
import com.example.ui.components.NotificationsDialog
import com.example.ui.screens.*
import com.example.ui.theme.DeepGreenPrimary
import com.example.ui.theme.DournaTheme
import com.example.ui.theme.SandAccent
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TerracottaPrimary
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: DournaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialInviteSlug = intent?.data?.lastPathSegment
        setContent {
            DournaTheme {
                DournaMainApp(
                    viewModel = viewModel,
                    initialInviteSlug = initialInviteSlug
                )
            }
        }
    }
}

@Composable
fun DournaMainApp(
    viewModel: DournaViewModel,
    initialInviteSlug: String? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPreloader by remember { mutableStateOf(true) }
    var handledInviteSlug by remember { mutableStateOf<String?>(null) }

    uiState.initializationError?.let { errorMessage ->
        StartupRecoveryScreen(
            errorMessage = errorMessage,
            onRetry = viewModel::retryInitialization
        )
        return
    }

    if (showPreloader || !uiState.isDatabaseInitialized) {
        AppPreloader(
            onFinished = { showPreloader = false }
        )
        return
    }

    LaunchedEffect(initialInviteSlug, uiState.isDatabaseInitialized) {
        val slug = initialInviteSlug?.takeIf { it.isNotBlank() }
        if (slug != null && slug != handledInviteSlug) {
            handledInviteSlug = slug
            viewModel.loadEventBySlug(slug)
        }
    }

    val navItems = listOf(
        Screen.Dashboard to (Icons.Default.Home to "Accueil"),
        Screen.Rotation to (Icons.Default.Sync to "Rotation"),
        Screen.Events to (Icons.Default.Event to "Repas"),
        Screen.Dishes to (Icons.Default.RestaurantMenu to "Plats"),
        Screen.Members to (Icons.Default.People to "Membres")
    )

    if (uiState.showNotificationsDialog) {
        NotificationsDialog(
            notifications = uiState.notifications,
            onDismiss = { viewModel.toggleNotificationsDialog() },
            onMarkAsRead = { id -> viewModel.markNotificationAsRead(id) },
            onMarkAllAsRead = { viewModel.markAllNotificationsAsRead() },
            onSimulateNotification = { viewModel.simulateDemoNotification() },
            onNavigateToEvent = { eventId, slug ->
                if (slug != null) {
                    viewModel.loadEventBySlug(slug)
                } else if (eventId != null) {
                    viewModel.loadEventDetails(eventId)
                    viewModel.navigateTo(Screen.Events)
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (uiState.currentScreen !is Screen.PublicInvitation) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                        color = Color.White.copy(alpha = 0.96f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x1A000000)),
                        shadowElevation = 8.dp
                    ) {
                        Column {
                            // Delicate top golden accent bar
                            MoroccanBorderFrieze(
                                color = SaffronGold,
                                alpha = 0.85f,
                                height = 3.dp
                            )
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp,
                                modifier = Modifier.height(68.dp)
                            ) {
                                navItems.forEach { (screen, iconAndLabel) ->
                                    val (icon, label) = iconAndLabel
                                    val isSelected = uiState.currentScreen.javaClass == screen.javaClass

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { viewModel.navigateTo(screen) },
                                        icon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = if (isSelected) DeepGreenPrimary else TextMuted
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) DeepGreenPrimary else TextMuted
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = DeepGreenPrimary.copy(alpha = 0.12f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                when (val currentScreen = uiState.currentScreen) {
                    is Screen.Dashboard -> DashboardScreen(uiState = uiState, viewModel = viewModel)
                    is Screen.Members -> MembersScreen(uiState = uiState, viewModel = viewModel)
                    is Screen.Rotation -> RotationScreen(uiState = uiState, viewModel = viewModel)
                    is Screen.Events -> EventsScreen(uiState = uiState, viewModel = viewModel)
                    is Screen.Dishes -> DishesScreen(uiState = uiState, viewModel = viewModel)
                    is Screen.HistoryStats -> HistoryStatsScreen(uiState = uiState, viewModel = viewModel)
                    is Screen.PublicInvitation -> PublicInvitationScreen(
                        eventSlug = currentScreen.eventSlug,
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }

            // Top Apple Dynamic Island Style Alert Pill
            val banner = uiState.latestNotificationBanner
            if (banner != null) {
                LaunchedEffect(banner.id) {
                    delay(5000)
                    viewModel.dismissNotificationBanner()
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp, start = 20.dp, end = 20.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                    color = DeepGreenPrimary,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.6f)),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = banner.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = banner.message,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(
                            onClick = { viewModel.dismissNotificationBanner() },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("OK", color = SandAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StartupRecoveryScreen(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.RestartAlt,
                contentDescription = null,
                tint = TerracottaPrimary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Daret doit réinitialiser ses données locales",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepGreenPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Cette version corrige une incompatibilité de base de données issue des anciens APK. Appuie sur le bouton pour repartir avec une base propre.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage.take(180),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepGreenPrimary,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Réinitialiser et ouvrir Daret")
            }
        }
    }
}


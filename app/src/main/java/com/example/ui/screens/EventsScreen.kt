package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Event
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.Screen
import com.example.ui.components.EventDialog
import com.example.ui.components.EventItemCard
import com.example.ui.components.MoroccanHeaderCard
import com.example.ui.theme.*

@Composable
fun EventsScreen(
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<Event?>(null) }
    var eventToDelete by remember { mutableStateOf<Event?>(null) }
    var suggestingDishForEvent by remember { mutableStateOf<Event?>(null) }

    val filteredEvents = remember(uiState.events, selectedStatusFilter) {
        if (selectedStatusFilter == "All") uiState.events else {
            uiState.events.filter { it.status == selectedStatusFilter }
        }
    }

    Scaffold(
        floatingActionButton = {
            if (uiState.isAdminMode) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = TerracottaPrimary,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Event")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Créer événement", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CreamBackground),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                MoroccanHeaderCard(
                    title = "Événements & Invitations",
                    subtitle = "Planifiez les prochains repas et retrouvez les invitations passées",
                    isAdminMode = uiState.isAdminMode,
                    onToggleAdminMode = { viewModel.toggleAdminMode() },
                    unreadNotificationCount = uiState.unreadNotificationCount,
                    onNotificationClick = { viewModel.toggleNotificationsDialog() }
                )
            }

            // Status Filter Chips Row
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "All" to "Tous",
                        "confirmed" to "Confirmés",
                        "completed" to "Terminés",
                        "postponed" to "Reportés",
                        "draft" to "Brouillons"
                    ).forEach { (statusKey, label) ->
                        item {
                            FilterChip(
                                selected = selectedStatusFilter == statusKey,
                                onClick = { selectedStatusFilter = statusKey },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            // Events List
            items(filteredEvents) { event ->
                val host = uiState.users.firstOrNull { it.id == event.hostUserId }
                val coHost = event.coHostUserId?.let { id -> uiState.users.firstOrNull { it.id == id } }
                val hostDisplayName = if (coHost != null) "${host?.fullName ?: ""} & ${coHost.fullName}" else host?.fullName ?: ""

                EventItemCard(
                    event = event,
                    host = host,
                    coHost = coHost,
                    dishesNames = if (event.id == uiState.selectedEventForInvitation?.id) {
                        uiState.selectedEventDishes.map { it.nameFr }
                    } else emptyList(),
                    confirmedCount = if (event.id == uiState.selectedEventForInvitation?.id) {
                        uiState.selectedEventAttendance.count { it.response == "present" }
                    } else 0,
                    isAdminMode = uiState.isAdminMode,
                    onViewInvitation = {
                        viewModel.loadEventBySlug(event.slug)
                    },
                    onShareWhatsApp = {
                        viewModel.shareEventOnWhatsApp(
                            context = context,
                            event = event,
                            hostName = host?.fullName ?: "",
                            coHostName = coHost?.fullName,
                            dishesNames = ""
                        )
                    },
                    onOpenMaps = {
                        viewModel.openGoogleMaps(context, event.googleMapsUrl, event.address)
                    },
                    onEditEvent = { editingEvent = event },
                    onDuplicateEvent = { viewModel.duplicateEvent(event.id) },
                    onUpdateStatus = { newStatus -> viewModel.updateEventStatus(event.id, newStatus) },
                    onDeleteEvent = { eventToDelete = event },
                    onSuggestDish = { suggestingDishForEvent = event }
                )
            }
        }
    }

    // Suggest Dish Dialog
    if (suggestingDishForEvent != null) {
        com.example.ui.components.SuggestDishDialog(
            eventTitle = suggestingDishForEvent?.title ?: "l'événement",
            availableDishes = uiState.dishes,
            onDismiss = { suggestingDishForEvent = null },
            onSuggest = { dishName ->
                suggestingDishForEvent?.let { ev ->
                    viewModel.suggestDishForEvent(ev.id, dishName, uiState.currentUserId)
                }
                suggestingDishForEvent = null
            }
        )
    }

    // Create / Edit Dialog
    if (showCreateDialog || editingEvent != null) {
        EventDialog(
            event = editingEvent,
            users = uiState.users,
            availableDishes = uiState.dishes,
            initialSelectedDishIds = uiState.selectedEventDishes.map { it.id },
            onDismiss = { showCreateDialog = false; editingEvent = null },
            onSave = { newEvent, selectedDishIds, customDishes ->
                viewModel.saveEvent(newEvent, selectedDishIds, customDishes)
                showCreateDialog = false
                editingEvent = null
            }
        )
    }

    // Delete confirmation dialog
    if (eventToDelete != null) {
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            title = { Text("Supprimer l'événement") },
            text = { Text("Voulez-vous vraiment supprimer cet événement ? Cette action est irréversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        eventToDelete?.let { viewModel.deleteEvent(it) }
                        eventToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Red)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { eventToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

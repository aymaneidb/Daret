package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.database.AppDatabase
import com.example.data.database.InitialDataSeed
import com.example.data.model.*
import com.example.repository.DournaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.*

sealed class Screen(val title: String, val iconName: String) {
    data object Dashboard : Screen("Home", "home")
    data object Members : Screen("Members", "people")
    data object Rotation : Screen("Rotation", "sync")
    data object Events : Screen("Events", "event")
    data object Dishes : Screen("Dishes", "restaurant")
    data object HistoryStats : Screen("History & Stats", "bar_chart")
    data class PublicInvitation(val eventSlug: String) : Screen("Invitation", "share")
}

data class DournaUiState(
    val isAdminMode: Boolean = true,
    val currentUserId: Long = 1L, // Default active logged-in member
    val currentScreen: Screen = Screen.Dashboard,
    val users: List<User> = emptyList(),
    val rotationQueue: List<RotationItem> = emptyList(),
    val rotationAdjustments: List<RotationAdjustment> = emptyList(),
    val events: List<Event> = emptyList(),
    val nextUpcomingEvent: Event? = null,
    val dishes: List<Dish> = emptyList(),
    val selectedEventForInvitation: Event? = null,
    val selectedEventDishes: List<Dish> = emptyList(),
    val selectedEventAttendance: List<Attendance> = emptyList(),
    val allAttendance: List<Attendance> = emptyList(),
    val searchQueryDishes: String = "",
    val selectedDishCategoryFilter: String = "All",
    val isDatabaseInitialized: Boolean = false,
    val notifications: List<NotificationItem> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val showNotificationsDialog: Boolean = false,
    val latestNotificationBanner: NotificationItem? = null,
    val suggestions: List<Suggestion> = emptyList(),
    val dishVotes: List<DishVote> = emptyList(),
    val initializationError: String? = null
)

class DournaViewModel(application: Application) : AndroidViewModel(application) {
    private var database = AppDatabase.getDatabase(application)
    private var repository = DournaRepository(database)
    private var observersStarted = false

    private val _uiState = MutableStateFlow(DournaUiState())
    val uiState: StateFlow<DournaUiState> = _uiState.asStateFlow()

    init {
        initializeDatabase(resetFirst = false)
    }

    private fun initializeDatabase(resetFirst: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDatabaseInitialized = false,
                    initializationError = null
                )
            }

            try {
                if (resetFirst) {
                    AppDatabase.resetDatabase(getApplication())
                    database = AppDatabase.getDatabase(getApplication())
                    repository = DournaRepository(database)
                    observersStarted = false
                }

                InitialDataSeed.seedDatabaseIfEmpty(database)

                if (!observersStarted) {
                    observeData()
                    observersStarted = true
                }

                seedInitialNotifications()
                _uiState.update {
                    it.copy(
                        isDatabaseInitialized = true,
                        initializationError = null
                    )
                }
            } catch (error: Throwable) {
                _uiState.update {
                    it.copy(
                        isDatabaseInitialized = true,
                        initializationError = error.message
                            ?: error::class.java.simpleName
                    )
                }
            }
        }
    }

    fun retryInitialization() {
        initializeDatabase(resetFirst = true)
    }

    private fun seedInitialNotifications() {
        val initialList = listOf(
            NotificationItem(
                title = "🎉 Nouveau repas Daret chez Ayoub !",
                message = "Grand repas de rentrée programmé le vendredi 4 septembre chez Ayoub (Hôte #1). Pensez à confirmer votre présence !",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 15,
                type = NotificationType.NEW_EVENT,
                isRead = false,
                eventSlug = "ev-ayoub-20260904"
            ),
            NotificationItem(
                title = "🍲 Menu mis à jour par Ayoub",
                message = "L'hôte Ayoub a sélectionné 'Tajine d'agneau aux pruneaux & amandes' et 'Jawhara' pour la rentrée.",
                timestamp = System.currentTimeMillis() - 1000 * 3600 * 2,
                type = NotificationType.MENU_UPDATED,
                isRead = false,
                eventSlug = "ev-ayoub-20260904"
            ),
            NotificationItem(
                title = "🔄 Mouvement dans la rotation",
                message = "Ordre de rotation des 11 membres mis à jour. Prochain hôte #1 : Ayoub (04/09/2026).",
                timestamp = System.currentTimeMillis() - 1000 * 3600 * 24,
                type = NotificationType.ROTATION_CHANGE,
                isRead = true
            )
        )
        _uiState.update {
            it.copy(
                notifications = initialList,
                unreadNotificationCount = initialList.count { n -> !n.isRead }
            )
        }
    }

    fun toggleNotificationsDialog() {
        _uiState.update { it.copy(showNotificationsDialog = !it.showNotificationsDialog) }
    }

    fun dismissNotificationBanner() {
        _uiState.update { it.copy(latestNotificationBanner = null) }
    }

    fun markNotificationAsRead(notificationId: String) {
        _uiState.update { state ->
            val updated = state.notifications.map { n ->
                if (n.id == notificationId) n.copy(isRead = true) else n
            }
            state.copy(
                notifications = updated,
                unreadNotificationCount = updated.count { !it.isRead }
            )
        }
    }

    fun markAllNotificationsAsRead() {
        _uiState.update { state ->
            val updated = state.notifications.map { it.copy(isRead = true) }
            state.copy(
                notifications = updated,
                unreadNotificationCount = 0
            )
        }
    }

    fun addNotification(
        title: String,
        message: String,
        type: NotificationType,
        eventId: Long? = null,
        eventSlug: String? = null
    ) {
        val newItem = NotificationItem(
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            type = type,
            isRead = false,
            eventId = eventId,
            eventSlug = eventSlug
        )
        _uiState.update { state ->
            val updated = listOf(newItem) + state.notifications
            state.copy(
                notifications = updated,
                unreadNotificationCount = updated.count { !it.isRead },
                latestNotificationBanner = newItem
            )
        }
    }

    fun simulateDemoNotification() {
        val hostName = _uiState.value.users.randomOrNull()?.fullName ?: "Salma Tazi"
        val sampleMenus = listOf(
            "Pastilla au Poulet & Amandes 🧁",
            "Tajine d'Agneau aux Pruneaux 🥩",
            "Couscous Royal aux 7 Légumes 🍲",
            "Seffa Medfouna au Poulet ✨",
            "Chwa & Brochettes mixtes 🍢"
        )
        val selectedDish = sampleMenus.random()

        addNotification(
            title = "🍲 Menu mis à jour par $hostName !",
            message = "$hostName vient d'ajouter $selectedDish au menu du prochain repas.",
            type = NotificationType.MENU_UPDATED,
            eventId = _uiState.value.nextUpcomingEvent?.id,
            eventSlug = _uiState.value.nextUpcomingEvent?.slug
        )
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.allUsers.collect { usersList ->
                _uiState.update { it.copy(users = usersList) }
            }
        }

        viewModelScope.launch {
            repository.rotationQueue.collect { queueList ->
                _uiState.update { it.copy(rotationQueue = queueList) }
            }
        }

        viewModelScope.launch {
            repository.rotationAdjustments.collect { adjustments ->
                _uiState.update { it.copy(rotationAdjustments = adjustments) }
            }
        }

        viewModelScope.launch {
            repository.allEvents.collect { eventsList ->
                _uiState.update { it.copy(events = eventsList) }
            }
        }

        viewModelScope.launch {
            repository.getNextUpcomingEvent().collect { nextEvent ->
                _uiState.update { it.copy(nextUpcomingEvent = nextEvent) }
                if (nextEvent != null) {
                    loadEventDetails(nextEvent.id)
                }
            }
        }

        viewModelScope.launch {
            repository.allDishes.collect { dishesList ->
                _uiState.update { it.copy(dishes = dishesList) }
            }
        }

        viewModelScope.launch {
            repository.allAttendance.collect { attendanceList ->
                _uiState.update { it.copy(allAttendance = attendanceList) }
            }
        }

        viewModelScope.launch {
            repository.allSuggestions.collect { suggestionsList ->
                _uiState.update { it.copy(suggestions = suggestionsList) }
            }
        }

        viewModelScope.launch {
            repository.allDishVotes.collect { votesList ->
                _uiState.update { it.copy(dishVotes = votesList) }
            }
        }
    }

    fun loadEventDetails(eventId: Long) {
        viewModelScope.launch {
            val event = repository.getEventById(eventId)
            val eventDishes = repository.getDishesForEvent(eventId)
            val attendances = repository.getAttendanceForEvent(eventId).first()
            _uiState.update {
                it.copy(
                    selectedEventForInvitation = event,
                    selectedEventDishes = eventDishes,
                    selectedEventAttendance = attendances
                )
            }
        }
    }

    fun loadEventBySlug(slug: String) {
        viewModelScope.launch {
            val event = repository.getEventBySlug(slug) ?: return@launch
            val eventDishes = repository.getDishesForEvent(event.id)
            val attendances = repository.getAttendanceForEvent(event.id).first()
            _uiState.update {
                it.copy(
                    selectedEventForInvitation = event,
                    selectedEventDishes = eventDishes,
                    selectedEventAttendance = attendances,
                    currentScreen = Screen.PublicInvitation(slug)
                )
            }
        }
    }

    fun toggleAdminMode() {
        _uiState.update { it.copy(isAdminMode = !it.isAdminMode) }
    }

    fun navigateTo(screen: Screen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    // Members
    fun saveMember(user: User) {
        viewModelScope.launch {
            if (user.id == 0L) {
                repository.insertUser(user)
            } else {
                repository.updateUser(user)
            }
        }
    }

    fun deleteMember(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }

    // Rotation
    fun adjustRotation(
        userId: Long,
        type: String,
        reason: String,
        targetUserId: Long? = null
    ) {
        viewModelScope.launch {
            repository.adjustRotationTurn(
                userId = userId,
                adjustmentType = type,
                reason = reason,
                targetUserId = targetUserId,
                changedBy = if (_uiState.value.isAdminMode) "Admin" else "Group Member"
            )
        }
    }

    fun reorderQueue(orderedUserIds: List<Long>, reason: String) {
        viewModelScope.launch {
            repository.reorderRotationQueue(
                userIdListInOrder = orderedUserIds,
                reason = reason,
                changedBy = if (_uiState.value.isAdminMode) "Admin" else "Group Member"
            )
        }
    }

    fun autoBalanceQueueFromEventHistory() {
        viewModelScope.launch {
            val balancedOrder = com.example.util.HostRotationCalculator.computeBalancedQueueOrder(
                users = _uiState.value.users,
                events = _uiState.value.events,
                rotationQueue = _uiState.value.rotationQueue
            )
            if (balancedOrder.isNotEmpty()) {
                repository.reorderRotationQueue(
                    userIdListInOrder = balancedOrder,
                    reason = "Rééquilibrage basé sur l'historique des événements",
                    changedBy = "Algorithme d'Équité"
                )
            }
        }
    }

    // Events
    fun saveEvent(
        event: Event,
        selectedDishIds: List<Long>,
        customDishNames: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            val isNew = event.id == 0L
            val slug = if (event.slug.isBlank()) "ev-${System.currentTimeMillis() % 100000}" else event.slug
            val eventToSave = event.copy(slug = slug)
            val eventId = repository.saveEvent(eventToSave, selectedDishIds, customDishNames)
            loadEventDetails(eventId)

            val host = repository.getUserById(eventToSave.hostUserId)
            val hostName = host?.fullName ?: "L'hôte"

            if (isNew) {
                addNotification(
                    title = "🎉 Nouveau repas Daret programmé !",
                    message = "L'hôte $hostName organise un repas le ${eventToSave.date} à ${eventToSave.venueName}.",
                    type = NotificationType.NEW_EVENT,
                    eventId = eventId,
                    eventSlug = slug
                )
            } else {
                addNotification(
                    title = "🍲 Menu & Infos mis à jour par $hostName",
                    message = "$hostName a mis à jour le menu et les consignes de réception pour le repas du ${eventToSave.date}.",
                    type = NotificationType.MENU_UPDATED,
                    eventId = eventId,
                    eventSlug = slug
                )
            }
        }
    }

    fun updateEventStatus(eventId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateEventStatus(eventId, newStatus)
        }
    }

    fun duplicateEvent(eventId: Long) {
        viewModelScope.launch {
            repository.duplicateEvent(eventId)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }

    // Dishes
    fun saveDish(dish: Dish) {
        viewModelScope.launch {
            if (dish.id == 0L) {
                repository.insertDish(dish)
            } else {
                repository.updateDish(dish)
            }
        }
    }

    fun setSearchQueryDishes(query: String) {
        _uiState.update { it.copy(searchQueryDishes = query) }
    }

    fun setDishCategoryFilter(category: String) {
        _uiState.update { it.copy(selectedDishCategoryFilter = category) }
    }

    // Attendance
    fun submitAttendance(
        eventId: Long,
        userId: Long,
        response: String,
        guests: Int,
        dietaryNote: String,
        message: String
    ) {
        viewModelScope.launch {
            repository.submitAttendance(
                eventId = eventId,
                userId = userId,
                response = response,
                additionalGuests = guests,
                dietaryNote = dietaryNote,
                message = message
            )
            loadEventDetails(eventId)

            val user = repository.getUserById(userId)
            val userName = user?.fullName ?: "Un membre"
            val responseText = when (response) {
                "present" -> "présence confirmée"
                "maybe" -> "réponse : peut-être"
                "absent" -> "absence confirmée"
                else -> "réponse mise à jour"
            }
            addNotification(
                title = "✅ Inscription RSVP enregistrée",
                message = "$userName ($responseText) avec $guests accompagnateur(s).",
                type = NotificationType.GUEST_RSVP,
                eventId = eventId
            )
        }
    }

    fun toggleRsvp(eventId: Long, newResponse: String) {
        val currentUserId = _uiState.value.currentUserId
        submitAttendance(
            eventId = eventId,
            userId = currentUserId,
            response = newResponse,
            guests = 0,
            dietaryNote = "",
            message = ""
        )
    }

    // Member Dish Suggestion
    fun suggestDishForEvent(eventId: Long, dishName: String, suggestedByUserId: Long) {
        viewModelScope.launch {
            val user = repository.getUserById(suggestedByUserId)
            val userName = user?.fullName ?: "Un membre"
            val newDish = Dish(
                nameFr = dishName,
                nameAr = "",
                category = "main",
                description = "Suggéré par $userName pour le repas"
            )
            val dishId = repository.insertDish(newDish)
            val event = repository.getEventById(eventId)
            if (event != null) {
                val currentDishes = repository.getDishesForEvent(eventId).map { it.id }.toMutableList()
                if (!currentDishes.contains(dishId)) {
                    currentDishes.add(dishId)
                    repository.saveEvent(event, currentDishes)
                    loadEventDetails(eventId)

                    addNotification(
                        title = "💡 Suggestion de plat au menu !",
                        message = "$userName a suggéré '$dishName' pour le repas.",
                        type = NotificationType.MENU_UPDATED,
                        eventId = eventId,
                        eventSlug = event.slug
                    )
                }
            }
        }
    }

    // WhatsApp Invitation Link Sharing Helper for Daret
    fun generateWhatsAppMessage(
        event: Event,
        hostName: String,
        coHostName: String? = null,
        dishesNames: String
    ): String {
        val publicLink = "${BuildConfig.INVITE_BASE_URL.trimEnd('/')}/${event.slug}"
        val menuText = if (dishesNames.isNotBlank()) dishesNames else "Menu gourmand marocain"
        val hostsText = if (!coHostName.isNullOrBlank()) {
            "$hostName & $coHostName"
        } else {
            hostName.ifBlank { "votre hôte" }
        }

        return """
            🍲 DARET – LA ROTATION GOURMANDE 🇲🇦

            Salam les amis 👋

            C’est au tour de $hostsText de nous recevoir !

            📅 Date & Heure : ${event.date} à ${event.startTime}
            📍 Lieu : ${event.venueName} (${event.address})
            🤝 Hôtes : $hostsText
            🍽️ Menu : $menuText

            ⚠️ Règle Daret : chaque invité hors groupe (+1) apporte un dessert, sauf s'il rejoint définitivement la rotation.

            👉 Confirmez votre présence & vos accompagnateurs ici :
            $publicLink
        """.trimIndent()
    }

    fun shareEventOnWhatsApp(
        context: Context,
        event: Event,
        hostName: String,
        coHostName: String? = null,
        dishesNames: String = ""
    ) {
        viewModelScope.launch {
            val finalDishesNames = if (dishesNames.isNotBlank()) {
                dishesNames
            } else {
                val dishes = repository.getDishesForEvent(event.id)
                if (dishes.isNotEmpty()) dishes.joinToString(", ") { it.nameFr } else "Menu gourmand marocain"
            }

            val message = generateWhatsAppMessage(event, hostName, coHostName, finalDishesNames)
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, message)
                type = "text/plain"
                setPackage("com.whatsapp")
            }
            try {
                context.startActivity(sendIntent)
            } catch (e: Exception) {
                // Fallback to standard chooser
                val shareIntent = Intent.createChooser(
                    Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, message)
                        type = "text/plain"
                    }, "Partager l'invitation Daret"
                )
                context.startActivity(shareIntent)
            }
        }
    }

    fun openGoogleMaps(context: Context, mapsUrl: String, address: String) {
        val intent = if (mapsUrl.isNotBlank()) {
            Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl))
        } else {
            val encoded = URLEncoder.encode(address, "UTF-8")
            Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Ouvrir le lieu"))
        } catch (_: Exception) {
            Toast.makeText(context, "Aucune application de cartes disponible", Toast.LENGTH_SHORT).show()
        }
    }

    // Active Member Switcher
    fun setCurrentUserId(userId: Long) {
        _uiState.update { it.copy(currentUserId = userId) }
    }

    // Profile Editing (User editing their own profile)
    fun updateMyProfile(
        userId: Long,
        fullName: String,
        phoneNumber: String,
        whatsappNumber: String,
        profileImage: String,
        foodPreferences: String,
        notes: String
    ) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null) {
                val updated = user.copy(
                    fullName = fullName.ifBlank { user.fullName },
                    phoneNumber = phoneNumber,
                    whatsappNumber = whatsappNumber,
                    profileImage = profileImage,
                    foodPreferences = foodPreferences,
                    notes = notes,
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateUser(updated)
            }
        }
    }

    // Suggestions System
    fun submitSuggestion(
        type: String, // "date_change", "location_change", "absence", "dish_suggestion", "extra_dish_request"
        title: String,
        description: String,
        suggestedValue: String = "",
        eventId: Long? = null,
        eventTitle: String? = null
    ) {
        viewModelScope.launch {
            val user = repository.getUserById(_uiState.value.currentUserId) ?: return@launch
            val suggestion = Suggestion(
                userId = user.id,
                userName = user.fullName,
                eventId = eventId,
                eventTitle = eventTitle,
                type = type,
                title = title,
                description = description,
                suggestedValue = suggestedValue,
                status = "pending",
                createdAt = System.currentTimeMillis()
            )
            repository.insertSuggestion(suggestion)

            // Trigger notification for Admin
            val typeLabel = when (type) {
                "date_change" -> "📅 Changement de date"
                "location_change" -> "📍 Changement de lieu"
                "absence" -> "🚫 Déclaration d'absence"
                "dish_suggestion" -> "🍲 Suggestion de plat"
                "extra_dish_request" -> "⚡ Demande d'accord Admin (plat supplémentaire)"
                else -> "💡 Suggestion"
            }

            val newNotif = NotificationItem(
                title = "Nouvelle suggestion : $typeLabel",
                message = "${user.fullName} propose : \"$title\". ${if (suggestedValue.isNotBlank()) "($suggestedValue)" else ""}",
                timestamp = System.currentTimeMillis(),
                type = NotificationType.GENERAL,
                isRead = false
            )
            val currentList = _uiState.value.notifications.toMutableList()
            currentList.add(0, newNotif)
            _uiState.update {
                it.copy(
                    notifications = currentList,
                    unreadNotificationCount = it.unreadNotificationCount + 1,
                    latestNotificationBanner = newNotif
                )
            }
        }
    }

    fun processSuggestion(suggestion: Suggestion, approve: Boolean) {
        viewModelScope.launch {
            val newStatus = if (approve) "approved" else "rejected"
            repository.updateSuggestion(suggestion.copy(status = newStatus))

            if (approve) {
                // Execute actions based on type
                when (suggestion.type) {
                    "date_change" -> {
                        suggestion.eventId?.let { evId ->
                            val event = repository.getEventById(evId)
                            if (event != null && suggestion.suggestedValue.isNotBlank()) {
                                repository.updateEventDetails(
                                    event.copy(date = suggestion.suggestedValue)
                                )
                            }
                        }
                    }
                    "location_change" -> {
                        suggestion.eventId?.let { evId ->
                            val event = repository.getEventById(evId)
                            if (event != null && suggestion.suggestedValue.isNotBlank()) {
                                repository.updateEventDetails(
                                    event.copy(
                                        address = suggestion.suggestedValue,
                                        venueName = suggestion.suggestedValue
                                    )
                                )
                            }
                        }
                    }
                    "absence" -> {
                        val user = repository.getUserById(suggestion.userId)
                        if (user != null) {
                            repository.updateUser(user.copy(notes = "Absence déclarée : ${suggestion.suggestedValue}"))
                        }
                    }
                    "dish_suggestion" -> {
                        if (suggestion.suggestedValue.isNotBlank()) {
                            val newDish = Dish(
                                nameFr = suggestion.suggestedValue,
                                category = "main",
                                description = "Suggéré par ${suggestion.userName}"
                            )
                            val dishId = repository.insertDish(newDish)
                            suggestion.eventId?.let { evId ->
                                val event = repository.getEventById(evId)
                                if (event != null) {
                                    val currentDishes = repository.getDishesForEvent(evId).map { it.id }.toMutableList()
                                    if (!currentDishes.contains(dishId)) {
                                        currentDishes.add(dishId)
                                        repository.saveEvent(event, currentDishes)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Send notification to member
            val statusText = if (approve) "approuvée ✅" else "refusée ❌"
            val notif = NotificationItem(
                title = "Suggestion $statusText",
                message = "Votre suggestion \"${suggestion.title}\" a été $statusText par l'Admin.",
                timestamp = System.currentTimeMillis(),
                type = NotificationType.GENERAL,
                isRead = false
            )
            val currentList = _uiState.value.notifications.toMutableList()
            currentList.add(0, notif)
            _uiState.update {
                it.copy(
                    notifications = currentList,
                    unreadNotificationCount = it.unreadNotificationCount + 1,
                    latestNotificationBanner = notif
                )
            }
        }
    }

    // Dish Voting
    fun toggleDishVote(eventId: Long, dishId: Long) {
        viewModelScope.launch {
            val userId = _uiState.value.currentUserId
            repository.toggleDishVote(eventId, dishId, userId)
        }
    }
}

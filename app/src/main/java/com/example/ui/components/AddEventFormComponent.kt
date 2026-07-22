package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * Modern, elegant form component allowing users to add or edit an event.
 * Includes:
 * - Event date and time picker / quick presets
 * - Location details (Venue name, address, Google Maps link)
 * - Selecting two co-hosts from the member list (Host 1 & Host 2)
 * - Choosing one of the predefined Moroccan dishes with visual previews
 * - Additional settings (Event type, dress code, description, dessert penalty rule)
 */
@Composable
fun AddEventFormComponent(
    initialEvent: Event? = null,
    users: List<User>,
    availableDishes: List<Dish>,
    initialSelectedDishIds: List<Long> = emptyList(),
    events: List<Event> = emptyList(),
    rotationQueue: List<com.example.data.model.RotationItem> = emptyList(),
    onCancel: () -> Unit,
    onSave: (Event, selectedDishIds: List<Long>, customDishes: List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Active members
    val activeMembers = remember(users) { users.filter { it.active } }

    // Calculate Host suggestions using fair distribution rotation calculator
    val hostSuggestions = remember(users, events, rotationQueue) {
        com.example.util.HostRotationCalculator.getFairHostSuggestions(users, events, rotationQueue)
    }
    val topSuggestion = hostSuggestions.firstOrNull()

    // Host 1 (Primary) & Host 2 (Co-host)
    var primaryHostId by remember { mutableLongStateOf(initialEvent?.hostUserId ?: (activeMembers.firstOrNull()?.id ?: 1L)) }
    var coHostId by remember { mutableStateOf<Long?>(initialEvent?.coHostUserId) }

    // Title
    var title by remember { mutableStateOf(initialEvent?.title ?: "") }

    // Date & Time
    val defaultDate = remember {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 14) // Next rotation usually in 2 weeks
        sdf.format(cal.time)
    }
    var date by remember { mutableStateOf(initialEvent?.date ?: defaultDate) }
    var startTime by remember { mutableStateOf(initialEvent?.startTime ?: "13:30") }
    var eventType by remember { mutableStateOf(initialEvent?.eventType ?: "lunch") }

    // Location
    var venueName by remember { mutableStateOf(initialEvent?.venueName ?: "") }
    var address by remember { mutableStateOf(initialEvent?.address ?: "") }
    var mapsUrl by remember { mutableStateOf(initialEvent?.googleMapsUrl ?: "") }

    // Moroccan Dish Selection
    val selectedDishIds = remember { mutableStateListOf<Long>().apply { addAll(initialSelectedDishIds) } }
    var selectedMainDishId by remember {
        mutableStateOf<Long?>(
            initialSelectedDishIds.firstOrNull() ?: availableDishes.firstOrNull()?.id
        )
    }
    var dishCategoryFilter by remember { mutableStateOf("all") }
    var dishSearchQuery by remember { mutableStateOf("") }

    val filteredDishes = remember(availableDishes, dishCategoryFilter, dishSearchQuery) {
        availableDishes.filter { dish ->
            val matchesCategory = when (dishCategoryFilter) {
                "poulet" -> dish.nameFr.lowercase().contains("poulet") || dish.nameFr.lowercase().contains("pastilla") || dish.nameFr.lowercase().contains("rfissa") || dish.nameFr.lowercase().contains("seffa")
                "viande" -> dish.nameFr.lowercase().contains("agneau") || dish.nameFr.lowercase().contains("méchoui") || dish.nameFr.lowercase().contains("tanjia") || dish.nameFr.lowercase().contains("mrouzia") || dish.nameFr.lowercase().contains("viande") || dish.nameFr.lowercase().contains("gigot")
                "poisson" -> dish.nameFr.lowercase().contains("poisson") || dish.nameFr.lowercase().contains("fruits de mer")
                "starter_dessert" -> dish.category == "starter" || dish.category == "dessert" || dish.category == "drink"
                else -> true
            }
            val matchesSearch = dishSearchQuery.isBlank() ||
                    dish.nameFr.contains(dishSearchQuery, ignoreCase = true) ||
                    dish.nameAr.contains(dishSearchQuery, ignoreCase = true)

            matchesCategory && matchesSearch
        }
    }

    // Additional fields
    var dressCode by remember { mutableStateOf(initialEvent?.dressCode ?: "Tenue décontractée / Beldi") }
    var description by remember { mutableStateOf(initialEvent?.description ?: "") }
    var dessertPenaltyEnabled by remember { mutableStateOf(initialEvent?.dessertPenaltyEnabled ?: true) }

    // Auto-update event title when primary host or co-host changes
    LaunchedEffect(primaryHostId, coHostId) {
        val host1Name = activeMembers.firstOrNull { it.id == primaryHostId }?.fullName ?: "Hôte"
        val host2Name = activeMembers.firstOrNull { it.id == coHostId }?.fullName
        if (title.isBlank() || title.startsWith("Daret Food – ")) {
            title = if (host2Name != null) {
                "Daret Food – Repas chez $host1Name & $host2Name"
            } else {
                "Daret Food – Repas chez $host1Name"
            }
        }
    }

    // Auto update selected dish list when main dish id changes
    LaunchedEffect(selectedMainDishId) {
        if (selectedMainDishId != null) {
            if (!selectedDishIds.contains(selectedMainDishId!!)) {
                selectedDishIds.clear()
                selectedDishIds.add(selectedMainDishId!!)
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CreamSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(DeepGreenPrimary, TerracottaPrimary)
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.EventAvailable,
                                contentDescription = null,
                                tint = SandAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (initialEvent == null) "Créer un événement" else "Modifier l'événement",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Remplissez les détails du prochain repas Daret Food",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // 1. SELECT CO-HOSTS (HOST 1 & HOST 2)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = TerracottaPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "1. Hôtes de l'événement (2 co-hôtes)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }

                    Text(
                        text = "Sélectionnez le 1er hôte et le 2ème co-hôte organisateurs du repas :",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    // Rotation Tracking Auto-Suggestion Banner
                    if (topSuggestion != null && initialEvent == null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = SaffronContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = TerracottaPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Suggestion d'équité (Rotation)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = TerracottaPrimary
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            primaryHostId = topSuggestion.primaryHost.id
                                            topSuggestion.coHost?.let { coHostId = it.id }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Appliquer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    text = "👑 1er Hôte : ${topSuggestion.primaryHost.fullName}" + (topSuggestion.coHost?.let { " • 🤝 Co-hôte : ${it.fullName}" } ?: ""),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "Motif : ${topSuggestion.scoreExplanation}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    // Primary Host Selection
                    Text("Premier Hôte (Principal) *", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TerracottaPrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        activeMembers.forEach { member ->
                            val isSelected = primaryHostId == member.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) TerracottaContainer else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) TerracottaPrimary else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        primaryHostId = member.id
                                        if (coHostId == member.id) {
                                            coHostId = null
                                        }
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        primaryHostId = member.id
                                        if (coHostId == member.id) coHostId = null
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = TerracottaPrimary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = member.fullName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp
                                    )
                                    if (member.whatsappNumber.isNotBlank()) {
                                        Text(member.whatsappNumber, fontSize = 11.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 4.dp), color = SandAccent.copy(alpha = 0.3f))

                    // Co-Host Selection
                    Text("Deuxième Co-hôte (Partenaire 🤝)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DeepGreenPrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        // Option: No co-host
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (coHostId == null) DeepGreenContainer else Color.White)
                                .clickable { coHostId = null }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = coHostId == null,
                                onClick = { coHostId = null },
                                colors = RadioButtonDefaults.colors(selectedColor = DeepGreenPrimary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Un seul hôte (Pas de 2ème co-hôte)", fontSize = 13.sp, color = TextDark)
                        }

                        // Options: Members other than primary host
                        activeMembers.filter { it.id != primaryHostId }.forEach { member ->
                            val isSelected = coHostId == member.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) DeepGreenContainer else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) DeepGreenPrimary else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { coHostId = member.id }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { coHostId = member.id },
                                    colors = RadioButtonDefaults.colors(selectedColor = DeepGreenPrimary)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = member.fullName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp
                                    )
                                    if (member.whatsappNumber.isNotBlank()) {
                                        Text(member.whatsappNumber, fontSize = 11.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. DATE AND TIME
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = TerracottaPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "2. Date et Heure de la rencontre",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }

                    // Quick date presets
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            AssistChip(
                                onClick = {
                                    val cal = Calendar.getInstance()
                                    cal.add(Calendar.DAY_OF_YEAR, 7)
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    date = sdf.format(cal.time)
                                },
                                label = { Text("Dans 1 semaine", fontSize = 11.sp) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    val cal = Calendar.getInstance()
                                    cal.add(Calendar.DAY_OF_YEAR, 14)
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    date = sdf.format(cal.time)
                                },
                                label = { Text("Dans 2 semaines", fontSize = 11.sp) }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    val cal = Calendar.getInstance()
                                    cal.add(Calendar.MONTH, 1)
                                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                    date = sdf.format(cal.time)
                                },
                                label = { Text("Mois prochain", fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = date,
                            onValueChange = { date = it },
                            label = { Text("Date (AAAA-MM-JJ) *") },
                            leadingIcon = { Icon(Icons.Outlined.CalendarToday, contentDescription = null) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("Heure *") },
                            placeholder = { Text("13:30") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Event Type
                    Text("Type de repas", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "lunch" to "Déjeuner (13:30)",
                            "dinner" to "Dîner (20:00)",
                            "brunch" to "Brunch (11:30)",
                            "tea" to "Thé / Gouters (16:30)"
                        ).forEach { (typeKey, label) ->
                            item {
                                FilterChip(
                                    selected = eventType == typeKey,
                                    onClick = {
                                        eventType = typeKey
                                        when (typeKey) {
                                            "lunch" -> startTime = "13:30"
                                            "dinner" -> startTime = "20:00"
                                            "brunch" -> startTime = "11:30"
                                            "tea" -> startTime = "16:30"
                                        }
                                    },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // 3. LOCATION
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = TerracottaPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "3. Lieu & Adresse de réception",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }

                    OutlinedTextField(
                        value = venueName,
                        onValueChange = { venueName = it },
                        label = { Text("Nom du lieu / Résidence *") },
                        placeholder = { Text("ex: Maison Tazi, Villa Agdal, Chez Youssef") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Adresse complète *") },
                        placeholder = { Text("ex: 12 Rue des Oliviers, quartier Anfa, Casablanca") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = mapsUrl,
                        onValueChange = { mapsUrl = it },
                        label = { Text("Lien Google Maps (Optionnel)") },
                        placeholder = { Text("https://maps.google.com/...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // 4. PREDEFINED MOROCCAN DISH SELECTION
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CreamSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Restaurant,
                                contentDescription = null,
                                tint = TerracottaPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "4. Choix du plat marocain prédéfini",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = TerracottaContainer
                        ) {
                            Text(
                                text = "${filteredDishes.size} plats",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TerracottaPrimary
                            )
                        }
                    }

                    Text(
                        text = "Choisissez le plat principal traditionnel parmi la sélection officielle Daret Food :",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    // Search input
                    OutlinedTextField(
                        value = dishSearchQuery,
                        onValueChange = { dishSearchQuery = it },
                        placeholder = { Text("Rechercher un plat (ex: Tajine, Pastilla...)", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (dishSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { dishSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Effacer", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    // Filter chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val categories = listOf(
                            "all" to "Tous 🇲🇦",
                            "poulet" to "Poulet & Pastilla 🍗",
                            "viande" to "Viandes & Agneau 🥩",
                            "poisson" to "Poissons 🐟",
                            "starter_dessert" to "Entrées & Desserts 🍊"
                        )
                        items(categories) { (catKey, catLabel) ->
                            FilterChip(
                                selected = dishCategoryFilter == catKey,
                                onClick = { dishCategoryFilter = catKey },
                                label = { Text(catLabel, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Predefined Dishes List / Cards
                    if (filteredDishes.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aucun plat ne correspond à votre recherche.",
                                fontSize = 12.sp,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredDishes.forEach { dish ->
                                val isSelected = selectedMainDishId == dish.id

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedMainDishId = dish.id
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) DeepGreenContainer else Color.White
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) DeepGreenPrimary else SandAccent.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedMainDishId = dish.id },
                                            colors = RadioButtonDefaults.colors(selectedColor = DeepGreenPrimary)
                                        )

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Thumbnail dish image preview if available
                                        if (dish.image.isNotBlank()) {
                                            val resId = context.resources.getIdentifier(
                                                dish.image,
                                                "drawable",
                                                context.packageName
                                            )
                                            if (resId != 0) {
                                                Image(
                                                    painter = painterResource(id = resId),
                                                    contentDescription = dish.nameFr,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(52.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = dish.nameFr,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    color = if (isSelected) DeepGreenPrimary else TextDark,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (dish.nameAr.isNotBlank()) {
                                                    Text(
                                                        text = dish.nameAr,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TerracottaPrimary
                                                    )
                                                }
                                            }

                                            if (dish.description.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = dish.description,
                                                    fontSize = 11.sp,
                                                    color = TextMuted,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. EVENT TITLE & ADDITIONAL DETAILS
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titre officiel de l'événement *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = dressCode,
                onValueChange = { dressCode = it },
                label = { Text("Code vestimentaire") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description & Instructions aux invités") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // Dessert Penalty Switch
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = TerracottaContainer.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Règle Daret Food (+1 = Dessert Penalty 🍮)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TerracottaPrimary
                        )
                        Text(
                            text = "Rappelle aux accompagnateurs qu'ils doivent apporter un dessert s'ils sont hors boucle",
                            fontSize = 11.sp,
                            color = TextDark
                        )
                    }
                    Switch(
                        checked = dessertPenaltyEnabled,
                        onCheckedChange = { dessertPenaltyEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = TerracottaPrimary)
                    )
                }
            }

            // ACTION BUTTONS (Cancel & Save)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Annuler")
                }

                Button(
                    onClick = {
                        if (title.isNotBlank() && venueName.isNotBlank() && address.isNotBlank()) {
                            val finalDishIds = if (selectedMainDishId != null) {
                                listOf(selectedMainDishId!!)
                            } else {
                                selectedDishIds.toList()
                            }

                            val newEvent = (initialEvent ?: Event(
                                title = title,
                                slug = "ev-${System.currentTimeMillis() % 10000}",
                                hostUserId = primaryHostId,
                                coHostUserId = coHostId,
                                date = date,
                                startTime = startTime,
                                venueName = venueName,
                                address = address
                            )).copy(
                                title = title,
                                hostUserId = primaryHostId,
                                coHostUserId = coHostId,
                                eventType = eventType,
                                date = date,
                                startTime = startTime,
                                venueName = venueName,
                                address = address,
                                googleMapsUrl = mapsUrl,
                                description = description,
                                dressCode = dressCode,
                                dessertPenaltyEnabled = dessertPenaltyEnabled,
                                updatedAt = System.currentTimeMillis()
                            )

                            onSave(newEvent, finalDishIds, emptyList())
                        }
                    },
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                    shape = RoundedCornerShape(12.dp),
                    enabled = title.isNotBlank() && venueName.isNotBlank() && address.isNotBlank()
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enregistrer L'événement", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

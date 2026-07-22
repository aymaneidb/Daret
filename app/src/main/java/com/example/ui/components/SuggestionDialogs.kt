package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.model.Event
import com.example.data.model.Suggestion
import com.example.ui.theme.*

@Composable
fun SuggestionDialog(
    userDishSuggestionCount: Int,
    upcomingEvents: List<Event>,
    onDismiss: () -> Unit,
    onSubmitSuggestion: (
        type: String,
        title: String,
        description: String,
        suggestedValue: String,
        eventId: Long?,
        eventTitle: String?
    ) -> Unit
) {
    var selectedType by remember { mutableStateOf("date_change") } // date_change, location_change, absence, dish_suggestion
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var suggestedValue by remember { mutableStateOf("") }
    var selectedEvent by remember { mutableStateOf<Event?>(upcomingEvents.firstOrNull()) }

    val isDishLimitReached = selectedType == "dish_suggestion" && userDishSuggestionCount >= 3

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("💡 Faire une suggestion à l'Admin", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Proposer un changement de date, lieu, absence ou plat", fontSize = 12.sp, color = TextMuted)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Category Selector
                Text("Type de suggestion", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "date_change" to ("📅 Changement de date"),
                        "location_change" to ("📍 Changement de lieu / place"),
                        "absence" to ("🚫 Déclaration d'absence"),
                        "dish_suggestion" to ("🍲 Suggestion de plat ($userDishSuggestionCount/3)")
                    ).forEach { (typeKey, label) ->
                        val isSelected = selectedType == typeKey
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedType = typeKey },
                            color = if (isSelected) DeepGreenContainer else CreamSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) DeepGreenPrimary else Color.LightGray
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedType = typeKey }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Dish Limit Warning Banner
                if (isDishLimitReached) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = TerracottaContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, TerracottaPrimary)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "⚠️ Limite de 3 plats atteinte",
                                fontWeight = FontWeight.Bold,
                                color = TerracottaPrimary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Vous avez déjà proposé 3 plats personnalisés. Soumettez cette demande pour solliciter une dérogation exceptionnelle auprès de l'Admin.",
                                fontSize = 11.sp,
                                color = TextDark
                            )
                        }
                    }
                }

                // Event Selector if applicable
                if (upcomingEvents.isNotEmpty() && selectedType != "absence") {
                    Text("Événement concerné", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        upcomingEvents.take(3).forEach { ev ->
                            FilterChip(
                                selected = selectedEvent?.id == ev.id,
                                onClick = { selectedEvent = ev },
                                label = { Text(ev.title, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = {
                        Text(
                            when (selectedType) {
                                "date_change" -> "Sujet / Date proposée"
                                "location_change" -> "Nouveau lieu proposé"
                                "absence" -> "Période d'absence"
                                "dish_suggestion" -> "Nom du plat à ajouter"
                                else -> "Titre de la suggestion"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when (selectedType) {
                                "date_change" -> "ex: Reporter au Samedi 12 Septembre"
                                "location_change" -> "ex: Chez Mehdi à Gueliz"
                                "absence" -> "ex: Absent du 10 au 20 Août"
                                "dish_suggestion" -> "ex: Tanjia Marrakchia originale"
                                else -> "Décrivez brièvement..."
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = suggestedValue,
                    onValueChange = { suggestedValue = it },
                    label = { Text("Valeur précise (Date YYYY-MM-DD / Adresse / Plat)") },
                    placeholder = { Text("ex: 2026-09-12 ou Tanjia") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Raison / Message explicatif") },
                    placeholder = { Text("Pourquoi proposez-vous ce changement ?") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalType = if (isDishLimitReached) "extra_dish_request" else selectedType
                    val finalTitle = title.ifBlank { "Suggestion de ${selectedEvent?.title ?: "Daret Food"}" }
                    onSubmitSuggestion(
                        finalType,
                        finalTitle,
                        description,
                        suggestedValue,
                        selectedEvent?.id,
                        selectedEvent?.title
                    )
                    onDismiss()
                },
                enabled = title.isNotBlank() || suggestedValue.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = if (isDishLimitReached) "Demander accord Admin (+1 plat)" else "Envoyer la suggestion",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun AdminSuggestionsDialog(
    suggestions: List<Suggestion>,
    onDismiss: () -> Unit,
    onProcessSuggestion: (Suggestion, Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📥 Suggestions reçues des membres", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            if (suggestions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aucune suggestion en attente.", color = TextMuted, fontSize = 13.sp)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    suggestions.forEach { sug ->
                        val isPending = sug.status == "pending"
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = when (sug.status) {
                                "approved" -> DeepGreenContainer
                                "rejected" -> TerracottaContainer
                                else -> CreamSurface
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when (sug.type) {
                                            "date_change" -> "📅 Changement de Date"
                                            "location_change" -> "📍 Changement de Lieu"
                                            "absence" -> "🚫 Absences"
                                            "dish_suggestion" -> "🍲 Plat Proposé"
                                            "extra_dish_request" -> "⚡ Demande Plat Sup."
                                            else -> "💡 Suggestion"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepGreenPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (sug.status) {
                                            "approved" -> DeepGreenPrimary
                                            "rejected" -> TerracottaPrimary
                                            else -> SaffronContainer
                                        }
                                    ) {
                                        Text(
                                            text = sug.status.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sug.status == "pending") SandOnContainer else Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(sug.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Proposé par : ${sug.userName}", fontSize = 11.sp, color = TextMuted)

                                if (sug.suggestedValue.isNotBlank()) {
                                    Text("Valeur : ${sug.suggestedValue}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (sug.description.isNotBlank()) {
                                    Text("Message : ${sug.description}", fontSize = 11.sp, color = TextDark)
                                }

                                if (isPending) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = { onProcessSuggestion(sug, false) },
                                            modifier = Modifier.height(32.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Refuser ❌", fontSize = 11.sp)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = { onProcessSuggestion(sug, true) },
                                            modifier = Modifier.height(32.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Approuver ✅", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer")
            }
        }
    )
}

package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Dish
import com.example.data.model.Event
import com.example.data.model.User
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EventDialog(
    event: Event? = null,
    users: List<User>,
    availableDishes: List<Dish>,
    initialSelectedDishIds: List<Long> = emptyList(),
    events: List<Event> = emptyList(),
    rotationQueue: List<com.example.data.model.RotationItem> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (Event, selectedDishIds: List<Long>, customDishes: List<String>) -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            AddEventFormComponent(
                initialEvent = event,
                users = users,
                availableDishes = availableDishes,
                initialSelectedDishIds = initialSelectedDishIds,
                events = events,
                rotationQueue = rotationQueue,
                onCancel = onDismiss,
                onSave = onSave
            )
        }
    }
}

@Composable
fun SuggestDishDialog(
    eventTitle: String,
    availableDishes: List<Dish>,
    onDismiss: () -> Unit,
    onSuggest: (dishName: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: From Database, 1: Custom
    var selectedDishName by remember { mutableStateOf("") }
    var customDishName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("💡 Proposer un plat pour $eventTitle", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "En tant que membre, vous pouvez suggérer un plat marocain à l'hôte pour enrichir le menu de la soirée !",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Base de plats", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Plat sur mesure", fontSize = 12.sp) }
                    )
                }

                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        availableDishes.forEach { dish ->
                            val isSelected = selectedDishName == dish.nameFr
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) DeepGreenContainer else CreamSurfaceVariant)
                                    .clickable { selectedDishName = dish.nameFr }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedDishName = dish.nameFr }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(dish.nameFr, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                    if (dish.nameAr.isNotBlank()) {
                                        Text(dish.nameAr, fontSize = 11.sp, color = TerracottaSecondary)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customDishName,
                        onValueChange = { customDishName = it },
                        label = { Text("Nom du plat suggéré") },
                        placeholder = { Text("ex: Seffa Medfouna au Poulet...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalName = if (selectedTab == 0) selectedDishName else customDishName.trim()
                    if (finalName.isNotBlank()) {
                        onSuggest(finalName)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Envoyer la suggestion")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}


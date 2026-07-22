package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Dish
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.components.DishDialog
import com.example.ui.components.DishItemCard
import com.example.ui.components.MoroccanHeaderCard
import com.example.ui.theme.*

@Composable
fun DishesScreen(
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDish by remember { mutableStateOf<Dish?>(null) }

    val filteredDishes = remember(uiState.dishes, searchQuery, selectedCategory) {
        uiState.dishes.filter { dish ->
            val matchesCategory = if (selectedCategory == "All") true else dish.category == selectedCategory
            val matchesSearch = if (searchQuery.isBlank()) true else {
                dish.nameFr.contains(searchQuery, ignoreCase = true) ||
                        dish.nameAr.contains(searchQuery, ignoreCase = true) ||
                        dish.description.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    Scaffold(
        floatingActionButton = {
            if (uiState.isAdminMode) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = TerracottaPrimary,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Dish")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nouveau plat", fontWeight = FontWeight.Bold)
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
                    title = "Gastronomie Marocaine (${uiState.dishes.size})",
                    subtitle = "Séléction des plus grands mets de notre patrimoine pour vos réceptions",
                    isAdminMode = uiState.isAdminMode,
                    onToggleAdminMode = { viewModel.toggleAdminMode() },
                    unreadNotificationCount = uiState.unreadNotificationCount,
                    onNotificationClick = { viewModel.toggleNotificationsDialog() }
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Rechercher un plat (ex: Pastilla, Tajine, Couscous)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CreamSurface,
                        unfocusedContainerColor = CreamSurface
                    )
                )
            }

            // Category Chips Row
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "All" to "Tous les plats",
                        "main" to "Plats principaux",
                        "starter" to "Entrées & Salades",
                        "dessert" to "Desserts & Douceurs",
                        "drink" to "Boissons & Thé"
                    ).forEach { (catKey, label) ->
                        item {
                            FilterChip(
                                selected = selectedCategory == catKey,
                                onClick = { selectedCategory = catKey },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Dishes List
            items(filteredDishes) { dish ->
                DishItemCard(
                    dish = dish,
                    isAdminMode = uiState.isAdminMode,
                    onEditDish = { editingDish = dish }
                )
            }
        }
    }

    // Add / Edit Dialog
    if (showAddDialog || editingDish != null) {
        DishDialog(
            dish = editingDish,
            onDismiss = { showAddDialog = false; editingDish = null },
            onSave = { savedDish ->
                viewModel.saveDish(savedDish)
                showAddDialog = false
                editingDish = null
            }
        )
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.ui.DournaUiState
import com.example.ui.DournaViewModel
import com.example.ui.components.MemberDialog
import com.example.ui.components.MemberGridCard
import com.example.ui.components.MemberItemCard
import com.example.ui.components.MoroccanHeaderCard
import com.example.ui.theme.*

@Composable
fun MembersScreen(
    uiState: DournaUiState,
    viewModel: DournaViewModel,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var userToDelete by remember { mutableStateOf<User?>(null) }

    val rotationMap = remember(uiState.rotationQueue) {
        uiState.rotationQueue.associate { it.userId to it.position }
    }

    val filteredUsers = remember(uiState.users, searchQuery) {
        if (searchQuery.isBlank()) uiState.users else {
            uiState.users.filter { it.fullName.contains(searchQuery, ignoreCase = true) || it.foodPreferences.contains(searchQuery, ignoreCase = true) }
        }
    }

    Scaffold(
        floatingActionButton = {
            if (uiState.isAdminMode) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = DeepGreenPrimary,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Member")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ajouter membre", fontWeight = FontWeight.Bold)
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
                    title = "Base des Membres (${uiState.users.size})",
                    subtitle = "Grille des membres, numéros WhatsApp & ordre de rotation Daret",
                    isAdminMode = uiState.isAdminMode,
                    onToggleAdminMode = { viewModel.toggleAdminMode() },
                    unreadNotificationCount = uiState.unreadNotificationCount,
                    onNotificationClick = { viewModel.toggleNotificationsDialog() }
                )
            }

            // Controls Bar: Search & Grid/List View Switcher
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Rechercher un membre...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CreamSurface,
                            unfocusedContainerColor = CreamSurface
                        ),
                        singleLine = true
                    )

                    // Grid / List Toggle Button
                    IconButton(
                        onClick = { isGridView = !isGridView },
                        modifier = Modifier
                            .size(52.dp)
                            .background(CreamSurface, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.Default.FormatListNumbered else Icons.Default.GridView,
                            contentDescription = "Toggle Grid/List View",
                            tint = DeepGreenPrimary
                        )
                    }
                }
            }

            // Reorder Banner Notice for Admin
            if (uiState.isAdminMode) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SandContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SandAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🔄", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mode Admin activé : Utilisez les flèches (▲/▼) pour réordonner la rotation en direct.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SandOnContainer
                            )
                        }
                    }
                }
            }

            // Data Grid View
            if (isGridView) {
                val userPairs = filteredUsers.chunked(2)
                itemsIndexed(userPairs) { rowIndex, pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        pair.forEachIndexed { itemIndex, user ->
                            val globalIndex = rowIndex * 2 + itemIndex
                            val pos = rotationMap[user.id]
                            Box(modifier = Modifier.weight(1f)) {
                                MemberGridCard(
                                    user = user,
                                    positionInRotation = pos,
                                    isAdminMode = uiState.isAdminMode,
                                    onEditUser = { editingUser = user },
                                    onDeleteUser = { userToDelete = user },
                                    onMoveUp = if (globalIndex > 0) {
                                        {
                                            val currentList = filteredUsers.map { it.id }.toMutableList()
                                            val temp = currentList[globalIndex]
                                            currentList[globalIndex] = currentList[globalIndex - 1]
                                            currentList[globalIndex - 1] = temp
                                            viewModel.reorderQueue(currentList, "Reordonnancement manuel de la rotation")
                                        }
                                    } else null,
                                    onMoveDown = if (globalIndex < filteredUsers.size - 1) {
                                        {
                                            val currentList = filteredUsers.map { it.id }.toMutableList()
                                            val temp = currentList[globalIndex]
                                            currentList[globalIndex] = currentList[globalIndex + 1]
                                            currentList[globalIndex + 1] = temp
                                            viewModel.reorderQueue(currentList, "Reordonnancement manuel de la rotation")
                                        }
                                    } else null
                                )
                            }
                        }
                        // If odd number of items, add an empty placeholder weight for balance
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // List Detail View
                itemsIndexed(filteredUsers) { index, user ->
                    val pos = rotationMap[user.id]
                    MemberItemCard(
                        user = user,
                        positionInRotation = pos,
                        isAdminMode = uiState.isAdminMode,
                        onEditUser = { editingUser = user },
                        onDeleteUser = { userToDelete = user },
                        onMoveUp = if (index > 0) {
                            {
                                val currentList = filteredUsers.map { it.id }.toMutableList()
                                val temp = currentList[index]
                                currentList[index] = currentList[index - 1]
                                currentList[index - 1] = temp
                                viewModel.reorderQueue(currentList, "Reordonnancement manuel de la rotation")
                            }
                        } else null,
                        onMoveDown = if (index < filteredUsers.size - 1) {
                            {
                                val currentList = filteredUsers.map { it.id }.toMutableList()
                                val temp = currentList[index]
                                currentList[index] = currentList[index + 1]
                                currentList[index + 1] = temp
                                viewModel.reorderQueue(currentList, "Reordonnancement manuel de la rotation")
                            }
                        } else null
                    )
                }
            }
        }
    }

    // Add / Edit Dialog
    if (showAddDialog || editingUser != null) {
        MemberDialog(
            user = editingUser,
            onDismiss = { showAddDialog = false; editingUser = null },
            onSave = { savedUser ->
                viewModel.saveMember(savedUser)
                showAddDialog = false
                editingUser = null
            }
        )
    }

    // Confirm Delete Dialog
    if (userToDelete != null) {
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Supprimer le membre") },
            text = { Text("Voulez-vous vraiment retirer ${userToDelete?.fullName} du groupe Daret Food ? Sa position en rotation sera réajustée.") },
            confirmButton = {
                Button(
                    onClick = {
                        userToDelete?.let { viewModel.deleteMember(it) }
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Red)
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}


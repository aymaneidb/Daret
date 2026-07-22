package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.User
import com.example.ui.theme.TerracottaPrimary

@Composable
fun MemberDialog(
    user: User? = null,
    onDismiss: () -> Unit,
    onSave: (User) -> Unit
) {
    var fullName by remember { mutableStateOf(user?.fullName ?: "") }
    var phone by remember { mutableStateOf(user?.phoneNumber ?: "") }
    var whatsapp by remember { mutableStateOf(user?.whatsappNumber ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var foodPref by remember { mutableStateOf(user?.foodPreferences ?: "") }
    var allergies by remember { mutableStateOf(user?.allergies ?: "") }
    var notes by remember { mutableStateOf(user?.notes ?: "") }
    var isActive by remember { mutableStateOf(user?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (user == null) "Ajouter un membre" else "Modifier le membre",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nom complet *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; if (whatsapp.isBlank()) whatsapp = it },
                    label = { Text("Numéro de téléphone *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("Numéro WhatsApp") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (Optionnel)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = foodPref,
                    onValueChange = { foodPref = it },
                    label = { Text("Préférences culinaires") },
                    placeholder = { Text("ex: Tajine d'agneau, Couscous...") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies / Restrictions") },
                    placeholder = { Text("ex: Sans arachides, Sans fruits de mer") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes & Disponibilités") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Membre actif dans la rotation")
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank()) {
                        val updated = (user ?: User(fullName = fullName, profileImage = "", phoneNumber = phone, whatsappNumber = whatsapp)).copy(
                            fullName = fullName,
                            phoneNumber = phone,
                            whatsappNumber = if (whatsapp.isBlank()) phone else whatsapp,
                            email = email,
                            foodPreferences = foodPref,
                            allergies = allergies,
                            notes = notes,
                            active = isActive,
                            updatedAt = System.currentTimeMillis()
                        )
                        onSave(updated)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

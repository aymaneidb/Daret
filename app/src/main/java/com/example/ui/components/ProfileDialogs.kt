package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.ui.theme.*

// Preset Moroccan Avatar options
val PRESET_AVATARS = listOf(
    "avatar_1", "avatar_2", "avatar_3", "avatar_4",
    "avatar_5", "avatar_6", "avatar_7", "avatar_8"
)

@Composable
fun MyProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (fullName: String, phone: String, whatsapp: String, image: String, preferences: String, notes: String) -> Unit
) {
    var fullName by remember { mutableStateOf(user.fullName) }
    var phoneNumber by remember { mutableStateOf(user.phoneNumber) }
    var whatsappNumber by remember { mutableStateOf(user.whatsappNumber) }
    var selectedImage by remember { mutableStateOf(user.profileImage) }
    var foodPreferences by remember { mutableStateOf(user.foodPreferences) }
    var notes by remember { mutableStateOf(user.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = SandContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = DeepGreenPrimary)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Mon Profil Membre", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Modifier mes coordonnées & préférences", fontSize = 12.sp, color = TextMuted)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar Selection
                Text("Photo de profil / Avatar", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(PRESET_AVATARS) { index, avatarKey ->
                        val isSelected = selectedImage == avatarKey
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) DeepGreenPrimary else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { selectedImage = avatarKey },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepGreenPrimary
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(DeepGreenPrimary.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nom complet") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Numéro de téléphone") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    label = { Text("Numéro WhatsApp") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = foodPreferences,
                    onValueChange = { foodPreferences = it },
                    label = { Text("Préférences alimentaires / Plats préférés") },
                    placeholder = { Text("ex: Tajine d'agneau, Sans sel, Halal...") },
                    leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes personnelles / Remarques") },
                    placeholder = { Text("ex: Indisponible les vendredis soirs...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(fullName, phoneNumber, whatsappNumber, selectedImage, foodPreferences, notes)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreenPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Enregistrer mon profil", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

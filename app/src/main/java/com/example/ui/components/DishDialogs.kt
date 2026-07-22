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
import androidx.compose.ui.unit.sp
import com.example.data.model.Dish
import com.example.ui.theme.TerracottaPrimary

@Composable
fun DishDialog(
    dish: Dish? = null,
    onDismiss: () -> Unit,
    onSave: (Dish) -> Unit
) {
    var nameFr by remember { mutableStateOf(dish?.nameFr ?: "") }
    var nameAr by remember { mutableStateOf(dish?.nameAr ?: "") }
    var category by remember { mutableStateOf(dish?.category ?: "main") }
    var description by remember { mutableStateOf(dish?.description ?: "") }
    var dietaryTags by remember { mutableStateOf(dish?.dietaryTags ?: "") }
    var servingSize by remember { mutableStateOf(dish?.servingSize ?: "6-8 personnes") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (dish == null) "Ajouter un plat marocain" else "Modifier le plat",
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
                    value = nameFr,
                    onValueChange = { nameFr = it },
                    label = { Text("Nom du plat (Français) *") },
                    placeholder = { Text("ex: Tajine de poulet au citron") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text("Nom en Arabe / Darija") },
                    placeholder = { Text("ex: طاجين الدجاج بالحامض") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Category Chips
                Text("Catégorie *", fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "starter" to "Entrée",
                        "main" to "Plat principal",
                        "side" to "Accompagnement",
                        "dessert" to "Dessert",
                        "drink" to "Boisson"
                    ).forEach { (catKey, label) ->
                        FilterChip(
                            selected = category == catKey,
                            onClick = { category = catKey },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description & Ingrédients") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dietaryTags,
                    onValueChange = { dietaryTags = it },
                    label = { Text("Tags allergènes / régimes (séparés par virgules)") },
                    placeholder = { Text("ex: vegetarian, nuts, gluten, seafood") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = servingSize,
                    onValueChange = { servingSize = it },
                    label = { Text("Taille de portion / personnes") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameFr.isNotBlank()) {
                        val newDish = (dish ?: Dish(nameFr = nameFr, category = category)).copy(
                            nameFr = nameFr,
                            nameAr = nameAr,
                            category = category,
                            description = description,
                            dietaryTags = dietaryTags,
                            servingSize = servingSize,
                            updatedAt = System.currentTimeMillis()
                        )
                        onSave(newDish)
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

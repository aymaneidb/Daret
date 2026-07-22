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
fun RotationAdjustmentDialog(
    user: User,
    allUsers: List<User>,
    onDismiss: () -> Unit,
    onConfirmAdjustment: (type: String, reason: String, targetUserId: Long?) -> Unit
) {
    var selectedType by remember { mutableStateOf("skip") } // skip, postpone, exchange
    var reasonText by remember { mutableStateOf("") }
    var targetExchangeUserId by remember { mutableStateOf<Long?>(null) }
    var showReasonError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Ajuster le tour de ${user.fullName}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choisissez l'action à appliquer sur la rotation :",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Radio buttons for action type
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        RadioButton(
                            selected = selectedType == "skip",
                            onClick = { selectedType = "skip" }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sauter ce tour (Passer à la fin de file)")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        RadioButton(
                            selected = selectedType == "postpone",
                            onClick = { selectedType = "postpone" }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reporter d'une position (Décaler de 1)")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        RadioButton(
                            selected = selectedType == "exchange",
                            onClick = { selectedType = "exchange" }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Échanger le tour avec un autre membre")
                    }
                }

                if (selectedType == "exchange") {
                    Text("Choisir le membre avec qui échanger :", fontWeight = FontWeight.SemiBold)
                    Column {
                        allUsers.filter { it.id != user.id }.forEach { other ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                RadioButton(
                                    selected = targetExchangeUserId == other.id,
                                    onClick = { targetExchangeUserId = other.id }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(other.fullName)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Mandatory Reason Field
                OutlinedTextField(
                    value = reasonText,
                    onValueChange = {
                        reasonText = it
                        showReasonError = false
                    },
                    label = { Text("Motif de la modification (Obligatoire) *") },
                    placeholder = { Text("ex: Voyage professionnel, Empêchement familial...") },
                    isError = showReasonError,
                    supportingText = if (showReasonError) {
                        { Text("Une explication est obligatoire pour tout ajustement de rotation.") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (reasonText.isBlank()) {
                        showReasonError = true
                    } else {
                        onConfirmAdjustment(selectedType, reasonText, targetExchangeUserId)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Appliquer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

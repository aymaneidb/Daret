package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.ui.theme.*

@Composable
fun MemberGridCard(
    user: User,
    positionInRotation: Int?,
    isAdminMode: Boolean,
    onEditUser: () -> Unit,
    onDeleteUser: () -> Unit,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isNextHost = positionInRotation == 1

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isNextHost) DeepGreenContainer.copy(alpha = 0.5f) else CreamSurface
        ),
        border = if (isNextHost) androidx.compose.foundation.BorderStroke(1.5.dp, DeepGreenPrimary) else androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Rotation Badge & Action Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (positionInRotation != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isNextHost) DeepGreenPrimary else SandContainer,
                        border = if (!isNextHost) androidx.compose.foundation.BorderStroke(1.dp, SandAccent) else null
                    ) {
                        Text(
                            text = if (isNextHost) "👑 Hôte #1" else "#$positionInRotation en file",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNextHost) Color.White else SandOnContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (isAdminMode) {
                    Row {
                        IconButton(onClick = onEditUser, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = onDeleteUser, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Profile Picture Avatar
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(if (user.active) TerracottaContainer else Color.LightGray.copy(alpha = 0.3f))
                    .border(
                        width = 2.dp,
                        color = if (user.active) TerracottaSecondary else Color.Gray,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.fullName.take(2).uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (user.active) TerracottaSecondary else Color.DarkGray
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full Name
            Text(
                text = user.fullName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Status Badge
            val statusText = if (!user.active) "Inactif" else if (user.unavailableUntil != null && user.unavailableUntil > System.currentTimeMillis()) "Indisponible" else "Actif"
            val statusColor = if (!user.active) Color.Gray else if (user.unavailableUntil != null && user.unavailableUntil > System.currentTimeMillis()) SandAccent else DeepGreenPrimary

            Text(
                text = statusText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Food Preferences / Notes if present
            if (user.foodPreferences.isNotBlank()) {
                Text(
                    text = "🍲 ${user.foodPreferences}",
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // WhatsApp Quick Action Button
            val whatsappNum = if (user.whatsappNumber.isNotBlank()) user.whatsappNumber else user.phoneNumber
            Surface(
                onClick = {
                    val cleanPhone = whatsappNum.replace(" ", "").replace("+", "")
                    val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode("Salam ${user.fullName}, à propos de la Daret Food...")}"
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (e: Exception) {
                        try {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${user.phoneNumber}")))
                        } catch (_: Exception) {}
                    }
                },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF25D366).copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25D366).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp",
                        tint = Color(0xFF128C7E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = whatsappNum,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF128C7E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Reorder controls for Admin
            if (isAdminMode && (onMoveUp != null || onMoveDown != null)) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onMoveUp?.invoke() },
                        enabled = onMoveUp != null,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowUpward,
                            contentDescription = "Monter dans la rotation",
                            tint = if (onMoveUp != null) DeepGreenPrimary else Color.LightGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text("Ordre", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)

                    IconButton(
                        onClick = { onMoveDown?.invoke() },
                        enabled = onMoveDown != null,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowDownward,
                            contentDescription = "Descendre dans la rotation",
                            tint = if (onMoveDown != null) DeepGreenPrimary else Color.LightGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MemberItemCard(
    user: User,
    positionInRotation: Int?,
    isAdminMode: Boolean,
    onEditUser: () -> Unit,
    onDeleteUser: () -> Unit,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CreamSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Avatar Circle with Initials
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (user.active) TerracottaContainer else Color.LightGray.copy(alpha = 0.4f)
                            )
                            .border(
                                width = 2.dp,
                                color = if (user.active) TerracottaSecondary else Color.Gray,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.fullName.take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (user.active) TerracottaSecondary else Color.DarkGray
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            if (positionInRotation != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = DeepGreenPrimary,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "#$positionInRotation",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Status Badge
                            val statusText = if (!user.active) "Inactif" else if (user.unavailableUntil != null && user.unavailableUntil > System.currentTimeMillis()) "Indisponible" else "Actif"
                            val statusColor = if (!user.active) Color.Gray else if (user.unavailableUntil != null && user.unavailableUntil > System.currentTimeMillis()) SandAccent else DeepGreenPrimary

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(statusColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = statusColor
                                )
                            }

                            if (user.foodPreferences.isNotBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "• ${user.foodPreferences}",
                                    fontSize = 11.sp,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Contact Actions (WhatsApp & Phone)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val whatsappNum = if (user.whatsappNumber.isNotBlank()) user.whatsappNumber else user.phoneNumber
                    IconButton(
                        onClick = {
                            val cleanPhone = whatsappNum.replace(" ", "").replace("+", "")
                            val url = "https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode("Salam ${user.fullName}, à propos de la Daret Food...")}"
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (e: Exception) {}
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp",
                            tint = Color(0xFF128C7E),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${user.phoneNumber}")))
                            } catch (e: Exception) {}
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call",
                            tint = TerracottaSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Allergies / Notes detail
            if (user.allergies.isNotBlank() || user.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CreamSurfaceVariant)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Dietary note",
                        tint = SandAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = listOfNotNull(
                            if (user.allergies.isNotBlank()) "Allergies: ${user.allergies}" else null,
                            if (user.notes.isNotBlank()) "Note: ${user.notes}" else null
                        ).joinToString(" | "),
                        fontSize = 11.sp,
                        color = TextDark
                    )
                }
            }

            // Admin reorder controls
            if (isAdminMode) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderLight)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Changer l'ordre :", fontSize = 11.sp, color = TextMuted)
                        IconButton(onClick = { onMoveUp?.invoke() }, enabled = onMoveUp != null, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = if (onMoveUp != null) DeepGreenPrimary else Color.LightGray)
                        }
                        IconButton(onClick = { onMoveDown?.invoke() }, enabled = onMoveDown != null, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = if (onMoveDown != null) DeepGreenPrimary else Color.LightGray)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onEditUser) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Modifier", fontSize = 12.sp)
                        }
                        TextButton(
                            onClick = onDeleteUser,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Supprimer", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}


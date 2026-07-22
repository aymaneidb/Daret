package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun MoroccanHeaderCard(
    title: String,
    subtitle: String,
    isAdminMode: Boolean,
    onToggleAdminMode: () -> Unit,
    modifier: Modifier = Modifier,
    unreadNotificationCount: Int = 0,
    onNotificationClick: (() -> Unit)? = null,
    actionButton: @Composable (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            DeepGreenPrimary,
                            Color(0xFF1E401A),
                            TerracottaSecondary
                        )
                    )
                )
        ) {
            // Geometric Moroccan zellige watermark overlay
            MoroccanZelligePattern(
                patternColor = SandAccent,
                accentColor = Color.White,
                alpha = 0.12f,
                tileRadiusDp = 22.dp
            )

            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, SandAccent.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.daret_brand_logo_1784717553445),
                                contentDescription = "Daret Logo",
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DARET – دَارَتْ",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SandAccent,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onNotificationClick != null) {
                            IconButton(onClick = onNotificationClick) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotificationCount > 0) {
                                            Badge(
                                                containerColor = TerracottaPrimary,
                                                contentColor = Color.White
                                            ) {
                                                Text(
                                                    text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notifications",
                                        tint = SandAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        // Mode Toggle Chip (Admin / Member Permission Switcher)
                        FilterChip(
                            selected = isAdminMode,
                            onClick = onToggleAdminMode,
                            label = {
                                Text(
                                    text = if (isAdminMode) "Admin" else "Membre",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAdminMode) DeepGreenPrimary else TerracottaSecondary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isAdminMode) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                    contentDescription = "Role Toggle",
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isAdminMode) DeepGreenPrimary else TerracottaSecondary
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.95f),
                                selectedContainerColor = CreamSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                borderColor = SandAccent
                            )
                        )
                    }
                }

                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )
                }

                if (actionButton != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    actionButton()
                }
            }
        }
    }
}


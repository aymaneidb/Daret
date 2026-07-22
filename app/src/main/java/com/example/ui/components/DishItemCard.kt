package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Dish
import com.example.ui.theme.*

@Composable
fun DishItemCard(
    dish: Dish,
    isAdminMode: Boolean,
    onEditDish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CreamSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dish Thumbnail
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TerracottaContainer),
                contentAlignment = Alignment.Center
            ) {
                val imageResId = when (dish.image) {
                    "img_pastilla_poulet_1784670828596" -> R.drawable.img_pastilla_poulet_1784670828596
                    "img_tajine_pruneaux_1784670838866" -> R.drawable.img_tajine_pruneaux_1784670838866
                    else -> null
                }

                if (imageResId != null) {
                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = dish.nameFr,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.RestaurantMenu,
                        contentDescription = null,
                        tint = TerracottaPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Dish Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dish.nameFr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        ),
                        maxLines = 1
                    )

                    if (isAdminMode) {
                        IconButton(onClick = onEditDish, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Dish", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (dish.nameAr.isNotBlank()) {
                    Text(
                        text = dish.nameAr,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TerracottaPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Chip
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DeepGreenContainer
                    ) {
                        Text(
                            text = dish.category.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepGreenSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Times served
                    Text(
                        text = "Servi ${dish.timesServed}x",
                        fontSize = 10.sp,
                        color = TextMuted
                    )

                    // Rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(12.dp))
                        Text(text = "${dish.popularityScore}/10", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SaffronGold)
                    }
                }

                if (dish.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dish.description,
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 2
                    )
                }

                // Dietary tags
                if (dish.dietaryTags.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        dish.dietaryTags.split(",").forEach { tag ->
                            if (tag.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = SaffronContainer
                                ) {
                                    Text(
                                        text = tag.trim(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SaffronOnContainer,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

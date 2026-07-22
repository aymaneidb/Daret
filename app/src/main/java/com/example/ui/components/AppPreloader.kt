package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AppPreloader(
    onFinished: () -> Unit = {}
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var currentStatusText by remember { mutableStateOf("Initialisation de Daret...") }

    // Pulsing logo animation
    val infiniteTransition = rememberInfiniteTransition(label = "preloader_infinite")
    
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRotation"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    // Progress animation loop
    LaunchedEffect(Unit) {
        delay(200)
        progress = 0.25f
        currentStatusText = "Chargement des membres..."
        delay(400)
        progress = 0.55f
        currentStatusText = "Calcul de la rotation Daret..."
        delay(400)
        progress = 0.85f
        currentStatusText = "Préparation des plats et réceptions..."
        delay(400)
        progress = 1.0f
        currentStatusText = "Bienvenue chez Daret !"
        delay(300)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DeepGreenPrimary,
                        Color(0xFF13322B),
                        Color(0xFF0D2520)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth()
        ) {
            // Rotating & Pulsing Logo Container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                // Outer dashed/gradient spinning ring
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .rotate(ringRotation)
                        .border(
                            width = 3.dp,
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    SaffronGold,
                                    TerracottaPrimary,
                                    SandAccent,
                                    SaffronGold
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Outer glowing halo
                Box(
                    modifier = Modifier
                        .size(135.dp)
                        .scale(logoScale)
                        .alpha(glowAlpha)
                        .clip(CircleShape)
                        .background(SaffronGold.copy(alpha = 0.25f))
                )

                // Main App AI Logo Image
                Surface(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(logoScale),
                    shape = CircleShape,
                    shadowElevation = 12.dp,
                    color = Color.White
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.daret_brand_logo_1784717553445),
                        contentDescription = "Daret Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Name & Tagline
            Text(
                text = "DARET",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 6.sp
            )

            Text(
                text = "─ دارت ─",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SandAccent,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Préparez votre prochaine\ntable entre amis",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.92f),
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Animated Loading Progress Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SaffronGold,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentStatusText,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = SaffronGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Footer Brand Note
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "✨ Cuisine & Convivialité Marocaine",
                fontSize = 11.sp,
                color = SandAccent.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

package org.gilistudio.tamee.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.gilistudio.tamee.theme.*

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    var currentStep by remember { mutableStateOf(0) }
    val stepsCount = 3

    val stepTitles = listOf(
        "Organize Your Life",
        "Track Your Progress",
        "Achieve Your Goals"
    )

    val stepDescriptions = listOf(
        "Tamee makes it easy to schedule daily tasks and organize them by categories. Take control of your day.",
        "Visualize your accomplishments with beautiful, interactive progress indicators and trends.",
        "Transform small daily actions into massive long-term successes. Start your journey today!"
    )

    val stepGradients = listOf(
        listOf(BrandPrimary, BrandSecondary),
        listOf(BrandSecondary, AccentyPink),
        listOf(BrandPrimary, AccentMint)
    )

    val illustrationIcon = listOf("✓", "📊", "🎯")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBgStart, DarkBgEnd)
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Skip",
                    color = BrandLight.copy(alpha = 0.6f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onFinished() }
                        .padding(8.dp)
                )
            }

            // Visual Center Illustration Card
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                }
            ) { step ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(200.dp)
                            .shadow(24.dp, shape = RoundedCornerShape(32.dp), ambientColor = stepGradients[step][0], spotColor = stepGradients[step][0])
                            .background(
                                Brush.linearGradient(colors = stepGradients[step]),
                                shape = RoundedCornerShape(32.dp)
                            )
                    ) {
                        Text(
                            text = illustrationIcon[step],
                            fontSize = 80.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = stepTitles[step],
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stepDescriptions[step],
                        color = BrandLight.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Bottom Section (Indicators & Buttons)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Dot indicators
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(30.dp)
                ) {
                    for (i in 0 until stepsCount) {
                        val isSelected = i == currentStep
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 24.dp else 8.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                        val dotColor = if (isSelected) BrandPrimary else BrandLight.copy(alpha = 0.3f)

                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(height = 8.dp, width = dotWidth)
                                .background(dotColor, shape = CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Button
                Button(
                    onClick = {
                        if (currentStep < stepsCount - 1) {
                            currentStep++
                        } else {
                            onFinished()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (currentStep == stepsCount - 1) "Get Started" else "Continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

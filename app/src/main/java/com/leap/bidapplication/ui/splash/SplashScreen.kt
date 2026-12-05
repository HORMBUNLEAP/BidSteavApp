package com.leap.bidapplication.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.ui.onboarding.OnboardingScreen
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Colors sampled from the screen recording
private val SplashBackground = Color(0xFF5A68E1)
private val LogoGreen = Color(0xFF00551F)
private val BoltYellow = Color(0xFFFFC93C)

private val LogoSize = 80.dp

/**
 * Open-app animation (matches the recording):
 *  1. Blue-violet background.
 *  2. Green gavel logo drops from above the screen to the centre.
 *  3. "Steav App" slides in from the left while fading in.
 *  4. Yellow lightning bolt pops in next to the text.
 *  5. Short hold, then the whole splash fades out, revealing the screen
 *     underneath (the first onboarding page).
 *
 * @param onFinished called once the fade-out has completed.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val dropProgress = remember { Animatable(0f) }   // 0 = above screen, 1 = at rest
    val textProgress = remember { Animatable(0f) }   // 0 = hidden/left, 1 = in place
    val boltScale = remember { Animatable(0f) }
    val splashAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        delay(250)

        // 2. logo drop
        dropProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )

        // 3 + 4. text slides in, bolt pops shortly after
        coroutineScope {
            launch {
                textProgress.animateTo(
                    1f,
                    tween(durationMillis = 450, easing = FastOutSlowInEasing)
                )
            }
            launch {
                delay(300)
                boltScale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }

        // 5. hold, then fade out the splash
        delay(1100)
        splashAlpha.animateTo(0f, tween(durationMillis = 600))
        onFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = splashAlpha.value }
            .background(SplashBackground)
    ) {
        val density = LocalDensity.current
        // Distance the logo has to travel: from fully above the screen to its rest position.
        val startOffsetPx = with(density) { (maxHeight / 2 + LogoSize).toPx() }
        val textStartOffset: Dp = (-120).dp

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                // the recording rests slightly above the true centre
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationY = -startOffsetPx * (1f - dropProgress.value)
                    }
                    .size(LogoSize)
                    .clip(RoundedCornerShape(20.dp))
                    .background(LogoGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Gavel,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // App name + bolt
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "Steav App",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .offset(x = textStartOffset * (1f - textProgress.value))
                        .graphicsLayer { alpha = textProgress.value }
                )
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = BoltYellow,
                    modifier = Modifier
                        .padding(start = 6.dp, top = 2.dp)
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = boltScale.value
                            scaleY = boltScale.value
                        }
                )
            }
        }
    }
}



@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    MaterialTheme {
        SplashScreen(onFinished = {})
    }
}
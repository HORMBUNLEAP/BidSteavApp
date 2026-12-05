package com.leap.bidapplication.ui.onboarding

import DefaultTestScreen
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors taken from the screen recording
private val Indigo = Color(0xFF5A68E1)
private val Yellow = Color(0xFFFFC93C)
private val Pink = Color(0xFFF08BA8)
private val Ink = Color(0xFF1E1E2D)
private val Gray = Color(0xFF6B7280)
private val Blob = Color(0xFFF1F2FB)
private val BlobYellow = Color(0xFFFFF7DD)
private val Skin = Color(0xFFF6B79A)

private class OnboardingPage(
    val title: String,
    val description: String,
    val button: String,
)

private val pages = listOf(
    OnboardingPage(
        "Bid Smart. Win Big!",
        "Discover amazing deals and enjoy exciting auctions.",
        "Get Started",
    ),
    OnboardingPage(
        "Discover Your Favorites",
        "Explore electronics, fashion, gadgets, and exclusive products.",
        "Continue",
    ),
    OnboardingPage(
        "Place Your Bid",
        "Compete with other bidders and make your best offer in real-time.",
        "Continue",
    ),
    OnboardingPage(
        "Your Next Win Awaits!",
        "Win your favorite products at prices you love. Start bidding today!",
        "Start Bidding",
    ),
)

/**
 * 4-page onboarding from the recording. The content cross-fades between pages,
 * the page dots stretch into a pill for the active page, and the dots hide on
 * the last page.
 *
 * @param onFinished called when "Start Bidding" is tapped on the last page.
 */
@Composable
fun OnboardingScreen(onFinished: () -> Unit = {}) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val lastIndex = pages.lastIndex

    BackHandler(enabled = page > 0) { page -= 1 }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // soft background blobs
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Blob, radius = size.width * 0.6f, center = Offset(size.width * 0.15f, size.height * 0.12f))
            drawCircle(BlobYellow, radius = size.width * 0.4f, center = Offset(size.width * 0.95f, size.height * 0.8f))
        }

        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = page,
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(450)) },
                label = "onboardingPage"
            ) { index ->
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        when (index) {
                            0 -> AuctionIllustration()
                            1 -> FavoritesIllustration()
                            2 -> BidIllustration()
                            else -> WinnerIllustration()
                        }
                    }
                    Text(
                        text = pages[index].title,
                        color = Ink,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = pages[index].description,
                        color = Gray,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 40.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }

            // page dots (hidden on the last page)
            val dotsAlpha by animateFloatAsState(
                targetValue = if (page < lastIndex) 1f else 0f,
                animationSpec = tween(300),
                label = "dotsAlpha"
            )
            Row(
                modifier = Modifier
                    .height(8.dp)
                    .graphicsLayer { alpha = dotsAlpha },
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(lastIndex) { i -> Dot(active = i == page) }
            }
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { if (page < lastIndex) page += 1 else onFinished() },
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo, contentColor = Color.White)
            ) {
                AnimatedContent(
                    targetState = pages[page].button,
                    transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                    label = "buttonLabel"
                ) { label ->
                    Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Dot(active: Boolean) {
    val width by animateDpAsState(if (active) 24.dp else 8.dp, tween(300), label = "dotWidth")
    val color by animateColorAsState(if (active) Indigo else Color(0xFFD9DCF5), tween(300), label = "dotColor")
    Box(
        Modifier
            .height(8.dp)
            .width(width)
            .clip(CircleShape)
            .background(color)
    )
}

// ───────────────────────── helpers ─────────────────────────

/** Gentle up-and-down bobbing for the floating badges. */
@Composable
private fun Modifier.floating(delayMs: Int = 0, amplitude: Dp = 6.dp): Modifier {
    val transition = rememberInfiniteTransition(label = "float")
    val dy by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, delayMillis = delayMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    return this.offset(y = amplitude * dy)
}

@Composable
private fun Bubble(text: String, color: Color, textColor: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontSize = (size.value * 0.27f).sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun IconTile(icon: ImageVector, bg: Color, tint: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun Chip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF1F2F6)),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

// ───────────────────────── page 1: auction card ─────────────────────────

@Composable
private fun AuctionIllustration() {
    Box(Modifier.size(300.dp)) {
        // phone/auction card
        Box(
            Modifier
                .offset(80.dp, 60.dp)
                .size(140.dp, 240.dp)
                .shadow(12.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                .background(Color.White)
        ) {
            Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 40.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("LIVE", Modifier.weight(1f))
                    Chip("LIVE", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text("Vintage Watch", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("\$450.00", color = Indigo, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        // small yellow dot
        Box(
            Modifier
                .offset(98.dp, 122.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(Yellow)
        )
        Bubble("\$99", Yellow, Ink, 64.dp, Modifier.offset(8.dp, 20.dp).floating(0).rotate(-8f))
        IconTile(Icons.Filled.CardGiftcard, Yellow, Ink, 56.dp, Modifier.offset(168.dp, 4.dp).floating(300).rotate(10f))
        Bubble("\$25", Indigo, Color.White, 60.dp, Modifier.offset(212.dp, 140.dp).floating(600).rotate(-10f))
        IconTile(Icons.Filled.ShoppingBag, Indigo, Color.White, 52.dp, Modifier.offset(8.dp, 180.dp).floating(900).rotate(-12f))
    }
}

// ───────────────────────── page 2: favorites ─────────────────────────

@Composable
private fun FavoritesIllustration() {
    Box(Modifier.size(300.dp)) {
        Box(
            Modifier
                .offset(50.dp, 40.dp)
                .size(230.dp)
                .clip(CircleShape)
                .background(Blob)
        )
        Icon(
            Icons.Filled.Headphones, null, tint = Indigo,
            modifier = Modifier.offset(40.dp, 50.dp).size(120.dp).floating(0)
        )
        // phone with check mark
        Box(
            Modifier
                .offset(160.dp, 40.dp)
                .size(84.dp, 150.dp)
                .floating(300)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(4.dp, Ink, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 22.dp)) {
                IconTile(Icons.Filled.Check, Blob, Indigo, 44.dp)
                Spacer(Modifier.height(14.dp))
                Box(Modifier.size(40.dp, 8.dp).clip(CircleShape).background(Indigo))
            }
        }
        Icon(Icons.Filled.Watch, null, tint = Pink, modifier = Modifier.offset(50.dp, 170.dp).size(58.dp).floating(600))
        Icon(Icons.Filled.Checkroom, null, tint = Ink, modifier = Modifier.offset(110.dp, 190.dp).size(72.dp).floating(900))
        Icon(Icons.Filled.ShoppingBag, null, tint = Yellow, modifier = Modifier.offset(200.dp, 180.dp).size(64.dp).floating(1200))
    }
}

// ───────────────────────── page 3: place your bid ─────────────────────────

@Composable
private fun BidIllustration() {
    Box(Modifier.size(300.dp)) {
        Box(
            Modifier
                .offset(60.dp, 40.dp)
                .size(180.dp, 210.dp)
                .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TIME LEFT", color = Indigo, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                Text("00:42:18", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                Text("Current Bid", color = Gray, fontSize = 10.sp)
                Text("\$1,250.00", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Indigo)
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text("↑ Place Bid", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text("+ \$25.00", color = Gray, fontSize = 8.sp)
            }
        }
        Bubble("BID", Yellow, Ink, 56.dp, Modifier.offset(4.dp, 10.dp).floating(0).rotate(-8f))
        IconTile(Icons.Filled.CardGiftcard, Yellow, Ink, 52.dp, Modifier.offset(226.dp, 20.dp).floating(300).rotate(10f))
        Bubble("WIN", Indigo, Color.White, 56.dp, Modifier.offset(230.dp, 176.dp).floating(600).rotate(-10f))
        IconTile(Icons.Filled.ShoppingBag, Indigo, Color.White, 48.dp, Modifier.offset(8.dp, 176.dp).floating(900).rotate(-12f))
    }
}

// ───────────────────────── page 4: winner ─────────────────────────

@Composable
private fun WinnerIllustration() {
    Box(Modifier.size(300.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.width / 300f
            fun p(x: Float, y: Float) = Offset(x * s, y * s)
            val dark = Color(0xFF2B2B3B)

            drawCircle(Blob, radius = 120f * s, center = p(150f, 140f))                       // backdrop
            drawOval(Color(0x1A000000), topLeft = p(95f, 262f), size = Size(110f * s, 14f * s)) // shadow

            // legs + shoes
            drawLine(dark, p(138f, 195f), p(132f, 258f), strokeWidth = 22f * s, cap = StrokeCap.Round)
            drawLine(dark, p(162f, 195f), p(168f, 258f), strokeWidth = 22f * s, cap = StrokeCap.Round)
            drawRoundRect(Indigo, p(114f, 254f), Size(32f * s, 12f * s), CornerRadius(6f * s))
            drawRoundRect(Indigo, p(154f, 254f), Size(32f * s, 12f * s), CornerRadius(6f * s))

            // torso + arms raised in celebration
            drawRoundRect(Indigo, p(118f, 128f), Size(64f * s, 84f * s), CornerRadius(26f * s))
            drawLine(Indigo, p(124f, 146f), p(88f, 92f), strokeWidth = 18f * s, cap = StrokeCap.Round)
            drawLine(Indigo, p(176f, 146f), p(212f, 92f), strokeWidth = 18f * s, cap = StrokeCap.Round)
            drawCircle(Skin, 10f * s, p(86f, 86f))
            drawCircle(Skin, 10f * s, p(214f, 86f))

            // head
            drawCircle(Skin, 30f * s, p(150f, 98f))
            drawArc(dark, 180f, 180f, true, p(120f, 68f), Size(60f * s, 60f * s))             // hair
            drawCircle(dark, 2.6f * s, p(140f, 102f))
            drawCircle(dark, 2.6f * s, p(160f, 102f))
            drawArc(dark, 20f, 140f, false, p(141f, 100f), Size(18f * s, 16f * s),
                style = Stroke(width = 2.5f * s, cap = StrokeCap.Round))                      // smile

            // confetti
            drawLine(Indigo, p(66f, 46f), p(72f, 60f), strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawLine(Yellow, p(232f, 56f), p(240f, 68f), strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawLine(Indigo, p(206f, 36f), p(210f, 52f), strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawLine(Yellow, p(96f, 30f), p(102f, 42f), strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawCircle(Pink, 3f * s, p(250f, 120f))
        }
        Icon(Icons.Filled.EmojiEvents, null, tint = Yellow,
            modifier = Modifier.offset(40.dp, 160.dp).size(60.dp).floating(0))
        Icon(Icons.Filled.CardGiftcard, null, tint = Pink,
            modifier = Modifier.offset(206.dp, 170.dp).size(54.dp).floating(400))
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnboardingScreenPreview() {
    MaterialTheme {
        OnboardingScreen()
    }
}
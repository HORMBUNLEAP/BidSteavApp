package com.leap.bidapplication.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.ui.splash.SplashScreen

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)

// Simple placeholder pages for the other bottom-bar tabs.
// Replace the body of each with your real screen when it is ready.

@Composable
fun SettingsScreen(onLogout: () -> Unit) {
    TabPlaceholder("Settings", "Manage your account and preferences.", Icons.Outlined.Settings) {
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White)
        ) {
            Text("Log out")
        }
    }
}

@Composable
private fun TabPlaceholder(
    title: String,
    message: String,
    icon: ImageVector,
    extra: @Composable () -> Unit = {},
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFC))
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(message, color = Gray, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))
        extra()
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen(onLogout = {})
    }
}
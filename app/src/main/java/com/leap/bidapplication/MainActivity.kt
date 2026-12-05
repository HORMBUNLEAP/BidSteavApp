package com.leap.bidapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.leap.bidapplication.navigation.AppNavHost
import com.leap.bidapplication.navigation.AppNavigator
import com.leap.bidapplication.navigation.NavEntry
import com.leap.bidapplication.navigation.Route
import com.leap.bidapplication.ui.profile.ProfileStore
import com.leap.bidapplication.ui.splash.SplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProfileStore.init(this) // load the saved profile before the first screen is drawn
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    // rememberSaveable so rotation doesn't replay the splash or lose the current page
    var showSplash by rememberSaveable { mutableStateOf(true) }
    val navigator = rememberSaveable(saver = AppNavigator.Saver) {
        AppNavigator(listOf(NavEntry(Route.Onboarding)))
    }

    Box(Modifier.fillMaxSize()) {
        AppNavHost(navigator)

        // The splash sits on top and fades out to reveal the first page.
        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
        }
    }
}
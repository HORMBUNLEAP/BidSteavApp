package com.leap.bidapplication.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.leap.bidapplication.ui.auth.LoginScreen
import com.leap.bidapplication.ui.auth.SignUpScreen
import com.leap.bidapplication.ui.bid.BidScreen
import com.leap.bidapplication.ui.home.HomeScreen
import com.leap.bidapplication.ui.onboarding.OnboardingScreen
import com.leap.bidapplication.ui.product.ProductDetailScreen
import com.leap.bidapplication.ui.product.ProductScreen
import com.leap.bidapplication.ui.profile.ProfileScreen
import com.leap.bidapplication.data.ProfileStore

/**
 * Every screen in the app. To add a new page:
 *   1. add a name here,
 *   2. add a `Route.X -> XScreen(...)` line in [AppNavHost] below,
 *   3. call `navigator.navigate(Route.X)` from anywhere.
 */
enum class Route { Onboarding, Login, SignUp, Home, Product, ProductDetail, Bid, Profile }

/** Routes that show the bottom navigation bar. */
val tabRoutes: Set<Route> = setOf(Route.Home, Route.Product, Route.Bid, Route.Profile)

/** One page on the back stack, with an optional argument (for example a product id). */
data class NavEntry(
    val route: Route,
    val arg: String? = null
)
/**
 * Tiny navigator with a back stack. No extra library needed.
 *
 *   navigator.navigate(Route.SignUp)                         // go to a page (back returns here)
 *   navigator.navigate(Route.ProductDetail, arg = "3")       // go to a page and pass a value
 *   navigator.navigate(Route.Home, clearBackStack = true)    // go and forget history (after login/logout)
 *   navigator.switchTab(Route.Product)                       // bottom-bar tab switch
 *   navigator.back()                                         // go back one page
 */
class AppNavigator(initial: List<NavEntry>) {

    private val stack = mutableStateListOf<NavEntry>().apply { addAll(initial) }

    val current: NavEntry get() = stack.lastOrNull() ?: NavEntry(Route.Onboarding)
    val canGoBack: Boolean get() = stack.size > 1

    fun navigate(route: Route, arg: String? = null, clearBackStack: Boolean = false) {
        if (clearBackStack) stack.clear()
        val entry = NavEntry(route, arg)
        if (stack.lastOrNull() != entry) stack.add(entry)
    }

    /** Bottom-bar tabs: Home is the root, so Back from another tab returns to Home. */
    fun switchTab(route: Route) {
        stack.clear()
        stack.add(NavEntry(Route.Home))
        if (route != Route.Home) stack.add(NavEntry(route))
    }

    fun back() {
        if (canGoBack) stack.removeAt(stack.lastIndex)
    }

    companion object {
        /** Keeps the back stack across rotation / process death. */
        val Saver: Saver<AppNavigator, Any> = listSaver(
            save = { navigator -> navigator.stack.map { "${it.route.name}|${it.arg.orEmpty()}" } },
            restore = { saved ->
                AppNavigator(
                    saved.map { text ->
                        val parts = text.split("|", limit = 2)
                        NavEntry(Route.valueOf(parts[0]), parts.getOrNull(1)?.ifEmpty { null })
                    }
                )
            }
        )
    }
}

/** Maps each [Route] to its screen and shows the bottom bar on the tab routes. */
@Composable
fun AppNavHost(navigator: AppNavigator) {
    val entry = navigator.current

    BackHandler(enabled = navigator.canGoBack) { navigator.back() }

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (entry.route in tabRoutes) {
                BottomNavBar(current = entry.route, onSelect = navigator::switchTab)
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = entry,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
            label = "navHost"
        ) { target ->
            when (target.route) {
                Route.Onboarding -> OnboardingScreen(
                    onFinished = { navigator.navigate(Route.Login) }
                )

                Route.Login -> LoginScreen(
                    // TODO: call your real login here, then navigate on success
                    onLogin = { email, _ ->
                        ProfileStore.signedIn(email)
                        navigator.navigate(Route.Home, clearBackStack = true)
                    },
                    onGoToSignUp = { navigator.navigate(Route.SignUp) },
                    onBack = { navigator.back() },
                )

                Route.SignUp -> SignUpScreen(
                    // TODO: call your real sign-up here, then navigate on success
                    onSignUp = { name, email, _ ->
                        ProfileStore.signedIn(email, name)
                        navigator.navigate(Route.Home, clearBackStack = true)
                    },
                    onGoToLogin = { navigator.back() },
                    onBack = { navigator.back() },
                )

                Route.Home -> HomeScreen(
                    onSearchClick = { navigator.switchTab(Route.Product) },
                    onViewAllClick = { navigator.switchTab(Route.Product) },
                )

                Route.Product -> ProductScreen(
                    onProductClick = { product ->
                        navigator.navigate(Route.ProductDetail, arg = product.id.toString())
                    }
                )

                Route.ProductDetail -> ProductDetailScreen(
                    productId = target.arg?.toIntOrNull() ?: -1,
                    onBack = { navigator.back() },
                )

                Route.Bid -> BidScreen(
                    onProductClick = { product ->
                        navigator.navigate(
                            Route.ProductDetail,
                            arg = product.id.toString()
                        )
                    },
                    onBrowse = {
                        navigator.switchTab(Route.Product)
                    }
                )

                Route.Profile -> ProfileScreen(
                    onLogout = { navigator.navigate(Route.Login, clearBackStack = true) }
                )
            }
        }
    }
}
package com.example.bidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(primary = Color.Black, background = Color.White, surface = Color.White)
            ) { BidApp() }
        }
    }
}

@Composable
fun BidApp(vm: AuctionViewModel = viewModel()) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            BidBottomBar(currentRoute = route?.substringBefore("/")?.let { if (it == "list" || it == "item") "browse" else it }) { tab ->
                nav.navigate(tab.route) {
                    popUpTo("home") { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {

            composable("home") {
                HomeScreen(vm.items, "Username", { nav.navigate("item/$it") }, vm::toggleFavorite)
            }

            composable("browse") {
                BrowseScreen { category -> nav.navigate("list/$category") }
            }

            composable("list/{category}", listOf(navArgument("category") { type = NavType.StringType })) { entry ->
                val cat = entry.arguments?.getString("category").orEmpty()
                // demo data only has Audio items; fall back to everything for other categories
                val list = vm.items.filter { it.category == cat }.ifEmpty { vm.items }
                ItemListScreen(cat, list, { nav.popBackStack() }, { nav.navigate("item/$it") }, vm::toggleFavorite)
            }

            composable("item/{id}", listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                vm.item(id)?.let { item ->
                    ItemDetailScreen(
                        item = item,
                        onBack = { nav.popBackStack() },
                        onFavorite = { vm.toggleFavorite(id) },
                        onPlaceBid = { amount -> vm.placeBid(id, amount) }
                    )
                }
            }

            composable("bids") {
                val mine = vm.items.filter { it.id in vm.myBidIds }
                if (mine.isEmpty()) Box(Modifier.fillMaxSize(), Alignment.Center) { Text("You haven't placed any bids yet") }
                else ItemListScreen("My bids", mine, { nav.popBackStack() }, { nav.navigate("item/$it") }, vm::toggleFavorite)
            }

            composable("profile") {
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Profile") }
            }
        }
    }
}
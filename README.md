# BidApplication (Steav)

An Android online-auction app built with **Kotlin** and **Jetpack Compose**. Users can browse live auctions, view products in a list or grid, place and adjust bids, and manage their profile and app settings.

> **Status:** UI prototype. Data is sample data and nothing is connected to a backend yet (see [Roadmap](#roadmap)).

---

## Features

- **Animated splash screen**: the logo drops in, the app name slides in, a bolt pops, then the splash fades into onboarding.
- **Onboarding**: four pages ("Bid Smart. Win Big!", "Discover Your Favorites", "Place Your Bid", "Your Next Win Awaits!") with cross-fade transitions and animated page dots.
- **Login and Sign Up**: form validation (email format, password length, matching passwords), show/hide password, loading state.
- **Home**: live-auction banner, category chips, Current Auctions, Featured Vehicles and Upcoming Auctions.
- **Filter popup**: bottom sheet with category, price range slider and sort options that filter the Current Auctions list.
- **Product tab**: switch between a **list view** and a **grid view**, with category filtering.
- **Product details**: description, condition, location and lot number.
- **Bidding**: raise or lower your bid with a stepper (never below the minimum bid), update it, or withdraw it.
- **Bid tab**: every product you have bid on, with your bid and the current price.
- **Profile tab**: profile with editable name and email, a credits card, notification switches, permission status and shortcuts to system settings, plus about links and log out.
- **Easy navigation**: one small navigator with a back stack (no extra library).

## Screens

| Screen | Description |
|---|---|
| Splash | Animated logo, fades into onboarding |
| Onboarding | 4 intro pages, ends with "Start Bidding" |
| Login / Sign Up | Validated forms |
| Home | Auctions, categories, filter popup |
| Product | List / grid of products, opens product details |
| Product details | Info and bid stepper |
| Bid | My active bids |
| Profile | Profile, notification and permission settings |

<!-- Add screenshots here, for example:
![Home](docs/home.png) ![Product](docs/product.png) -->

## Tech stack

- Kotlin
- Jetpack Compose with Material 3
- Min SDK 29, target SDK 36, compile SDK 37
- No third-party navigation, image or networking libraries yet

## Getting started

### Requirements

- Android Studio (recent version) with Android SDK 37 installed
- JDK 11 or newer (the one bundled with Android Studio works)

### Run it

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR-USERNAME/BidApplication.git
   ```
2. Open the folder in Android Studio and let Gradle sync.
3. Choose an emulator or a connected phone and press **Run**.

### Setup notes

- The app uses extended Material icons. `app/build.gradle.kts` must contain:
  ```kotlin
  implementation("androidx.compose.material:material-icons-extended")
  ```
- To show the notification permission prompt on Android 13 and newer, `AndroidManifest.xml` must contain:
  ```xml
  <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
  ```

## Project structure

```
app/src/main/java/com/leap/bidapplication/
├── MainActivity.kt              # entry point, shows splash over the navigation host
├── navigation/
│   ├── AppNavigator.kt          # routes, back stack and screen mapping
│   └── BottomNavBar.kt          # Home / Product / Bid / Profile tabs
└── ui/
    ├── splash/SplashScreen.kt
    ├── onboarding/OnboardingScreen.kt
    ├── auth/AuthScreens.kt      # Login and Sign Up
    ├── home/
    │   ├── HomeScreen.kt
    │   └── FilterSheet.kt       # filter popup
    ├── product/
    │   ├── ProductData.kt       # product model and sample data
    │   ├── ProductScreen.kt     # list / grid
    │   └── ProductDetailScreen.kt
    ├── bid/
    │   ├── BidStore.kt          # the user's bids (in memory)
    │   └── BidScreen.kt
    └── profile/
        ├── ProfileScreen.kt
        └── ProfileStore.kt      # profile and settings saved on the phone
```

## Navigation

All screens are listed in `Route` (`navigation/AppNavigator.kt`). From any screen you can call:

```kotlin
navigator.navigate(Route.SignUp)                         // go to a page
navigator.navigate(Route.ProductDetail, arg = "3")       // go to a page and pass a value
navigator.navigate(Route.Home, clearBackStack = true)    // go and clear history
navigator.switchTab(Route.Product)                       // switch a bottom-bar tab
navigator.back()                                         // go back
```

To add a page: add a name to `Route`, add one line for it in `AppNavHost`, then call `navigator.navigate(...)`.

## Using your own data and images

- **Products:** edit the list in `ui/product/ProductData.kt` (and the auction lists in `ui/home/HomeScreen.kt`).
- **Photos:** put images in `res/drawable` and set `imageRes = R.drawable.your_image` on a product. Without an image, a colored icon tile is shown.

## Roadmap

- [ ] Backend for login and sign-up (for example Firebase Auth or a REST API)
- [ ] Load auctions and products from a server instead of sample data
- [ ] Send placed bids to a server and show real "Outbid" status
- [ ] Push notifications (for example Firebase Cloud Messaging)
- [ ] Open product details from the Home auction cards
- [ ] Google sign-in, forgot password, language picker
- [ ] Credits top-up and payments
- [ ] Profile photo

## Known limitations

- Bids are stored in memory only and are lost when the app is fully closed.
- Every bid shows as "Leading" because other bidders are not simulated.
- The notification switches save the user's choice but do not send notifications yet.

## License

Add a license here (for example MIT) before sharing the project publicly.

package com.leap.bidapplication.data


import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * The signed-in user's name and email, saved on the phone (SharedPreferences).
 * Screens should observe the states so the UI updates correctly.
 */
object ProfileStore {
    private var prefs: SharedPreferences? = null

    // Exposed as MutableState so Compose can observe changes
    val nameState = mutableStateOf("Guest User")
    val emailState = mutableStateOf("guest@example.com")

    val name: String get() = nameState.value
    val email: String get() = emailState.value

    /** A short id shown on the profile, derived from the email. */
    val userId: String
        get() = "bid_" + "%08x".format(emailState.value.lowercase().hashCode()) +
                "%08x".format(emailState.value.reversed().hashCode())

    /** Call once at app start (AppRoot does this). */
    fun init(context: Context) {
        if (prefs != null) return
        val saved = context.applicationContext.getSharedPreferences("profile", Context.MODE_PRIVATE)
        prefs = saved
        nameState.value = saved.getString("name", nameState.value) ?: nameState.value
        emailState.value = saved.getString("email", emailState.value) ?: emailState.value
    }

    fun update(name: String, email: String) {
        nameState.value = name
        emailState.value = email
        prefs?.edit()?.putString("name", name)?.putString("email", email)?.apply()
    }

    /** Call after a successful login or sign-up. */
    fun signedIn(email: String, name: String? = null) {
        val chosenName = name
            ?: if (email.equals(emailState.value, ignoreCase = true)) nameState.value
            else email.substringBefore("@").replaceFirstChar { it.uppercase() }
        update(chosenName, email)
    }

    /** Call on logout. */
    fun clear() {
        nameState.value = "Guest User"
        emailState.value = "guest@example.com"
        prefs?.edit()?.clear()?.apply()
    }
}

/** A Boolean setting that is remembered on the phone. */
@Composable
fun rememberPrefBoolean(key: String, default: Boolean): MutableState<Boolean> {
    val prefs = LocalContext.current.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val state = remember(key) { mutableStateOf(prefs.getBoolean(key, default)) }
    LaunchedEffect(state.value) {
        prefs.edit().putBoolean(key, state.value).apply()
    }
    return state
}
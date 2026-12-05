package com.leap.bidapplication.ui.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.ui.onboarding.OnboardingScreen

private val Indigo = Color(0xFF5A68E1)
private val Ink = Color(0xFF1E1E2D)
private val Gray = Color(0xFF6B7280)
private val Border = Color(0xFFE3E5F3)
private val LogoGreen = Color(0xFF00551F)
private val ErrorRed = Color(0xFFD93025)

// ───────────────────────── Login ─────────────────────────

/**
 * @param onLogin called with the email and password once the form is valid.
 *                Hook your real authentication (Firebase, your API...) here.
 * @param isLoading set to true while your login request is running.
 */
@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onGoToSignUp: () -> Unit,
    onBack: (() -> Unit)? = null,
    isLoading: Boolean = false,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val emailError = if (submitted && !email.isValidEmail()) "Enter a valid email address" else null
    val passwordError = if (submitted && password.isBlank()) "Enter your password" else null

    fun submit() {
        submitted = true
        if (email.isValidEmail() && password.isNotBlank()) onLogin(email.trim(), password)
    }

    AuthScaffold(
        title = "Welcome Back!",
        subtitle = "Log in to keep bidding on your favorite auctions.",
        onBack = onBack
    ) {
        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            leadingIcon = Icons.Filled.Email,
            error = emailError,
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(8.dp))
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            leadingIcon = Icons.Filled.Lock,
            error = passwordError,
            isPassword = true,
            imeAction = ImeAction.Done,
            onDone = ::submit,
        )
        Text(
            text = "Forgot password?",
            color = Indigo,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.End)
                .clickable { /* TODO: navigate to forgot-password */ }
                .padding(vertical = 4.dp)
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Login", isLoading, ::submit)
        OrDivider()
        GoogleButton()
        Spacer(Modifier.height(24.dp))
        SwitchAuthText("Don't have an account? ", "Sign Up", onGoToSignUp)
    }
}

// ───────────────────────── Sign up ─────────────────────────

@Composable
fun SignUpScreen(
    onSignUp: (name: String, email: String, password: String) -> Unit,
    onGoToLogin: () -> Unit,
    onBack: (() -> Unit)? = null,
    isLoading: Boolean = false,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val nameError = if (submitted && name.isBlank()) "Enter your full name" else null
    val emailError = if (submitted && !email.isValidEmail()) "Enter a valid email address" else null
    val passwordError = if (submitted && password.length < 6) "Use at least 6 characters" else null
    val confirmError = if (submitted && confirm != password) "Passwords don't match" else null

    fun submit() {
        submitted = true
        val valid = name.isNotBlank() && email.isValidEmail() && password.length >= 6 && confirm == password
        if (valid) onSignUp(name.trim(), email.trim(), password)
    }

    AuthScaffold(
        title = "Create Account",
        subtitle = "Join Steav App and start winning great deals.",
        onBack = onBack
    ) {
        AuthTextField(
            value = name,
            onValueChange = { name = it },
            label = "Full name",
            leadingIcon = Icons.Filled.Person,
            error = nameError,
        )
        Spacer(Modifier.height(8.dp))
        AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            leadingIcon = Icons.Filled.Email,
            error = emailError,
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(8.dp))
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            leadingIcon = Icons.Filled.Lock,
            error = passwordError,
            isPassword = true,
        )
        Spacer(Modifier.height(8.dp))
        AuthTextField(
            value = confirm,
            onValueChange = { confirm = it },
            label = "Confirm password",
            leadingIcon = Icons.Filled.Lock,
            error = confirmError,
            isPassword = true,
            imeAction = ImeAction.Done,
            onDone = ::submit,
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Create Account", isLoading, ::submit)
        OrDivider()
        GoogleButton()
        Spacer(Modifier.height(24.dp))
        SwitchAuthText("Already have an account? ", "Login", onGoToLogin)
    }
}

// ───────────────────────── shared pieces ─────────────────────────

private fun String.isValidEmail() = Patterns.EMAIL_ADDRESS.matcher(trim()).matches()

@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)?,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
                }
            } else {
                Spacer(Modifier.height(44.dp))
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LogoGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Gavel, null, tint = Color.Black, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(title, color = Ink, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = Gray, fontSize = 15.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(28.dp))
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    error: String?,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: (() -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password"
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = {
                focusManager.clearFocus()
                onDone?.invoke()
            }
        ),
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo,
            unfocusedBorderColor = Border,
            focusedLabelColor = Indigo,
            cursorColor = Indigo,
            focusedLeadingIconColor = Indigo,
            errorBorderColor = ErrorRed,
        )
    )
}

@Composable
private fun PrimaryButton(text: String, isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Indigo,
            contentColor = Color.White,
            disabledContainerColor = Indigo.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun OrDivider() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(Modifier.weight(1f), color = Border)
        Text("or", color = Gray, fontSize = 13.sp)
        HorizontalDivider(Modifier.weight(1f), color = Border)
    }
}

/** Placeholder: not wired to Google Sign-In yet. */
@Composable
private fun GoogleButton() {
    OutlinedButton(
        onClick = { /* TODO: Google sign-in */ },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Border)
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F2FB)),
            contentAlignment = Alignment.Center
        ) {
            Text("G", color = Indigo, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.size(12.dp))
        Text("Continue with Google", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SwitchAuthText(prefix: String, action: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(prefix, color = Gray, fontSize = 14.sp, textAlign = TextAlign.Center)
        Text(
            action,
            color = Indigo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onClick)
        )
    }
}



@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    MaterialTheme {
        LoginScreen(
            onLogin = { _, _ -> },
            onGoToSignUp = {},
            onBack = {}
        )
    }
}
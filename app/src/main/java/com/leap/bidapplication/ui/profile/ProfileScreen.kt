package com.leap.bidapplication.ui.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.QuestionMark
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.leap.bidapplication.data.ProfileStore
import com.leap.bidapplication.data.rememberPrefBoolean
import com.leap.bidapplication.ui.onboarding.OnboardingScreen
// or
private val PageDark = Color(0xFF0F0F13)   // soft dark
// or
private val Purple = Color(0xFF7B6CF0)
private val GlassFill = Color.White.copy(alpha = 0.07f)
private val GlassBorder = Color.White.copy(alpha = 0.12f)
private val TextSoft = Color.White.copy(alpha = 0.65f)
private val Danger = Color(0xFFFF7A8A)

/**
 * Profile tab: the user's profile on top, then app settings (notifications, permissions)
 * and about links.
 */
@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    var showEdit by remember { mutableStateOf(false) }

    // Observe ProfileStore so the UI updates when name/email change
    val name by ProfileStore.nameState
    val email by ProfileStore.emailState

    // settings saved on the phone
    var pushOn by rememberPrefBoolean("push", true)
    var outbidOn by rememberPrefBoolean("outbid", true)
    var endingOn by rememberPrefBoolean("ending", true)
    var soundOn by rememberPrefBoolean("sound", true)

    // is the app allowed to show notifications? (re-checked when the user comes back from system settings)
    var notifAllowed by remember { mutableStateOf(notificationsAllowed(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notifAllowed = notificationsAllowed(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifAllowed = notificationsAllowed(context)
        pushOn = granted
    }

    val pushEffective = pushOn && notifAllowed
    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(PageDark)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(Purple.copy(alpha = 0.75f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.04f),
                        radius = size.width * 0.95f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0xFFC8A27C).copy(alpha = 0.40f), Color.Transparent),
                        center = Offset(size.width * 0.98f, size.height * 0.45f),
                        radius = size.width * 0.75f
                    )
                )
            }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // title + edit
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Profile",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassFill)
                        .border(1.dp, GlassBorder, CircleShape)
                        .clickable { showEdit = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Edit profile",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // avatar + name + email
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Purple, Color(0xFFC8A27C))))
                        .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        initialsOf(name),
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    email,
                    color = TextSoft,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(22.dp))
            SectionLabel("About")
            GlassCard {
                SettingRow(
                    icon = Icons.Outlined.Person,
                    title = "ID",
                    value = ProfileStore.userId
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.QuestionMark,
                    title = "Help and Feedback",
                    onClick = { /* TODO */ }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Shield,
                    title = "Privacy Policy",
                    onClick = { /* TODO */ }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Description,
                    title = "User Agreement",
                    onClick = { /* TODO */ }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Info,
                    title = "Version",
                    value = version
                )
            }
            Spacer(Modifier.height(22.dp))
            SectionLabel("Notifications")
            GlassCard {
                SettingRow(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Push notifications",
                    subtitle = if (notifAllowed) "Alerts about your bids" else "Turned off in system settings",
                    trailing = {
                        GlassSwitch(checked = pushEffective) { wantOn ->
                            if (!wantOn) {
                                pushOn = false
                            } else if (Build.VERSION.SDK_INT >= 33 && !notifAllowed) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else if (!notifAllowed) {
                                openNotificationSettings(context)
                            } else {
                                pushOn = true
                            }
                        }
                    }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Gavel,
                    title = "Outbid alerts",
                    subtitle = "When someone beats your bid",
                    trailing = {
                        GlassSwitch(
                            checked = outbidOn && pushEffective,
                            enabled = pushEffective
                        ) { outbidOn = it }
                    }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Timer,
                    title = "Ending soon reminders",
                    subtitle = "Before an auction you bid on ends",
                    trailing = {
                        GlassSwitch(
                            checked = endingOn && pushEffective,
                            enabled = pushEffective
                        ) { endingOn = it }
                    }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Vibration,
                    title = "Sound and vibration",
                    trailing = {
                        GlassSwitch(checked = soundOn) { soundOn = it }
                    }
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel("Permissions")
            GlassCard {
                SettingRow(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Notification permission",
                    value = if (notifAllowed) "Allowed" else "Not allowed",
                    valueColor = if (notifAllowed) Color(0xFF7BE0A4) else Danger,
                    onClick = {
                        if (!notifAllowed && Build.VERSION.SDK_INT >= 33) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            openNotificationSettings(context)
                        }
                    }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.AdminPanelSettings,
                    title = "App permissions",
                    subtitle = "Camera, photos, location and more",
                    onClick = { openAppSettings(context) }
                )
                RowDivider()
                SettingRow(
                    icon = Icons.Outlined.Language,
                    title = "Language",
                    value = "English",
                    onClick = { /* TODO: language picker */ }
                )
            }


            Spacer(Modifier.height(18.dp))
            GlassCard {
                SettingRow(
                    icon = Icons.Outlined.PowerSettingsNew,
                    title = "Log out",
                    titleColor = Danger,
                    iconTint = Danger,
                    onClick = {
                        ProfileStore.clear()
                        onLogout()
                    }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showEdit) {
        EditProfileDialog(
            initialName = name,
            initialEmail = email,
            onSave = { newName, newEmail ->
                ProfileStore.update(newName, newEmail)
                showEdit = false
            },
            onDismiss = { showEdit = false }
        )
    }
}

// ───────────────────────── helpers ─────────────────────────

private fun notificationsAllowed(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED)

private fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { openAppSettings(context) }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.fromParts("package", context.packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

private fun initialsOf(name: String): String =
    name.trim()
        .split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

// ───────────────────────── pieces ─────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = TextSoft,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, shape),
        content = content
    )
}

@Composable
private fun RowDivider() {
    Box(
        Modifier
            .padding(start = 70.dp, end = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.07f))
    )
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    value: String? = null,
    valueColor: Color = TextSoft,
    titleColor: Color = Color.White,
    iconTint: Color = Color.White,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, GlassBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = titleColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, color = TextSoft, fontSize = 12.sp)
            }
        }
        if (value != null) {
            Spacer(Modifier.width(8.dp))
            Text(value, color = valueColor, fontSize = 13.sp, maxLines = 1)
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        } else if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSoft,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun GlassSwitch(
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Purple,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White.copy(alpha = 0.8f),
            uncheckedTrackColor = Color.White.copy(alpha = 0.15f),
            uncheckedBorderColor = Color.Transparent,
            disabledCheckedTrackColor = Purple.copy(alpha = 0.35f),
            disabledCheckedThumbColor = Color.White.copy(alpha = 0.6f),
            disabledUncheckedTrackColor = Color.White.copy(alpha = 0.08f),
            disabledUncheckedThumbColor = Color.White.copy(alpha = 0.4f),
            disabledUncheckedBorderColor = Color.Transparent,
            disabledCheckedBorderColor = Color.Transparent,
        )
    )
}

/** "Get more Credits" card. The Buy Now button calls [onBuy]. */
@Composable
private fun CreditsBanner(onBuy: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Purple.copy(alpha = 0.45f), Color.White.copy(alpha = 0.10f))
                )
            )
            .border(1.dp, GlassBorder, shape)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Get more Credits",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Top up to place bigger bids",
                color = TextSoft,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFB9B6FF), Color(0xFFFFC98B))
                        )
                    )
                    .clickable(onClick = onBuy)
                    .padding(horizontal = 26.dp, vertical = 11.dp)
            ) {
                Text(
                    "Buy Now",
                    color = Color(0xFF1B1530),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        MoneyBag(Modifier.size(112.dp))
    }
}

/** Simple drawn money bag with coins. */
@Composable
private fun MoneyBag(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val gold = Color(0xFFFFC93C)
            val goldDark = Color(0xFFE0A100)
            val bag = Color(0xFF6D4FD6)

            // bag body and neck
            drawCircle(bag, radius = w * 0.34f, center = Offset(w * 0.46f, w * 0.68f))
            drawRoundRect(
                bag,
                topLeft = Offset(w * 0.34f, w * 0.30f),
                size = androidx.compose.ui.geometry.Size(w * 0.24f, w * 0.20f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f)
            )
            // rope
            drawLine(
                Color(0xFFE8B35A),
                Offset(w * 0.30f, w * 0.40f),
                Offset(w * 0.62f, w * 0.40f),
                strokeWidth = w * 0.05f,
                cap = StrokeCap.Round
            )
            // coins
            listOf(
                Offset(w * 0.30f, w * 0.14f) to 0.11f,
                Offset(w * 0.52f, w * 0.10f) to 0.10f,
                Offset(w * 0.76f, w * 0.22f) to 0.10f
            ).forEach { (c, r) ->
                drawCircle(gold, radius = w * r, center = c)
                drawCircle(goldDark, radius = w * r, center = c, style = Stroke(width = w * 0.02f))
            }
        }
        Text(
            "$",
            color = Color.White,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 26.dp, end = 8.dp)
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    onSave: (name: String, email: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    val valid = name.isNotBlank() &&
            android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    isError = email.isNotBlank() && !valid && name.isNotBlank()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name.trim(), email.trim()) },
                enabled = valid
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreen(
            onLogout = {}
        )
    }
}
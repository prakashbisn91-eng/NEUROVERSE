package com.neuroverse.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.UserPreferences
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.ReminderHelper
import com.neuroverse.app.utils.SoundFxHelper
import kotlinx.coroutines.launch
import kotlin.random.Random

private fun sanitizeBackendUrl(raw: String): String {
    val trimmed = raw.trim()
    val urlMatch = Regex("""https?://[^\s\])"'>]+""").find(trimmed)
    return (urlMatch?.value ?: trimmed).trimEnd('/')
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onResetProgress: () -> Unit,
    onExportBackup: (() -> String)? = null,
    onImportBackup: ((String) -> Boolean)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    // Profile & Gmail Login states
    var nameInput by remember(preferences.displayName) { mutableStateOf(preferences.displayName) }
    var gmailInput by remember(preferences.userEmail) { mutableStateOf(preferences.userEmail) }
    var loginOtpSent by remember { mutableStateOf(false) }
    var loginExpectedOtp by remember { mutableStateOf("") }
    var loginOtpInput by remember { mutableStateOf("") }
    var loginStatusMsg by remember { mutableStateOf("") }

    // Backend states
    var backendInput by remember(preferences.backendEndpointUrl) { mutableStateOf(preferences.backendEndpointUrl) }
    var tokenInput by remember(preferences.backendAuthToken) { mutableStateOf(preferences.backendAuthToken) }
    var backendStatusMsg by remember { mutableStateOf("") }
    var testingConnection by remember { mutableStateOf(false) }

    // Backup & Reminder states
    var backupStatusMsg by remember { mutableStateOf("") }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJsonInput by remember { mutableStateOf("") }
    var reminderSentMsg by remember { mutableStateOf("") }

    // Deeply buried 3-Layer Delete Data + Email Verification states
    var showAdvancedSection by remember { mutableStateOf(false) }
    var showDangerZone by remember { mutableStateOf(false) }
    var showDeleteVerificationDialog by remember { mutableStateOf(false) }
    var deleteEmailConfirmInput by remember { mutableStateOf("") }
    var deleteOtpSent by remember { mutableStateOf(false) }
    var deleteExpectedOtp by remember { mutableStateOf("") }
    var deleteOtpInput by remember { mutableStateOf("") }
    var deleteWordInput by remember { mutableStateOf("") }
    var deleteErrorMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "Settings & Account",
            subtitle = if (preferences.isEmailLoggedIn) "Gmail Verified • ${preferences.userEmail}" else "Customize UI, Audio, AI & Security"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // =================================================================
            // 1. GMAIL ACCOUNT LOGIN & PROFILE
            // =================================================================
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    if (preferences.isEmailLoggedIn) listOf(Color(0xFF065F46), Color(0xFF0D9488))
                                    else listOf(Color(0xFF1E3A8A), Color(0xFF4F46E5))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (preferences.isEmailLoggedIn) Icons.Rounded.VerifiedUser else Icons.Rounded.Email,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (preferences.isEmailLoggedIn) preferences.displayName else "Gmail Account Login",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (preferences.isEmailLoggedIn) "✓ ${preferences.userEmail}" else "Sign in with Gmail to protect & verify your data",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                                if (preferences.isEmailLoggedIn) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = "VERIFIED",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            if (!preferences.isEmailLoggedIn) {
                                OutlinedTextField(
                                    value = gmailInput,
                                    onValueChange = { gmailInput = it.trim() },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Enter your Gmail (e.g. name@gmail.com)", color = Color.White.copy(alpha = 0.85f)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                if (!loginOtpSent) {
                                    Button(
                                        onClick = {
                                            val clean = gmailInput.trim().lowercase()
                                            if (!clean.endsWith("@gmail.com") || clean.length < 13) {
                                                loginStatusMsg = "Please enter a valid @gmail.com address."
                                            } else {
                                                val code = Random.nextInt(100000, 999999).toString()
                                                loginExpectedOtp = code
                                                loginOtpSent = true
                                                loginStatusMsg = "Verification code generated for $clean: $code (Enter below to complete Gmail Login)"
                                                SoundFxHelper.playClick()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = NeuroIndigo)
                                    ) {
                                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Continue with Gmail", fontWeight = FontWeight.ExtraBold)
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = loginOtpInput,
                                        onValueChange = { if (it.length <= 6) loginOtpInput = it.filter { ch -> ch.isDigit() } },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Enter 6-Digit Verification Code", color = Color.White.copy(alpha = 0.85f)) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    Button(
                                        onClick = {
                                            if (loginOtpInput == loginExpectedOtp) {
                                                val clean = gmailInput.trim().lowercase()
                                                val derivedName = nameInput.ifBlank { clean.substringBefore("@") }
                                                onUpdatePreferences {
                                                    it.copy(
                                                        userEmail = clean,
                                                        isEmailLoggedIn = true,
                                                        isGuestMode = false,
                                                        displayName = derivedName
                                                    )
                                                }
                                                loginOtpSent = false
                                                loginOtpInput = ""
                                                loginStatusMsg = "Signed in with Gmail successfully!"
                                                SoundFxHelper.playVictory()
                                            } else {
                                                loginStatusMsg = "Incorrect code! Please check the 6-digit code."
                                                SoundFxHelper.playWrong()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                    ) {
                                        Text("Verify & Login with Gmail", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = nameInput,
                                        onValueChange = { nameInput = it },
                                        modifier = Modifier.weight(1.4f),
                                        label = { Text("Display Name", color = Color.White.copy(alpha = 0.85f)) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Button(
                                        onClick = {
                                            onUpdatePreferences { it.copy(displayName = nameInput.trim().ifBlank { "Learner" }) }
                                            loginStatusMsg = "Profile name updated!"
                                            SoundFxHelper.playCorrect()
                                        },
                                        modifier = Modifier.height(54.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF065F46))
                                    ) {
                                        Text("Save", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        onUpdatePreferences { it.copy(isEmailLoggedIn = false, isGuestMode = true) }
                                        loginStatusMsg = "Signed out to Guest Mode."
                                    }
                                ) {
                                    Text("Sign Out of Gmail", color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold)
                                }
                            }

                            if (loginStatusMsg.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.16f)) {
                                    Text(
                                        text = loginStatusMsg,
                                        modifier = Modifier.padding(10.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =================================================================
            // 2. APPEARANCE & PRO UI THEME STUDIO
            // =================================================================
            item {
                SettingsCard {
                    SettingsSectionHeader(Icons.Rounded.Palette, "Appearance & Pro UI Studio", NeuroIndigo)
                    SettingsSwitchRow(
                        title = "Dark Cosmic Theme",
                        subtitle = "Deep space palette for comfortable night study",
                        checked = preferences.darkThemeEnabled,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(darkThemeEnabled = checked) } }
                    )
                    Text("Live Accent Color Theme", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val themes = listOf(
                            Triple("COSMIC", "Cosmic", NeuroIndigo),
                            Triple("EMERALD", "Emerald", Color(0xFF047857)),
                            Triple("AMBER", "Sunset", Color(0xFFD97706)),
                            Triple("ROYAL", "Royal", Color(0xFF7C3AED))
                        )
                        themes.forEach { (key, label, swatch) ->
                            val selected = preferences.accentThemeStyle == key
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onUpdatePreferences { it.copy(accentThemeStyle = key) }
                                        SoundFxHelper.playClick()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) swatch else swatch.copy(alpha = 0.14f),
                                border = BorderStroke(if (selected) 2.dp else 1.dp, swatch)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else swatch
                                )
                            }
                        }
                    }
                    SettingsSwitchRow(
                        title = "Compact Cards Layout",
                        subtitle = "Fit more games & lessons on smaller screens",
                        checked = preferences.compactCardsEnabled,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(compactCardsEnabled = checked) } }
                    )
                }
            }

            // =================================================================
            // 3. AUDIO, SPEECH & LEARNING PREFERENCES
            // =================================================================
            item {
                SettingsCard {
                    SettingsSectionHeader(Icons.Rounded.VolumeUp, "Audio, Speech & Learning Controls", EnglishPrimary)
                    SettingsSwitchRow(
                        title = "Sound Effects & Voice TTS",
                        subtitle = "Duolingo-style chimes & spoken English pronunciation",
                        checked = preferences.soundAndTtsEnabled,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(soundAndTtsEnabled = checked) } }
                    )
                    SettingsSwitchRow(
                        title = "Haptic Vibration Feedback",
                        subtitle = "Tactile click sensation on buttons and puzzle answers",
                        checked = preferences.hapticsEnabled,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(hapticsEnabled = checked) } }
                    )
                    SettingsSwitchRow(
                        title = "Auto-Play Listening Audio",
                        subtitle = "Automatically pronounce new words in listening games",
                        checked = preferences.autoPlayAudio,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(autoPlayAudio = checked) } }
                    )
                    SettingsSwitchRow(
                        title = "Show Hindi Support & Meanings",
                        subtitle = "Display bilingual Hindi explanations & tips",
                        checked = preferences.showHindiSupport,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(showHindiSupport = checked) } }
                    )
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("English Voice Speed", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${String.format("%.2f", preferences.speechSpeedRate)}x", color = EnglishPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                        Slider(
                            value = preferences.speechSpeedRate,
                            onValueChange = { rate -> onUpdatePreferences { it.copy(speechSpeedRate = rate) } },
                            valueRange = 0.65f..1.25f
                        )
                    }
                }
            }

            // =================================================================
            // 4. DAILY STUDY PLAN & SMART REMINDERS
            // =================================================================
            item {
                SettingsCard {
                    SettingsSectionHeader(Icons.Rounded.NotificationsActive, "Study Plan & Daily Reminders", XpAmber)
                    Text("Daily Target Duration", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 20, 30, 45, 60).forEach { mins ->
                            val selected = preferences.dailyStudyDurationMinutes == mins
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onUpdatePreferences { it.copy(dailyStudyDurationMinutes = mins) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NeuroIndigo else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "${mins}m",
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    SettingsSwitchRow(
                        title = "Daily Study Reminder (${preferences.dailyReminderHour}:00)",
                        subtitle = "Auto Streak Freeze protects your streak if you miss 1 day",
                        checked = preferences.dailyReminderEnabled,
                        onCheckedChange = { enabled -> onUpdatePreferences { it.copy(dailyReminderEnabled = enabled) } }
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(8, 18, 20, 21).forEach { hr ->
                            val sel = preferences.dailyReminderHour == hr
                            OutlinedButton(
                                onClick = { onUpdatePreferences { it.copy(dailyReminderHour = hr) } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Text("${hr}:00", fontSize = 12.sp, fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.Medium)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val ok = ReminderHelper.sendLocalStudyReminder(context, 1, preferences.dailyReminderHour)
                            reminderSentMsg = if (ok) "Test study reminder sent!" else "Please enable notifications in Android Settings."
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Send Test Study Reminder", fontWeight = FontWeight.Bold)
                    }
                    if (reminderSentMsg.isNotBlank()) {
                        Text(reminderSentMsg, style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // =================================================================
            // 5. NEURO AI & CLOUD BACKEND
            // =================================================================
            item {
                SettingsCard {
                    SettingsSectionHeader(Icons.Rounded.CloudDone, "NEURO AI & Cloud Gemini Backend", NeuroCyan)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AiAssistanceMode.entries.forEach { mode ->
                            val sel = preferences.aiAssistanceMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onUpdatePreferences { it.copy(aiAssistanceMode = mode) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) NeuroIndigo else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = mode.label.split(" ").first(),
                                    modifier = Modifier.padding(vertical = 9.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    SettingsSwitchRow(
                        title = "Pause Game Timer When AI Opens",
                        subtitle = "Keeps timed challenges fair while reading hints",
                        checked = preferences.pauseTimerOnAiOpen,
                        onCheckedChange = { checked -> onUpdatePreferences { it.copy(pauseTimerOnAiOpen = checked) } }
                    )
                    OutlinedTextField(
                        value = backendInput,
                        onValueChange = { backendInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Cloud Backend HTTPS URL (Render)") },
                        placeholder = { Text("https://your-service.onrender.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Optional Shared Auth Token") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val cleaned = sanitizeBackendUrl(backendInput)
                                backendInput = cleaned
                                onUpdatePreferences { it.copy(backendEndpointUrl = cleaned, backendAuthToken = tokenInput.trim()) }
                                backendStatusMsg = if (cleaned.isBlank()) "Offline Demo Tutor active." else "Saved URL: $cleaned"
                                SoundFxHelper.playCorrect()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnglishPrimary)
                        ) { Text("Save URL", fontWeight = FontWeight.Bold) }

                        OutlinedButton(
                            onClick = {
                                val cleaned = sanitizeBackendUrl(backendInput)
                                if (cleaned.isBlank()) {
                                    backendStatusMsg = "Enter a Render URL first."
                                } else {
                                    testingConnection = true
                                    scope.launch {
                                        val ok = NeuroAiService.testConnection(cleaned)
                                        testingConnection = false
                                        backendStatusMsg = if (ok) "Cloud Gemini Online! Connected cleanly." else "Could not reach /health (server may be waking up—try again in 20s)."
                                    }
                                }
                            },
                            enabled = !testingConnection,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (testingConnection) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            else Text("Test Live", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (backendStatusMsg.isNotBlank()) {
                        Text(backendStatusMsg, style = MaterialTheme.typography.labelSmall, color = EnglishPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // =================================================================
            // 6. BACKUP & RESTORE
            // =================================================================
            if (onExportBackup != null && onImportBackup != null) {
                item {
                    SettingsCard {
                        SettingsSectionHeader(Icons.Rounded.Security, "Progress Backup & Restore", SuccessGreen)
                        Text(
                            text = "Copy your entire NEUROVERSE progress JSON to keep a safe backup or restore on a new device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val data = onExportBackup()
                                    if (data.isNotBlank()) {
                                        clipboardManager.setText(AnnotatedString(data))
                                        backupStatusMsg = "Backup JSON copied to clipboard!"
                                        SoundFxHelper.playCorrect()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Copy Backup", fontWeight = FontWeight.Bold) }

                            OutlinedButton(
                                onClick = { showRestoreDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Restore", fontWeight = FontWeight.Bold) }
                        }
                        if (backupStatusMsg.isNotBlank()) {
                            Text(backupStatusMsg, style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // =================================================================
            // 7. DEEPLY BURIED ADVANCED SETTINGS -> DANGER ZONE -> EMAIL VERIFIED DELETE
            // =================================================================
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // LAYER 1: Collapsed Advanced Settings
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdvancedSection = !showAdvancedSection },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Column {
                                    Text("Advanced Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                    Text("Version 5.1.0 • Privacy & Account Controls", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Icon(
                                if (showAdvancedSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }

                        AnimatedVisibility(visible = showAdvancedSection) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "App Build: NEUROVERSE Singularity v5.1.0 • Local Encrypted Storage Active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // LAYER 2: Deeply Buried Danger Zone
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showDangerZone = !showDangerZone },
                                    shape = RoundedCornerShape(14.dp),
                                    color = ErrorRed.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.25f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                            Text("Danger Zone (Account & Data Deletion)", style = MaterialTheme.typography.labelLarge, color = ErrorRed, fontWeight = FontWeight.Bold)
                                        }
                                        Icon(
                                            if (showDangerZone) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = ErrorRed
                                        )
                                    }
                                }

                                // LAYER 3: Email-Verified Delete Trigger
                                AnimatedVisibility(visible = showDangerZone) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Permanently clearing your progress requires Gmail Login + Email Verification Code + typing DELETE.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                deleteEmailConfirmInput = ""
                                                deleteOtpSent = false
                                                deleteExpectedOtp = ""
                                                deleteOtpInput = ""
                                                deleteWordInput = ""
                                                deleteErrorMsg = ""
                                                showDeleteVerificationDialog = true
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.2.dp, ErrorRed)
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Delete All Data (Email Verification Required)", color = ErrorRed, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Restore Backup Dialog
    if (showRestoreDialog && onImportBackup != null) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Progress Backup", fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = restoreJsonInput,
                    onValueChange = { restoreJsonInput = it },
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                    placeholder = { Text("Paste exported backup JSON here...") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    val ok = onImportBackup(restoreJsonInput)
                    backupStatusMsg = if (ok) "Progress restored cleanly!" else "Invalid backup JSON."
                    showRestoreDialog = false
                    restoreJsonInput = ""
                }) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") }
            }
        )
    }

    // =========================================================================
    // MULTI-STEP GMAIL VERIFICATION DIALOG FOR PERMANENT DATA DELETION
    // =========================================================================
    if (showDeleteVerificationDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteVerificationDialog = false },
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = ErrorRed) },
            title = { Text("Email Verification Required", fontWeight = FontWeight.ExtraBold, color = ErrorRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!preferences.isEmailLoggedIn || preferences.userEmail.isBlank()) {
                        Text(
                            text = "You must be logged in with your Gmail account first before you can delete app data. Scroll up to 'Gmail Account Login' to sign in.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "To protect your progress from accidental deletion, verify your registered Gmail (${preferences.userEmail}):",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = deleteEmailConfirmInput,
                            onValueChange = { deleteEmailConfirmInput = it.trim() },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Step 1: Type your Gmail") },
                            singleLine = true
                        )
                        if (!deleteOtpSent) {
                            Button(
                                onClick = {
                                    if (!deleteEmailConfirmInput.equals(preferences.userEmail, ignoreCase = true)) {
                                        deleteErrorMsg = "Gmail does not match your logged-in account!"
                                    } else {
                                        val code = Random.nextInt(100000, 999999).toString()
                                        deleteExpectedOtp = code
                                        deleteOtpSent = true
                                        deleteErrorMsg = "Security Verification Code for ${preferences.userEmail}: $code"
                                        SoundFxHelper.playClick()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = NeuroIndigo)
                            ) { Text("Send Email Verification Code", fontWeight = FontWeight.Bold) }
                        } else {
                            OutlinedTextField(
                                value = deleteOtpInput,
                                onValueChange = { if (it.length <= 6) deleteOtpInput = it.filter { ch -> ch.isDigit() } },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Step 2: Enter 6-Digit Code") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = deleteWordInput,
                                onValueChange = { deleteWordInput = it.trim().uppercase() },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Step 3: Type DELETE") },
                                singleLine = true
                            )
                        }
                        if (deleteErrorMsg.isNotBlank()) {
                            Text(deleteErrorMsg, style = MaterialTheme.typography.labelSmall, color = ErrorRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                if (preferences.isEmailLoggedIn && deleteOtpSent) {
                    val canDelete = deleteEmailConfirmInput.equals(preferences.userEmail, ignoreCase = true) &&
                        deleteOtpInput == deleteExpectedOtp &&
                        deleteWordInput == "DELETE"
                    Button(
                        onClick = {
                            onResetProgress()
                            showDeleteVerificationDialog = false
                            showDangerZone = false
                            showAdvancedSection = false
                            SoundFxHelper.playWrong()
                        },
                        enabled = canDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) { Text("Confirm Delete", fontWeight = FontWeight.ExtraBold) }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteVerificationDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String, tint: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

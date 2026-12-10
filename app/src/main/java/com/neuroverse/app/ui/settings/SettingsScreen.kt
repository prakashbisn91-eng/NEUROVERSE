package com.neuroverse.app.ui.settings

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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiTethering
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.sp
import com.neuroverse.app.ai.NeuroAiService
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.UserPreferences
import com.neuroverse.app.ui.components.NeuroTopBar
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.EnglishPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.NeuroCyan
import com.neuroverse.app.ui.theme.NeuroIndigo
import com.neuroverse.app.ui.theme.SuccessGreen
import com.neuroverse.app.ui.theme.XpAmber
import com.neuroverse.app.utils.ReminderHelper
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onResetProgress: () -> Unit,
    onExportBackup: (() -> String)? = null,
    onImportBackup: ((String) -> Boolean)? = null
) {
    val clipboardManager = LocalClipboardManager.current
    var showRestoreDialog by rememberSaveable { mutableStateOf(false) }
    var restoreInput by rememberSaveable { mutableStateOf("") }
    var backupNotice by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var nameInput by rememberSaveable(preferences.displayName) { mutableStateOf(preferences.displayName) }
    var endpointInput by rememberSaveable(preferences.backendEndpointUrl) { mutableStateOf(preferences.backendEndpointUrl) }
    var tokenInput by rememberSaveable(preferences.backendAuthToken) { mutableStateOf(preferences.backendAuthToken) }

    var profileNotice by remember { mutableStateOf("") }
    var backendNotice by remember { mutableStateOf("") }
    var backendNoticeOk by remember { mutableStateOf(true) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val isOnlineConfigured = NeuroAiService.sanitizeBackendUrl(preferences.backendEndpointUrl).startsWith("https://")
    val initialChar = preferences.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "L"

    Column(modifier = Modifier.fillMaxSize()) {
        NeuroTopBar(
            title = "Settings",
            subtitle = "Profile, Appearance, Study Goals & Cloud AI"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. PROFILE HERO CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(NeuroIndigo, NeuroCyan))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initialChar,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preferences.displayName.ifBlank { "Learner" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Goal: ${preferences.dailyStudyDurationMinutes} min/day • ${preferences.aiAssistanceMode.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = {
                                nameInput = it
                                profileNotice = ""
                            },
                            label = { Text("Display Name") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        SafeActionButton(
                            text = "Save Display Name",
                            onClick = {
                                val clean = nameInput.trim().ifBlank { "Learner" }
                                nameInput = clean
                                onUpdatePreferences { it.copy(displayName = clean, isGuestMode = false) }
                                profileNotice = "Saved as \"$clean\""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = NeuroIndigo
                        )

                        AnimatedVisibility(visible = profileNotice.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text(profileNotice, style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 2. APPEARANCE & AUDIO CONTROLS (Both Switches Fully Working!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SettingsSectionTitle(
                            icon = Icons.Rounded.DarkMode,
                            title = "Appearance & Audio",
                            tint = NeuroIndigo
                        )

                        SettingsToggleRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "Dark Theme",
                            subtitle = "Deep cosmic dark mode for night study",
                            checked = preferences.darkThemeEnabled,
                            onCheckedChange = { enabled ->
                                onUpdatePreferences { it.copy(darkThemeEnabled = enabled) }
                            }
                        )

                        SettingsToggleRow(
                            icon = Icons.Rounded.VolumeUp,
                            title = "English Voice & Audio (TTS)",
                            subtitle = "Pronunciation, flashcards, listening & AI voice",
                            checked = preferences.soundAndTtsEnabled,
                            onCheckedChange = { enabled ->
                                onUpdatePreferences { it.copy(soundAndTtsEnabled = enabled) }
                            }
                        )
                    }
                }
            }

            // 3. DAILY STUDY DURATION (Clean Single-Line Pills — No Wrapping!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsSectionTitle(
                            icon = Icons.Rounded.Schedule,
                            title = "Daily Study Goal",
                            tint = EnglishPrimary
                        )
                        Text(
                            text = "Adaptive daily plans adjust automatically to your chosen time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(10, 20, 30, 45, 60).forEach { mins ->
                                val selected = preferences.dailyStudyDurationMinutes == mins
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onUpdatePreferences { it.copy(dailyStudyDurationMinutes = mins) }
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) EnglishPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) EnglishPrimary else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${mins}m",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. NEURO AI ASSISTANCE POLICY
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SettingsSectionTitle(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "NEURO AI Assistance Mode",
                            tint = Color(0xFF7C3AED)
                        )

                        AiAssistanceMode.entries.forEach { mode ->
                            val selected = preferences.aiAssistanceMode == mode
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onUpdatePreferences { it.copy(aiAssistanceMode = mode) }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) NeuroIndigo.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) NeuroIndigo else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onUpdatePreferences { it.copy(aiAssistanceMode = mode) } },
                                        colors = RadioButtonDefaults.colors(selectedColor = NeuroIndigo)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) NeuroIndigo else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = mode.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        SettingsToggleRow(
                            icon = Icons.Rounded.Timer,
                            title = "Pause Game Timer When AI Opens",
                            subtitle = "Keeps Timed Mode fair while reading hints",
                            checked = preferences.pauseTimerOnAiOpen,
                            onCheckedChange = { pause ->
                                onUpdatePreferences { it.copy(pauseTimerOnAiOpen = pause) }
                            }
                        )
                    }
                }
            }

            // 5. ONLINE CLOUD GEMINI AI BACKEND (Auto-Cleans URL + Live Test Connection!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isOnlineConfigured) SuccessGreen.copy(alpha = 0.45f) else XpAmber.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsSectionTitle(
                                icon = if (isOnlineConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                title = "Online Cloud Gemini AI",
                                tint = if (isOnlineConfigured) SuccessGreen else XpAmber
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isOnlineConfigured) SuccessGreen.copy(alpha = 0.14f) else XpAmber.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (isOnlineConfigured) "ONLINE" else "OFFLINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isOnlineConfigured) SuccessGreen else Color(0xFFB45309),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NeuroIndigo.copy(alpha = 0.08f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = NeuroIndigo, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Paste your Render HTTPS URL below (e.g., https://neuroverse.onrender.com). Markdown or extra spaces are auto-cleaned automatically.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        OutlinedTextField(
                            value = endpointInput,
                            onValueChange = {
                                endpointInput = it
                                backendNotice = ""
                            },
                            label = { Text("Render Backend HTTPS URL") },
                            placeholder = { Text("https://neuroverse-xxxx.onrender.com") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            label = { Text("Optional Shared Auth Token") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cleaned = NeuroAiService.sanitizeBackendUrl(endpointInput)
                                    endpointInput = cleaned
                                    isTestingConnection = true
                                    backendNotice = ""
                                    scope.launch {
                                        val (ok, msg) = NeuroAiService.testBackendConnection(cleaned, tokenInput)
                                        isTestingConnection = false
                                        backendNoticeOk = ok
                                        backendNotice = msg
                                        if (ok) {
                                            onUpdatePreferences {
                                                it.copy(
                                                    backendEndpointUrl = cleaned,
                                                    backendAuthToken = tokenInput.trim()
                                                )
                                            }
                                        }
                                    }
                                },
                                enabled = !isTestingConnection && endpointInput.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                if (isTestingConnection) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.WifiTethering, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Test", fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = {
                                    val cleaned = NeuroAiService.sanitizeBackendUrl(endpointInput)
                                    endpointInput = cleaned
                                    onUpdatePreferences {
                                        it.copy(
                                            backendEndpointUrl = cleaned,
                                            backendAuthToken = tokenInput.trim()
                                        )
                                    }
                                    if (cleaned.startsWith("https://")) {
                                        backendNoticeOk = true
                                        backendNotice = "Saved! NEURO AI is now connected to $cleaned"
                                    } else {
                                        backendNoticeOk = true
                                        backendNotice = "Cleared backend URL — Local Smart Tutor active."
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .defaultMinSize(minHeight = 50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Save & Connect AI", fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        AnimatedVisibility(visible = backendNotice.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (backendNoticeOk) SuccessGreen.copy(alpha = 0.12f) else ErrorRed.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = backendNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (backendNoticeOk) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 6. DATA MANAGEMENT
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.06f)),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Daily Smart Notifications & Streak Freeze (v5.0)
                        val reminderContext = LocalContext.current
                        var reminderSentMsg by remember { mutableStateOf("") }
                        SettingsSectionTitle(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "Daily Study Reminders & Streak Freeze",
                            tint = NeuroIndigo
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Daily Study Reminder (${preferences.dailyReminderHour}:00)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("Protects your streak with auto Streak Freeze", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = preferences.dailyReminderEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdatePreferences { it.copy(dailyReminderEnabled = enabled) }
                                }
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(8, 18, 20, 21).forEach { hr ->
                                OutlinedButton(
                                    onClick = { onUpdatePreferences { it.copy(dailyReminderHour = hr) } },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("${hr}:00", fontWeight = if (preferences.dailyReminderHour == hr) FontWeight.ExtraBold else FontWeight.Normal)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val ok = ReminderHelper.sendLocalStudyReminder(reminderContext, 1, preferences.dailyReminderHour)
                                reminderSentMsg = if (ok) "Test reminder sent to notification bar!" else "Enable notifications in Android Settings."
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Send Test Study Reminder", fontWeight = FontWeight.Bold)
                        }
                        if (reminderSentMsg.isNotBlank()) {
                            Text(reminderSentMsg, style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        SettingsSectionTitle(
                            icon = Icons.Rounded.DeleteForever,
                            title = "Data Management",
                            tint = ErrorRed
                        )
                        Text(
                            text = "All Brain Arena levels, English Mastery progress, and XP are autosaved safely on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (onExportBackup != null && onImportBackup != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val data = onExportBackup()
                                        if (data.isNotBlank()) {
                                            clipboardManager.setText(AnnotatedString(data))
                                            backupNotice = "Backup copied to clipboard! Paste it in Notes to keep safe."
                                        }
                                    },
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) { Text("Copy Backup", fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { showRestoreDialog = true },
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) { Text("Restore", fontWeight = FontWeight.Bold) }
                            }
                            if (backupNotice.isNotBlank()) {
                                Text(backupNotice, style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, ErrorRed.copy(alpha = 0.6f))
                        ) {
                            Text("Reset All Progress", color = ErrorRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    
    if (showRestoreDialog && onImportBackup != null) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Progress Backup", fontWeight = FontWeight.ExtraBold) },
            text = {
                OutlinedTextField(
                    value = restoreInput,
                    onValueChange = { restoreInput = it },
                    label = { Text("Paste Backup JSON") },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val ok = onImportBackup(restoreInput)
                    showRestoreDialog = false
                    restoreInput = ""
                    backupNotice = if (ok) "Progress restored successfully!" else "Invalid backup JSON format."
                }) { Text("Restore", color = SuccessGreen, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Progress?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("This clears all Brain Arena levels, English Mastery days, XP, and badges. Your display name, theme, and Cloud AI settings remain safe.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetProgress()
                    profileNotice = "All progress has been reset."
                }) { Text("Reset", color = ErrorRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionTitle(
    icon: ImageVector,
    title: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) NeuroIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = NeuroIndigo)
        )
    }
}

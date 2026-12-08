package com.neuroverse.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.UserPreferences
import com.neuroverse.app.ui.components.InfoBannerCard
import com.neuroverse.app.ui.components.SafeActionButton
import com.neuroverse.app.ui.theme.BrainPrimary
import com.neuroverse.app.ui.theme.ErrorRed
import com.neuroverse.app.ui.theme.SuccessGreen

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onResetProgress: () -> Unit
) {
    var nameInput by rememberSaveable(preferences.displayName) { mutableStateOf(preferences.displayName) }
    var endpointInput by rememberSaveable(preferences.backendEndpointUrl) { mutableStateOf(preferences.backendEndpointUrl) }
    var tokenInput by rememberSaveable(preferences.backendAuthToken) { mutableStateOf(preferences.backendAuthToken) }
    var savedNotice by rememberSaveable { mutableStateOf("") }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Customize theme, study schedule, AI assistance mode, and secure backend",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Profile & Appearance
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Profile & Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SafeActionButton(
                        text = "Save Display Name",
                        onClick = {
                            val clean = nameInput.trim().ifBlank { "Learner" }
                            onUpdatePreferences { it.copy(displayName = clean, isGuestMode = false) }
                            savedNotice = "Display name saved!"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = BrainPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Theme", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("Light theme is default for daytime readability", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = preferences.darkThemeEnabled,
                            onCheckedChange = { enabled -> onUpdatePreferences { it.copy(darkThemeEnabled = enabled) } }
                        )
                    }
                }
            }
        }

        // Daily Study Duration
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Study Duration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Adaptive daily plans adjust automatically to your available time.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 30, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = preferences.dailyStudyDurationMinutes == mins,
                                onClick = { onUpdatePreferences { it.copy(dailyStudyDurationMinutes = mins) } },
                                label = { Text("${mins}m") },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        // Neuro AI Assistance Policy
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NEURO AI Game Assistance Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    AiAssistanceMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.aiAssistanceMode == mode,
                            onClick = { onUpdatePreferences { it.copy(aiAssistanceMode = mode) } },
                            label = { Text("${mode.label}: ${mode.description}") },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pause Game Timer When AI Opens", style = MaterialTheme.typography.bodyLarge)
                            Text("Keeps Timed Mode fair while reading hints", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = preferences.pauseTimerOnAiOpen,
                            onCheckedChange = { pause -> onUpdatePreferences { it.copy(pauseTimerOnAiOpen = pause) } }
                        )
                    }
                }
            }
        }

        // Secure Backend Configuration (Zero API Keys in APK)
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Secure Cloud Backend (Optional)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    InfoBannerCard(
                        title = "API Key Security Rule",
                        body = "Never enter a private Gemini API key inside this app. Deploy the included `backend/server.js` proxy with your API key on the server, then enter your server's HTTPS URL below.",
                        accentColor = BrainPrimary
                    )
                    OutlinedTextField(
                        value = endpointInput,
                        onValueChange = { endpointInput = it },
                        label = { Text("Backend HTTPS URL (e.g., https://your-proxy.onrender.com)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("Optional Shared App Auth Token") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SafeActionButton(
                        text = "Save Backend Configuration",
                        onClick = {
                            onUpdatePreferences {
                                it.copy(
                                    backendEndpointUrl = endpointInput.trim(),
                                    backendAuthToken = tokenInput.trim()
                                )
                            }
                            savedNotice = if (endpointInput.trim().startsWith("https://")) {
                                "Secure HTTPS backend endpoint saved!"
                            } else {
                                "Cleared backend URL — Offline Demo Tutor Mode active."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SuccessGreen
                    )
                    if (savedNotice.isNotBlank()) {
                        Text(savedNotice, style = MaterialTheme.typography.bodyMedium, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Data Safety & Reset
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.06f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Data Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ErrorRed)
                    Text("All progress is autosaved locally on your device.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Reset All Progress", color = ErrorRed)
                    }
                }
            }
            Spacer(modifier = Modifier.height(72.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This clears all Brain Arena levels, English Mastery days, XP, and badges. Your settings remain intact.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetProgress()
                    savedNotice = "All progress has been reset."
                }) { Text("Reset", color = ErrorRed) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

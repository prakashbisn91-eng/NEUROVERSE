package com.neuroverse.app.ui.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.neuroverse.app.models.ActiveScreenContext
import com.neuroverse.app.models.AiAssistanceMode
import com.neuroverse.app.models.AiChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeuroAiOverlay(
    assistanceMode: AiAssistanceMode,
    screenContext: ActiveScreenContext,
    backendUrl: String,
    authToken: String,
    messages: List<AiChatMessage>,
    onAppendMessages: (List<AiChatMessage>) -> Unit,
    onChangeMode: (AiAssistanceMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.80f)
        ) {
            Text(
                text = "NEURO AI • ${screenContext.screenName}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            NeuroAiChatPanel(
                assistanceMode = assistanceMode,
                screenContext = screenContext,
                backendUrl = backendUrl,
                authToken = authToken,
                messages = messages,
                onAppendMessages = onAppendMessages,
                onChangeMode = onChangeMode,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

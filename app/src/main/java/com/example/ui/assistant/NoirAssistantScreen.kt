package com.example.ui.assistant

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.assistant.AssistantUiState
import com.example.assistant.AssistantViewModel
import com.example.core.model.ChatMessage
import com.example.designsystem.LiquidGlassCard
import com.example.designsystem.LiquidGlassToolbar
import com.example.designsystem.liquidGlassSurface
import com.example.ui.components.NoirWallpaperBackground
import com.example.ui.theme.LocalLauncherSettings
import com.example.ui.theme.LocalNoirGlassPalette

@Composable
fun NoirAssistantScreen(
    assistantViewModel: AssistantViewModel,
    initialPrompt: String?,
    isOnline: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoirGlassPalette.current
    val settings = LocalLauncherSettings.current

    val messages by assistantViewModel.messages.collectAsStateWithLifecycle()
    val uiState by assistantViewModel.uiState.collectAsStateWithLifecycle()

    var input by remember { mutableStateOf("") }
    var voiceFeedback by remember { mutableStateOf<String?>(null) }
    var copiedNotice by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { res ->
            if (res.resultCode == Activity.RESULT_OK) {
                val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    input = spoken
                }
            }
        }
    )

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            assistantViewModel.sendMessage(initialPrompt)
        }
    }

    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NoirWallpaperBackground(blurBackdrop = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.deepBackground.copy(alpha = 0.58f))
                .navigationBarsPadding()
                .imePadding()
        ) {
            LiquidGlassToolbar(
                title = stringResource(R.string.assistant_title),
                subtitle = stringResource(R.string.assistant_subtitle),
                onBack = onBack,
                actions = {
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = { assistantViewModel.clearConversation() },
                            modifier = Modifier.testTag("clear_assistant_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.assistant_clear_chat),
                                tint = palette.mintHighlight
                            )
                        }
                    }
                }
            )

            if (!isOnline) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.assistant_offline_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            if (copiedNotice) {
                Text(
                    text = stringResource(R.string.copied_to_clipboard),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mintHighlight,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            voiceFeedback?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (messages.isEmpty() && uiState is AssistantUiState.Idle) {
                    item {
                        LiquidGlassCard(accentBorder = true) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.accentGlow)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.assistant_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.assistant_empty_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                items(messages, key = { "${it.id}_${it.timestampMs}" }) { msg ->
                    ChatBubble(
                        message = msg,
                        onCopy = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("NOIR Assistant", msg.text))
                            copiedNotice = true
                        }
                    )
                }

                when (val s = uiState) {
                    is AssistantUiState.Loading -> {
                        item {
                            LiquidGlassCard(modifier = Modifier.widthIn(max = 240.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = palette.mintHighlight
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Thinking…", style = MaterialTheme.typography.bodySmall, color = palette.mintHighlight)
                                }
                            }
                        }
                    }
                    is AssistantUiState.Streaming -> {
                        item {
                            ChatBubble(
                                message = ChatMessage(role = "model", text = s.partialText, isStreaming = true),
                                onCopy = {}
                            )
                        }
                    }
                    is AssistantUiState.Error -> {
                        item {
                            LiquidGlassCard(accentBorder = true) {
                                Text(
                                    text = s.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    AssistantUiState.Idle -> Unit
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(26.dp), elevation = 12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.assistant_input_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assistant_input_field")
                )

                if (settings.voiceInputEnabled) {
                    IconButton(onClick = {
                        try {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                            }
                            voiceLauncher.launch(intent)
                        } catch (_: Exception) {
                            voiceFeedback = context.getString(R.string.assistant_voice_unavailable)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.assistant_voice_input),
                            tint = palette.mintHighlight
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val toSend = input
                        input = ""
                        copiedNotice = false
                        assistantViewModel.sendMessage(toSend)
                    },
                    enabled = input.isNotBlank() && uiState !is AssistantUiState.Loading && uiState !is AssistantUiState.Streaming,
                    modifier = Modifier.testTag("assistant_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.assistant_send),
                        tint = if (input.isNotBlank()) palette.accentGlow else palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onCopy: () -> Unit
) {
    val palette = LocalNoirGlassPalette.current
    val isUser = message.role == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        LiquidGlassCard(
            modifier = Modifier.widthIn(max = 320.dp),
            shape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 22.dp,
                bottomStart = if (isUser) 22.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 22.dp
            ),
            accentBorder = !isUser
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )
            if (!isUser && !message.isStreaming) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy),
                            tint = palette.mintHighlight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

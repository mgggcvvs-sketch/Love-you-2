package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.ChatMessage
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicRoyal
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.NeonSky
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnDarkMuted
import java.util.Locale

@Composable
fun GeminiLiveModal(
    messages: List<ChatMessage>,
    input: String,
    isStreaming: Boolean,
    error: String?,
    isVoiceOutputEnabled: Boolean,
    onUpdateInput: (String) -> Unit,
    onSendPrompt: (String?) -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onToggleVoiceOutput: () -> Unit,
    onClearSession: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var isListening by remember { mutableStateOf(false) }
    var micStatusHint by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var lastSpokenId by remember { mutableStateOf<String?>(null) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.forLanguageTag("hi-IN")
                ttsReady = true
            }
        }
        engine
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    fun startVoiceListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            micStatusHint = context.getString(R.string.live_mic_unavailable)
            return
        }
        micStatusHint = null
        runCatching { tts.stop() }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }

            override fun onError(errorCode: Int) {
                isListening = false
                micStatusHint = "आवाज़ साफ नहीं मिली। दोबारा माइक दबाएं या नीचे टाइप करें।"
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!spoken.isNullOrEmpty()) {
                    onSendPrompt(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.live_listening))
        }
        runCatching {
            recognizer.startListening(intent)
        }.onFailure {
            isListening = false
            micStatusHint = context.getString(R.string.live_mic_unavailable)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceListening()
        } else {
            micStatusHint = context.getString(R.string.live_mic_permission_needed)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            }
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    // Auto-scroll and speak completed AI replies aloud when Voice Output is on
    LaunchedEffect(messages.size, messages.lastOrNull()?.isStreaming) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
        val latest = messages.lastOrNull()
        if (latest != null && !latest.isUser && !latest.isStreaming && latest.id != lastSpokenId) {
            lastSpokenId = latest.id
            if (ttsReady && isVoiceOutputEnabled) {
                runCatching {
                    tts.speak(latest.text, TextToSpeech.QUEUE_FLUSH, null, latest.id)
                }
            }
        }
    }

    LaunchedEffect(isVoiceOutputEnabled) {
        if (!isVoiceOutputEnabled) {
            runCatching { tts.stop() }
        }
    }

    val pulse = rememberInfiniteTransition(label = "live_orb_pulse")
    val orbScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening || isStreaming) 1.18f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 650 else 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onClose)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CosmicDeep, CosmicRoyal, Color(0xFF160B3F))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .testTag("gemini_live_modal")
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(LiveGreen)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.live_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextOnDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.live_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextOnDarkMuted
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onToggleVoiceOutput,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("live_voice_toggle")
                    ) {
                        Icon(
                            imageVector = if (isVoiceOutputEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = "Voice Output",
                            tint = if (isVoiceOutputEnabled) NeonSky else TextOnDarkMuted
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearSession,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear Live Chat",
                                tint = TextOnDarkMuted
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gemini_live_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = Color.White
                        )
                    }
                }
            }

            // Central Glowing Orb & Mic Trigger
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(126.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .scale(orbScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        NeonSky.copy(alpha = 0.45f),
                                        BrandMagenta.copy(alpha = 0.25f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isListening) {
                                        listOf(LiveGreen, BrightCyan)
                                    } else {
                                        listOf(RoyalPurple, BrandMagenta, NeonSky)
                                    }
                                )
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            .clickable {
                                if (isListening) {
                                    isListening = false
                                    runCatching { speechRecognizer?.stopListening() }
                                } else {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        startVoiceListening()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag("live_mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.chat_mic_desc),
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Text(
                    text = when {
                        isListening -> stringResource(R.string.live_listening)
                        isStreaming -> stringResource(R.string.chat_thinking)
                        else -> stringResource(R.string.live_tap_to_speak)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isListening) LiveGreen else NeonSky
                )

                if (micStatusHint != null) {
                    Text(
                        text = micStatusHint!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFDE047),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }

            // Transcript List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_lovgpt_robot_mascot),
                                    contentDescription = "LovGPT2 Live",
                                    modifier = Modifier.size(56.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "नमस्ते! मैं लाइव सुनने के लिए तैयार हूँ।",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "माइक दबाकर कोई भी सवाल पूछें, या नीचे टाइप करके तुरंत जवाब सुनें।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextOnDarkMuted
                                    )
                                }
                            }
                        }
                    }
                }

                items(items = messages, key = { it.id }) { msg ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = if (msg.isUser) RoyalPurple else Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(
                                1.dp,
                                if (msg.isUser) NeonSky.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.18f)
                            )
                        ) {
                            Text(
                                text = if (msg.isStreaming && msg.text.isEmpty()) {
                                    stringResource(R.string.chat_thinking)
                                } else {
                                    msg.text
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = error != null) {
                if (error != null) {
                    ErrorBannerCard(
                        message = error,
                        onRetry = onRetry,
                        onOpenSettings = {
                            onClose()
                            onOpenSettings()
                        },
                        onDismiss = onDismissError,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Text fallback input bar inside Live Modal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onUpdateInput,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.live_input_hint),
                            color = TextOnDarkMuted
                        )
                    },
                    maxLines = 2,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSendPrompt(null) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonSky,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = NeonSky
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_text_input")
                )

                val sendEnabled = input.isNotBlank() && !isStreaming
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (sendEnabled) {
                                Brush.linearGradient(listOf(RoyalPurple, BrightCyan))
                            } else {
                                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.12f)))
                            }
                        )
                        .clickable(enabled = sendEnabled) { onSendPrompt(null) }
                        .testTag("live_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isStreaming) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.chat_send),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

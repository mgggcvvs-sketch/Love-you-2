package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CameraMotion
import com.example.model.GeneratedVideoProject
import com.example.model.VideoSceneFrame
import com.example.model.VideoStudioUiState
import com.example.ui.components.AiDisclaimerFooter
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonShimmerCard
import com.example.ui.components.ReportAiContentDialog
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorderSoft
import com.example.ui.theme.CardBorderStrong
import com.example.ui.theme.CardSoftLavender
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicRoyal
import com.example.ui.theme.ErrorBgLight
import com.example.ui.theme.ErrorBorderLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonSky
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VividViolet
import java.util.Locale

private val videoIdeaTemplates = listOf(
    "🤖 चाय वाला रोबोट कॉमेडी" to "एक मज़ेदार कॉमेडी सीन जहाँ एक स्मार्ट रोबोट मुंबई की सड़क पर मसाला चाय बना रहा है और ग्राहक हैरान हैं",
    "🚀 भविष्य का दिल्ली" to "2090 की फ्यूचरिस्टिक दिल्ली जहाँ उड़ती मेट्रो और नियॉन होलोग्राम चमक रहे हैं",
    "🦁 जंगल का सुपरहीरो" to "एक बहादुर सुनहरा शेर जो चमकते जंगल की रक्षा कर रहा है, सिनेमाई एक्शन सीन"
)

@Composable
fun VideoStudioScreen(
    videoPrompt: String,
    uiState: VideoStudioUiState,
    isPlaying: Boolean,
    activeSceneIndex: Int,
    isVoiceEnabled: Boolean,
    onUpdatePrompt: (String) -> Unit,
    onGenerateVideo: () -> Unit,
    onTogglePlay: () -> Unit,
    onSelectScene: (Int) -> Unit,
    onToggleVoice: () -> Unit,
    onRetrySceneFrame: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Storyboard Prompt Card
        GlassPanel(borderColor = RoyalPurple.copy(alpha = 0.35f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = videoPrompt,
                    onValueChange = onUpdatePrompt,
                    label = { Text("वीडियो सीन आइडिया (Story / Scene)", color = RoyalPurple) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.video_input_hint),
                            color = InkSecondary
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalPurple,
                        unfocusedBorderColor = CardBorderSoft,
                        focusedContainerColor = CardSoftLavender,
                        unfocusedContainerColor = CardSoftLavender,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        cursorColor = RoyalPurple
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_prompt_input")
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    videoIdeaTemplates.forEachIndexed { idx, (label, promptText) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardSoftLavender,
                            border = BorderStroke(1.dp, CardBorderStrong),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onUpdatePrompt(promptText) }
                                .testTag("video_template_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                val isBusy = uiState is VideoStudioUiState.GeneratingPlan ||
                    uiState is VideoStudioUiState.GeneratingFrames

                if (uiState is VideoStudioUiState.Error) {
                    ErrorBannerCard(
                        message = uiState.message,
                        onRetry = onGenerateVideo,
                        onOpenSettings = onOpenSettings
                    )
                }

                NeonGradientButton(
                    text = stringResource(R.string.video_generate_cta),
                    onClick = onGenerateVideo,
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_video_button"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }

        // Video Studio Output State
        when (uiState) {
            is VideoStudioUiState.Idle, is VideoStudioUiState.Error -> {
                GlassPanel {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(144.dp)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_sample_cyber_mumbai),
                                contentDescription = "LovGPT2 Video Storyboard Studio",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(CosmicDeep.copy(alpha = 0.35f), CosmicDeep.copy(alpha = 0.8f))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🎬 AI Storyboard & Script Studio",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.video_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
            }

            is VideoStudioUiState.GeneratingPlan -> {
                NeonShimmerCard(
                    title = stringResource(R.string.video_director_loading),
                    subtitle = "AI डायरेक्टर 3 सिनेमाई सीन, कैमरा मूवमेंट और वॉइसओवर स्क्रिप्ट तैयार कर रहा है…",
                    modifier = Modifier.height(220.dp)
                )
            }

            is VideoStudioUiState.GeneratingFrames -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonShimmerCard(
                        title = stringResource(
                            R.string.video_frames_loading,
                            uiState.completedFrames + 1,
                            uiState.totalFrames
                        ),
                        subtitle = uiState.plan.title,
                        modifier = Modifier.height(200.dp)
                    )
                    LinearProgressIndicator(
                        progress = {
                            (uiState.completedFrames.toFloat() / uiState.totalFrames.coerceAtLeast(1))
                                .coerceIn(0.08f, 1f)
                        },
                        color = RoyalPurple,
                        trackColor = CardBorderSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }

            is VideoStudioUiState.Ready -> {
                AnimatedVideoStoryboardPlayer(
                    project = uiState.project,
                    isPlaying = isPlaying,
                    activeSceneIndex = activeSceneIndex,
                    isVoiceEnabled = isVoiceEnabled,
                    onTogglePlay = onTogglePlay,
                    onSelectScene = onSelectScene,
                    onToggleVoice = onToggleVoice,
                    onRetrySceneFrame = onRetrySceneFrame,
                    onCopyText = { label, contentText ->
                        val clipboard =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText(label, contentText))
                        Toast.makeText(
                            context,
                            context.getString(R.string.chat_copied_toast),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AnimatedVideoStoryboardPlayer(
    project: GeneratedVideoProject,
    isPlaying: Boolean,
    activeSceneIndex: Int,
    isVoiceEnabled: Boolean,
    onTogglePlay: () -> Unit,
    onSelectScene: (Int) -> Unit,
    onToggleVoice: () -> Unit,
    onRetrySceneFrame: (Int) -> Unit,
    onCopyText: (String, String) -> Unit
) {
    val context = LocalContext.current
    val safeIndex = activeSceneIndex.coerceIn(0, (project.frames.size - 1).coerceAtLeast(0))
    val currentFrame = project.frames.getOrNull(safeIndex) ?: return

    var ttsReady by remember { mutableStateOf(false) }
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

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    LaunchedEffect(isVoiceEnabled, isPlaying, safeIndex, ttsReady) {
        runCatching {
            if (ttsReady && isVoiceEnabled && isPlaying) {
                tts.speak(currentFrame.caption, TextToSpeech.QUEUE_FLUSH, null, "scene_$safeIndex")
            } else {
                tts.stop()
            }
        }
    }

    val motionProgress = remember { Animatable(0f) }

    LaunchedEffect(safeIndex, isPlaying, project.frames.size) {
        if (isPlaying && project.frames.isNotEmpty()) {
            motionProgress.snapTo(0f)
            motionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = currentFrame.durationSeconds * 1000,
                    easing = LinearEasing
                )
            )
            val nextIdx = (safeIndex + 1) % project.frames.size
            onSelectScene(nextIdx)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Widescreen Storyboard Player Card
        GlassPanel(borderColor = RoyalPurple.copy(alpha = 0.4f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "मूड: ${project.mood}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalPurple
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalPurple,
                    ) {
                        Text(
                            text = "सीन ${safeIndex + 1}/${project.frames.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Animated Widescreen Viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(CosmicDeep, CosmicRoyal)))
                ) {
                    Crossfade(
                        targetState = currentFrame,
                        animationSpec = tween(400),
                        label = "scene_crossfade"
                    ) { frame ->
                        when {
                            frame.bitmap != null -> {
                                val p = motionProgress.value
                                val (scale, tx, ty) = when (frame.cameraMotion) {
                                    CameraMotion.ZOOM_IN -> Triple(1.0f + 0.14f * p, 0f, 0f)
                                    CameraMotion.ZOOM_OUT -> Triple(1.14f - 0.14f * p, 0f, 0f)
                                    CameraMotion.PAN_LEFT -> Triple(1.12f, 24f - 48f * p, 0f)
                                    CameraMotion.PAN_RIGHT -> Triple(1.12f, -24f + 48f * p, 0f)
                                    CameraMotion.TILT_UP -> Triple(1.12f, 0f, 20f - 40f * p)
                                }
                                Image(
                                    bitmap = frame.bitmap.asImageBitmap(),
                                    contentDescription = frame.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            translationX = tx
                                            translationY = ty
                                        }
                                )
                            }

                            frame.isGeneratingImage -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = NeonSky,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "सीन ${frame.sceneNumber} विजुअल तैयार हो रहा है…",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }

                            else -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "सीन ${frame.sceneNumber} की प्रीव्यू फोटो लोड नहीं हुई",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = RoyalPurple,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onRetrySceneFrame(safeIndex) }
                                    ) {
                                        Text(
                                            text = stringResource(R.string.retry),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Gradient Subtitle Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, CosmicDeep.copy(alpha = 0.88f))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = currentFrame.caption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { motionProgress.value },
                    color = RoyalPurple,
                    trackColor = CardBorderSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                // Player Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = RoyalPurple,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onTogglePlay)
                                .testTag("video_play_pause_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) {
                                        stringResource(R.string.video_pause)
                                    } else {
                                        stringResource(R.string.video_play)
                                    },
                                    tint = Color.White
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isVoiceEnabled) RoyalPurple else CardSoftLavender,
                            border = BorderStroke(1.dp, if (isVoiceEnabled) RoyalPurple else CardBorderStrong),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onToggleVoice)
                                .testTag("video_voice_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isVoiceEnabled) {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    },
                                    contentDescription = null,
                                    tint = if (isVoiceEnabled) Color.White else RoyalPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isVoiceEnabled) {
                                        stringResource(R.string.video_voice_on)
                                    } else {
                                        stringResource(R.string.video_voice_off)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isVoiceEnabled) Color.White else RoyalPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        project.frames.forEachIndexed { idx, _ ->
                            val selected = idx == safeIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) RoyalPurple else CardSoftLavender,
                                border = BorderStroke(1.dp, if (selected) RoyalPurple else CardBorderSoft),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectScene(idx) }
                                    .testTag("video_scene_pill_$idx")
                            ) {
                                Text(
                                    text = "S${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Director's Voiceover Script Card
    var showReportDialog by rememberSaveable { mutableStateOf(false) }

    if (showReportDialog) {
        ReportAiContentDialog(
            contentLabel = "वीडियो स्टोरीबोर्ड",
            onDismiss = { showReportDialog = false },
            onSubmitted = {
                showReportDialog = false
                Toast.makeText(
                    context,
                    context.getString(R.string.report_ai_submitted_toast),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (project.narrationScript.isNotBlank()) {
            GlassPanel {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.video_script_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalPurple,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardSoftLavender,
                                border = BorderStroke(1.dp, CardBorderStrong),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onCopyText("LovGPT2 Script", project.narrationScript) }
                                    .testTag("copy_video_script_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = stringResource(R.string.chat_copy),
                                        tint = RoyalPurple,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.chat_copy),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showReportDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("report_video_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = stringResource(R.string.report_ai_action),
                                    tint = InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = project.narrationScript,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                }
            }
        }

        // Individual Visual Storyboard Scene Cards (with Camera Motion + Prompt Copy + Per-Scene Retry)
        Text(
            text = stringResource(R.string.video_storyboard_cards_title),
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )

        project.frames.forEachIndexed { idx, frame ->
            StoryboardSceneDetailCard(
                sceneIndex = idx,
                frame = frame,
                isActive = idx == safeIndex,
                onSelect = { onSelectScene(idx) },
                onRetryFrame = { onRetrySceneFrame(idx) },
                onCopyPrompt = { onCopyText("Scene ${frame.sceneNumber} Prompt", frame.visualPrompt) }
            )
        }

        AiDisclaimerFooter()
    }
}

@Composable
private fun StoryboardSceneDetailCard(
    sceneIndex: Int,
    frame: VideoSceneFrame,
    isActive: Boolean,
    onSelect: () -> Unit,
    onRetryFrame: () -> Unit,
    onCopyPrompt: () -> Unit
) {
    GlassPanel(
        borderColor = if (isActive) RoyalPurple else CardBorderSoft,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("storyboard_scene_card_$sceneIndex")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoyalPurple.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "सीन ${frame.sceneNumber} • ${frame.durationSeconds}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = null,
                        tint = BrightCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = frame.cameraMotion.labelHi,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }

            // Scene Preview Image / Shimmer / Error with Retry
            when {
                frame.bitmap != null -> {
                    Image(
                        bitmap = frame.bitmap.asImageBitmap(),
                        contentDescription = frame.caption,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                frame.isGeneratingImage -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardSoftLavender),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = RoyalPurple,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "प्रीव्यू फोटो बन रही है…",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalPurple
                            )
                        }
                    }
                }

                frame.imageError != null -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorBgLight,
                        border = BorderStroke(1.dp, ErrorBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = frame.imageError,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalPurple,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onRetryFrame)
                                    .testTag("retry_scene_frame_$sceneIndex")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = stringResource(R.string.retry),
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.retry),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = frame.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = frame.visualPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSoftLavender,
                    border = BorderStroke(1.dp, CardBorderStrong),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCopyPrompt)
                        .testTag("copy_scene_prompt_$sceneIndex")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.video_copy_prompt),
                            tint = RoyalPurple,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "कॉपी",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

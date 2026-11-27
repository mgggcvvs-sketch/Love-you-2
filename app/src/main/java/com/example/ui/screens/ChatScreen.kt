package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.ui.components.AiDisclaimerFooter
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GlassPanel
import com.example.ui.components.ReportAiContentDialog
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorderSoft
import com.example.ui.theme.CardBorderStrong
import com.example.ui.theme.CardSoftLavender
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicRoyal
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.NeonSky
import com.example.ui.theme.PastelLavenderBg
import com.example.ui.theme.PastelLavenderBorder
import com.example.ui.theme.PastelMintBg
import com.example.ui.theme.PastelMintBorder
import com.example.ui.theme.PastelRoseBg
import com.example.ui.theme.PastelRoseBorder
import com.example.ui.theme.PastelSkyBg
import com.example.ui.theme.PastelSkyBorder
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.VividEmerald
import com.example.ui.theme.VividOrange
import com.example.ui.theme.VividViolet
import com.example.ui.theme.WarmAmber

private data class QuickStarterCardData(
    val title: String,
    val prompt: String,
    val emoji: String,
    val bgColor: Color,
    val borderColor: Color
)

private val quickChatStarters = listOf(
    QuickStarterCardData(
        title = "मज़ेदार कॉमेडी स्क्रिप्ट लिखें",
        prompt = "2 दोस्तों के बीच एक मज़ेदार 1-मिनट की कॉमेडी यूट्यूब स्क्रिप्ट लिखें",
        emoji = "😂",
        bgColor = PastelMintBg,
        borderColor = PastelMintBorder
    ),
    QuickStarterCardData(
        title = "एक्शन मूवी सीन",
        prompt = "मुंबई की बारिश में एक शानदार हाई-ऑक्टेन एक्शन मूवी सीन लिखें",
        emoji = "🎬",
        bgColor = PastelLavenderBg,
        borderColor = PastelLavenderBorder
    ),
    QuickStarterCardData(
        title = "नई कहानी आइडिया",
        prompt = "एक रोमांचक हिंदी शॉर्ट फिल्म की अनोखी कहानी और डायलॉग लिखें",
        emoji = "✨",
        bgColor = PastelSkyBg,
        borderColor = PastelSkyBorder
    ),
    QuickStarterCardData(
        title = "वायरल वीडियो आइडिया",
        prompt = "2026 में भारत में वायरल होने वाले 5 क्रिएटिव यूट्यूब शॉर्ट्स और रील्स आइडिया बताएं",
        emoji = "🚀",
        bgColor = PastelRoseBg,
        borderColor = PastelRoseBorder
    )
)

@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    selectedPersona: ChatPersona,
    chatInput: String,
    isStreaming: Boolean,
    chatError: String?,
    onSelectPersona: (ChatPersona) -> Unit,
    onUpdateInput: (String) -> Unit,
    onSendMessage: () -> Unit,
    onSendQuickPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenLiveModal: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissError: () -> Unit,
    onRetryLastMessage: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val inputFocusRequester = remember { FocusRequester() }
    val isHomeShowcase = messages.size <= 1
    var reportingMessageId by rememberSaveable { mutableStateOf<String?>(null) }

    if (reportingMessageId != null) {
        ReportAiContentDialog(
            contentLabel = "AI उत्तर",
            onDismiss = { reportingMessageId = null },
            onSubmitted = {
                reportingMessageId = null
                Toast.makeText(
                    context,
                    context.getString(R.string.report_ai_submitted_toast),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.size > 1) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // When chatting actively, show sleek compact persona bar + New Chat button
        if (!isHomeShowcase) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChatPersona.entries.forEach { persona ->
                    val selected = persona == selectedPersona
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) RoyalPurple else CardWhite,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) RoyalPurple else CardBorderSoft
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectPersona(persona) }
                            .testTag("persona_chip_${persona.name.lowercase()}")
                    ) {
                        Text(
                            text = persona.titleHi,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else InkPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardSoftLavender,
                    border = BorderStroke(1.dp, CardBorderStrong),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onClearChat)
                        .testTag("new_chat_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.chat_clear),
                            tint = RoyalPurple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.chat_clear),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Main Scrollable Content (Home Showcase + Chat Thread)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isHomeShowcase) {
                item(key = "cosmic_hero_banner") {
                    CosmicRobotHeroBanner(onOpenLiveModal = onOpenLiveModal)
                }

                item(key = "glossy_persona_grid") {
                    GlossyPersonaTileGrid(
                        selectedPersona = selectedPersona,
                        onSelectPersona = onSelectPersona
                    )
                }

                item(key = "personal_super_ai_card") {
                    PersonalSuperAiSpotlightCard(
                        onStartChatClick = {
                            runCatching { inputFocusRequester.requestFocus() }
                        }
                    )
                }
            }

            items(items = messages, key = { it.id }) { message ->
                if (isHomeShowcase && message.id == "welcome-msg") {
                    WelcomeRobotAssistantCard(
                        message = message,
                        onCopy = { copyToClipboard(context, message.text) },
                        onShare = { shareText(context, message.text) }
                    )
                } else {
                    ChatMessageBubble(
                        message = message,
                        onCopy = { copyToClipboard(context, message.text) },
                        onShare = { shareText(context, message.text) },
                        onReport = if (!message.isUser && message.id != "welcome-msg") {
                            { reportingMessageId = message.id }
                        } else {
                            null
                        }
                    )
                }
            }

            if (isHomeShowcase) {
                item(key = "quick_starters_grid") {
                    QuickPromptsGridSection(onSelectPrompt = onSendQuickPrompt)
                }
            }

            item(key = "ai_disclaimer_footer") {
                AiDisclaimerFooter()
            }
        }

        // Exact Clear Hindi Error Banner + Retry + Settings shortcut
        AnimatedVisibility(visible = chatError != null) {
            if (chatError != null) {
                ErrorBannerCard(
                    message = chatError,
                    onRetry = onRetryLastMessage,
                    onOpenSettings = onOpenSettings,
                    onDismiss = onDismissError,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Floating White Pill Input Bar with Mic + Purple Send Button (matching mockup!)
        Surface(
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = CardWhite,
                border = BorderStroke(1.2.dp, CardBorderStrong),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onOpenLiveModal,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_mic_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.chat_mic_desc),
                            tint = RoyalPurple,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = onUpdateInput,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.chat_input_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSendMessage() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary,
                            cursorColor = RoyalPurple
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(inputFocusRequester)
                            .testTag("chat_input_field")
                    )

                    val sendEnabled = chatInput.isNotBlank() && !isStreaming
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (sendEnabled) {
                                    Brush.linearGradient(listOf(RoyalPurple, VividViolet))
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            RoyalPurple.copy(alpha = 0.45f),
                                            VividViolet.copy(alpha = 0.45f)
                                        )
                                    )
                                }
                            )
                            .clickable(enabled = sendEnabled, onClick = onSendMessage)
                            .testTag("chat_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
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
}

@Composable
private fun CosmicRobotHeroBanner(
    onOpenLiveModal: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = RoyalPurple.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CosmicDeep, CosmicRoyal, CosmicViolet)
                )
            )
            .border(1.dp, NeonSky.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
    ) {
        // Soft glowing nebula highlights
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NeonSky.copy(alpha = 0.25f),
                            BrandMagenta.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        radius = 520f
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1.15f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.chat_hero_headline),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 19.sp,
                        lineHeight = 25.sp
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Brush.horizontalGradient(listOf(CrownGold, Color(0xFFFDE047))))
                )

                // Interactive Gemini Live Pill inside Hero matching mockup
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenLiveModal)
                        .testTag("hero_gemini_live_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(LiveGreen)
                        )
                        Text(
                            text = "Gemini Live",
                            style = MaterialTheme.typography.labelLarge,
                            color = CosmicDeep,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Image(
                painter = painterResource(id = R.drawable.ic_lovgpt_robot_mascot),
                contentDescription = "LovGPT2 AI Robot Mascot",
                modifier = Modifier
                    .size(118.dp)
                    .padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun GlossyPersonaTileGrid(
    selectedPersona: ChatPersona,
    onSelectPersona: (ChatPersona) -> Unit
) {
    val tiles = listOf(
        Triple(ChatPersona.SUPER_AI, Icons.Filled.AutoAwesome, listOf(Color(0xFFA855F7), Color(0xFF6D28D9))),
        Triple(ChatPersona.COMEDY_SCRIPT, Icons.Filled.MovieFilter, listOf(NeonSky, RoyalBlue)),
        Triple(ChatPersona.ACTION_SCENE, Icons.Filled.LocalMovies, listOf(VividEmerald, DeepEmerald)),
        Triple(ChatPersona.CODE_PRO, Icons.Filled.Code, listOf(WarmAmber, VividOrange))
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { (persona, icon, colors) ->
                    val selected = persona == selectedPersona
                    GlossyPersonaTile(
                        title = persona.titleHi,
                        icon = icon,
                        gradientColors = colors,
                        selected = selected,
                        onClick = { onSelectPersona(persona) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("persona_chip_${persona.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun GlossyPersonaTile(
    title: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(78.dp)
            .shadow(
                elevation = if (selected) 10.dp else 5.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = gradientColors.last().copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(gradientColors))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PersonalSuperAiSpotlightCard(
    onStartChatClick: () -> Unit
) {
    GlassPanel(borderColor = CardBorderStrong) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Crowned Purple Pill Header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RoyalPurple,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Personal Super AI",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(CosmicRoyal, BrightCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AI",
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 24.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "चैट, कॉमेडी/एक्शन स्क्रिप्ट, कोडिंग और क्रिएटिव सहायता — तुरंत स्ट्रीमिंग के साथ।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(RoyalPurple, BrandMagenta)))
                            .clickable(onClick = onStartChatClick)
                            .testTag("spotlight_start_chat_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "चैट करें",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeRobotAssistantCard(
    message: ChatMessage,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    GlassPanel(borderColor = CardBorderSoft) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(54.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_lovgpt_robot_mascot),
                        contentDescription = "LovGPT2 Avatar",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(CardSoftLavender)
                            .border(1.5.dp, CardBorderStrong, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(LiveGreen)
                            .border(2.dp, CardWhite, CircleShape)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.chat_welcome_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardSoftLavender,
                    border = BorderStroke(1.dp, CardBorderStrong),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onCopy)
                        .testTag("copy_msg_${message.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.chat_copy),
                            tint = RoyalPurple,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.chat_copy),
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("share_msg_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.chat_share),
                        tint = RoyalPurple,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPromptsGridSection(
    onSelectPrompt: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.RocketLaunch,
                contentDescription = null,
                tint = RoyalPurple,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "त्वरित आइडिया (Quick Prompts)",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        quickChatStarters.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEachIndexed { colIdx, item ->
                    val globalIdx = rowIdx * 2 + colIdx
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = item.bgColor,
                        border = BorderStroke(1.dp, item.borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectPrompt(item.prompt) }
                            .testTag("quick_prompt_$globalIdx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = item.emoji, fontSize = 20.sp)
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onReport: (() -> Unit)? = null
) {
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val infiniteTransition = rememberInfiniteTransition(label = "stream_cursor")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        if (message.isUser) {
            Box(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp))
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = 20.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(Brush.linearGradient(listOf(RoyalPurple, VividViolet)))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            Surface(
                modifier = Modifier
                    .widthIn(max = 350.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = 6.dp,
                    bottomEnd = 20.dp
                ),
                color = CardWhite,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (message.isStreaming) RoyalPurple else CardBorderSoft
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (message.isStreaming && message.text.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = RoyalPurple,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = stringResource(R.string.chat_thinking),
                                style = MaterialTheme.typography.bodyMedium,
                                color = RoyalPurple,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        val displayText = if (message.isStreaming) "${message.text} ▍" else message.text
                        Text(
                            text = displayText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkPrimary.copy(alpha = if (message.isStreaming) 0.85f + 0.15f * cursorAlpha else 1f)
                        )
                    }

                    if (!message.isStreaming && message.text.isNotBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardSoftLavender,
                                border = BorderStroke(1.dp, CardBorderStrong),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onCopy)
                                    .testTag("copy_msg_${message.id}")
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
                                onClick = onShare,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("share_msg_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.chat_share),
                                    tint = InkSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            if (onReport != null) {
                                IconButton(
                                    onClick = onReport,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("report_msg_${message.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Flag,
                                        contentDescription = stringResource(R.string.report_ai_action),
                                        tint = InkSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("LovGPT2", text))
    Toast.makeText(context, context.getString(R.string.chat_copied_toast), Toast.LENGTH_SHORT).show()
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "LovGPT2 उत्तर शेयर करें"))
}

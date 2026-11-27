package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChatSession
import com.example.ui.theme.CardBorderSoft
import com.example.ui.theme.CardBorderStrong
import com.example.ui.theme.CardSoftLavender
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicRoyal
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.ErrorBgLight
import com.example.ui.theme.ErrorBorderLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderBgTop
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnDarkMuted
import com.example.ui.theme.VividEmerald

@Composable
fun LovGptDrawerSheet(
    chatHistory: List<ChatSession>,
    activeSessionId: String,
    hasCustomApiKey: Boolean,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = LavenderBgTop,
        drawerContentColor = InkPrimary,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight()
            .testTag("lovgpt_drawer_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding()
        ) {
            // Cosmic Purple Drawer Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CosmicDeep, CosmicRoyal, RoyalPurple)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lovgpt_robot_mascot),
                            contentDescription = "LovGPT2",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                        )
                        Column {
                            Text(
                                text = "मेनू और इतिहास",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextOnDark,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "LovGPT2 Super AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextOnDarkMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onCloseDrawer,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("drawer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "बंद करें",
                            tint = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Active AI Engine & API Key Status Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (hasCustomApiKey) SuccessGreenBg else CardWhite,
                    border = BorderStroke(
                        1.dp,
                        if (hasCustomApiKey) SuccessGreenBorder else CardBorderSoft
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenSettings)
                        .testTag("drawer_settings_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasCustomApiKey) LiveGreen.copy(alpha = 0.16f)
                                    else CardSoftLavender
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (hasCustomApiKey) Icons.Filled.CheckCircle else Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = if (hasCustomApiKey) LiveGreen else RoyalPurple,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasCustomApiKey) "कस्टम API Key सक्रिय" else "Firebase AI सक्रिय",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (hasCustomApiKey) SuccessGreenText else InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "API Key और सेटिंग्स खोलें →",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalPurple
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // + New Chat CTA Button
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(VividEmerald, DeepEmerald)))
                        .clickable(onClick = onNewChat)
                        .testTag("drawer_new_chat_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "नई चैट शुरू करें",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text(
                    text = "पुरानी चैट (इतिहास) • ${chatHistory.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    fontWeight = FontWeight.Bold
                )

                // Saved Chat History List
                if (chatHistory.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, CardBorderSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "अभी कोई पुरानी चैट सेव नहीं है। जब आप AI से बात करेंगे, तो आपकी चैट अपने-आप यहाँ सेव हो जाएगी।",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = chatHistory, key = { it.id }) { session ->
                            val isActive = session.id == activeSessionId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isActive) CardSoftLavender else CardWhite,
                                border = BorderStroke(
                                    1.dp,
                                    if (isActive) RoyalPurple else CardBorderSoft
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectSession(session.id) }
                                    .testTag("drawer_history_item_${session.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = if (isActive) RoyalPurple else InkSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = session.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = InkPrimary,
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${session.persona.titleHi} • ${session.messages.count { it.isUser }} सवाल",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteSession(session.id) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("drawer_delete_session_${session.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "चैट हटाएं",
                                            tint = ErrorRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Clear History Button
            if (chatHistory.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorBgLight,
                    border = BorderStroke(1.dp, ErrorBorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onClearHistory)
                        .testTag("drawer_clear_history_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "इतिहास साफ़ करें (Clear History)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ErrorRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

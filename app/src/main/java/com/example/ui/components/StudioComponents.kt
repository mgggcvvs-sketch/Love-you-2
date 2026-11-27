package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ChatSession
import com.example.model.StudioTab
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorderSoft
import com.example.ui.theme.CardBorderStrong
import com.example.ui.theme.CardSoftLavender
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CosmicBottomBar
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicRoyal
import com.example.ui.theme.CrownGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.ErrorBgLight
import com.example.ui.theme.ErrorBorderLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderBgBottom
import com.example.ui.theme.LavenderBgMid
import com.example.ui.theme.LavenderBgTop
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.LivePillBg
import com.example.ui.theme.LivePillBorder
import com.example.ui.theme.NeonSky
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnDarkMuted
import com.example.ui.theme.VividEmerald
import com.example.ui.theme.VividViolet

@Composable
fun CyberSpaceBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LavenderBgTop,
                        LavenderBgMid,
                        LavenderBgBottom
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            RoyalPurple.copy(alpha = 0.08f),
                            NeonSky.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(780f, 160f),
                        radius = 900f
                    )
                )
        )
        content()
    }
}

@Composable
fun LovGptTopHeader(
    selectedTab: StudioTab,
    isOnline: Boolean = true,
    onOpenDrawer: () -> Unit = {},
    onOpenLiveModal: () -> Unit = {},
    onOpenPrivacyInfo: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(CosmicDeep, CosmicRoyal, Color(0xFF3B1996))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Hamburger Menu (☰) + LovGPT2 + Compact SUPER AI Badge on ONE crisp line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("drawer_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = stringResource(R.string.drawer_menu_desc),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.titleLarge.merge(
                            TextStyle(
                                fontSize = 19.sp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(NeonSky, Color(0xFFE879F9))
                                )
                            )
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CrownGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, CrownGold.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "SUPER AI",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }

                // Right: Info (i) + Single-line Gemini Live Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenPrivacyInfo)
                            .testTag("privacy_info_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = stringResource(R.string.privacy_info_button_desc),
                                    tint = TextOnDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    val pillBg = if (isOnline) LivePillBg else Color(0xFFFEE2E2)
                    val pillBorder = if (isOnline) LivePillBorder else ErrorBorderLight
                    val dotColor = if (isOnline) LiveGreen else ErrorRed
                    val textColor = if (isOnline) Color(0xFF065F46) else ErrorRed

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = pillBg,
                        border = BorderStroke(1.dp, pillBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenLiveModal)
                            .testTag("gemini_live_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) dotColor.copy(alpha = dotAlpha) else dotColor)
                            )
                            Text(
                                text = if (isOnline) {
                                    stringResource(R.string.status_live)
                                } else {
                                    stringResource(R.string.status_offline)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        if (!isOnline) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ErrorBgLight)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("offline_strip_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "इंटरनेट ऑफ़लाइन है — Wi-Fi या मोबाइल डेटा चालू करें।",
                    style = MaterialTheme.typography.labelMedium,
                    color = ErrorRed,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = CardBorderSoft,
    containerColor: Color = CardWhite,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 6.dp,
            shape = RoundedCornerShape(22.dp),
            ambientColor = RoyalPurple.copy(alpha = 0.14f),
            spotColor = RoyalPurple.copy(alpha = 0.12f)
        ),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(content = content)
    }
}

@Composable
fun NeonGradientButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = listOf(RoyalPurple, VividViolet, BrightCyan),
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(gradientColors)
    } else {
        Brush.horizontalGradient(gradientColors.map { it.copy(alpha = 0.4f) })
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(brush)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun NeonShimmerCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "neon_shimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFEDE9FE),
            RoyalPurple.copy(alpha = 0.22f),
            NeonSky.copy(alpha = 0.24f),
            Color(0xFFEDE9FE)
        ),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 420f, 360f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(shimmerBrush)
            .border(1.2.dp, RoyalPurple.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(RoyalPurple, BrightCyan))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
    }
}

@Composable
fun ErrorBannerCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ErrorBgLight,
        border = BorderStroke(1.dp, ErrorBorderLight)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = "Error",
                    tint = ErrorRed,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF7F1D1D),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenSettings != null) {
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("error_open_settings_button")
                    ) {
                        Text(
                            text = "API Key सेटअप",
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (onRetry != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RoyalPurple,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onRetry)
                            .testTag("error_retry_button")
                    ) {
                        Text(
                            text = stringResource(R.string.retry),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                if (onDismiss != null) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("error_dismiss_button")
                    ) {
                        Text(
                            text = stringResource(R.string.close),
                            color = ErrorRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudioBottomBar(
    selectedTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = CosmicBottomBar,
        border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.45f)),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val labelColor by animateColorAsState(
                    targetValue = if (selected) Color.White else TextOnDarkMuted,
                    label = "tab_label_color"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 42.dp else 34.dp)
                            .clip(CircleShape)
                            .then(
                                if (selected) {
                                    Modifier
                                        .background(
                                            Brush.linearGradient(
                                                listOf(RoyalPurple, BrandMagenta)
                                            )
                                        )
                                        .border(1.5.dp, NeonSky.copy(alpha = 0.85f), CircleShape)
                                } else {
                                    Modifier.background(Color.Transparent)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = tabLabel(tab),
                            tint = if (selected) Color.White else TextOnDarkMuted,
                            modifier = Modifier.size(if (selected) 22.dp else 20.dp)
                        )
                    }
                    Text(
                        text = tabLabel(tab),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = labelColor,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun StudioNavigationRail(
    selectedTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = CosmicBottomBar,
        contentColor = TextOnDark
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        StudioTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .testTag("rail_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tabLabel(tab)
                    )
                },
                label = {
                    Text(
                        text = tabLabel(tab),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = NeonSky,
                    unselectedIconColor = TextOnDarkMuted,
                    unselectedTextColor = TextOnDarkMuted,
                    indicatorColor = RoyalPurple
                )
            )
        }
    }
}

@Composable
fun PrivacyInfoDialog(
    onDismiss: () -> Unit,
    onClearAllData: () -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("privacy_dialog"),
        containerColor = CardWhite,
        titleContentColor = InkPrimary,
        textContentColor = InkSecondary,
        icon = {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = RoyalPurple,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.privacy_dialog_title),
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.privacy_dialog_permissions_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.privacy_dialog_permissions_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
                Text(
                    text = stringResource(R.string.privacy_dialog_data_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = BrightCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.privacy_dialog_data_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onClearAllData,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("clear_all_data_button")
            ) {
                Text(
                    text = stringResource(R.string.privacy_clear_data),
                    color = ErrorRed,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("privacy_dialog_close")
            ) {
                Text(
                    text = stringResource(R.string.close),
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

private fun tabIcon(tab: StudioTab, selected: Boolean) = when (tab) {
    StudioTab.CHAT -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    StudioTab.IMAGE -> if (selected) Icons.Filled.Image else Icons.Outlined.Image
    StudioTab.VIDEO -> if (selected) Icons.Filled.Movie else Icons.Outlined.Movie
    StudioTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}

@Composable
private fun tabLabel(tab: StudioTab): String = when (tab) {
    StudioTab.CHAT -> stringResource(R.string.tab_chat)
    StudioTab.IMAGE -> stringResource(R.string.tab_image)
    StudioTab.VIDEO -> stringResource(R.string.tab_video)
    StudioTab.SETTINGS -> stringResource(R.string.tab_settings)
}

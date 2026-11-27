package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassPanel
import com.example.ui.components.NeonGradientButton
import com.example.ui.theme.BrightCyan
import com.example.ui.theme.CardBorderSoft
import com.example.ui.theme.CardSoftLavender
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicRoyal
import com.example.ui.theme.ErrorBgLight
import com.example.ui.theme.ErrorBorderLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LiveGreen
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.SuccessGreenText
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.TextOnDarkMuted
import com.example.ui.theme.VividViolet

@Composable
fun SettingsScreen(
    savedApiKey: String,
    apiKeyInput: String,
    apiKeyStatusMessage: String?,
    isApiKeyStatusError: Boolean,
    isTestingApiKey: Boolean,
    isVoiceEnabled: Boolean,
    onUpdateApiKeyInput: (String) -> Unit,
    onSaveApiKey: () -> Unit,
    onTestApiKey: () -> Unit,
    onClearApiKey: () -> Unit,
    onToggleVoice: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showKeyPlainText by rememberSaveable { mutableStateOf(false) }
    val hasSavedKey = savedApiKey.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.horizontalGradient(listOf(CosmicDeep, CosmicRoyal, RoyalPurple)))
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextOnDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "APK में बिना रुकावट AI चलाने के लिए अपनी Gemini API Key सेव करें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextOnDarkMuted
                    )
                }
            }
        }

        // Gemini API Key Card
        GlassPanel(borderColor = RoyalPurple.copy(alpha = 0.35f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_api_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Active AI Engine Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasSavedKey) SuccessGreenBg else Color(0xFFEDE9FE),
                    border = BorderStroke(
                        1.dp,
                        if (hasSavedKey) SuccessGreenBorder else RoyalPurple.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("api_key_active_status")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (hasSavedKey) Icons.Filled.CheckCircle else Icons.Filled.CloudDone,
                            contentDescription = null,
                            tint = if (hasSavedKey) LiveGreen else RoyalPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasSavedKey) {
                                stringResource(R.string.settings_api_active_custom)
                            } else {
                                stringResource(R.string.settings_api_active_firebase)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hasSavedKey) SuccessGreenText else RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.settings_api_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = onUpdateApiKeyInput,
                    label = { Text("Gemini API Key", color = RoyalPurple) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.settings_api_hint),
                            color = InkSecondary
                        )
                    },
                    singleLine = true,
                    visualTransformation = if (showKeyPlainText) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { showKeyPlainText = !showKeyPlainText },
                            modifier = Modifier.testTag("api_key_visibility_toggle")
                        ) {
                            Icon(
                                imageVector = if (showKeyPlainText) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = "Toggle API key visibility",
                                tint = RoyalPurple
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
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
                        .testTag("api_key_input")
                )

                if (apiKeyStatusMessage != null) {
                    val isWarning = isApiKeyStatusError
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isWarning) ErrorBgLight else SuccessGreenBg,
                        border = BorderStroke(
                            1.dp,
                            if (isWarning) ErrorBorderLight else SuccessGreenBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("api_key_feedback_banner")
                    ) {
                        Text(
                            text = apiKeyStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isWarning) ErrorRed else SuccessGreenText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonGradientButton(
                        text = stringResource(R.string.settings_api_save),
                        onClick = {
                            onSaveApiKey()
                            if (apiKeyInput.trim().isNotEmpty()) {
                                Toast.makeText(
                                    context,
                                    "Gemini API Key सेव हो गई!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_api_key_button"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    if (hasSavedKey) {
                        OutlinedButton(
                            onClick = onClearApiKey,
                            border = BorderStroke(1.dp, ErrorBorderLight),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("clear_api_key_button")
                        ) {
                            Text(
                                text = stringResource(R.string.settings_api_clear),
                                color = ErrorRed,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onTestApiKey,
                    enabled = !isTestingApiKey,
                    border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_api_key_button")
                ) {
                    if (isTestingApiKey) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = RoyalPurple
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_api_testing),
                            color = RoyalPurple,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.WifiTethering,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_api_test),
                            color = RoyalPurple,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSoftLavender,
                    border = BorderStroke(1.dp, CardBorderSoft)
                ) {
                    Text(
                        text = stringResource(R.string.settings_api_guide),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Studio Preferences Card
        GlassPanel {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEDE9FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "वीडियो स्टूडियो वॉइस नरेशन (Hindi TTS)",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary
                        )
                        Text(
                            text = "स्टोरीबोर्ड चलते समय स्क्रिप्ट बोलकर सुनाएं",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                Switch(
                    checked = isVoiceEnabled,
                    onCheckedChange = { onToggleVoice() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = RoyalPurple
                    ),
                    modifier = Modifier.testTag("settings_voice_switch")
                )
            }
        }

        // About & Privacy Policy Card
        GlassPanel {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = BrightCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.privacy_dialog_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                }

                Text(
                    text = stringResource(R.string.privacy_dialog_permissions_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Text(
                    text = stringResource(R.string.privacy_dialog_data_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorBgLight,
                    border = BorderStroke(1.dp, ErrorBorderLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onClearAllData()
                            Toast.makeText(
                                context,
                                context.getString(R.string.privacy_data_cleared_toast),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .testTag("settings_clear_all_data_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.privacy_clear_data),
                            style = MaterialTheme.typography.labelLarge,
                            color = ErrorRed
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

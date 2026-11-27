package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.model.StudioTab
import com.example.ui.components.CyberSpaceBackdrop
import com.example.ui.components.GeminiLiveModal
import com.example.ui.components.LovGptDrawerSheet
import com.example.ui.components.LovGptTopHeader
import com.example.ui.components.PrivacyInfoDialog
import com.example.ui.components.StudioBottomBar
import com.example.ui.components.StudioNavigationRail
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoStudioScreen
import com.example.ui.theme.LovGpt2Theme
import com.example.viewmodel.LovGptViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            LovGpt2Theme {
                LovGpt2StudioRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
fun LovGpt2StudioRoot(
    viewModel: LovGptViewModel = viewModel(
        factory = LovGptViewModel.provideFactory(context = LocalContext.current)
    )
) {
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    val savedApiKey by viewModel.savedGeminiApiKey.collectAsStateWithLifecycle()
    val apiKeyInput by viewModel.apiKeyInput.collectAsStateWithLifecycle()
    val apiKeyStatusMessage by viewModel.apiKeyStatusMessage.collectAsStateWithLifecycle()
    val isApiKeyStatusError by viewModel.isApiKeyStatusError.collectAsStateWithLifecycle()
    val isTestingApiKey by viewModel.isTestingApiKey.collectAsStateWithLifecycle()

    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val selectedPersona by viewModel.selectedPersona.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatInput.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val canRetryChat by viewModel.canRetryChat.collectAsStateWithLifecycle()

    val imagePrompt by viewModel.imagePrompt.collectAsStateWithLifecycle()
    val selectedAspect by viewModel.selectedAspect.collectAsStateWithLifecycle()
    val selectedQuality by viewModel.selectedQuality.collectAsStateWithLifecycle()
    val selectedStyle by viewModel.selectedStyle.collectAsStateWithLifecycle()
    val imageUiState by viewModel.imageUiState.collectAsStateWithLifecycle()
    val gallery by viewModel.generatedGallery.collectAsStateWithLifecycle()
    val previewImage by viewModel.previewImage.collectAsStateWithLifecycle()

    val videoPrompt by viewModel.videoPrompt.collectAsStateWithLifecycle()
    val videoUiState by viewModel.videoUiState.collectAsStateWithLifecycle()
    val isVideoPlaying by viewModel.isVideoPlaying.collectAsStateWithLifecycle()
    val activeSceneIndex by viewModel.activeSceneIndex.collectAsStateWithLifecycle()
    val isVoiceEnabled by viewModel.isVoiceEnabled.collectAsStateWithLifecycle()

    val isLiveModalOpen by viewModel.isLiveModalOpen.collectAsStateWithLifecycle()
    val liveMessages by viewModel.liveMessages.collectAsStateWithLifecycle()
    val liveInput by viewModel.liveInput.collectAsStateWithLifecycle()
    val isLiveStreaming by viewModel.isLiveStreaming.collectAsStateWithLifecycle()
    val liveError by viewModel.liveError.collectAsStateWithLifecycle()
    val isLiveVoiceOutputEnabled by viewModel.isLiveVoiceOutputEnabled.collectAsStateWithLifecycle()

    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if (showPrivacyDialog) {
        PrivacyInfoDialog(
            onDismiss = { showPrivacyDialog = false },
            onClearAllData = {
                viewModel.clearAllAppData()
                showPrivacyDialog = false
                Toast.makeText(
                    context,
                    context.getString(R.string.privacy_data_cleared_toast),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    if (isLiveModalOpen) {
        GeminiLiveModal(
            messages = liveMessages,
            input = liveInput,
            isStreaming = isLiveStreaming,
            error = liveError,
            isVoiceOutputEnabled = isLiveVoiceOutputEnabled,
            onUpdateInput = viewModel::updateLiveInput,
            onSendPrompt = viewModel::sendLivePrompt,
            onRetry = viewModel::retryLastLivePrompt,
            onDismissError = viewModel::dismissLiveError,
            onToggleVoiceOutput = viewModel::toggleLiveVoiceOutput,
            onClearSession = viewModel::clearLiveSession,
            onOpenSettings = { viewModel.selectTab(StudioTab.SETTINGS) },
            onClose = viewModel::closeLiveModal
        )
    }

    // Close drawer first on system Back, otherwise return to Chat tab
    BackHandler(enabled = drawerState.isOpen || selectedTab != StudioTab.CHAT) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.selectTab(StudioTab.CHAT)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            LovGptDrawerSheet(
                chatHistory = chatHistory,
                activeSessionId = activeSessionId,
                hasCustomApiKey = savedApiKey.isNotBlank(),
                onNewChat = {
                    viewModel.startNewChat()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { sessionId ->
                    viewModel.selectHistorySession(sessionId)
                    scope.launch { drawerState.close() }
                },
                onDeleteSession = { sessionId ->
                    viewModel.deleteHistorySession(sessionId)
                },
                onClearHistory = {
                    viewModel.clearChatHistory()
                    Toast.makeText(
                        context,
                        context.getString(R.string.drawer_history_cleared_toast),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onOpenSettings = {
                    viewModel.selectTab(StudioTab.SETTINGS)
                    scope.launch { drawerState.close() }
                },
                onCloseDrawer = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        CyberSpaceBackdrop(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                if (useRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        StudioNavigationRail(
                            selectedTab = selectedTab,
                            onSelectTab = viewModel::selectTab
                        )
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            LovGptTopHeader(
                                selectedTab = selectedTab,
                                isOnline = isOnline,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenLiveModal = viewModel::openLiveModal,
                                onOpenPrivacyInfo = { showPrivacyDialog = true }
                            )
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                StudioTabContent(
                                    selectedTab = selectedTab,
                                    viewModel = viewModel,
                                    savedApiKey = savedApiKey,
                                    apiKeyInput = apiKeyInput,
                                    apiKeyStatusMessage = apiKeyStatusMessage,
                                    isApiKeyStatusError = isApiKeyStatusError,
                                    isTestingApiKey = isTestingApiKey,
                                    messages = messages,
                                    selectedPersona = selectedPersona,
                                    chatInput = chatInput,
                                    isChatStreaming = isChatStreaming,
                                    chatError = chatError,
                                    canRetryChat = canRetryChat,
                                    imagePrompt = imagePrompt,
                                    selectedAspect = selectedAspect,
                                    selectedQuality = selectedQuality,
                                    selectedStyle = selectedStyle,
                                    imageUiState = imageUiState,
                                    gallery = gallery,
                                    previewImage = previewImage,
                                    videoPrompt = videoPrompt,
                                    videoUiState = videoUiState,
                                    isVideoPlaying = isVideoPlaying,
                                    activeSceneIndex = activeSceneIndex,
                                    isVoiceEnabled = isVoiceEnabled,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .widthIn(max = 840.dp)
                                        .fillMaxWidth()
                                )
                            }
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            LovGptTopHeader(
                                selectedTab = selectedTab,
                                isOnline = isOnline,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenLiveModal = viewModel::openLiveModal,
                                onOpenPrivacyInfo = { showPrivacyDialog = true }
                            )
                        },
                        bottomBar = {
                            StudioBottomBar(
                                selectedTab = selectedTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    ) { innerPadding ->
                        StudioTabContent(
                            selectedTab = selectedTab,
                            viewModel = viewModel,
                            savedApiKey = savedApiKey,
                            apiKeyInput = apiKeyInput,
                            apiKeyStatusMessage = apiKeyStatusMessage,
                            isApiKeyStatusError = isApiKeyStatusError,
                            isTestingApiKey = isTestingApiKey,
                            messages = messages,
                            selectedPersona = selectedPersona,
                            chatInput = chatInput,
                            isChatStreaming = isChatStreaming,
                            chatError = chatError,
                            canRetryChat = canRetryChat,
                            imagePrompt = imagePrompt,
                            selectedAspect = selectedAspect,
                            selectedQuality = selectedQuality,
                            selectedStyle = selectedStyle,
                            imageUiState = imageUiState,
                            gallery = gallery,
                            previewImage = previewImage,
                            videoPrompt = videoPrompt,
                            videoUiState = videoUiState,
                            isVideoPlaying = isVideoPlaying,
                            activeSceneIndex = activeSceneIndex,
                            isVoiceEnabled = isVoiceEnabled,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTabContent(
    selectedTab: StudioTab,
    viewModel: LovGptViewModel,
    savedApiKey: String,
    apiKeyInput: String,
    apiKeyStatusMessage: String?,
    isApiKeyStatusError: Boolean,
    isTestingApiKey: Boolean,
    messages: List<com.example.model.ChatMessage>,
    selectedPersona: com.example.model.ChatPersona,
    chatInput: String,
    isChatStreaming: Boolean,
    chatError: String?,
    canRetryChat: Boolean,
    imagePrompt: String,
    selectedAspect: com.example.model.ImageAspectOption,
    selectedQuality: com.example.model.ImageQualityOption,
    selectedStyle: com.example.model.ImageStylePreset,
    imageUiState: com.example.model.ImageGenUiState,
    gallery: List<com.example.model.GeneratedImageItem>,
    previewImage: com.example.model.GeneratedImageItem?,
    videoPrompt: String,
    videoUiState: com.example.model.VideoStudioUiState,
    isVideoPlaying: Boolean,
    activeSceneIndex: Int,
    isVoiceEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val openSettingsTab = { viewModel.selectTab(StudioTab.SETTINGS) }

    Crossfade(
        targetState = selectedTab,
        modifier = modifier,
        label = "studio_tab_crossfade"
    ) { tab ->
        when (tab) {
            StudioTab.CHAT -> ChatScreen(
                messages = messages,
                selectedPersona = selectedPersona,
                chatInput = chatInput,
                isStreaming = isChatStreaming,
                chatError = chatError,
                onSelectPersona = viewModel::selectPersona,
                onUpdateInput = viewModel::updateChatInput,
                onSendMessage = viewModel::sendChatMessage,
                onSendQuickPrompt = viewModel::sendQuickPrompt,
                onClearChat = viewModel::startNewChat,
                onOpenLiveModal = viewModel::openLiveModal,
                onOpenSettings = openSettingsTab,
                onDismissError = viewModel::dismissChatError,
                onRetryLastMessage = if (canRetryChat) viewModel::retryLastChatMessage else null
            )

            StudioTab.IMAGE -> ImageStudioScreen(
                prompt = imagePrompt,
                selectedAspect = selectedAspect,
                selectedQuality = selectedQuality,
                selectedStyle = selectedStyle,
                uiState = imageUiState,
                gallery = gallery,
                previewItem = previewImage,
                onUpdatePrompt = viewModel::updateImagePrompt,
                onSelectAspect = viewModel::selectAspect,
                onSelectQuality = viewModel::selectQuality,
                onSelectStyle = viewModel::selectStyle,
                onApplySample = viewModel::applySampleShowcase,
                onGenerateImage = viewModel::generateImage,
                onSelectGalleryItem = viewModel::selectGalleryImage,
                onOpenPreview = viewModel::openImagePreview,
                onOpenSettings = openSettingsTab
            )

            StudioTab.VIDEO -> VideoStudioScreen(
                videoPrompt = videoPrompt,
                uiState = videoUiState,
                isPlaying = isVideoPlaying,
                activeSceneIndex = activeSceneIndex,
                isVoiceEnabled = isVoiceEnabled,
                onUpdatePrompt = viewModel::updateVideoPrompt,
                onGenerateVideo = viewModel::generateVideoScene,
                onTogglePlay = viewModel::toggleVideoPlayback,
                onSelectScene = viewModel::selectVideoScene,
                onToggleVoice = viewModel::toggleVoiceNarration,
                onRetrySceneFrame = viewModel::retryVideoSceneFrame,
                onOpenSettings = openSettingsTab
            )

            StudioTab.SETTINGS -> SettingsScreen(
                savedApiKey = savedApiKey,
                apiKeyInput = apiKeyInput,
                apiKeyStatusMessage = apiKeyStatusMessage,
                isApiKeyStatusError = isApiKeyStatusError,
                isTestingApiKey = isTestingApiKey,
                isVoiceEnabled = isVoiceEnabled,
                onUpdateApiKeyInput = viewModel::updateApiKeyInput,
                onSaveApiKey = viewModel::saveGeminiApiKey,
                onTestApiKey = viewModel::testGeminiApiKey,
                onClearApiKey = viewModel::clearGeminiApiKey,
                onToggleVoice = viewModel::toggleVoiceNarration,
                onClearAllData = viewModel::clearAllAppData
            )
        }
    }
}

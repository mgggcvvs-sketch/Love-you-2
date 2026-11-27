package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.FirebaseLovGptAiRepository
import com.example.ai.LovGptAiRepository
import com.example.data.ChatPersistence
import com.example.data.DataStoreChatPersistence
import com.example.data.InMemoryChatPersistence
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ChatSession
import com.example.model.GeneratedImageItem
import com.example.model.GeneratedVideoProject
import com.example.model.ImageAspectOption
import com.example.model.ImageGenUiState
import com.example.model.ImageQualityOption
import com.example.model.ImageStylePreset
import com.example.model.SampleShowcaseItem
import com.example.model.StudioTab
import com.example.model.VideoSceneFrame
import com.example.model.VideoStudioUiState
import com.example.util.AlwaysOnlineNetworkStatusProvider
import com.example.util.AndroidNetworkMonitor
import com.example.util.NetworkStatusProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "LovGptViewModel"
private const val OFFLINE_ERROR_MESSAGE =
    "इंटरनेट कनेक्शन बंद है! कृपया Wi-Fi या मोबाइल डेटा चालू करके पुनः प्रयास करें।"

class LovGptViewModel(
    private val repository: LovGptAiRepository = FirebaseLovGptAiRepository(),
    private val chatPersistence: ChatPersistence = InMemoryChatPersistence(),
    private val networkMonitor: NetworkStatusProvider = AlwaysOnlineNetworkStatusProvider()
) : ViewModel() {

    private val welcomeMessage = ChatMessage(
        id = "welcome-msg",
        isUser = false,
        text = "नमस्ते! मैं LovGPT2 हूँ। मुझसे दुनिया का कोई भी सवाल पूछें, किसी भी तरह की कॉमेडी या एक्शन स्क्रिप्ट लिखवाएं, या कोई भी काम करवाएं।"
    )

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val _selectedTab = MutableStateFlow(StudioTab.CHAT)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    // --- Settings / Custom Gemini API Key State (persisted locally in DataStore) ---
    private val _savedGeminiApiKey = MutableStateFlow("")
    val savedGeminiApiKey: StateFlow<String> = _savedGeminiApiKey.asStateFlow()

    private val _apiKeyInput = MutableStateFlow("")
    val apiKeyInput: StateFlow<String> = _apiKeyInput.asStateFlow()

    private val _apiKeyStatusMessage = MutableStateFlow<String?>(null)
    val apiKeyStatusMessage: StateFlow<String?> = _apiKeyStatusMessage.asStateFlow()

    private val _isApiKeyStatusError = MutableStateFlow(false)
    val isApiKeyStatusError: StateFlow<Boolean> = _isApiKeyStatusError.asStateFlow()

    private val _isTestingApiKey = MutableStateFlow(false)
    val isTestingApiKey: StateFlow<Boolean> = _isTestingApiKey.asStateFlow()

    private var apiKeyTestJob: Job? = null

    // --- Chat & Multi-Session History State ---
    private val _selectedPersona = MutableStateFlow(ChatPersona.SUPER_AI)
    val selectedPersona: StateFlow<ChatPersona> = _selectedPersona.asStateFlow()

    private val _activeSessionId = MutableStateFlow(UUID.randomUUID().toString())
    val activeSessionId: StateFlow<String> = _activeSessionId.asStateFlow()

    private val _chatHistory = MutableStateFlow<List<ChatSession>>(emptyList())
    val chatHistory: StateFlow<List<ChatSession>> = _chatHistory.asStateFlow()

    private val _messages = MutableStateFlow(listOf(welcomeMessage))
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _canRetryChat = MutableStateFlow(false)
    val canRetryChat: StateFlow<Boolean> = _canRetryChat.asStateFlow()

    private var lastFailedChatPrompt: String? = null
    private var chatJob: Job? = null

    // --- 4K Image Studio State ---
    private val _imagePrompt = MutableStateFlow("")
    val imagePrompt: StateFlow<String> = _imagePrompt.asStateFlow()

    private val _selectedAspect = MutableStateFlow(ImageAspectOption.SQUARE)
    val selectedAspect: StateFlow<ImageAspectOption> = _selectedAspect.asStateFlow()

    private val _selectedQuality = MutableStateFlow(ImageQualityOption.RES_4K)
    val selectedQuality: StateFlow<ImageQualityOption> = _selectedQuality.asStateFlow()

    private val _selectedStyle = MutableStateFlow(ImageStylePreset.AUTO)
    val selectedStyle: StateFlow<ImageStylePreset> = _selectedStyle.asStateFlow()

    private val _imageUiState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val imageUiState: StateFlow<ImageGenUiState> = _imageUiState.asStateFlow()

    private val _generatedGallery = MutableStateFlow<List<GeneratedImageItem>>(emptyList())
    val generatedGallery: StateFlow<List<GeneratedImageItem>> = _generatedGallery.asStateFlow()

    private val _previewImage = MutableStateFlow<GeneratedImageItem?>(null)
    val previewImage: StateFlow<GeneratedImageItem?> = _previewImage.asStateFlow()

    private var imageJob: Job? = null

    // --- Video Studio State ---
    private val _videoPrompt = MutableStateFlow("")
    val videoPrompt: StateFlow<String> = _videoPrompt.asStateFlow()

    private val _videoUiState = MutableStateFlow<VideoStudioUiState>(VideoStudioUiState.Idle)
    val videoUiState: StateFlow<VideoStudioUiState> = _videoUiState.asStateFlow()

    private val _isVideoPlaying = MutableStateFlow(true)
    val isVideoPlaying: StateFlow<Boolean> = _isVideoPlaying.asStateFlow()

    private val _activeSceneIndex = MutableStateFlow(0)
    val activeSceneIndex: StateFlow<Int> = _activeSceneIndex.asStateFlow()

    private val _isVoiceEnabled = MutableStateFlow(false)
    val isVoiceEnabled: StateFlow<Boolean> = _isVoiceEnabled.asStateFlow()

    private var videoJob: Job? = null
    private val sceneRetryJobs = mutableMapOf<Int, Job>()

    // --- Gemini Live Modal State ---
    private val _isLiveModalOpen = MutableStateFlow(false)
    val isLiveModalOpen: StateFlow<Boolean> = _isLiveModalOpen.asStateFlow()

    private val _liveMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val liveMessages: StateFlow<List<ChatMessage>> = _liveMessages.asStateFlow()

    private val _liveInput = MutableStateFlow("")
    val liveInput: StateFlow<String> = _liveInput.asStateFlow()

    private val _isLiveStreaming = MutableStateFlow(false)
    val isLiveStreaming: StateFlow<Boolean> = _isLiveStreaming.asStateFlow()

    private val _liveError = MutableStateFlow<String?>(null)
    val liveError: StateFlow<String?> = _liveError.asStateFlow()

    private val _isLiveVoiceOutputEnabled = MutableStateFlow(true)
    val isLiveVoiceOutputEnabled: StateFlow<Boolean> = _isLiveVoiceOutputEnabled.asStateFlow()

    private var lastFailedLivePrompt: String? = null
    private var liveJob: Job? = null

    private val restoreJob: Job = viewModelScope.launch {
            val restored = chatPersistence.loadState() ?: return@launch
            _selectedPersona.value = restored.persona
            _isVoiceEnabled.value = restored.isVoiceEnabled
            if (restored.geminiApiKey.isNotBlank()) {
                _savedGeminiApiKey.value = restored.geminiApiKey
                _apiKeyInput.value = restored.geminiApiKey
                repository.setCustomApiKey(restored.geminiApiKey)
            }
            if (restored.chatHistory.isNotEmpty()) {
                _chatHistory.value = restored.chatHistory
            }
            if (_messages.value.size <= 1 && restored.messages.isNotEmpty()) {
                val hasWelcome = restored.messages.any { it.id == welcomeMessage.id }
                _messages.value = if (hasWelcome) {
                    restored.messages
                } else {
                    listOf(welcomeMessage) + restored.messages
                }
                // Migrate legacy messages into history if history was empty
                if (_chatHistory.value.isEmpty() && restored.messages.any { it.isUser }) {
                    val migratedSession = buildSessionFromMessages(
                        id = _activeSessionId.value,
                        persona = restored.persona,
                        messages = _messages.value
                    )
                    if (migratedSession != null) {
                        _chatHistory.value = listOf(migratedSession)
                        chatPersistence.saveChatHistory(_chatHistory.value)
                    }
                }
            }
        }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.stop()
    }

    fun selectTab(tab: StudioTab) {
        _selectedTab.value = tab
    }

    // --- Settings / API Key Actions ---
    fun updateApiKeyInput(value: String) {
        _apiKeyInput.value = value
        _apiKeyStatusMessage.value = null
        _isApiKeyStatusError.value = false
    }

    fun saveGeminiApiKey() {
        val trimmed = _apiKeyInput.value.trim()
        if (trimmed.isEmpty()) {
            _isApiKeyStatusError.value = true
            _apiKeyStatusMessage.value = "कृपया पहले अपनी Gemini API Key दर्ज करें।"
            return
        }
        _savedGeminiApiKey.value = trimmed
        _apiKeyInput.value = trimmed
        repository.setCustomApiKey(trimmed)
        _isApiKeyStatusError.value = false
        _apiKeyStatusMessage.value = "Gemini API Key सुरक्षित रूप से सेव हो गई! अब सभी AI फीचर्स बिना App Check एरर के सीधे इस Key से चलेंगे।"
        viewModelScope.launch {
            chatPersistence.saveGeminiApiKey(trimmed)
        }
    }

    fun testGeminiApiKey() {
        if (_isTestingApiKey.value) return
        val candidate = _apiKeyInput.value.trim().ifEmpty { _savedGeminiApiKey.value.trim() }
        if (candidate.isEmpty()) {
            _isApiKeyStatusError.value = true
            _apiKeyStatusMessage.value = "कृपया पहले अपनी Gemini API Key पेस्ट करें।"
            return
        }
        if (!isOnline.value) {
            _isApiKeyStatusError.value = true
            _apiKeyStatusMessage.value = OFFLINE_ERROR_MESSAGE
            return
        }
        apiKeyTestJob?.cancel()
        apiKeyTestJob = viewModelScope.launch {
            _isTestingApiKey.value = true
            _isApiKeyStatusError.value = false
            _apiKeyStatusMessage.value = null
            try {
                val result = repository.verifyApiKey(candidate)
                result.onSuccess { activeModel ->
                    _savedGeminiApiKey.value = candidate
                    _apiKeyInput.value = candidate
                    repository.setCustomApiKey(candidate)
                    chatPersistence.saveGeminiApiKey(candidate)
                    _isApiKeyStatusError.value = false
                    _apiKeyStatusMessage.value =
                        "कनेक्शन सफल! ($activeModel) आपकी Gemini API Key सेव और सक्रिय हो गई है।"
                }.onFailure { err ->
                    _isApiKeyStatusError.value = true
                    _apiKeyStatusMessage.value =
                        err.localizedMessage ?: "API Key जांच विफल रही। कृपया अपनी Key दोबारा जांचें।"
                }
            } finally {
                _isTestingApiKey.value = false
            }
        }
    }

    fun clearGeminiApiKey() {
        apiKeyTestJob?.cancel()
        _isTestingApiKey.value = false
        _savedGeminiApiKey.value = ""
        _apiKeyInput.value = ""
        repository.setCustomApiKey("")
        _isApiKeyStatusError.value = false
        _apiKeyStatusMessage.value = "कस्टम API Key हटा दी गई। ऐप अब डिफ़ॉल्ट Firebase AI Logic का उपयोग करेगा।"
        viewModelScope.launch {
            chatPersistence.saveGeminiApiKey("")
        }
    }

    fun dismissApiKeyStatus() {
        _apiKeyStatusMessage.value = null
        _isApiKeyStatusError.value = false
    }

    // --- Chat & History Actions ---
    fun selectPersona(persona: ChatPersona) {
        _selectedPersona.value = persona
        viewModelScope.launch {
            chatPersistence.savePersona(persona)
        }
    }

    fun updateChatInput(value: String) {
        _chatInput.value = value
    }

    fun sendQuickPrompt(prompt: String) {
        if (_isChatStreaming.value) return
        _chatInput.value = prompt
        sendChatMessage()
    }

    fun startNewChat() {
        chatJob?.cancel()
        chatJob = null
        _isChatStreaming.value = false
        _chatError.value = null
        _canRetryChat.value = false
        lastFailedChatPrompt = null
        _activeSessionId.value = UUID.randomUUID().toString()
        _messages.value = listOf(welcomeMessage)
        _selectedTab.value = StudioTab.CHAT
        viewModelScope.launch {
            chatPersistence.clearMessages()
        }
    }

    fun clearChat() {
        startNewChat()
    }

    fun selectHistorySession(sessionId: String) {
        val target = _chatHistory.value.firstOrNull { it.id == sessionId } ?: return
        chatJob?.cancel()
        chatJob = null
        _isChatStreaming.value = false
        _chatError.value = null
        _canRetryChat.value = false
        lastFailedChatPrompt = null
        _activeSessionId.value = target.id
        _selectedPersona.value = target.persona
        val hasWelcome = target.messages.any { it.id == welcomeMessage.id }
        _messages.value = if (hasWelcome) target.messages else listOf(welcomeMessage) + target.messages
        _selectedTab.value = StudioTab.CHAT
        viewModelScope.launch {
            chatPersistence.savePersona(target.persona)
            chatPersistence.saveMessages(_messages.value)
        }
    }

    fun deleteHistorySession(sessionId: String) {
        val updated = _chatHistory.value.filterNot { it.id == sessionId }
        _chatHistory.value = updated
        if (_activeSessionId.value == sessionId) {
            _activeSessionId.value = UUID.randomUUID().toString()
            _messages.value = listOf(welcomeMessage)
        }
        viewModelScope.launch {
            chatPersistence.saveChatHistory(updated)
            if (_messages.value.size <= 1) {
                chatPersistence.clearMessages()
            }
        }
    }

    fun clearChatHistory() {
        chatJob?.cancel()
        chatJob = null
        _isChatStreaming.value = false
        _chatError.value = null
        _canRetryChat.value = false
        lastFailedChatPrompt = null
        _chatHistory.value = emptyList()
        _activeSessionId.value = UUID.randomUUID().toString()
        _messages.value = listOf(welcomeMessage)
        viewModelScope.launch {
            chatPersistence.clearChatHistory()
        }
    }

    fun clearAllAppData() {
        chatJob?.cancel()
        imageJob?.cancel()
        videoJob?.cancel()
        liveJob?.cancel()
        sceneRetryJobs.values.forEach { it.cancel() }
        sceneRetryJobs.clear()
        _isChatStreaming.value = false
        _chatError.value = null
        _canRetryChat.value = false
        lastFailedChatPrompt = null
        _chatInput.value = ""
        _selectedPersona.value = ChatPersona.SUPER_AI
        _chatHistory.value = emptyList()
        _activeSessionId.value = UUID.randomUUID().toString()
        _messages.value = listOf(welcomeMessage)
        _imagePrompt.value = ""
        _imageUiState.value = ImageGenUiState.Idle
        _generatedGallery.value = emptyList()
        _previewImage.value = null
        _videoPrompt.value = ""
        _videoUiState.value = VideoStudioUiState.Idle
        _isVoiceEnabled.value = false
        _liveMessages.value = emptyList()
        _liveInput.value = ""
        _liveError.value = null
        _isLiveStreaming.value = false
        _savedGeminiApiKey.value = ""
        _apiKeyInput.value = ""
        _apiKeyStatusMessage.value = null
        repository.setCustomApiKey("")
        viewModelScope.launch {
            chatPersistence.clearAll()
        }
    }

    fun dismissChatError() {
        _chatError.value = null
        _canRetryChat.value = false
    }

    fun retryLastChatMessage() {
        val pending = lastFailedChatPrompt?.trim().orEmpty()
        if (pending.isEmpty()) return
        _chatInput.value = pending
        sendChatMessage()
    }

    fun sendChatMessage() {
        val prompt = _chatInput.value.trim()
        if (prompt.isEmpty() || _isChatStreaming.value) return

        if (!isOnline.value) {
            lastFailedChatPrompt = prompt
            _canRetryChat.value = true
            _chatError.value = OFFLINE_ERROR_MESSAGE
            return
        }

        _chatError.value = null
        _canRetryChat.value = false
        lastFailedChatPrompt = null
        _chatInput.value = ""

        val userMessage = ChatMessage(isUser = true, text = prompt)
        val assistantPlaceholder = ChatMessage(isUser = false, text = "", isStreaming = true)
        val historyBeforeTurn = _messages.value.filterNot { it.id == welcomeMessage.id }

        _messages.update { it + userMessage + assistantPlaceholder }
        _isChatStreaming.value = true

        chatJob = viewModelScope.launch {
            restoreJob.join()
            val accumulated = StringBuilder()
            try {
                repository.streamChatReply(
                    persona = _selectedPersona.value,
                    history = historyBeforeTurn,
                    userPrompt = prompt
                ).collect { chunk ->
                    accumulated.append(chunk)
                    val currentText = accumulated.toString()
                    _messages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantPlaceholder.id) {
                                msg.copy(text = currentText, isStreaming = true)
                            } else {
                                msg
                            }
                        }
                    }
                }
                val finalText = accumulated.toString().trim()
                if (finalText.isEmpty()) {
                    handleChatFailure(
                        prompt = prompt,
                        userMsgId = userMessage.id,
                        assistantMsgId = assistantPlaceholder.id,
                        errorMessage = "AI से कोई उत्तर प्राप्त नहीं हुआ। कृपया पुनः प्रयास करें।"
                    )
                } else {
                    _messages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantPlaceholder.id) {
                                msg.copy(text = finalText, isStreaming = false)
                            } else {
                                msg
                            }
                        }
                    }
                    persistActiveSessionToHistory()
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timeout", e)
                handleChatFailure(
                    prompt = prompt,
                    userMsgId = userMessage.id,
                    assistantMsgId = assistantPlaceholder.id,
                    errorMessage = "स्क्रिप्ट/जवाब मिलने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।"
                )
            } catch (e: CancellationException) {
                if (!isActive) {
                    throw e
                }
                Log.e(TAG, "Unexpected cancellation in chat", e)
                handleChatFailure(
                    prompt = prompt,
                    userMsgId = userMessage.id,
                    assistantMsgId = assistantPlaceholder.id,
                    errorMessage = "स्क्रिप्ट जनरेशन बीच में रुक गया (${e.localizedMessage ?: "Cancelled"})। कृपया पुनः प्रयास करें।"
                )
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                handleChatFailure(
                    prompt = prompt,
                    userMsgId = userMessage.id,
                    assistantMsgId = assistantPlaceholder.id,
                    errorMessage = e.localizedMessage ?: "नेटवर्क त्रुटि! कृपया पुनः प्रयास करें।"
                )
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    private suspend fun persistActiveSessionToHistory() {
        val currentMessages = _messages.value
        chatPersistence.saveMessages(currentMessages)
        val session = buildSessionFromMessages(
            id = _activeSessionId.value,
            persona = _selectedPersona.value,
            messages = currentMessages
        ) ?: return
        val updatedHistory = (listOf(session) + _chatHistory.value.filterNot { it.id == session.id }).take(30)
        _chatHistory.value = updatedHistory
        chatPersistence.saveChatHistory(updatedHistory)
    }

    private fun buildSessionFromMessages(
        id: String,
        persona: ChatPersona,
        messages: List<ChatMessage>
    ): ChatSession? {
        val firstUserPrompt = messages.firstOrNull { it.isUser && it.text.isNotBlank() }?.text?.trim()
            ?: return null
        val title = if (firstUserPrompt.length > 36) {
            firstUserPrompt.take(36).trimEnd() + "…"
        } else {
            firstUserPrompt
        }
        return ChatSession(
            id = id,
            title = title,
            persona = persona,
            messages = messages.filter { !it.isStreaming && it.text.isNotBlank() },
            updatedAtMs = System.currentTimeMillis()
        )
    }

    private fun handleChatFailure(
        prompt: String,
        userMsgId: String,
        assistantMsgId: String,
        errorMessage: String
    ) {
        lastFailedChatPrompt = prompt
        _canRetryChat.value = true
        _messages.update { list ->
            list.filterNot { it.id == assistantMsgId || it.id == userMsgId }
        }
        _chatError.value = errorMessage
    }

    // --- Image Studio Actions ---
    fun updateImagePrompt(value: String) {
        _imagePrompt.value = value
    }

    fun selectAspect(aspect: ImageAspectOption) {
        _selectedAspect.value = aspect
    }

    fun selectQuality(quality: ImageQualityOption) {
        _selectedQuality.value = quality
    }

    fun selectStyle(style: ImageStylePreset) {
        _selectedStyle.value = style
    }

    fun applySampleShowcase(sample: SampleShowcaseItem) {
        _imagePrompt.value = sample.prompt
        _selectedStyle.value = sample.style
        _selectedAspect.value = sample.aspect
    }

    fun selectGalleryImage(item: GeneratedImageItem) {
        _imageUiState.value = ImageGenUiState.Success(item)
    }

    fun openImagePreview(item: GeneratedImageItem?) {
        _previewImage.value = item
    }

    fun generateImage() {
        if (_imageUiState.value is ImageGenUiState.Loading) return

        val basePrompt = _imagePrompt.value.trim()
        if (basePrompt.isEmpty()) {
            _imageUiState.value = ImageGenUiState.Error("कृपया पहले लिखें कि कैसी फोटो बनानी है!")
            return
        }

        if (!isOnline.value) {
            _imageUiState.value = ImageGenUiState.Error(OFFLINE_ERROR_MESSAGE)
            return
        }

        val styleSuffix = _selectedStyle.value.promptSuffix
        val fullPrompt = if (styleSuffix.isNotEmpty()) "$basePrompt, $styleSuffix" else basePrompt
        val aspect = _selectedAspect.value
        val quality = _selectedQuality.value

        imageJob = viewModelScope.launch {
            restoreJob.join()
            _imageUiState.value = ImageGenUiState.Loading(elapsedSeconds = 0)
            val tickerJob = launch {
                var sec = 0
                while (true) {
                    delay(1_000L)
                    sec += 1
                    val current = _imageUiState.value
                    if (current is ImageGenUiState.Loading) {
                        _imageUiState.value = ImageGenUiState.Loading(elapsedSeconds = sec)
                    } else {
                        break
                    }
                }
            }
            try {
                val bitmap = repository.generateImage(
                    prompt = fullPrompt,
                    aspect = aspect,
                    quality = quality
                )
                tickerJob.cancel()
                val item = GeneratedImageItem(
                    prompt = basePrompt,
                    aspect = aspect,
                    quality = quality,
                    bitmap = bitmap
                )
                _generatedGallery.update { list -> (listOf(item) + list).take(6) }
                _imageUiState.value = ImageGenUiState.Success(item)
            } catch (e: TimeoutCancellationException) {
                tickerJob.cancel()
                _imageUiState.value = ImageGenUiState.Error(
                    "इमेज बनने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।"
                )
            } catch (e: CancellationException) {
                tickerJob.cancel()
                if (!isActive) throw e
                _imageUiState.value = ImageGenUiState.Error(
                    "इमेज जनरेशन बीच में रुक गया। कृपया पुनः प्रयास करें।"
                )
            } catch (e: Exception) {
                tickerJob.cancel()
                Log.e(TAG, "Image generation error", e)
                _imageUiState.value = ImageGenUiState.Error(
                    e.localizedMessage ?: "इमेज बनाने में त्रुटि हुई।"
                )
            }
        }
    }

    // --- Video Studio Actions ---
    fun updateVideoPrompt(value: String) {
        _videoPrompt.value = value
    }

    fun toggleVideoPlayback() {
        _isVideoPlaying.update { !it }
    }

    fun selectVideoScene(index: Int) {
        _activeSceneIndex.value = index
    }

    fun toggleVoiceNarration() {
        val next = !_isVoiceEnabled.value
        _isVoiceEnabled.value = next
        viewModelScope.launch {
            chatPersistence.saveVoiceEnabled(next)
        }
    }

    fun generateVideoScene() {
        val currentState = _videoUiState.value
        if (currentState is VideoStudioUiState.GeneratingPlan ||
            currentState is VideoStudioUiState.GeneratingFrames
        ) {
            return
        }

        val story = _videoPrompt.value.trim()
        if (story.isEmpty()) {
            _videoUiState.value = VideoStudioUiState.Error("कृपया अपनी वीडियो की कहानी या सीन लिखें!")
            return
        }

        if (!isOnline.value) {
            _videoUiState.value = VideoStudioUiState.Error(OFFLINE_ERROR_MESSAGE)
            return
        }

        sceneRetryJobs.values.forEach { it.cancel() }
        sceneRetryJobs.clear()

        videoJob = viewModelScope.launch {
            restoreJob.join()
            try {
                _videoUiState.value = VideoStudioUiState.GeneratingPlan(story)
                val plan = repository.generateStoryboardPlan(story)

                val initialFrames = plan.scenes.map { scenePlan ->
                    VideoSceneFrame(
                        sceneNumber = scenePlan.sceneNumber,
                        durationSeconds = scenePlan.durationSeconds,
                        cameraMotion = scenePlan.cameraMotion,
                        caption = scenePlan.caption,
                        visualPrompt = scenePlan.visualPrompt,
                        bitmap = null,
                        isGeneratingImage = true,
                        imageError = null
                    )
                }
                _activeSceneIndex.value = 0
                _isVideoPlaying.value = true
                _videoUiState.value = VideoStudioUiState.Ready(
                    GeneratedVideoProject(
                        title = plan.title,
                        mood = plan.mood,
                        narrationScript = plan.narrationScript,
                        frames = initialFrames
                    )
                )

                coroutineScope {
                    plan.scenes.forEachIndexed { idx, scenePlan ->
                        launch {
                            try {
                                val bitmap = repository.generateSceneFrame(scenePlan.visualPrompt)
                                updateSingleVideoFrame(idx) { frame ->
                                    frame.copy(bitmap = bitmap, isGeneratingImage = false, imageError = null)
                                }
                            } catch (e: TimeoutCancellationException) {
                                updateSingleVideoFrame(idx) { frame ->
                                    frame.copy(
                                        isGeneratingImage = false,
                                        imageError = "सीन ${idx + 1} की फोटो बनने में समय समाप्त हो गया।"
                                    )
                                }
                            } catch (e: CancellationException) {
                                if (!isActive) throw e
                                updateSingleVideoFrame(idx) { frame ->
                                    frame.copy(
                                        isGeneratingImage = false,
                                        imageError = "सीन ${idx + 1} की फोटो रिक्वेस्ट रुक गई।"
                                    )
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Scene frame $idx generation failed", e)
                                updateSingleVideoFrame(idx) { frame ->
                                    frame.copy(
                                        isGeneratingImage = false,
                                        imageError = e.localizedMessage ?: "सीन ${idx + 1} की फोटो तैयार नहीं हो सकी।"
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Video studio timeout", e)
                _videoUiState.value = VideoStudioUiState.Error(
                    "वीडियो स्क्रिप्ट और स्टोरीबोर्ड बनने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।"
                )
            } catch (e: CancellationException) {
                if (!isActive) throw e
                _videoUiState.value = VideoStudioUiState.Error(
                    "वीडियो स्टोरीबोर्ड जनरेशन बीच में रुक गया। कृपया पुनः प्रयास करें।"
                )
            } catch (e: Exception) {
                Log.e(TAG, "Video studio generation error", e)
                _videoUiState.value = VideoStudioUiState.Error(
                    e.localizedMessage ?: "वीडियो सीन तैयार करने में त्रुटि हुई।"
                )
            }
        }
    }

    fun retryVideoSceneFrame(sceneIndex: Int) {
        val current = _videoUiState.value as? VideoStudioUiState.Ready ?: return
        val frame = current.project.frames.getOrNull(sceneIndex) ?: return
        if (frame.isGeneratingImage) return

        if (!isOnline.value) {
            updateSingleVideoFrame(sceneIndex) { it.copy(imageError = OFFLINE_ERROR_MESSAGE) }
            return
        }

        sceneRetryJobs[sceneIndex]?.cancel()
        sceneRetryJobs[sceneIndex] = viewModelScope.launch {
            updateSingleVideoFrame(sceneIndex) {
                it.copy(isGeneratingImage = true, imageError = null)
            }
            try {
                val bitmap = repository.generateSceneFrame(frame.visualPrompt)
                updateSingleVideoFrame(sceneIndex) {
                    it.copy(bitmap = bitmap, isGeneratingImage = false, imageError = null)
                }
            } catch (e: TimeoutCancellationException) {
                updateSingleVideoFrame(sceneIndex) {
                    it.copy(isGeneratingImage = false, imageError = "समय समाप्त हो गया। कृपया पुनः प्रयास करें।")
                }
            } catch (e: CancellationException) {
                if (!isActive) throw e
                updateSingleVideoFrame(sceneIndex) {
                    it.copy(isGeneratingImage = false, imageError = "रिक्वेस्ट रुक गई। कृपया पुनः प्रयास करें।")
                }
            } catch (e: Exception) {
                updateSingleVideoFrame(sceneIndex) {
                    it.copy(
                        isGeneratingImage = false,
                        imageError = e.localizedMessage ?: "सीन फोटो जनरेशन विफल रहा।"
                    )
                }
            }
        }
    }

    private fun updateSingleVideoFrame(
        index: Int,
        transform: (VideoSceneFrame) -> VideoSceneFrame
    ) {
        _videoUiState.update { state ->
            if (state !is VideoStudioUiState.Ready) return@update state
            val updatedFrames = state.project.frames.mapIndexed { idx, item ->
                if (idx == index) transform(item) else item
            }
            VideoStudioUiState.Ready(state.project.copy(frames = updatedFrames))
        }
    }

    // --- Gemini Live Modal Actions ---
    fun openLiveModal() {
        _isLiveModalOpen.value = true
    }

    fun closeLiveModal() {
        _isLiveModalOpen.value = false
    }

    fun updateLiveInput(value: String) {
        _liveInput.value = value
    }

    fun toggleLiveVoiceOutput() {
        _isLiveVoiceOutputEnabled.update { !it }
    }

    fun clearLiveSession() {
        liveJob?.cancel()
        liveJob = null
        _isLiveStreaming.value = false
        _liveError.value = null
        lastFailedLivePrompt = null
        _liveMessages.value = emptyList()
    }

    fun dismissLiveError() {
        _liveError.value = null
    }

    fun retryLastLivePrompt() {
        val pending = lastFailedLivePrompt?.trim().orEmpty()
        if (pending.isEmpty()) return
        sendLivePrompt(pending)
    }

    fun sendLivePrompt(overridePrompt: String? = null) {
        val prompt = (overridePrompt ?: _liveInput.value).trim()
        if (prompt.isEmpty() || _isLiveStreaming.value) return

        if (!isOnline.value) {
            lastFailedLivePrompt = prompt
            _liveError.value = OFFLINE_ERROR_MESSAGE
            return
        }

        _liveError.value = null
        lastFailedLivePrompt = null
        if (overridePrompt == null) {
            _liveInput.value = ""
        }

        val userMsg = ChatMessage(isUser = true, text = prompt)
        val aiPlaceholder = ChatMessage(isUser = false, text = "", isStreaming = true)
        val historyBefore = _liveMessages.value

        _liveMessages.update { it + userMsg + aiPlaceholder }
        _isLiveStreaming.value = true

        liveJob = viewModelScope.launch {
            restoreJob.join()
            val acc = StringBuilder()
            try {
                repository.streamLiveReply(
                    history = historyBefore,
                    userPrompt = prompt
                ).collect { chunk ->
                    acc.append(chunk)
                    val textNow = acc.toString()
                    _liveMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == aiPlaceholder.id) msg.copy(text = textNow, isStreaming = true) else msg
                        }
                    }
                }
                val finalText = acc.toString().trim()
                if (finalText.isEmpty()) {
                    lastFailedLivePrompt = prompt
                    _liveMessages.update { list -> list.filterNot { it.id == aiPlaceholder.id || it.id == userMsg.id } }
                    _liveError.value = "Gemini Live से कोई उत्तर नहीं मिला। कृपया पुनः प्रयास करें।"
                } else {
                    _liveMessages.update { list ->
                        list.map { msg ->
                            if (msg.id == aiPlaceholder.id) msg.copy(text = finalText, isStreaming = false) else msg
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                lastFailedLivePrompt = prompt
                _liveMessages.update { list -> list.filterNot { it.id == aiPlaceholder.id || it.id == userMsg.id } }
                _liveError.value = "Gemini Live का समय समाप्त हो गया। कृपया पुनः प्रयास करें।"
            } catch (e: CancellationException) {
                if (!isActive) throw e
                lastFailedLivePrompt = prompt
                _liveMessages.update { list -> list.filterNot { it.id == aiPlaceholder.id || it.id == userMsg.id } }
                _liveError.value = "Gemini Live रिक्वेस्ट बीच में रुक गई। कृपया पुनः प्रयास करें।"
            } catch (e: Exception) {
                lastFailedLivePrompt = prompt
                _liveMessages.update { list -> list.filterNot { it.id == aiPlaceholder.id || it.id == userMsg.id } }
                _liveError.value = e.localizedMessage ?: "Gemini Live में त्रुटि आई। कृपया पुनः प्रयास करें।"
            } finally {
                _isLiveStreaming.value = false
            }
        }
    }

    companion object {
        fun provideFactory(
            context: Context? = null,
            repository: LovGptAiRepository = FirebaseLovGptAiRepository()
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appContext = context?.applicationContext
                val persistence = if (appContext != null) {
                    DataStoreChatPersistence(appContext)
                } else {
                    InMemoryChatPersistence()
                }
                val monitor = if (appContext != null) {
                    AndroidNetworkMonitor(appContext)
                } else {
                    AlwaysOnlineNetworkStatusProvider()
                }
                LovGptViewModel(
                    repository = repository,
                    chatPersistence = persistence,
                    networkMonitor = monitor
                )
            }
        }
    }
}

package com.example

import android.graphics.Bitmap
import com.example.ai.LovGptAiRepository
import com.example.data.InMemoryChatPersistence
import com.example.model.CameraMotion
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ImageAspectOption
import com.example.model.ImageGenUiState
import com.example.model.ImageQualityOption
import com.example.model.StoryboardPlan
import com.example.model.StoryboardScenePlan
import com.example.model.VideoStudioUiState
import com.example.util.NetworkStatusProvider
import com.example.viewmodel.LovGptViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    @Test
    fun `settings gemini api key saves locally, syncs to repository, restores on restart, and clears`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val persistence = InMemoryChatPersistence()
            val repo1 = UnitFakeRepo()
            val vm1 = LovGptViewModel(repo1, persistence, UnitFakeNetwork(true))
            advanceUntilIdle()

            vm1.updateApiKeyInput("  AIzaSyUnitTestKey123  ")
            vm1.saveGeminiApiKey()
            advanceUntilIdle()

            assertEquals("AIzaSyUnitTestKey123", vm1.savedGeminiApiKey.value)
            assertEquals("AIzaSyUnitTestKey123", repo1.savedKey)

            // Simulate fresh app restart reading local storage
            val repo2 = UnitFakeRepo()
            val vm2 = LovGptViewModel(repo2, persistence, UnitFakeNetwork(true))
            advanceUntilIdle()

            assertEquals("AIzaSyUnitTestKey123", vm2.savedGeminiApiKey.value)
            assertEquals("AIzaSyUnitTestKey123", repo2.savedKey)

            vm2.clearGeminiApiKey()
            advanceUntilIdle()
            assertEquals("", vm2.savedGeminiApiKey.value)
            assertEquals("", repo2.savedKey)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `script generation surfaces exact Hindi error on failure and succeeds on retry`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = UnitFakeRepo().apply { failNextChat = "AI त्रुटि: HTTP 503 सर्वर व्यस्त" }
            val vm = LovGptViewModel(repo, InMemoryChatPersistence(), UnitFakeNetwork(true))
            advanceUntilIdle()

            vm.selectPersona(ChatPersona.COMEDY_SCRIPT)
            vm.updateChatInput("कॉमेडी स्क्रिप्ट लिखें")
            vm.sendChatMessage()
            advanceUntilIdle()

            assertEquals("AI त्रुटि: HTTP 503 सर्वर व्यस्त", vm.chatError.value)
            assertTrue(vm.canRetryChat.value)
            assertEquals(1, vm.messages.value.size)

            vm.retryLastChatMessage()
            advanceUntilIdle()

            assertNull(vm.chatError.value)
            assertEquals(3, vm.messages.value.size)
            assertEquals("सीन 1: मज़ेदार कॉमेडी स्क्रिप्ट तैयार है!", vm.messages.value[2].text)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `video studio preserves generated script if a scene image fails and allows per-scene retry`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = UnitFakeRepo().apply { failFrameOnce = 1 }
            val vm = LovGptViewModel(repo, InMemoryChatPersistence(), UnitFakeNetwork(true))
            advanceUntilIdle()

            vm.updateVideoPrompt("चाय वाला रोबोट कॉमेडी")
            vm.generateVideoScene()
            advanceUntilIdle()

            val ready = vm.videoUiState.value as VideoStudioUiState.Ready
            assertEquals("Chai Robot Comedy", ready.project.title)
            assertEquals(3, ready.project.frames.size)
            assertEquals("फोटो कोटा सीमा", ready.project.frames[1].imageError)
            assertEquals(3, repo.frameCallCount)

            vm.retryVideoSceneFrame(1)
            advanceUntilIdle()
            assertEquals(4, repo.frameCallCount)
            assertTrue(vm.videoUiState.value is VideoStudioUiState.Ready)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `offline mode blocks requests immediately with Hindi message and supports retry`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = UnitFakeRepo()
            val net = UnitFakeNetwork(false)
            val vm = LovGptViewModel(repo, InMemoryChatPersistence(), net)
            advanceUntilIdle()

            vm.updateChatInput("नमस्ते")
            vm.sendChatMessage()
            assertTrue(vm.chatError.value!!.contains("इंटरनेट"))
            assertEquals(0, repo.chatCalls)

            vm.updateImagePrompt("Neon Mumbai")
            vm.generateImage()
            assertTrue(vm.imageUiState.value is ImageGenUiState.Error)

            net.setOnline(true)
            vm.retryLastChatMessage()
            advanceUntilIdle()
            assertEquals(1, repo.chatCalls)
            assertEquals(3, vm.messages.value.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `gemini live streams assistant replies cleanly`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val vm = LovGptViewModel(UnitFakeRepo(), InMemoryChatPersistence(), UnitFakeNetwork(true))
            vm.openLiveModal()
            assertTrue(vm.isLiveModalOpen.value)
            vm.sendLivePrompt("हैलो Gemini Live")
            advanceUntilIdle()
            assertEquals(2, vm.liveMessages.value.size)
            assertEquals("लाइव उत्तर तैयार है!", vm.liveMessages.value[1].text)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `chat history saves multiple sessions, switches between them, deletes, and clears`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val persistence = InMemoryChatPersistence()
            val vm = LovGptViewModel(UnitFakeRepo(), persistence, UnitFakeNetwork(true))
            advanceUntilIdle()

            // First chat session
            vm.updateChatInput("पहली कॉमेडी स्क्रिप्ट")
            vm.sendChatMessage()
            advanceUntilIdle()
            assertEquals(1, vm.chatHistory.value.size)
            val firstId = vm.chatHistory.value[0].id

            // Start second chat session
            vm.startNewChat()
            vm.selectPersona(ChatPersona.ACTION_SCENE)
            vm.updateChatInput("दूसरा एक्शन सीन")
            vm.sendChatMessage()
            advanceUntilIdle()
            assertEquals(2, vm.chatHistory.value.size)

            // Switch back to first chat session
            vm.selectHistorySession(firstId)
            advanceUntilIdle()
            assertEquals("पहली कॉमेडी स्क्रिप्ट", vm.messages.value[1].text)

            // Delete first session
            vm.deleteHistorySession(firstId)
            advanceUntilIdle()
            assertEquals(1, vm.chatHistory.value.size)

            // Clear all history
            vm.clearChatHistory()
            advanceUntilIdle()
            assertEquals(0, vm.chatHistory.value.size)
            assertEquals(1, vm.messages.value.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `settings testGeminiApiKey verifies connection, reports failure, and auto-saves valid key`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val persistence = InMemoryChatPersistence()
            val repo = UnitFakeRepo().apply { verifyFailure = "API Key गलत है" }
            val vm = LovGptViewModel(repo, persistence, UnitFakeNetwork(true))
            advanceUntilIdle()

            vm.updateApiKeyInput("bad-key")
            vm.testGeminiApiKey()
            advanceUntilIdle()
            assertTrue(vm.isApiKeyStatusError.value)
            assertEquals("API Key गलत है", vm.apiKeyStatusMessage.value)
            assertEquals("", vm.savedGeminiApiKey.value)

            repo.verifyFailure = null
            vm.updateApiKeyInput("AIzaSyValidKey999")
            vm.testGeminiApiKey()
            advanceUntilIdle()
            assertFalse(vm.isApiKeyStatusError.value)
            assertTrue(vm.apiKeyStatusMessage.value!!.contains("कनेक्शन सफल"))
            assertEquals("AIzaSyValidKey999", vm.savedGeminiApiKey.value)
            assertEquals("AIzaSyValidKey999", repo.savedKey)
        } finally {
            Dispatchers.resetMain()
        }
    }
}

private class UnitFakeNetwork(initial: Boolean) : NetworkStatusProvider {
    private val _online = MutableStateFlow(initial)
    override val isOnline: StateFlow<Boolean> = _online.asStateFlow()
    fun setOnline(v: Boolean) { _online.value = v }
}

private class UnitFakeRepo : LovGptAiRepository {
    var savedKey: String = ""
    var chatCalls: Int = 0
    var failNextChat: String? = null
    var failFrameOnce: Int = -1
    var frameCallCount: Int = 0
    var verifyFailure: String? = null

    override fun setCustomApiKey(apiKey: String?) {
        savedKey = apiKey.orEmpty()
    }

    override suspend fun verifyApiKey(apiKey: String): Result<String> {
        val fail = verifyFailure
        return if (fail != null) {
            Result.failure(IllegalStateException(fail))
        } else {
            Result.success("gemini-3.8-flash")
        }
    }

    override fun streamChatReply(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        chatCalls += 1
        val err = failNextChat
        if (err != null) {
            failNextChat = null
            throw IllegalStateException(err)
        }
        emit("सीन 1: ")
        emit("मज़ेदार कॉमेडी स्क्रिप्ट तैयार है!")
    }

    override fun streamLiveReply(history: List<ChatMessage>, userPrompt: String): Flow<String> = flow {
        emit("लाइव उत्तर तैयार है!")
    }

    override suspend fun generateImage(
        prompt: String,
        aspect: ImageAspectOption,
        quality: ImageQualityOption
    ): Bitmap {
        // Pure JVM tests don't allocate native Android Bitmap; return null-safe stub only when invoked via Robolectric
        throw UnsupportedOperationException("Bitmap requires Robolectric")
    }

    override suspend fun generateStoryboardPlan(storyPrompt: String): StoryboardPlan {
        return StoryboardPlan(
            title = "Chai Robot Comedy",
            mood = "Vibrant Comedy",
            narrationScript = "सीन 1: रोबोट चाय बनाता है।",
            scenes = listOf(
                StoryboardScenePlan(1, 4, CameraMotion.ZOOM_IN, "सीन 1", "Robot making chai"),
                StoryboardScenePlan(2, 4, CameraMotion.PAN_LEFT, "सीन 2", "Steam rising"),
                StoryboardScenePlan(3, 4, CameraMotion.TILT_UP, "सीन 3", "Customers smiling")
            )
        )
    }

    override suspend fun generateSceneFrame(visualPrompt: String): Bitmap {
        val idx = frameCallCount++
        if (idx == failFrameOnce) {
            failFrameOnce = -1
            throw IllegalStateException("फोटो कोटा सीमा")
        }
        // Return mock default Bitmap in JVM (isReturnDefaultValues returns null safely; catch in test via non-null check)
        return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    }
}

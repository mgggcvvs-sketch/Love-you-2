package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import com.example.ai.LovGptAiRepository
import com.example.data.InMemoryChatPersistence
import com.example.model.CameraMotion
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ImageAspectOption
import com.example.model.ImageGenUiState
import com.example.model.ImageQualityOption
import com.example.model.ImageStylePreset
import com.example.model.StoryboardPlan
import com.example.model.StoryboardScenePlan
import com.example.model.StudioTab
import com.example.model.VideoStudioUiState
import com.example.ui.theme.LovGpt2Theme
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name matches LovGPT2`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("LovGPT2", appName)
    }

    @Test
    fun `compose studio shell switches across all four tabs and opens live and privacy modals`() {
        val viewModel = LovGptViewModel(
            repository = FakeLovGptAiRepository(),
            chatPersistence = InMemoryChatPersistence(),
            networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
        )
        composeRule.setContent {
            LovGpt2Theme {
                LovGpt2StudioRoot(viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        try {
            // Home Chat tab with mockup hero + persona grid + input bar
            composeRule.onNodeWithTag("chat_input_field").assertIsDisplayed()
            composeRule.onNodeWithTag("persona_chip_comedy_script").performClick()
            composeRule.waitForIdle()

            // Open and close Gemini Live modal
            composeRule.onNodeWithTag("gemini_live_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("gemini_live_modal").assertIsDisplayed()
            composeRule.onNodeWithTag("gemini_live_close_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("gemini_live_modal").assertDoesNotExist()

            // Switch to 4K Image Studio & verify sample showcase populates prompt
            composeRule.onNodeWithTag("nav_tab_image").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("image_prompt_input").assertIsDisplayed()
            composeRule.onNodeWithTag("style_chip_cartoon_3d").performScrollTo().performClick()
            composeRule.onNodeWithTag("aspect_chip_landscape").performScrollTo().performClick()
            composeRule.onNodeWithTag("sample_showcase_chai_robot").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(ImageStylePreset.CARTOON_3D, viewModel.selectedStyle.value)
            assertTrue(viewModel.imagePrompt.value.contains("chai", ignoreCase = true))

            // Switch to Video Studio
            composeRule.onNodeWithTag("nav_tab_video").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("video_prompt_input").assertIsDisplayed()
            composeRule.onNodeWithTag("generate_video_button").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("error_retry_button").performScrollTo().assertIsDisplayed()

            // Switch to Settings tab and save a Gemini API Key
            composeRule.onNodeWithTag("nav_tab_settings").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("api_key_input").performScrollTo().performTextInput("AIzaSyTestKey12345")
            composeRule.onNodeWithTag("save_api_key_button").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals("AIzaSyTestKey12345", viewModel.savedGeminiApiKey.value)

            // Privacy dialog
            composeRule.onNodeWithTag("privacy_info_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("privacy_dialog").assertIsDisplayed()
            composeRule.onNodeWithTag("privacy_dialog_close").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("privacy_dialog").assertDoesNotExist()
        } catch (t: Throwable) {
            throw AssertionError(
                "${t.message}\nSemantic tree:\n${composeRule.onRoot().printToString()}",
                t
            )
        }
    }

    @Test
    fun `custom Gemini API key persists locally and restores on relaunch`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val sharedPersistence = InMemoryChatPersistence()
            val repo1 = FakeLovGptAiRepository()
            val vm1 = LovGptViewModel(
                repository = repo1,
                chatPersistence = sharedPersistence,
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            advanceUntilIdle()

            vm1.updateApiKeyInput("  AIzaSyMyPersistedKey999  ")
            vm1.saveGeminiApiKey()
            advanceUntilIdle()

            assertEquals("AIzaSyMyPersistedKey999", vm1.savedGeminiApiKey.value)
            assertEquals("AIzaSyMyPersistedKey999", repo1.lastCustomApiKey)

            // Reopen with fresh ViewModel & Repository reading same local store
            val repo2 = FakeLovGptAiRepository()
            val vm2 = LovGptViewModel(
                repository = repo2,
                chatPersistence = sharedPersistence,
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            advanceUntilIdle()

            assertEquals("AIzaSyMyPersistedKey999", vm2.savedGeminiApiKey.value)
            assertEquals("AIzaSyMyPersistedKey999", repo2.lastCustomApiKey)

            vm2.clearGeminiApiKey()
            advanceUntilIdle()
            assertEquals("", vm2.savedGeminiApiKey.value)
            assertEquals("", repo2.lastCustomApiKey)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `chat streaming accumulates chunks, persists locally, and restores across restart`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val sharedPersistence = InMemoryChatPersistence()
            val viewModel = LovGptViewModel(
                repository = FakeLovGptAiRepository(),
                chatPersistence = sharedPersistence,
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            advanceUntilIdle()

            viewModel.selectPersona(ChatPersona.COMEDY_SCRIPT)
            viewModel.updateChatInput("कॉमेडी स्क्रिप्ट लिखो")
            viewModel.sendChatMessage()
            advanceUntilIdle()

            val msgs = viewModel.messages.value
            assertEquals(3, msgs.size)
            assertTrue(msgs[1].isUser)
            assertEquals("कॉमेडी स्क्रिप्ट लिखो", msgs[1].text)
            assertFalse(msgs[2].isUser)
            assertFalse(msgs[2].isStreaming)
            assertEquals("नमस्ते दोस्त! यह रही कॉमेडी स्क्रिप्ट।", msgs[2].text)

            val reopenedViewModel = LovGptViewModel(
                repository = FakeLovGptAiRepository(),
                chatPersistence = sharedPersistence,
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            advanceUntilIdle()

            assertEquals(ChatPersona.COMEDY_SCRIPT, reopenedViewModel.selectedPersona.value)
            assertEquals(3, reopenedViewModel.messages.value.size)

            reopenedViewModel.clearChat()
            advanceUntilIdle()
            assertEquals(1, reopenedViewModel.messages.value.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `script generation failure surfaces exact Hindi error and supports retry`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = FakeLovGptAiRepository().apply { failNextChatWith = "सर्वर अस्थायी रूप से व्यस्त है (503)" }
            val viewModel = LovGptViewModel(
                repository = repo,
                chatPersistence = InMemoryChatPersistence(),
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            advanceUntilIdle()

            viewModel.updateChatInput("कॉमेडी स्क्रिप्ट लिखें")
            viewModel.sendChatMessage()
            advanceUntilIdle()

            assertEquals("सर्वर अस्थायी रूप से व्यस्त है (503)", viewModel.chatError.value)
            assertTrue(viewModel.canRetryChat.value)
            assertEquals(1, viewModel.messages.value.size)

            // Retry now succeeds
            viewModel.retryLastChatMessage()
            advanceUntilIdle()

            assertNull(viewModel.chatError.value)
            assertEquals(3, viewModel.messages.value.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `video studio preserves storyboard script if a scene image fails and supports per-scene retry`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val repo = FakeLovGptAiRepository().apply { failFrameIndexOnce = 1 }
            val viewModel = LovGptViewModel(
                repository = repo,
                chatPersistence = InMemoryChatPersistence(),
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            viewModel.selectTab(StudioTab.VIDEO)
            viewModel.updateVideoPrompt("एक रोबोट चाय बना रहा है")
            viewModel.generateVideoScene()
            advanceUntilIdle()

            val state = viewModel.videoUiState.value
            assertTrue(state is VideoStudioUiState.Ready)
            val project = (state as VideoStudioUiState.Ready).project
            assertEquals(3, project.frames.size)
            assertEquals("Chai Robot Comedy", project.title)
            assertNotNull(project.frames[0].bitmap)
            assertNull(project.frames[1].bitmap)
            assertNotNull(project.frames[1].imageError)
            assertNotNull(project.frames[2].bitmap)

            // Retry scene 2 specifically
            viewModel.retryVideoSceneFrame(1)
            advanceUntilIdle()
            val retried = (viewModel.videoUiState.value as VideoStudioUiState.Ready).project
            assertNotNull(retried.frames[1].bitmap)
            assertNull(retried.frames[1].imageError)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `gemini live streams responses cleanly`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val viewModel = LovGptViewModel(
                repository = FakeLovGptAiRepository(),
                chatPersistence = InMemoryChatPersistence(),
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            viewModel.openLiveModal()
            assertTrue(viewModel.isLiveModalOpen.value)

            viewModel.sendLivePrompt("आज का मोटिवेशन बताओ")
            advanceUntilIdle()

            assertEquals(2, viewModel.liveMessages.value.size)
            assertEquals("लाइव जवाब तैयार है!", viewModel.liveMessages.value[1].text)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `offline network blocks requests immediately with Hindi error and shows offline badge`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val fakeRepo = FakeLovGptAiRepository()
            val network = FakeNetworkStatusProvider(initiallyOnline = false)
            val viewModel = LovGptViewModel(
                repository = fakeRepo,
                chatPersistence = InMemoryChatPersistence(),
                networkMonitor = network
            )
            advanceUntilIdle()

            viewModel.updateChatInput("नमस्ते")
            viewModel.sendChatMessage()
            assertNotNull(viewModel.chatError.value)
            assertTrue(viewModel.chatError.value!!.contains("इंटरनेट"))
            assertTrue(viewModel.canRetryChat.value)
            assertEquals(0, fakeRepo.chatCalls)

            network.setOnline(true)
            viewModel.retryLastChatMessage()
            advanceUntilIdle()
            assertEquals(1, fakeRepo.chatCalls)
            assertEquals(3, viewModel.messages.value.size)

            network.setOnline(false)
            viewModel.updateImagePrompt("Neon Mumbai")
            viewModel.generateImage()
            assertTrue(viewModel.imageUiState.value is ImageGenUiState.Error)
            assertEquals(0, fakeRepo.imageCalls)

            composeRule.setContent {
                LovGpt2Theme {
                    LovGpt2StudioRoot(viewModel = viewModel)
                }
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithText("ऑफ़लाइन").assertIsDisplayed()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `image generation populates success state and gallery`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val viewModel = LovGptViewModel(
                repository = FakeLovGptAiRepository(),
                chatPersistence = InMemoryChatPersistence(),
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            viewModel.selectTab(StudioTab.IMAGE)
            viewModel.updateImagePrompt("Flying futuristic car in Mumbai")
            viewModel.generateImage()
            advanceUntilIdle()

            val state = viewModel.imageUiState.value
            assertTrue(state is ImageGenUiState.Success)
            assertEquals(1, viewModel.generatedGallery.value.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `main activity launches without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertFalse(activity.isFinishing)
        composeRule.waitForIdle()
    }

    @Test
    fun `privacy clear all data button wipes messages gallery and api key`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val persistence = InMemoryChatPersistence()
            val viewModel = LovGptViewModel(
                repository = FakeLovGptAiRepository(),
                chatPersistence = persistence,
                networkMonitor = FakeNetworkStatusProvider(initiallyOnline = true)
            )
            viewModel.updateApiKeyInput("AIzaSyTempKey")
            viewModel.saveGeminiApiKey()
            viewModel.updateChatInput("हेलो")
            viewModel.sendChatMessage()
            viewModel.updateImagePrompt("Skyline")
            viewModel.generateImage()
            advanceUntilIdle()

            composeRule.setContent {
                LovGpt2Theme {
                    LovGpt2StudioRoot(viewModel = viewModel)
                }
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("privacy_info_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("clear_all_data_button").performClick()
            composeRule.waitForIdle()
            advanceUntilIdle()

            assertEquals(1, viewModel.messages.value.size)
            assertEquals(0, viewModel.generatedGallery.value.size)
            assertEquals("", viewModel.savedGeminiApiKey.value)
            assertEquals(null, persistence.loadState())
        } finally {
            Dispatchers.resetMain()
        }
    }
}

private class FakeNetworkStatusProvider(initiallyOnline: Boolean) : NetworkStatusProvider {
    private val _isOnline = MutableStateFlow(initiallyOnline)
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    fun setOnline(online: Boolean) {
        _isOnline.value = online
    }
}

private class FakeLovGptAiRepository : LovGptAiRepository {
    var chatCalls = 0
    var imageCalls = 0
    var videoPlanCalls = 0
    var sceneFrameCalls = 0
    var lastCustomApiKey: String = ""
    var failNextChatWith: String? = null
    var failFrameIndexOnce: Int = -1

    override fun setCustomApiKey(apiKey: String?) {
        lastCustomApiKey = apiKey.orEmpty()
    }

    override fun streamChatReply(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        chatCalls += 1
        val failure = failNextChatWith
        if (failure != null) {
            failNextChatWith = null
            throw IllegalStateException(failure)
        }
        emit("नमस्ते दोस्त! ")
        emit("यह रही कॉमेडी स्क्रिप्ट।")
    }

    override fun streamLiveReply(
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        emit("लाइव जवाब तैयार है!")
    }

    override suspend fun generateImage(
        prompt: String,
        aspect: ImageAspectOption,
        quality: ImageQualityOption
    ): Bitmap {
        imageCalls += 1
        return Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
    }

    override suspend fun generateStoryboardPlan(storyPrompt: String): StoryboardPlan {
        videoPlanCalls += 1
        return StoryboardPlan(
            title = "Chai Robot Comedy",
            mood = "Vibrant Neon Comedy",
            narrationScript = "सीन 1: रोबोट अदरक कूटता है।",
            scenes = listOf(
                StoryboardScenePlan(1, 4, CameraMotion.ZOOM_IN, "रोबोट ने चाय की केतली उठाई", "Robot holding kettle"),
                StoryboardScenePlan(2, 4, CameraMotion.PAN_LEFT, "अदरक और इलायची की खुशबू", "Robot adding ginger"),
                StoryboardScenePlan(3, 4, CameraMotion.TILT_UP, "गरमा-गरम मसाला चाय तैयार!", "Robot serving hot chai")
            )
        )
    }

    override suspend fun generateSceneFrame(visualPrompt: String): Bitmap {
        val currentCall = sceneFrameCalls
        sceneFrameCalls += 1
        if (currentCall == failFrameIndexOnce) {
            failFrameIndexOnce = -1
            throw IllegalStateException("फोटो कोटा सीमा (429)")
        }
        return Bitmap.createBitmap(128, 72, Bitmap.Config.ARGB_8888)
    }
}

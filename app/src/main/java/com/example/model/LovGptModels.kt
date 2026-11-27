package com.example.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import java.util.UUID

enum class StudioTab {
    CHAT,
    IMAGE,
    VIDEO,
    SETTINGS
}

enum class ChatPersona(
    val titleHi: String,
    val titleEn: String,
    val systemPrompt: String
) {
    SUPER_AI(
        titleHi = "सुपर AI",
        titleEn = "Super AI",
        systemPrompt = "You are LovGPT2, a charismatic, brilliant personal Super AI assistant. Respond clearly in the user's language (Hindi, Hinglish, or English). Keep answers practical, vivid, well-structured, and ready to use."
    ),
    COMEDY_SCRIPT(
        titleHi = "कॉमेडी स्क्रिप्ट",
        titleEn = "Comedy Script",
        systemPrompt = "You are LovGPT2 Comedy Screenwriter. Write punchy, hilarious, stage/reel-ready comedy skits, dialogues, character cues, and comedic timing in the user's language (Hindi, Hinglish, or English)."
    ),
    ACTION_SCENE(
        titleHi = "एक्शन सीन",
        titleEn = "Action Script",
        systemPrompt = "You are LovGPT2 Action Film Director. Write high-octane cinematic action scenes with camera angles, sound effects, punchy dialogues, and dramatic pacing in the user's language."
    ),
    CODE_PRO(
        titleHi = "कोडिंग",
        titleEn = "Coding",
        systemPrompt = "You are LovGPT2 Senior Engineer. Provide clean, accurate, production-ready code, debugging steps, and concise explanations in the user's language."
    )
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val persona: ChatPersona = ChatPersona.SUPER_AI,
    val messages: List<ChatMessage>,
    val updatedAtMs: Long = System.currentTimeMillis()
)

enum class ImageAspectOption(
    val label: String,
    val ratioFloat: Float
) {
    SQUARE("1:1", 1f),
    PORTRAIT("9:16", 9f / 16f),
    LANDSCAPE("16:9", 16f / 9f),
    CLASSIC("4:3", 4f / 3f),
    TALL("3:4", 3f / 4f)
}

enum class ImageQualityOption(
    val label: String,
    val badge: String
) {
    RES_1K("1K", "Fast"),
    RES_2K("2K", "HD"),
    RES_4K("4K", "Ultra")
}

enum class ImageStylePreset(
    val label: String,
    val promptSuffix: String
) {
    AUTO("ऑटो (Auto)", ""),
    CARTOON_3D("3D Cartoon", "Pixar and Disney inspired glossy 3D cartoon style, expressive character, soft volumetric studio lighting, ultra crisp 4K"),
    REALISTIC("Realistic", "ultra photorealistic 8K photography, natural lighting, razor sharp lens focus, authentic details"),
    ANIME("Anime", "vibrant modern Japanese anime film style, expressive lighting, Studio Makoto Shinkai sky, crisp cel shading"),
    CINEMATIC("Cinematic", "cinematic Hollywood movie still, dramatic rim lighting, anamorphic lens flare, rich color grading, 4K detail")
}

data class SampleShowcaseItem(
    val id: String,
    val title: String,
    val prompt: String,
    val style: ImageStylePreset,
    val aspect: ImageAspectOption,
    @DrawableRes val drawableRes: Int
)

data class GeneratedImageItem(
    val id: String = UUID.randomUUID().toString(),
    val prompt: String,
    val aspect: ImageAspectOption,
    val quality: ImageQualityOption,
    val bitmap: Bitmap,
    val createdAtMs: Long = System.currentTimeMillis()
)

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data class Loading(val elapsedSeconds: Int = 0) : ImageGenUiState
    data class Success(val item: GeneratedImageItem) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
}

enum class CameraMotion(val labelHi: String) {
    ZOOM_IN("ज़ूम इन (Zoom In)"),
    ZOOM_OUT("ज़ूम आउट (Zoom Out)"),
    PAN_LEFT("पैन लेफ्ट (Pan Left)"),
    PAN_RIGHT("पैन राइट (Pan Right)"),
    TILT_UP("टिल्ट अप (Tilt Up)")
}

data class StoryboardScenePlan(
    val sceneNumber: Int,
    val durationSeconds: Int,
    val cameraMotion: CameraMotion,
    val caption: String,
    val visualPrompt: String
)

data class StoryboardPlan(
    val title: String,
    val mood: String,
    val narrationScript: String,
    val scenes: List<StoryboardScenePlan>
)

data class VideoSceneFrame(
    val sceneNumber: Int,
    val durationSeconds: Int,
    val cameraMotion: CameraMotion,
    val caption: String,
    val visualPrompt: String,
    val bitmap: Bitmap? = null,
    val isGeneratingImage: Boolean = false,
    val imageError: String? = null
)

data class GeneratedVideoProject(
    val title: String,
    val mood: String,
    val narrationScript: String,
    val frames: List<VideoSceneFrame>
)

sealed interface VideoStudioUiState {
    data object Idle : VideoStudioUiState
    data class GeneratingPlan(val prompt: String) : VideoStudioUiState
    data class GeneratingFrames(
        val plan: StoryboardPlan,
        val completedFrames: Int,
        val totalFrames: Int
    ) : VideoStudioUiState
    data class Ready(val project: GeneratedVideoProject) : VideoStudioUiState
    data class Error(val message: String) : VideoStudioUiState
}

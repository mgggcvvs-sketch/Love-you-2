package com.example.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.model.CameraMotion
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ImageAspectOption
import com.example.model.ImageQualityOption
import com.example.model.StoryboardPlan
import com.example.model.StoryboardScenePlan
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicReference

private const val TAG = "LovGptAiRepo"
private const val FIREBASE_CHAT_MODEL = "gemini-3.8-flash"
private const val FIREBASE_IMAGE_MODEL = "gemini-nano-banana-2.1"
private const val DIRECT_TEXT_MODEL_PRIMARY = "gemini-3.8-flash"
private const val DIRECT_TEXT_MODEL_FALLBACK = "gemini-3.5-flash-lite"
private const val DIRECT_IMAGE_MODEL_PRIMARY = "gemini-nano-banana-2.1"
private const val DIRECT_IMAGE_MODEL_FALLBACK = "gemini-3.1-flash-lite-image"
private const val AI_TIMEOUT_MS = 90_000L

private const val GEMINI_LIVE_SYSTEM_PROMPT =
    "You are LovGPT2 Live Voice Assistant. Give clear, friendly, spoken-style answers in the user's language (Hindi, Hinglish, or English). Keep responses concise (2-4 crisp sentences unless asked for a full script) so they sound great when read aloud."

interface LovGptAiRepository {
    fun setCustomApiKey(apiKey: String?) {}

    fun streamChatReply(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String>

    fun streamLiveReply(
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String>

    suspend fun generateImage(
        prompt: String,
        aspect: ImageAspectOption,
        quality: ImageQualityOption
    ): Bitmap

    suspend fun generateStoryboardPlan(storyPrompt: String): StoryboardPlan

    suspend fun generateSceneFrame(visualPrompt: String): Bitmap

    suspend fun verifyApiKey(apiKey: String): Result<String> = Result.success(DIRECT_TEXT_MODEL_PRIMARY)
}

class FirebaseLovGptAiRepository : LovGptAiRepository {

    private val customApiKeyRef = AtomicReference("")

    override fun setCustomApiKey(apiKey: String?) {
        customApiKeyRef.set(apiKey?.trim().orEmpty())
    }

    private fun activeApiKey(): String = customApiKeyRef.get().trim()

    private val storyboardSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Catchy short title in the user's language"),
                "mood" to Schema.string(description = "Visual atmosphere and lighting style"),
                "narrationScript" to Schema.string(
                    description = "Engaging narrator voiceover or dialogue script matching the story language (Hindi/Hinglish/English)"
                ),
                "scenes" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "sceneNumber" to Schema.integer(description = "1-based index of scene"),
                            "durationSeconds" to Schema.integer(description = "Duration between 4 and 6 seconds"),
                            "cameraMotion" to Schema.enumeration(
                                values = listOf("ZOOM_IN", "ZOOM_OUT", "PAN_LEFT", "PAN_RIGHT", "TILT_UP"),
                                description = "Camera movement style for this shot"
                            ),
                            "caption" to Schema.string(
                                description = "Short punchy subtitle line (max 12 words) in the user's language"
                            ),
                            "visualPrompt" to Schema.string(
                                description = "Rich cinematic English image prompt describing subjects, action, lighting, and setting for this frame"
                            )
                        )
                    ),
                    description = "Exactly 3 sequential visual scenes telling the story"
                )
            )
        )
    }

    private val storyboardModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FIREBASE_CHAT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storyboardSchema
            },
            systemInstruction = content {
                text(
                    "You are LovGPT2 Video Director. Convert any user story or scene idea into a cohesive 3-scene visual storyboard with vivid cinematic visual prompts in English and engaging captions/narration in the user's language."
                )
            }
        )
    }

    private fun createChatModel(systemPrompt: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = FIREBASE_CHAT_MODEL,
            systemInstruction = content { text(systemPrompt) }
        )

    private fun createImageModel(
        aspect: ImageAspectOption,
        quality: ImageQualityOption
    ): GenerativeModel {
        val sdkAspect = when (aspect) {
            ImageAspectOption.SQUARE -> AspectRatio.SQUARE_1x1
            ImageAspectOption.LANDSCAPE -> AspectRatio.LANDSCAPE_16x9
            ImageAspectOption.PORTRAIT -> AspectRatio.PORTRAIT_9x16
            ImageAspectOption.CLASSIC -> AspectRatio.LANDSCAPE_4x3
            ImageAspectOption.TALL -> AspectRatio.PORTRAIT_3x4
        }
        val sdkSize = when (quality) {
            ImageQualityOption.RES_1K -> ImageSize.SIZE_1K
            ImageQualityOption.RES_2K -> ImageSize.SIZE_2K
            ImageQualityOption.RES_4K -> ImageSize.SIZE_4K
        }
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setAspectRatio(sdkAspect)
                .setImageSize(sdkSize)
                .build()
        }
        return Firebase.ai.generativeModel(
            modelName = FIREBASE_IMAGE_MODEL,
            generationConfig = config
        )
    }

    override fun streamChatReply(
        persona: ChatPersona,
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = streamTextInternal(
        systemPrompt = persona.systemPrompt,
        history = history,
        userPrompt = userPrompt
    )

    override fun streamLiveReply(
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = streamTextInternal(
        systemPrompt = GEMINI_LIVE_SYSTEM_PROMPT,
        history = history,
        userPrompt = userPrompt
    )

    private fun streamTextInternal(
        systemPrompt: String,
        history: List<ChatMessage>,
        userPrompt: String
    ): Flow<String> = flow {
        val cleanHistory = sanitizeAlternatingHistory(history)
        val apiKey = activeApiKey()
        if (apiKey.isNotEmpty()) {
            streamViaDirectApiKey(
                apiKey = apiKey,
                systemPrompt = systemPrompt,
                history = cleanHistory,
                userPrompt = userPrompt,
                emitChunk = { emit(it) }
            )
            return@flow
        }

        try {
            val chatHistory: List<Content> = cleanHistory.map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }
            val model = createChatModel(systemPrompt)
            val chat = model.startChat(history = chatHistory)
            var emittedAny = false

            withTimeout(AI_TIMEOUT_MS) {
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val chunkText = chunk.text
                    if (!chunkText.isNullOrEmpty()) {
                        emittedAny = true
                        emit(chunkText)
                    }
                }
            }

            // Fallback to non-streaming call if stream completed with empty payload
            if (!emittedAny) {
                val fallbackResp = withTimeout(AI_TIMEOUT_MS) {
                    model.generateContent(userPrompt)
                }
                val fallbackText = fallbackResp.text?.trim().orEmpty()
                if (fallbackText.isNotEmpty()) {
                    emit(fallbackText)
                } else {
                    throw IllegalStateException("AI से खाली जवाब मिला। कृपया प्रॉम्प्ट बदलकर पुनः प्रयास करें।")
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chat streaming timed out", e)
            throw IllegalStateException("जवाब मिलने में 90 सेकंड से अधिक समय लगा। कृपया पुनः प्रयास करें।", e)
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Chat quota exceeded", e)
            throw IllegalStateException("AI सेवा की सीमा पूरी हो गई है। कृपया थोड़ी देर बाद प्रयास करें या सेटिंग्स में अपनी Gemini API Key जोड़ें।", e)
        } catch (e: CancellationException) {
            if (!currentCoroutineContext().isActive) {
                throw e
            }
            Log.e(TAG, "Unexpected internal cancellation during chat", e)
            throw IllegalStateException("कनेक्शन बीच में रुक गया। कृपया पुनः प्रयास करें।", e)
        } catch (e: Exception) {
            Log.e(TAG, "Chat streaming failed", e)
            throw IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = false), e)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun generateImage(
        prompt: String,
        aspect: ImageAspectOption,
        quality: ImageQualityOption
    ): Bitmap = withContext(Dispatchers.IO) {
        val apiKey = activeApiKey()
        if (apiKey.isNotEmpty()) {
            return@withContext generateImageViaDirectApiKey(
                apiKey = apiKey,
                prompt = prompt,
                aspect = aspect
            )
        }

        try {
            val model = createImageModel(aspect, quality)
            val response = withTimeout(AI_TIMEOUT_MS) {
                model.generateContent(prompt)
            }
            val bitmap = response.candidates.firstOrNull()
                ?.content?.parts
                ?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
                ?.image
            bitmap ?: throw IllegalStateException("मॉडल से कोई इमेज प्राप्त नहीं हुई। कृपया प्रॉम्प्ट बदलकर पुनः प्रयास करें।")
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Image generation timed out", e)
            throw IllegalStateException("इमेज बनने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।", e)
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Image generation quota exceeded", e)
            throw IllegalStateException("इमेज जनरेशन की सीमा पूरी हो गई है। कृपया बाद में प्रयास करें या सेटिंग्स में अपनी Gemini API Key जोड़ें।", e)
        } catch (e: CancellationException) {
            if (!currentCoroutineContext().isActive) throw e
            throw IllegalStateException("इमेज रिक्वेस्ट बीच में रुक गई। कृपया पुनः प्रयास करें।", e)
        } catch (e: Exception) {
            Log.e(TAG, "Image generation failed", e)
            throw IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = false), e)
        }
    }

    override suspend fun generateStoryboardPlan(storyPrompt: String): StoryboardPlan =
        withContext(Dispatchers.IO) {
            val apiKey = activeApiKey()
            if (apiKey.isNotEmpty()) {
                return@withContext generateStoryboardViaDirectApiKey(
                    apiKey = apiKey,
                    storyPrompt = storyPrompt
                )
            }

            try {
                val response = withTimeout(AI_TIMEOUT_MS) {
                    storyboardModel.generateContent(
                        "Create a 3-scene cinematic storyboard and script for this video idea: $storyPrompt"
                    )
                }
                val rawJson = response.text
                    ?: throw IllegalStateException("स्टोरीबोर्ड तैयार नहीं हो सका। कृपया पुनः प्रयास करें।")
                parseStoryboardJson(rawJson, storyPrompt)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Storyboard plan timed out", e)
                throw IllegalStateException("स्टोरीबोर्ड बनने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।", e)
            } catch (e: QuotaExceededException) {
                Log.e(TAG, "Storyboard quota exceeded", e)
                throw IllegalStateException("AI सेवा की सीमा पूरी हो गई है। कृपया थोड़ी देर बाद प्रयास करें या सेटिंग्स में अपनी Gemini API Key जोड़ें।", e)
            } catch (e: CancellationException) {
                if (!currentCoroutineContext().isActive) throw e
                throw IllegalStateException("स्टोरीबोर्ड रिक्वेस्ट बीच में रुक गई। कृपया पुनः प्रयास करें।", e)
            } catch (e: Exception) {
                Log.e(TAG, "Storyboard generation failed", e)
                throw IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = false), e)
            }
        }

    override suspend fun generateSceneFrame(visualPrompt: String): Bitmap {
        return generateImage(
            prompt = "$visualPrompt, cinematic widescreen movie still, vivid lighting, high detail",
            aspect = ImageAspectOption.LANDSCAPE,
            quality = ImageQualityOption.RES_1K
        )
    }

    override suspend fun verifyApiKey(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        val trimmed = apiKey.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("कृपया पहले अपनी Gemini API Key दर्ज करें।"))
        }
        val payload = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", "Reply with OK")))
                    }
                )
            )
            put("generationConfig", JSONObject().put("maxOutputTokens", 8))
        }

        val modelsToTry = listOf(DIRECT_TEXT_MODEL_PRIMARY, DIRECT_TEXT_MODEL_FALLBACK)
        var lastError: Exception? = null
        for (modelName in modelsToTry) {
            try {
                withTimeout(25_000L) {
                    executeDirectGeminiRequest(
                        apiKey = trimmed,
                        modelName = modelName,
                        payload = payload
                    )
                }
                return@withContext Result.success(modelName)
            } catch (e: HttpApiException) {
                lastError = e
                if (e.statusCode != 404 && e.statusCode != 429) {
                    return@withContext Result.failure(
                        IllegalStateException(formatDirectApiError(e.statusCode, e.apiMessage), e)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                return@withContext Result.failure(
                    IllegalStateException("कनेक्शन जांचने में समय समाप्त हो गया। कृपया इंटरनेट जांचें।", e)
                )
            } catch (e: CancellationException) {
                if (!currentCoroutineContext().isActive) throw e
                return@withContext Result.failure(
                    IllegalStateException("जांच बीच में रुक गई। कृपया पुनः प्रयास करें।", e)
                )
            } catch (e: Exception) {
                lastError = e
                return@withContext Result.failure(
                    IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = true), e)
                )
            }
        }
        val finalMsg = when (val err = lastError) {
            is HttpApiException -> formatDirectApiError(err.statusCode, err.apiMessage)
            else -> formatFriendlyHindiError(err ?: IllegalStateException("API त्रुटि"), hasCustomKey = true)
        }
        Result.failure(IllegalStateException(finalMsg, lastError))
    }

    // --- Direct Gemini REST API (when user provides their own Gemini API Key in Settings) ---

    private suspend fun streamViaDirectApiKey(
        apiKey: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        userPrompt: String,
        emitChunk: suspend (String) -> Unit
    ) {
        val payload = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemPrompt))
                )
            )
            val contents = JSONArray()
            history.filter { it.text.isNotBlank() && !it.isStreaming }
                .takeLast(12)
                .forEach { msg ->
                    contents.put(
                        JSONObject().apply {
                            put("role", if (msg.isUser) "user" else "model")
                            put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                        }
                    )
                }
            contents.put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                }
            )
            put("contents", contents)
        }

        val modelsToTry = listOf(DIRECT_TEXT_MODEL_PRIMARY, DIRECT_TEXT_MODEL_FALLBACK)
        var lastError: Exception? = null

        for (modelName in modelsToTry) {
            try {
                var emittedAny = false
                withTimeout(AI_TIMEOUT_MS) {
                    executeDirectGeminiStreamRequest(
                        apiKey = apiKey,
                        modelName = modelName,
                        payload = payload,
                        onTextChunk = { piece ->
                            if (piece.isNotEmpty()) {
                                emittedAny = true
                                emitChunk(piece)
                            }
                        }
                    )
                }
                if (emittedAny) return

                // Fallback to unary call if SSE closed without chunks
                val responseText = withTimeout(AI_TIMEOUT_MS) {
                    executeDirectGeminiRequest(
                        apiKey = apiKey,
                        modelName = modelName,
                        payload = payload
                    )
                }
                val text = extractTextFromGeminiJson(responseText)
                if (text.isNotBlank()) {
                    emitChunk(text)
                    return
                }
                lastError = IllegalStateException("Gemini API से खाली जवाब मिला।")
            } catch (e: HttpApiException) {
                lastError = e
                // Fall back to secondary model on 404 (unavailable) or 429 (quota on primary model)
                if (e.statusCode != 404 && e.statusCode != 429) {
                    throw IllegalStateException(formatDirectApiError(e.statusCode, e.apiMessage), e)
                }
            } catch (e: TimeoutCancellationException) {
                throw IllegalStateException("Gemini API से जवाब मिलने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।", e)
            } catch (e: CancellationException) {
                if (!currentCoroutineContext().isActive) throw e
                throw IllegalStateException("रिक्वेस्ट बीच में रुक गई। कृपया पुनः प्रयास करें।", e)
            } catch (e: Exception) {
                lastError = e
                throw IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = true), e)
            }
        }
        throw IllegalStateException(
            formatFriendlyHindiError(lastError ?: IllegalStateException("API त्रुटि"), hasCustomKey = true),
            lastError
        )
    }

    private suspend fun generateStoryboardViaDirectApiKey(
        apiKey: String,
        storyPrompt: String
    ): StoryboardPlan {
        val jsonInstruction = """
            You are LovGPT2 Video Director. Convert the user's video idea into a JSON object ONLY (no markdown fences) with this exact schema:
            {
              "title": "short catchy title in user's language",
              "mood": "visual mood and lighting style",
              "narrationScript": "engaging Hindi/Hinglish/English voiceover script matching the user's language",
              "scenes": [
                {
                  "sceneNumber": 1,
                  "durationSeconds": 4,
                  "cameraMotion": "ZOOM_IN",
                  "caption": "short subtitle in user's language (max 12 words)",
                  "visualPrompt": "vivid cinematic English image prompt"
                }
              ]
            }
            Generate exactly 3 scenes. cameraMotion must be one of: ZOOM_IN, ZOOM_OUT, PAN_LEFT, PAN_RIGHT, TILT_UP.
        """.trimIndent()

        val payload = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", jsonInstruction)))
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().put(
                                JSONObject().put(
                                    "text",
                                    "Create a 3-scene cinematic storyboard and script for this video idea: $storyPrompt"
                                )
                            )
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().put("responseMimeType", "application/json")
            )
        }

        val modelsToTry = listOf(DIRECT_TEXT_MODEL_PRIMARY, DIRECT_TEXT_MODEL_FALLBACK)
        var lastError: Exception? = null
        for (modelName in modelsToTry) {
            try {
                val rawResponse = withTimeout(AI_TIMEOUT_MS) {
                    executeDirectGeminiRequest(
                        apiKey = apiKey,
                        modelName = modelName,
                        payload = payload
                    )
                }
                val text = extractTextFromGeminiJson(rawResponse)
                return parseStoryboardJson(text, storyPrompt)
            } catch (e: HttpApiException) {
                lastError = e
                if (e.statusCode != 404 && e.statusCode != 429) {
                    throw IllegalStateException(formatDirectApiError(e.statusCode, e.apiMessage), e)
                }
            } catch (e: TimeoutCancellationException) {
                throw IllegalStateException("स्टोरीबोर्ड बनने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।", e)
            } catch (e: CancellationException) {
                if (!currentCoroutineContext().isActive) throw e
                throw IllegalStateException("स्टोरीबोर्ड रिक्वेस्ट बीच में रुक गई। कृपया पुनः प्रयास करें।", e)
            } catch (e: Exception) {
                lastError = e
                throw IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = true), e)
            }
        }
        throw IllegalStateException(
            formatFriendlyHindiError(lastError ?: IllegalStateException("स्टोरीबोर्ड त्रुटि"), hasCustomKey = true),
            lastError
        )
    }

    private suspend fun generateImageViaDirectApiKey(
        apiKey: String,
        prompt: String,
        aspect: ImageAspectOption
    ): Bitmap {
        val enrichedPrompt = "$prompt (aspect ratio ${aspect.label})"
        val payload = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", enrichedPrompt)))
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().put(
                    "responseModalities",
                    JSONArray().put("TEXT").put("IMAGE")
                )
            )
        }

        val modelsToTry = listOf(DIRECT_IMAGE_MODEL_PRIMARY, DIRECT_IMAGE_MODEL_FALLBACK)
        var lastError: Exception? = null

        for (modelName in modelsToTry) {
            try {
                val rawResponse = withTimeout(AI_TIMEOUT_MS) {
                    executeDirectGeminiRequest(
                        apiKey = apiKey,
                        modelName = modelName,
                        payload = payload
                    )
                }
                val bitmap = extractBitmapFromGeminiJson(rawResponse)
                if (bitmap != null) return bitmap
                lastError = IllegalStateException("इमेज मॉडल से फोटो डेटा नहीं मिला।")
            } catch (e: HttpApiException) {
                lastError = e
                if (e.statusCode != 404 && e.statusCode != 429) {
                    throw IllegalStateException(formatDirectApiError(e.statusCode, e.apiMessage), e)
                }
            } catch (e: TimeoutCancellationException) {
                throw IllegalStateException("इमेज बनने में समय समाप्त हो गया। कृपया पुनः प्रयास करें।", e)
            } catch (e: CancellationException) {
                if (!currentCoroutineContext().isActive) throw e
                throw IllegalStateException("इमेज रिक्वेस्ट बीच में रुक गई। कृपया पुनः प्रयास करें।", e)
            } catch (e: Exception) {
                lastError = e
                throw IllegalStateException(formatFriendlyHindiError(e, hasCustomKey = true), e)
            }
        }
        throw IllegalStateException(
            formatFriendlyHindiError(lastError ?: IllegalStateException("इमेज जनरेशन विफल रहा।"), hasCustomKey = true),
            lastError
        )
    }

    private suspend fun executeDirectGeminiStreamRequest(
        apiKey: String,
        modelName: String,
        payload: JSONObject,
        onTextChunk: suspend (String) -> Unit
    ) {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$modelName:streamGenerateContent?alt=sse&key=$encodedKey"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 80_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "text/event-stream")
        }
        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                val body = connection.errorStream?.let { input ->
                    BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
                }.orEmpty()
                val apiMsg = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
                }.getOrDefault(body.take(200))
                throw HttpApiException(code, apiMsg.ifBlank { "HTTP $code" })
            }
            BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { reader ->
                var line = reader.readLine()
                while (line != null && currentCoroutineContext().isActive) {
                    val trimmed = line.trim()
                    if (trimmed.startsWith("data:")) {
                        val jsonPart = trimmed.removePrefix("data:").trim()
                        if (jsonPart.isNotEmpty() && jsonPart != "[DONE]") {
                            val chunkText = runCatching { extractRawChunkTextFromGeminiJson(jsonPart) }.getOrDefault("")
                            if (chunkText.isNotEmpty()) {
                                onTextChunk(chunkText)
                            }
                        }
                    }
                    line = reader.readLine()
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun executeDirectGeminiRequest(
        apiKey: String,
        modelName: String,
        payload: JSONObject
    ): String {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$encodedKey"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 80_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.let { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                val apiMsg = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
                }.getOrDefault(body.take(200))
                throw HttpApiException(code, apiMsg.ifBlank { "HTTP $code" })
            }
            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun extractRawChunkTextFromGeminiJson(rawResponse: String): String {
        val root = JSONObject(rawResponse)
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val parts = candidates.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
            if (partText.isNotEmpty()) sb.append(partText)
        }
        return sb.toString()
    }

    private fun extractTextFromGeminiJson(rawResponse: String): String =
        extractRawChunkTextFromGeminiJson(rawResponse).trim()

    private fun extractBitmapFromGeminiJson(rawResponse: String): Bitmap? {
        val root = JSONObject(rawResponse)
        val candidates = root.optJSONArray("candidates") ?: return null
        for (c in 0 until candidates.length()) {
            val parts = candidates.optJSONObject(c)
                ?.optJSONObject("content")
                ?.optJSONArray("parts") ?: continue
            for (p in 0 until parts.length()) {
                val part = parts.optJSONObject(p) ?: continue
                val inlineData = part.optJSONObject("inlineData")
                    ?: part.optJSONObject("inline_data")
                    ?: continue
                val b64 = inlineData.optString("data", "")
                if (b64.isNotBlank()) {
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bitmap != null) return bitmap
                }
            }
        }
        return null
    }

    private fun parseStoryboardJson(rawText: String, fallbackPrompt: String): StoryboardPlan {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val jsonStart = cleaned.indexOf('{')
        val jsonEnd = cleaned.lastIndexOf('}')
        val jsonSlice = if (jsonStart >= 0 && jsonEnd > jsonStart) {
            cleaned.substring(jsonStart, jsonEnd + 1)
        } else {
            cleaned
        }

        val root = JSONObject(jsonSlice)
        val title = root.optString("title", "LovGPT2 Studio Scene").ifBlank { "LovGPT2 Studio Scene" }
        val mood = root.optString("mood", "Cinematic Vibrant").ifBlank { "Cinematic Vibrant" }
        val narration = root.optString("narrationScript", "")
        val scenesJson = root.optJSONArray("scenes")
            ?: throw IllegalStateException("स्टोरीबोर्ड में सीन डेटा नहीं मिला। कृपया पुनः प्रयास करें।")

        val scenes = (0 until scenesJson.length()).take(3).map { index ->
            val item = scenesJson.getJSONObject(index)
            val motionName = item.optString("cameraMotion", "ZOOM_IN")
            val motion = runCatching { CameraMotion.valueOf(motionName) }
                .getOrDefault(CameraMotion.ZOOM_IN)
            StoryboardScenePlan(
                sceneNumber = item.optInt("sceneNumber", index + 1),
                durationSeconds = item.optInt("durationSeconds", 4).coerceIn(3, 7),
                cameraMotion = motion,
                caption = item.optString("caption", "सीन ${index + 1}"),
                visualPrompt = item.optString("visualPrompt", fallbackPrompt)
            )
        }
        if (scenes.isEmpty()) {
            throw IllegalStateException("कोई वीडियो सीन जनरेट नहीं हुआ। कृपया पुनः प्रयास करें।")
        }
        return StoryboardPlan(
            title = title,
            mood = mood,
            narrationScript = narration,
            scenes = scenes
        )
    }

    private fun formatDirectApiError(statusCode: Int, apiMessage: String): String {
        val lower = apiMessage.lowercase()
        return when {
            statusCode == 400 && (lower.contains("api key") || lower.contains("invalid")) ->
                "आपकी Gemini API Key गलत या अमान्य है। कृपया 'सेटिंग्स' में जाकर सही API Key सेव करें। ($apiMessage)"
            statusCode == 403 ->
                "API Key को इस मॉडल की अनुमति नहीं है। कृपया Google AI Studio में API Key जांचें। ($apiMessage)"
            statusCode == 429 ->
                "फ्री API कोटा/रेट लिमिट पूरी हो गई है। कृपया 1 मिनट बाद पुनः प्रयास करें। ($apiMessage)"
            statusCode >= 500 ->
                "Google AI सर्वर अभी व्यस्त है (HTTP $statusCode)। कृपया पुनः प्रयास करें।"
            else ->
                "AI त्रुटि (HTTP $statusCode): $apiMessage"
        }
    }

    private fun formatFriendlyHindiError(e: Exception, hasCustomKey: Boolean): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        val lower = raw.lowercase()
        return when {
            lower.contains("app check") || lower.contains("appcheck") || lower.contains("attestation") ->
                if (!hasCustomKey) {
                    "Firebase App Check सत्यापन विफल रहा ($raw)। APK में सीधे चलाने के लिए कृपया नीचे 'सेटिंग्स' टैब में अपनी Gemini API Key सेव करें या पुनः प्रयास करें।"
                } else {
                    "सत्यापन त्रुटि: $raw"
                }
            lower.contains("unable to resolve host") || lower.contains("failed to connect") || lower.contains("network") ->
                "इंटरनेट कनेक्शन में समस्या है। कृपया नेटवर्क जांचें और पुनः प्रयास करें। ($raw)"
            lower.contains("quota") || lower.contains("429") || lower.contains("resource_exhausted") ->
                "AI सेवा की सीमा पूरी हो गई है। कृपया थोड़ी देर बाद पुनः प्रयास करें। ($raw)"
            raw.isNotBlank() ->
                "AI त्रुटि: $raw"
            else ->
                "AI अनुरोध विफल रहा। कृपया पुनः प्रयास करें।"
        }
    }

    private fun sanitizeAlternatingHistory(rawHistory: List<ChatMessage>): List<ChatMessage> {
        val filtered = rawHistory
            .filter { it.id != "welcome-msg" && !it.isStreaming && it.text.isNotBlank() }
            .takeLast(14)
        val result = mutableListOf<ChatMessage>()
        for (msg in filtered) {
            // History must start with a user message
            if (result.isEmpty() && !msg.isUser) continue
            val last = result.lastOrNull()
            if (last != null && last.isUser == msg.isUser) {
                // Merge consecutive same-role entries to preserve strict user/model alternation
                result[result.lastIndex] = last.copy(text = "${last.text}\n${msg.text}")
            } else {
                result.add(msg)
            }
        }
        // History before a new user prompt must end on a model reply
        while (result.isNotEmpty() && result.last().isUser) {
            result.removeAt(result.lastIndex)
        }
        return result
    }

    private class HttpApiException(
        val statusCode: Int,
        val apiMessage: String
    ) : Exception("HTTP $statusCode: $apiMessage")
}

package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ChatSession
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.studioDataStore by preferencesDataStore(name = "lovgpt2_studio_prefs")

private const val CURRENT_SCHEMA_VERSION = 3

data class RestoredStudioState(
    val messages: List<ChatMessage>,
    val persona: ChatPersona,
    val isVoiceEnabled: Boolean,
    val geminiApiKey: String = "",
    val chatHistory: List<ChatSession> = emptyList()
)

interface ChatPersistence {
    suspend fun loadState(): RestoredStudioState?
    suspend fun saveMessages(messages: List<ChatMessage>)
    suspend fun saveChatHistory(sessions: List<ChatSession>)
    suspend fun savePersona(persona: ChatPersona)
    suspend fun saveVoiceEnabled(enabled: Boolean)
    suspend fun saveGeminiApiKey(apiKey: String)
    suspend fun clearMessages()
    suspend fun clearChatHistory()
    suspend fun clearAll()
}

class InMemoryChatPersistence : ChatPersistence {
    private var savedMessages: List<ChatMessage> = emptyList()
    private var savedHistory: List<ChatSession> = emptyList()
    private var savedPersona: ChatPersona = ChatPersona.SUPER_AI
    private var voiceEnabled: Boolean = false
    private var savedApiKey: String = ""

    override suspend fun loadState(): RestoredStudioState? {
        if (savedMessages.isEmpty() &&
            savedHistory.isEmpty() &&
            savedPersona == ChatPersona.SUPER_AI &&
            !voiceEnabled &&
            savedApiKey.isEmpty()
        ) {
            return null
        }
        return RestoredStudioState(
            messages = savedMessages,
            persona = savedPersona,
            isVoiceEnabled = voiceEnabled,
            geminiApiKey = savedApiKey,
            chatHistory = savedHistory
        )
    }

    override suspend fun saveMessages(messages: List<ChatMessage>) {
        savedMessages = messages
    }

    override suspend fun saveChatHistory(sessions: List<ChatSession>) {
        savedHistory = sessions
    }

    override suspend fun savePersona(persona: ChatPersona) {
        savedPersona = persona
    }

    override suspend fun saveVoiceEnabled(enabled: Boolean) {
        voiceEnabled = enabled
    }

    override suspend fun saveGeminiApiKey(apiKey: String) {
        savedApiKey = apiKey.trim()
    }

    override suspend fun clearMessages() {
        savedMessages = emptyList()
    }

    override suspend fun clearChatHistory() {
        savedHistory = emptyList()
    }

    override suspend fun clearAll() {
        savedMessages = emptyList()
        savedHistory = emptyList()
        savedPersona = ChatPersona.SUPER_AI
        voiceEnabled = false
        savedApiKey = ""
    }
}

class DataStoreChatPersistence(context: Context) : ChatPersistence {
    private val appContext = context.applicationContext

    private object Keys {
        val SCHEMA_VERSION = intPreferencesKey("schema_version")
        val MESSAGES_JSON = stringPreferencesKey("chat_messages_json")
        val CHAT_HISTORY_JSON = stringPreferencesKey("chat_history_sessions_json")
        val SELECTED_PERSONA = stringPreferencesKey("selected_persona")
        val VOICE_ENABLED = booleanPreferencesKey("video_voice_enabled")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
    }

    override suspend fun loadState(): RestoredStudioState? = runCatching {
        migrateIfNeeded()
        val prefs = appContext.studioDataStore.data.first()
        val personaName = prefs[Keys.SELECTED_PERSONA] ?: ChatPersona.SUPER_AI.name
        val persona = runCatching { ChatPersona.valueOf(personaName) }
            .getOrDefault(ChatPersona.SUPER_AI)
        val voice = prefs[Keys.VOICE_ENABLED] ?: false
        val apiKey = prefs[Keys.GEMINI_API_KEY]?.trim().orEmpty()
        val parsedMessages = parseMessagesJson(prefs[Keys.MESSAGES_JSON])
        val parsedHistory = parseHistoryJson(prefs[Keys.CHAT_HISTORY_JSON])

        RestoredStudioState(
            messages = parsedMessages,
            persona = persona,
            isVoiceEnabled = voice,
            geminiApiKey = apiKey,
            chatHistory = parsedHistory
        )
    }.getOrNull()

    private suspend fun migrateIfNeeded() {
        appContext.studioDataStore.edit { prefs ->
            val storedVersion = prefs[Keys.SCHEMA_VERSION] ?: 0
            if (storedVersion < CURRENT_SCHEMA_VERSION) {
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
            }
        }
    }

    override suspend fun saveMessages(messages: List<ChatMessage>) {
        val jsonArray = encodeMessagesJson(messages)
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
                prefs[Keys.MESSAGES_JSON] = jsonArray.toString()
            }
        }
    }

    override suspend fun saveChatHistory(sessions: List<ChatSession>) {
        val arr = JSONArray()
        sessions.take(30).forEach { session ->
            arr.put(
                JSONObject().apply {
                    put("id", session.id)
                    put("title", session.title)
                    put("persona", session.persona.name)
                    put("updatedAtMs", session.updatedAtMs)
                    put("messages", encodeMessagesJson(session.messages))
                }
            )
        }
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
                prefs[Keys.CHAT_HISTORY_JSON] = arr.toString()
            }
        }
    }

    override suspend fun savePersona(persona: ChatPersona) {
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
                prefs[Keys.SELECTED_PERSONA] = persona.name
            }
        }
    }

    override suspend fun saveVoiceEnabled(enabled: Boolean) {
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
                prefs[Keys.VOICE_ENABLED] = enabled
            }
        }
    }

    override suspend fun saveGeminiApiKey(apiKey: String) {
        val trimmed = apiKey.trim()
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
                if (trimmed.isEmpty()) {
                    prefs.remove(Keys.GEMINI_API_KEY)
                } else {
                    prefs[Keys.GEMINI_API_KEY] = trimmed
                }
            }
        }
    }

    override suspend fun clearMessages() {
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs.remove(Keys.MESSAGES_JSON)
            }
        }
    }

    override suspend fun clearChatHistory() {
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs.remove(Keys.CHAT_HISTORY_JSON)
                prefs.remove(Keys.MESSAGES_JSON)
            }
        }
    }

    override suspend fun clearAll() {
        runCatching {
            appContext.studioDataStore.edit { prefs ->
                prefs.clear()
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
            }
        }
    }

    private fun encodeMessagesJson(messages: List<ChatMessage>): JSONArray {
        val toPersist = messages
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(40)
        val jsonArray = JSONArray()
        toPersist.forEach { msg ->
            jsonArray.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("isUser", msg.isUser)
                    put("text", msg.text)
                    put("timestampMs", msg.timestampMs)
                }
            )
        }
        return jsonArray
    }

    private fun parseMessagesJson(rawJson: String?): List<ChatMessage> {
        if (rawJson.isNullOrBlank()) return emptyList()
        val array = JSONArray(rawJson)
        return parseMessagesArray(array)
    }

    private fun parseMessagesArray(array: JSONArray): List<ChatMessage> {
        return (0 until array.length()).mapNotNull { idx ->
            val obj = array.optJSONObject(idx) ?: return@mapNotNull null
            val text = obj.optString("text", "")
            if (text.isBlank()) return@mapNotNull null
            ChatMessage(
                id = obj.optString("id", "restored-$idx"),
                isUser = obj.optBoolean("isUser", false),
                text = text,
                isStreaming = false,
                timestampMs = obj.optLong("timestampMs", System.currentTimeMillis())
            )
        }
    }

    private fun parseHistoryJson(rawJson: String?): List<ChatSession> {
        if (rawJson.isNullOrBlank()) return emptyList()
        val array = JSONArray(rawJson)
        return (0 until array.length()).mapNotNull { idx ->
            val obj = array.optJSONObject(idx) ?: return@mapNotNull null
            val msgsArr = obj.optJSONArray("messages") ?: return@mapNotNull null
            val msgs = parseMessagesArray(msgsArr)
            if (msgs.isEmpty()) return@mapNotNull null
            val personaName = obj.optString("persona", ChatPersona.SUPER_AI.name)
            val persona = runCatching { ChatPersona.valueOf(personaName) }
                .getOrDefault(ChatPersona.SUPER_AI)
            ChatSession(
                id = obj.optString("id", "session-$idx"),
                title = obj.optString("title", "चैट #${idx + 1}"),
                persona = persona,
                messages = msgs,
                updatedAtMs = obj.optLong("updatedAtMs", System.currentTimeMillis())
            )
        }
    }
}

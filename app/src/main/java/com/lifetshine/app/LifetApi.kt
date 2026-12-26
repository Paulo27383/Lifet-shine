package com.lifetshine.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LifetApi(context: Context) {
    private val masterKey = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
    private val prefs = EncryptedSharedPreferences.create(
        context, "lifet_api_session", masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    private val baseUrl = BuildConfig.API_BASE_URL.trim().trimEnd('/')
    val isConfigured: Boolean get() = baseUrl.startsWith("https://")
    val isLoggedIn: Boolean get() = !prefs.getString("access_token", null).isNullOrBlank()
    val savedUserName: String get() = prefs.getString("display_name", "") ?: ""

    private suspend fun request(method: String, path: String, payload: JSONObject? = null, authenticated: Boolean = true, allowRefresh: Boolean = true): JSONObject =
        withContext(Dispatchers.IO) {
            if (!isConfigured) throw ApiException("O servidor ainda não está configurado nesta versão.")
            val connection = (URL(baseUrl + "/v1" + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Accept", "application/json")
                if (payload != null) setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (authenticated) prefs.getString("access_token", null)?.let {
                    setRequestProperty("Authorization", "Bearer " + it)
                }
                doInput = true
                if (payload != null) {
                    doOutput = true
                    outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                }
            }
            try {
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                val result = if (raw.isBlank()) JSONObject() else JSONObject(raw)
                if (code !in 200..299) {
                    if (code == 401 && authenticated && allowRefresh) {
                        val refresh = prefs.getString("refresh_token", null)
                        if (!refresh.isNullOrBlank()) {
                            try {
                                val renewed = request("POST", "/auth/refresh", JSONObject().put("refresh_token", refresh), authenticated = false, allowRefresh = false)
                                saveSession(renewed)
                            } catch (_: Exception) { clearSession() }
                            if (!prefs.getString("access_token", null).isNullOrBlank()) {
                                return@withContext request(method, path, payload, authenticated = true, allowRefresh = false)
                            }
                        } else clearSession()
                    }
                    val detail = result.optJSONObject("error")?.optString("message").orEmpty()
                    throw ApiException(if (detail.isBlank()) "Falha de comunicação ($code)." else detail)
                }
                result
            } finally {
                connection.disconnect()
            }
        }

    private fun saveSession(result: JSONObject) {
        val user = result.optJSONObject("user") ?: JSONObject()
        prefs.edit()
            .putString("access_token", result.optString("access_token"))
            .putString("refresh_token", result.optString("refresh_token"))
            .putString("display_name", user.optString("display_name"))
            .putString("username", user.optString("username"))
            .putString("user_id", user.optString("id"))
            .apply()
    }

    fun clearSession() { prefs.edit().clear().apply() }

    suspend fun register(name: String, username: String, email: String, password: String) {
        val result = request("POST", "/auth/register", JSONObject()
            .put("display_name", name).put("username", username)
            .put("email", email).put("password", password), authenticated = false)
        saveSession(result)
    }

    suspend fun login(identity: String, password: String) {
        val result = request("POST", "/auth/login", JSONObject()
            .put("identity", identity).put("password", password), authenticated = false)
        saveSession(result)
    }

    suspend fun me(): JSONObject = request("GET", "/me")
    suspend fun updateProfile(name: String, bio: String): JSONObject =
        request("POST", "/me/profile", JSONObject().put("display_name", name).put("bio", bio))
    suspend fun createPost(body: String): JSONObject =
        request("POST", "/posts", JSONObject().put("body", body).put("visibility", "public"))
    suspend fun feed(): JSONArray = request("GET", "/feed").optJSONArray("items") ?: JSONArray()
    suspend fun searchUsers(query: String): JSONArray =
        request("GET", "/users/search?q=" + java.net.URLEncoder.encode(query, "UTF-8")).optJSONArray("items") ?: JSONArray()
    suspend fun sendFriendRequest(userId: String): JSONObject =
        request("POST", "/friend-requests", JSONObject().put("user_id", userId))
    fun setActiveConversationId(id: String) { prefs.edit().putString("active_conversation_id", id).apply() }
    fun activeConversationId(): String = prefs.getString("active_conversation_id", "") ?: ""
    suspend fun conversations(): JSONArray = request("GET", "/conversations").optJSONArray("items") ?: JSONArray()
    suspend fun startConversation(userId: String): String =
        request("POST", "/conversations", JSONObject().put("user_id", userId)).optString("conversation_id")
    suspend fun messages(conversationId: String): JSONArray =
        request("GET", "/conversations/" + conversationId + "/messages").optJSONArray("items") ?: JSONArray()
    suspend fun sendMessage(conversationId: String, body: String): JSONObject =
        request("POST", "/conversations/" + conversationId + "/messages", JSONObject().put("body", body))
    suspend fun notifications(): JSONArray = request("GET", "/notifications").optJSONArray("items") ?: JSONArray()
    suspend fun markNotificationRead(id: String) {
        request("POST", "/notifications/" + id + "/read", JSONObject())
    }

    suspend fun logout() {
        try { request("POST", "/auth/logout", JSONObject()) } finally { clearSession() }
    }
}

class ApiException(message: String) : Exception(message)

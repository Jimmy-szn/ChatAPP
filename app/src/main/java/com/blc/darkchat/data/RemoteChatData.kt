package com.blc.darkchat.data

import android.content.Context
import com.blc.darkchat.AppConfig
import com.blc.darkchat.util.AuthManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaTypeOrNull

data class User(
    val id: String,
    val email: String,
    val username: String
)

// Fetch all users from backend
suspend fun fetchUsers(context: Context): List<User> = withContext(Dispatchers.IO) {
    val token = AuthManager.getToken(context)
    val client = OkHttpClient()
    val url = "${AppConfig.BACKEND_URL}users"
    println("fetchUsers GET: $url")
    val request = Request.Builder()
        .url(url)
        .addHeader("Authorization", "Bearer $token")
        .get()
        .build()
    val users = mutableListOf<User>()
    try {
        val response = client.newCall(request).execute()
        val code = response.code
        val body = response.body?.string() ?: "[NO BODY]"
        println("fetchUsers response code: $code")
        println("fetchUsers response body: $body")
        if (response.isSuccessful) {
            val arr = JSONArray(body)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                users.add(User(
                    id = obj.optString("id"),
                    email = obj.optString("email"),
                    username = obj.optString("username")
                ))
            }
        } else {
            println("fetchUsers error: HTTP ${code} - ${response.message}")
        }
    } catch (e: Exception) {
        println("fetchUsers exception: ${e}")
    }
    users
}

// Helper to extract user ID from JWT
fun extractUserIdFromJwt(token: String): String? {
    val parts = token.split(".")
    if (parts.size < 2) return null
    val payload = android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE)
    val json = JSONObject(String(payload))
    return json.optString("id")
}

// Data model for messages
data class Message(
    val id: String,
    val fromId: String,
    val toId: String,
    val content: String, // This will be plaintext after decryption
    val createdAt: String,
    val fromUsername: String?,
    val toUsername: String?
)

// Decrypt a message using backend
suspend fun decryptMessage(context: Context, messageId: String): String? = withContext(Dispatchers.IO) {
    val token = AuthManager.getToken(context)
    val client = OkHttpClient()
    val json = JSONObject()
    json.put("message_id", messageId)
    val body = okhttp3.RequestBody.create("application/json".toMediaTypeOrNull(), json.toString())
    val url = "${AppConfig.BACKEND_URL}decrypt"
    val request = Request.Builder()
        .url(url)
        .addHeader("Authorization", "Bearer $token")
        .post(body)
        .build()
    try {
        val response = client.newCall(request).execute()
        val code = response.code
        val respBody = response.body?.string() ?: "[NO BODY]"
        println("decryptMessage response code: $code")
        println("decryptMessage response body: $respBody")
        if (response.isSuccessful) {
            val obj = JSONObject(respBody)
            return@withContext obj.optString("plaintext")
        }
    } catch (e: Exception) {
        println("decryptMessage exception: ${e}")
    }
    null
}

// Fetch messages between two users and decrypt each message
suspend fun fetchMessages(context: Context, fromId: String, toId: String): List<Message> = withContext(Dispatchers.IO) {
    val token = AuthManager.getToken(context)
    val client = OkHttpClient()
    val queryParams = mutableListOf<String>()
    if (fromId.isNotEmpty()) queryParams.add("from_id=$fromId")
    if (toId.isNotEmpty()) queryParams.add("to_id=$toId")
    val queryString = if (queryParams.isNotEmpty()) "?" + queryParams.joinToString("&") else ""
    val url = "${AppConfig.BACKEND_URL}messages$queryString"
    println("fetchMessages GET: $url")
    val request = Request.Builder()
        .url(url)
        .addHeader("Authorization", "Bearer $token")
        .get()
        .build()
    val messages = mutableListOf<Message>()
    try {
        val response = client.newCall(request).execute()
        val code = response.code
        val body = response.body?.string() ?: "[NO BODY]"
        println("fetchMessages response code: $code")
        println("fetchMessages response body: $body")
        if (response.isSuccessful) {
            val arr = JSONArray(body)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val messageId = obj.optString("id")
                // Decrypt the message content using backend
                val plaintext = decryptMessage(context, messageId) ?: obj.optString("content")
                messages.add(Message(
                    id = messageId,
                    fromId = obj.optString("from_id"),
                    toId = obj.optString("to_id"),
                    content = plaintext,
                    createdAt = obj.optString("created_at"),
                    fromUsername = obj.optString("from_username"),
                    toUsername = obj.optString("to_username")
                ))
            }
        } else {
            println("fetchMessages error: HTTP ${code} - ${response.message}")
        }
    } catch (e: Exception) {
        println("fetchMessages exception: ${e}")
    }
    messages
}

// Send a message to another user
suspend fun sendMessage(context: Context, toEmail: String, content: String): Boolean = withContext(Dispatchers.IO) {
    val token = AuthManager.getToken(context)
    println("sendMessage token: $token")
    println("sendMessage to_email: $toEmail")
    println("sendMessage content: $content")
    val client = OkHttpClient()
    val json = JSONObject()
    json.put("action", "send")
    json.put("to_email", toEmail)
    json.put("content", content)
    val body = okhttp3.RequestBody.create("application/json".toMediaTypeOrNull(), json.toString())
    val request = Request.Builder()
        .url("${AppConfig.BACKEND_URL}messages")
        .addHeader("Authorization", "Bearer $token")
        .post(body)
        .build()
    val response = client.newCall(request).execute()
    val code = response.code
    val respBody = response.body?.string() ?: "[NO BODY]"
    println("sendMessage response code: $code")
    println("sendMessage response body: $respBody")
    response.isSuccessful
}
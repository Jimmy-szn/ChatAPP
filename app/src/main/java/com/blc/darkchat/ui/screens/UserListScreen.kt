package com.blc.darkchat.ui.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.navigation.NavController
import com.blc.darkchat.data.fetchMessages
import com.blc.darkchat.data.fetchUsers
import com.blc.darkchat.data.User

@Composable
fun UserListScreen(navController: NavController, onUserSelected: (String) -> Unit) {
    val context = LocalContext.current
    fun logout() {
        com.blc.darkchat.util.AuthManager.clearToken(context)
        navController.navigate("auth") {
            popUpTo("users") { inclusive = true }
        }
    }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var lastMessages by remember { mutableStateOf<Map<String, Triple<String, String, String>>>(emptyMap()) }
    fun getUserImageById(userId: String): Int {
        return when (userId) {
            "1" -> com.blc.darkchat.R.drawable.ann
            "2" -> com.blc.darkchat.R.drawable.janet
            "3" -> com.blc.darkchat.R.drawable.jason
            "4" -> com.blc.darkchat.R.drawable.nicolas
            "5" -> com.blc.darkchat.R.drawable.carol
            else -> com.blc.darkchat.R.drawable.janet
        }
    }

    LaunchedEffect(Unit) {
        try {
            // Fetch all users from backend
            val fetchedUsers = fetchUsers(context)
            println("UserListScreen users: $fetchedUsers")
            users = fetchedUsers
            // Get current user id from token
            val token = com.blc.darkchat.util.AuthManager.getToken(context)
            val myId = com.blc.darkchat.data.extractUserIdFromJwt(token ?: "")
            // For each user, fetch last message
            val msgMap = mutableMapOf<String, Triple<String, String, String>>()
            for (user in fetchedUsers) {
                if (user.id == myId) continue // skip self
                val sent = fetchMessages(context, fromId = myId ?: "", toId = user.id)
                val received = fetchMessages(context, fromId = user.id, toId = myId ?: "")
                val all = (sent + received).sortedByDescending { it.createdAt }
                val last = all.firstOrNull()
                if (last != null) {
                    // Extract time, add 3 hours, and format as HH:mm
                    val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")
                    val outputFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                    println("[UserListScreen][DEBUG] last.createdAt for user ${user.id}: ${last.createdAt}")
                    val zoned = try {
                        java.time.ZonedDateTime.parse(last.createdAt, formatter)
                    } catch (e: Exception) {
                        println("[UserListScreen][DEBUG] Failed to parse ZonedDateTime: ${e.message}")
                        null
                    }
                    println("[UserListScreen][DEBUG] Parsed ZonedDateTime for user ${user.id}: $zoned")
                    val timeText = zoned?.plusHours(3)?.format(outputFormatter)
                        ?: Regex("(\\d{2}:\\d{2})").find(last.createdAt)?.value
                        ?: last.createdAt
                    println("[UserListScreen][DEBUG] Final timeText for user ${user.id}: $timeText")
                    val sentByMe = if (last.fromId == myId) "me" else "other"
                    msgMap[user.id] = Triple(last.content, timeText, sentByMe)
                }
            }
            lastMessages = msgMap.toMap()
        } catch (e: Exception) {
            error = e.localizedMessage ?: "Failed to load users/messages"
        }
        loading = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                androidx.compose.material3.Button(onClick = { logout() }) {
                    Text("Logout")
                }
            }
            Text("Select a user to chat with:", modifier = Modifier.padding(bottom = 8.dp))
            if (loading) {
                CircularProgressIndicator()
            } else if (error.isNotEmpty()) {
                Text("Error: $error")
            } else if (users.isEmpty()) {
                Text("No users found.", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn {
                    items(users) { user ->
                        if (user.id == com.blc.darkchat.data.extractUserIdFromJwt(com.blc.darkchat.util.AuthManager.getToken(context) ?: "")) return@items
                        val lastMsg = lastMessages[user.id]
                        val imageRes = getUserImageById(user.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUserSelected("${user.id}|${user.username}|${user.email}")
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.username,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (lastMsg != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = lastMsg.first,
                                            color = Color.Gray,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (lastMsg.third == "me") {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = lastMsg.second,
                                                    color = Color.Gray,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.padding(start = 8.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Image(
                                                    painter = painterResource(id = com.blc.darkchat.R.drawable.tick),
                                                    contentDescription = "Sent",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = lastMsg.second,
                                                color = Color.Gray,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(start = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.blc.darkchat.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.blc.darkchat.data.Message
import com.blc.darkchat.data.fetchMessages
import com.blc.darkchat.util.AuthManager
import com.blc.darkchat.ui.components.ChatAppBar
import com.blc.darkchat.ui.components.MessageBox
import com.blc.darkchat.ui.components.MessageInputField
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController, otherUserId: String) {
    val context = LocalContext.current
    var messages by remember { mutableStateOf<List<Message>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    val myId = remember {
        val token = com.blc.darkchat.util.AuthManager.getToken(context)
        com.blc.darkchat.data.extractUserIdFromJwt(token ?: "")
    }
    val parts = otherUserId.split("|")
    val otherIdOnly = parts.getOrNull(0) ?: otherUserId
    val otherUsernameOnly = parts.getOrNull(1) ?: ""
    val otherEmailOnly = parts.getOrNull(2) ?: ""

    LaunchedEffect(otherUserId) {
        loading = true
        while (true) {
            try {
                println("ChatScreen myId: $myId, otherUserId: $otherIdOnly, otherEmail: $otherEmailOnly")
                // Use only user IDs for GET
                val sent = fetchMessages(context, fromId = myId ?: "", toId = otherIdOnly)
                val received = fetchMessages(context, fromId = otherIdOnly, toId = myId ?: "")
                val allMessages = (sent + received).sortedBy { it.createdAt }
                println("ChatScreen messages: $allMessages")
                messages = allMessages
            } catch (e: Exception) {
                error = e.localizedMessage ?: "Failed to load messages"
            }
            loading = false
            kotlinx.coroutines.delay(3000) // refresh every 3 seconds
        }
    }
    val topBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState)

    Scaffold(
        modifier = Modifier
            .navigationBarsPadding()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.navigationBars)
            .exclude(WindowInsets.ime),
        topBar = {
            ChatAppBar(navController = navController, username = otherUsernameOnly)
        },
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues = paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            if (loading) {
                androidx.compose.material3.CircularProgressIndicator()
            } else if (error.isNotEmpty()) {
                androidx.compose.material3.Text("Error: $error")
            } else if (messages.isEmpty()) {
                androidx.compose.material3.Text("No messages found.", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    reverseLayout = false // Show oldest at top, newest at bottom
                ) {
                    items(messages) { message ->
                        MessageBox(message = message, myId = myId ?: "")
                    }
                }
            }

            MessageInputField(navController = navController, otherUserEmail = otherEmailOnly)
        }
    }
}
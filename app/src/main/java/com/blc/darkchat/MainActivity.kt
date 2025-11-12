package com.blc.darkchat

import android.os.Bundle
import androidx.compose.runtime.LaunchedEffect
import com.blc.darkchat.util.AuthManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.blc.darkchat.ui.screens.CallScreen
import com.blc.darkchat.ui.screens.CameraScreen
import com.blc.darkchat.ui.screens.ChatScreen
import com.blc.darkchat.ui.screens.HomeScreen
import com.blc.darkchat.ui.theme.DarkChatComposeTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DarkChatComposeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF1C1B1B)
                ) {
                    val navController = rememberNavController()
                    var authToken by remember { mutableStateOf<String?>(null) }
                    // Load token on launch
                    LaunchedEffect(Unit) {
                        authToken = AuthManager.getToken(this@MainActivity)
                        if (authToken != null) {
                            navController.navigate("chat") {
                                popUpTo(0)
                            }
                        }
                    }
                    var selectedUserId by remember { mutableStateOf<String?>(null) }
                    NavHost(navController = navController, startDestination = if (authToken == null) "auth" else "users") {
                        composable("auth") {
                            com.blc.darkchat.ui.auth.LoginScreen(
                                onLoginSuccess = { token ->
                                    authToken = token
                                    AuthManager.saveToken(this@MainActivity, token)
                                    navController.navigate("users") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                },
                                onSignupClick = {
                                    navController.navigate("signup")
                                }
                            )
                        }
                        composable("signup") {
                            com.blc.darkchat.ui.auth.SignupScreen(
                                onSignupSuccess = { token ->
                                    authToken = token
                                    AuthManager.saveToken(this@MainActivity, token)
                                    navController.navigate("users") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                },
                                onLoginClick = {
                                    navController.navigate("auth") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("users") {
                            com.blc.darkchat.ui.screens.UserListScreen(
                                navController = navController,
                                onUserSelected = { userId ->
                                    selectedUserId = userId
                                    navController.navigate("chat")
                                }
                            )
                        }
                        composable("chat") {
                            if (authToken != null && selectedUserId != null) {
                                ChatScreen(navController = navController, otherUserId = selectedUserId!!)
                            } else {
                                navController.navigate("auth") {
                                    popUpTo("chat") { inclusive = true }
                                }
                            }
                        }
                        composable("home") {
                            HomeScreen(navController = navController)
                        }
                        composable("camera") {
                            CameraScreen(navController = navController)
                        }
                        composable("call") {
                            val otherUsername = selectedUserId?.split("|")?.getOrNull(1) ?: ""
                            CallScreen(navController = navController, otherUsername = otherUsername)
                        }
                    }
                }
            }
        }
    }
}
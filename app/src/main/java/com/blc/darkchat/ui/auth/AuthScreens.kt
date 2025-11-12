package com.blc.darkchat.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import org.json.JSONObject
import com.blc.darkchat.AppConfig

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onSignupClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
    Text(text = "Login", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                loading = true
                error = ""
                CoroutineScope(Dispatchers.IO).launch {
                    val client = OkHttpClient()
                    val json = JSONObject()
                    json.put("action", "signin")
                    json.put("email", email)
                    json.put("password", password)
                    val body = RequestBody.create("application/json".toMediaTypeOrNull(), json.toString())
                    val request = Request.Builder()
                        .url("${AppConfig.BACKEND_URL}/auth")
                        .post(body)
                        .build()
                    try {
                        val response: Response = client.newCall(request).execute()
                        val responseBody = response.body?.string()
                        val token = JSONObject(responseBody ?: "{}").optString("token")
                        if (response.isSuccessful && token.isNotEmpty()) {
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                onLoginSuccess(token)
                            }
                        } else {
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                error = if (response.isSuccessful) "Invalid response from server." else "Login failed: ${response.message}"
                            }
                        }
                    } catch (e: Exception) {
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            error = "Error: ${e.localizedMessage}"
                        }
                    }
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onSignupClick, modifier = Modifier.fillMaxWidth()) {
            Text("Don't have an account? Sign Up")
        }
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun SignupScreen(
    onSignupSuccess: (String) -> Unit,
    onLoginClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
    Text(text = "Sign Up", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                loading = true
                error = ""
                CoroutineScope(Dispatchers.IO).launch {
                    val client = OkHttpClient()
                    val json = JSONObject()
                    json.put("action", "signup")
                    json.put("email", email)
                    json.put("username", username)
                    json.put("password", password)
                    val body = RequestBody.create("application/json".toMediaTypeOrNull(), json.toString())
                    val request = Request.Builder()
                        .url("${AppConfig.BACKEND_URL}/auth")
                        .post(body)
                        .build()
                    try {
                        val response: Response = client.newCall(request).execute()
                        val responseBody = response.body?.string()
                        val token = JSONObject(responseBody ?: "{}").optString("token")
                        if (response.isSuccessful && token.isNotEmpty()) {
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                onSignupSuccess(token)
                            }
                        } else {
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                error = if (response.isSuccessful) "Invalid response from server." else "Signup failed: ${response.message}"
                            }
                        }
                    } catch (e: Exception) {
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            error = "Error: ${e.localizedMessage}"
                        }
                    }
                    kotlinx.coroutines.withContext(Dispatchers.Main) {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Up")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onLoginClick, modifier = Modifier.fillMaxWidth()) {
            Text("Already have an account? Login")
        }
        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
    }
}

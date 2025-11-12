package com.blc.darkchat.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun DarkChatComposeTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val systemUiController = rememberSystemUiController()
    val window = (view.context as Activity).window

    WindowCompat.setDecorFitsSystemWindows(window, false)

    // Set system bars to light color
    systemUiController.setSystemBarsColor(
        color = Color(0xFFF5F5F5), // Light background
        darkIcons = true
    )

    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            background = Color(0xFFF5F5F5),
            surface = Color(0xFFFFFFFF),
            primary = Color(0xFF1976D2),
            onPrimary = Color.White,
            secondary = Color(0xFF90CAF9),
            onSecondary = Color.Black,
            onBackground = Color.Black,
            onSurface = Color.Black
        ),
        typography = Typography,
        content = content
    )
}
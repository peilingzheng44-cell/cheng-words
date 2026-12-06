package com.example.vocabulary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun VocabularyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF48A9DF), onPrimary = Color.White,
            background = Color(0xFFF9F9F7), surface = Color.White,
            onBackground = Color(0xFF191B20), onSurface = Color(0xFF191B20),
            secondary = Color(0xFF748590), outline = Color(0xFFE3E5E8)
        ), typography = Typography, content = content
    )
}

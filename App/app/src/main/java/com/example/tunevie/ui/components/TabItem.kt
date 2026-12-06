package com.example.tunevie.ui.components
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.tunevie.MainTab

data class TabItem(
    val tab: MainTab,
    val icon: ImageVector,
    val contentDescription: String
)

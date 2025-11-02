package com.raja.pixiro.android.data

data class WhiteBalanceSettings(
    val temperature: Float = 0f,  // Range: -1f (cool) to +1f (warm)
    val tint: Float = 0f          // Range: -1f (green) to +1f (magenta)
)
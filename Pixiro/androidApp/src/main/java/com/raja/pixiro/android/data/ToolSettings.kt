package com.raja.pixiro.android.data

data class TuneToolSettings(
    val brightness: Float = 1f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val warmth: Float = 1f
)

enum class CurveChannel { RED, GREEN, BLUE }
enum class RotationChannel { ROTATE, MIRROR}



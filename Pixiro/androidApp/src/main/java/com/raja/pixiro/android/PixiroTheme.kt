package com.raja.pixiro.android

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PixiroTheme(
    content: @Composable () -> Unit
) {
    val poppinsRegular = FontFamily(
        Font(R.font.poppins_regular)
    )
    val darkColorScheme = darkColorScheme(
        primary = colorResource(id = R.color.colorPrimary),
        secondary = colorResource(id = R.color.colorSecondary),
        background = Color.Black,       // or any custom background
        surface = Color.DarkGray
    )
    val typography = Typography(
        bodyMedium = TextStyle(
            fontFamily = poppinsRegular,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp
        ),
        titleLarge = TextStyle(
            fontFamily = poppinsRegular,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )
    )
    val shapes = Shapes(
        small = RoundedCornerShape(4.dp),
        medium = RoundedCornerShape(4.dp),
        large = RoundedCornerShape(0.dp)
    )

    MaterialTheme(
        colorScheme = darkColorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}

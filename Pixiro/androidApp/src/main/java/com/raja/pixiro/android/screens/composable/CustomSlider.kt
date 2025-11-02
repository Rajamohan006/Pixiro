package com.raja.pixiro.android.screens.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun CustomSlider(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
    onChangeFinished: (() -> Unit)? = null,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Color.White
            )
            Text(
                text = "%.2f".format(value),
                color = Color.White
            )
        }

        Slider(
            value = value,
            onValueChange = onChange,
            onValueChangeFinished = onChangeFinished,
            valueRange = range,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(30.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.Green,
                inactiveTrackColor = Color.Gray
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSliderWithLabel() {
    var sliderValue by remember { mutableStateOf(10f) }

    MaterialTheme {
        Surface(color = Color.Black) { // Optional: dark background for white text
            CustomSlider(
                label = "Test",
                value = sliderValue,
                range = 0f..20f,
                onChange = { sliderValue = it }
            )
        }
    }
}
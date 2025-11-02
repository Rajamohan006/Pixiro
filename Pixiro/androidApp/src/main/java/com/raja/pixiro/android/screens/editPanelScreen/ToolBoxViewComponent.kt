package com.raja.pixiro.android.screens.editPanelScreen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raja.pixiro.android.R

@Composable
fun ToolBoxViewComponent(
    @DrawableRes icon: Int,
    text: String,
    onClick:() -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color = colorResource(R.color.colorSurface))
            .clickable { onClick() }
            .size(72.dp)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .padding(top = 10.dp)
                .size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = text,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
    }
}
@Composable
@Preview(showBackground = false)
fun ToolBoxViewComponentPreview(){
    ToolBoxViewComponent(
        icon = R.drawable.bright_24,
        text = "Action Name",
        onClick = {}
    )
}
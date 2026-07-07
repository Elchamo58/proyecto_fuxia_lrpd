package com.upsjb.fuxia.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun OndaSuperior() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.55f)
            .background(
                Color.White,
                shape = RoundedCornerShape(
                    topStart = 60.dp,
                    topEnd = 60.dp
                )
            )
    )
}
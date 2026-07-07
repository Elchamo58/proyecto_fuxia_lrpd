package com.upsjb.fuxia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(

    primary = RosaFuxia,
    secondary = RosadoClaro,
    background = Blanco,
    surface = Blanco,
    onPrimary = Blanco,
    onSecondary = GrisOscuro,
    onBackground = GrisOscuro,
    onSurface = GrisOscuro
)

@Composable
fun FuxiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
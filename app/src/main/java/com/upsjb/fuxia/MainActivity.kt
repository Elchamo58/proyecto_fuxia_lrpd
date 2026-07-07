package com.upsjb.fuxia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upsjb.fuxia.navegacion.Navegacion
import com.upsjb.fuxia.ui.theme.FuxiaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            FuxiaTheme {
                Navegacion()
            }
        }
    }
}

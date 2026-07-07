package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CerrarSesionUI(navController: NavController) {
    val fucsiaColor = Color(0xFFE91E63)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cerrar Sesión", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Ilustración central
            Box(
                modifier = Modifier
                    .size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // Decoraciones de fondo (Círculos y figuras)
                Canvas(modifier = Modifier.size(200.dp)) {
                    val softPink = fucsiaColor.copy(alpha = 0.2f)
                    drawCircle(color = softPink, radius = 90.dp.toPx())
                    
                    // Pequeños detalles decorativos
                    drawCircle(
                        color = fucsiaColor.copy(alpha = 0.4f),
                        radius = 4.dp.toPx(),
                        center = center.copy(x = center.x - 70.dp.toPx(), y = center.y - 50.dp.toPx())
                    )
                    drawCircle(
                        color = fucsiaColor.copy(alpha = 0.4f),
                        radius = 6.dp.toPx(),
                        center = center.copy(x = center.x + 80.dp.toPx(), y = center.y - 40.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Icono principal (Puerta/Salida)
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = fucsiaColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "¿Deseas cerrar sesión?",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Por tu seguridad, serás redirigido\na la pantalla de inicio de sesión.",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(50.dp))

            // Botón Cerrar Sesión
            Button(
                onClick = {
                    Sesion.usuarioLogueado = null
                    navController.navigate(RutasNav.Inicio.ruta) {
                        popUpTo(0)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón Cancelar
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, fucsiaColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = fucsiaColor)
            ) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Cancelar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

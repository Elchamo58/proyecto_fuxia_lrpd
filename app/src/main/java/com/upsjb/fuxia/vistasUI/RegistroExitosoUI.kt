package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.upsjb.fuxia.R
import com.upsjb.fuxia.navegacion.RutasNav

@Composable
fun RegistroExitosoUI(navController: NavController) {
    val fucsiaColor = Color(0xFFE91E63)

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo con logo y onda
        Image(
            painter = painterResource(id = R.drawable.fondofuxia_onda),
            contentDescription = "Fondo Fuxia",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Círculo rosa exterior con transparencia/puntos (simulado con un Box)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                // Puntos decorativos (simulados)
                repeat(12) { i ->
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (Math.cos(i * Math.PI / 6) * 90).dp,
                                y = (Math.sin(i * Math.PI / 6) * 90).dp
                            )
                            .size(if (i % 2 == 0) 8.dp else 4.dp)
                            .background(fucsiaColor.copy(alpha = 0.5f), CircleShape)
                    )
                }

                // Círculo central rosa
                Surface(
                    shape = CircleShape,
                    color = fucsiaColor,
                    modifier = Modifier.size(120.dp),
                    shadowElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Éxito",
                            tint = Color.White,
                            modifier = Modifier.size(60.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "¡Cuenta creada\nexitosamente!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "El nuevo usuario ha sido registrado correctamente en el sistema.",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Botón Volver a Usuarios
            Button(
                onClick = {
                    navController.navigate(RutasNav.Usuarios.ruta) {
                        popUpTo(RutasNav.Usuarios.ruta) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Volver a Usuarios",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

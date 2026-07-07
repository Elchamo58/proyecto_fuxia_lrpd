package com.upsjb.fuxia.vistasUI

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.R
import com.upsjb.fuxia.navegacion.RutasNav

@Composable
fun RegistroUI(navController: NavController, viewModel: RegistroViewModel) {
    val context = LocalContext.current
    val fucsiaColor = Color(0xFFE91E63)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Image(
            painter = painterResource(id = R.drawable.fondo_onda),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Icon(
                imageVector = Icons.Default.ArrowBackIosNew,
                contentDescription = "Atrás",
                tint = fucsiaColor,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { navController.popBackStack() }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepCircle(step = 1, currentStep = 1, fucsiaColor = fucsiaColor)
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(1.dp)
                        .background(Color.LightGray)
                )
                StepCircle(step = 2, currentStep = 1, fucsiaColor = fucsiaColor)
            }

            Spacer(modifier = Modifier.height(30.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (viewModel.id == null) "Crear cuenta" else "Editar usuario",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Paso 1 de 2",
                    fontSize = 14.sp,
                    color = fucsiaColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Ingresa tus datos personales",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(35.dp))

            RegistroField(
                label = "Nombres",
                value = viewModel.nombres,
                onValueChange = { input ->
                    viewModel.nombres = input.split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
                },
                placeholder = "Ingresa tus nombres",
                icon = Icons.Outlined.Person,
                fucsiaColor = fucsiaColor
            )
            Spacer(modifier = Modifier.height(20.dp))
            RegistroField(
                label = "Apellidos",
                value = viewModel.apellidos,
                onValueChange = { input ->
                    viewModel.apellidos = input.split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
                },
                placeholder = "Ingresa tus apellidos",
                icon = Icons.Outlined.Person,
                fucsiaColor = fucsiaColor
            )
            Spacer(modifier = Modifier.height(20.dp))
            RegistroField(
                label = "DNI",
                value = viewModel.dni,
                onValueChange = { if (it.length <= 8 && it.all { char -> char.isDigit() }) viewModel.dni = it },
                placeholder = "Ingresa tu DNI",
                icon = Icons.Outlined.Badge,
                fucsiaColor = fucsiaColor,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                helperText = "Coloque su DNI de 8 dígitos"
            )
            Spacer(modifier = Modifier.height(20.dp))
            RegistroField(
                label = "Teléfono",
                value = viewModel.telefono,
                onValueChange = { input ->
                    if (input.isEmpty()) {
                        viewModel.telefono = ""
                    } else if (input.length <= 9 && input.all { it.isDigit() }) {
                        if (input.length == 1 && input != "9") {
                            Toast.makeText(context, "El teléfono debe empezar con 9", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.telefono = input
                        }
                    }
                },
                placeholder = "9XXXXXXXX",
                icon = Icons.Outlined.Call,
                fucsiaColor = fucsiaColor,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                helperText = "9 dígitos que comiencen con 9"
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    if (viewModel.nombres.isBlank() || viewModel.apellidos.isBlank() || viewModel.dni.isBlank() || viewModel.telefono.isBlank()) {
                        Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                    } else if (viewModel.dni.length != 8) {
                        Toast.makeText(context, "El DNI debe tener 8 números", Toast.LENGTH_SHORT).show()
                    } else if (viewModel.telefono.length != 9) {
                        Toast.makeText(context, "El teléfono debe tener 9 números", Toast.LENGTH_SHORT).show()
                    } else {
                        // Verificar si el DNI ya existe antes de pasar al paso 2
                        ManejadorRT.verificarDniUnico(viewModel.dni, viewModel.id) { esUnico ->
                            if (esUnico) {
                                navController.navigate(RutasNav.RegistroPaso2.ruta)
                            } else {
                                Toast.makeText(context, "El DNI ya está registrado", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Siguiente", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            Row(
                modifier = Modifier
                    .padding(bottom = 40.dp)
                    .clickable { navController.popBackStack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = fucsiaColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Volver", color = fucsiaColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun StepCircle(step: Int, currentStep: Int, fucsiaColor: Color) {
    val isActive = step == currentStep
    val isCompleted = step < currentStep
    Box(
        modifier = Modifier
            .size(32.dp)
            .background(color = if (isActive || isCompleted) fucsiaColor else Color.White, shape = CircleShape)
            .border(width = 1.dp, color = if (isActive || isCompleted) fucsiaColor else Color.LightGray, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = step.toString(), color = if (isActive || isCompleted) Color.White else Color.LightGray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RegistroField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    fucsiaColor: Color,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    helperText: String? = null
) {
    Column {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = fucsiaColor) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = fucsiaColor,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            singleLine = true,
            keyboardOptions = keyboardOptions
        )
        if (helperText != null) {
            Text(
                text = helperText,
                color = Color.Gray,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 8.dp, top = 2.dp)
            )
        }
    }
}

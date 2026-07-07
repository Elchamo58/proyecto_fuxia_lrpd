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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.upsjb.fuxia.R
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroPaso2UI(navController: NavController, viewModel: RegistroViewModel) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val fucsiaColor = Color(0xFFE91E63)

    val roles = listOf("Administrador", "Almacén", "Vendedor")
    var expandedRol by remember { mutableStateOf(false) }

    val estados = listOf("Activo", "Inactivo")
    var expandedEstado by remember { mutableStateOf(false) }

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
                StepCircle(step = 1, currentStep = 2, fucsiaColor = fucsiaColor)
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(1.dp)
                        .background(fucsiaColor)
                )
                StepCircle(step = 2, currentStep = 2, fucsiaColor = fucsiaColor)
            }

            Spacer(modifier = Modifier.height(30.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (viewModel.id == null) "Datos de acceso" else "Editar acceso",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Paso 2 de 2",
                    fontSize = 14.sp,
                    color = fucsiaColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Crea tus credenciales de acceso",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(35.dp))

            RegistroField("Correo electrónico", viewModel.email, { viewModel.email = it.trim() }, "Ingresa tu correo electrónico", Icons.Outlined.Email, fucsiaColor)
            Spacer(modifier = Modifier.height(20.dp))

            RegistroField(
                label = "Usuario",
                value = viewModel.usuario,
                onValueChange = { input ->
                    // El usuario no debe contener espacios y máximo 15 caracteres
                    val inputFiltrado = input.filter { !it.isWhitespace() }
                    if (inputFiltrado.length <= 15) {
                        viewModel.usuario = inputFiltrado
                    }
                },
                placeholder = "Crea un nombre de usuario",
                icon = Icons.Outlined.Person,
                fucsiaColor = fucsiaColor
            )
            Spacer(modifier = Modifier.height(20.dp))

            Text("Contraseña", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
            OutlinedTextField(
                value = viewModel.password,
                onValueChange = { viewModel.password = it },
                placeholder = { Text("Crea una contraseña", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = fucsiaColor) },
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(image, contentDescription = null, tint = fucsiaColor)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = fucsiaColor, unfocusedBorderColor = Color(0xFFE0E0E0), focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Confirmar contraseña", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
            OutlinedTextField(
                value = viewModel.confirmarPassword,
                onValueChange = { viewModel.confirmarPassword = it },
                placeholder = { Text("Confirma tu contraseña", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = fucsiaColor) },
                trailingIcon = {
                    val image = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(image, contentDescription = null, tint = fucsiaColor)
                    }
                },
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = fucsiaColor, unfocusedBorderColor = Color(0xFFE0E0E0), focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Rol del Usuario", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
            ExposedDropdownMenuBox(
                expanded = expandedRol,
                onExpandedChange = { expandedRol = !expandedRol },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = viewModel.rol,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Selecciona un rol") },
                    leadingIcon = { Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = fucsiaColor) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRol) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = fucsiaColor,
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedRol,
                    onDismissRequest = { expandedRol = false }
                ) {
                    roles.forEach { role ->
                        DropdownMenuItem(
                            text = { Text(role) },
                            onClick = {
                                viewModel.rol = role
                                expandedRol = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Estado de la Cuenta", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
            ExposedDropdownMenuBox(
                expanded = expandedEstado,
                onExpandedChange = { expandedEstado = !expandedEstado },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = viewModel.estado,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Selecciona el estado") },
                    leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = fucsiaColor) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEstado) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = fucsiaColor,
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedEstado,
                    onDismissRequest = { expandedEstado = false }
                ) {
                    estados.forEach { estado ->
                        DropdownMenuItem(
                            text = { Text(estado) },
                            onClick = {
                                viewModel.estado = estado
                                expandedEstado = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PasswordCriteriaItem("Mínimo 6 caracteres", viewModel.password.length >= 6, fucsiaColor)
                PasswordCriteriaItem("Al menos una mayúscula", viewModel.password.any { it.isUpperCase() }, fucsiaColor)
                PasswordCriteriaItem("Al menos un número", viewModel.password.any { it.isDigit() }, fucsiaColor)
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    if (viewModel.email.isBlank() || viewModel.usuario.isBlank() || viewModel.password.isBlank() || viewModel.confirmarPassword.isBlank()) {
                        Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(viewModel.email).matches()) {
                        Toast.makeText(context, "Formato de correo inválido", Toast.LENGTH_SHORT).show()
                    } else if (viewModel.password != viewModel.confirmarPassword) {
                        Toast.makeText(context, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                    } else if (viewModel.password.length < 6 || !viewModel.password.any { it.isUpperCase() } || !viewModel.password.any { it.isDigit() }) {
                        Toast.makeText(context, "La contraseña no cumple los requisitos", Toast.LENGTH_SHORT).show()
                    } else {
                        val nuevoUsuario = viewModel.obtenerUsuarioCompleto()
                        if (viewModel.id == null) {
                            ManejadorRT.registrarUsuario(nuevoUsuario) { exito, mensaje ->
                                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                if (exito) {
                                    viewModel.limpiarCampos()
                                    navController.navigate(RutasNav.RegistroExitoso.ruta)
                                }
                            }
                        } else {
                            ManejadorRT.actualizarUsuario(nuevoUsuario) { exito, mensaje ->
                                if (exito) {
                                    Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                    viewModel.limpiarCampos()
                                    navController.navigate(RutasNav.Usuarios.ruta) {
                                        popUpTo(RutasNav.Usuarios.ruta) { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (viewModel.id == null) "Crear cuenta" else "Actualizar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                Text(text = "Atrás", color = fucsiaColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun PasswordCriteriaItem(text: String, isMet: Boolean, fucsiaColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = if (isMet) fucsiaColor else Color.LightGray.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, fontSize = 12.sp, color = if (isMet) Color.Black else Color.Gray)
    }
}

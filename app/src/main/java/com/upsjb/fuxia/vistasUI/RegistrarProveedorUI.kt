package com.upsjb.fuxia.vistasUI

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Proveedor
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarProveedorUI(navController: NavController, proveedorId: String? = null) {
    var nombre by remember { mutableStateOf("") }
    var ruc by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var contacto by remember { mutableStateOf("") }
    var existingImageUrl by remember { mutableStateOf("") }
    var mostrarBuscadorWeb by remember { mutableStateOf(false) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }
    
    val fucsiaColor = Color(0xFFE91E63)
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val isEditing = proveedorId != null

    LaunchedEffect(proveedorId) {
        if (isEditing) {
            ManejadorRT.obtenerProveedores { provs ->
                provs.find { it.id == proveedorId }?.let {
                    nombre = it.nombre
                    ruc = it.ruc
                    telefono = it.telefono
                    correo = it.correo
                    direccion = it.direccion
                    contacto = it.contacto
                    existingImageUrl = it.imagenUrl
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isEditing) "Editar proveedor" else "Registrar proveedor", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(navController, currentRoute = RutasNav.Proveedores.ruta)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Selector de Imagen - Abre buscador web directamente
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFF5F8))
                    .clickable { 
                        if (existingImageUrl.isNotEmpty()) {
                            mostrarConfirmacion = true
                        } else {
                            mostrarBuscadorWeb = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val stroke = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color(0xFFFFC1CC),
                        style = stroke,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx())
                    )
                }

                if (existingImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = existingImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        placeholder = rememberVectorPainter(Icons.Default.Image),
                        error = rememberVectorPainter(Icons.Default.Image)
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null,
                            tint = fucsiaColor,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Logotipo", color = fucsiaColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            CustomTextField(
                label = "Nombre de la empresa",
                value = nombre,
                onValueChange = { nombre = it },
                placeholder = "Ej: Bisuteria Perú SAC",
                isRequired = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                label = "RUC",
                value = ruc,
                onValueChange = { 
                    if (it.length <= 11 && it.all { char -> char.isDigit() }) {
                        ruc = it
                    }
                },
                placeholder = "Ej: 20123456789",
                isRequired = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                label = "Teléfono",
                value = telefono,
                onValueChange = { input ->
                    if (input.isEmpty()) {
                        telefono = ""
                    } else if (input.length <= 9 && input.all { it.isDigit() }) {
                        if (input.length == 1 && input != "9") {
                            Toast.makeText(context, "El teléfono debe empezar con 9", Toast.LENGTH_SHORT).show()
                        } else {
                            telefono = input
                        }
                    }
                },
                placeholder = "Ej: 987654321",
                isRequired = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                label = "Correo",
                value = correo,
                onValueChange = { correo = it },
                placeholder = "Ej: ventas@empresa.com"
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                label = "Dirección",
                value = direccion,
                onValueChange = { direccion = it },
                placeholder = "Ej: Av. Los Próceres 123, Lima"
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                label = "Persona de contacto (opcional)",
                value = contacto,
                onValueChange = { contacto = it },
                placeholder = "Ej: María Gómez"
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    if (nombre.isNotBlank() && ruc.length == 11 && telefono.length == 9) {
                        val proveedor = Proveedor(
                            id = proveedorId ?: "",
                            nombre = nombre,
                            ruc = ruc,
                            telefono = telefono,
                            correo = correo,
                            direccion = direccion,
                            contacto = contacto,
                            imagenUrl = existingImageUrl
                        )
                        
                        if (isEditing) {
                            ManejadorRT.actualizarProveedor(proveedor) { exito ->
                                if (exito) {
                                    Toast.makeText(context, "Proveedor actualizado", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                }
                            }
                        } else {
                            ManejadorRT.agregarProveedor(proveedor) { exito, mensaje ->
                                if (exito) {
                                    Toast.makeText(context, "Proveedor guardado", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    } else {
                        if (nombre.isBlank()) {
                            Toast.makeText(context, "Ingrese el nombre de la empresa", Toast.LENGTH_SHORT).show()
                        } else if (ruc.length != 11) {
                            Toast.makeText(context, "El RUC debe tener obligatoriamente 11 dígitos", Toast.LENGTH_SHORT).show()
                        } else if (telefono.length != 9) {
                            Toast.makeText(context, "El teléfono debe tener 9 dígitos y empezar con 9", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor)
            ) {
                Text(if (isEditing) "Actualizar proveedor" else "Guardar proveedor", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }

        if (mostrarConfirmacion) {
            AlertDialog(
                onDismissRequest = { mostrarConfirmacion = false },
                title = { Text("Cambiar imagen") },
                text = { Text("¿Desea cambiar la imagen?") },
                confirmButton = {
                    TextButton(onClick = {
                        mostrarConfirmacion = false
                        mostrarBuscadorWeb = true
                    }) {
                        Text("Confirmar", color = fucsiaColor)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarConfirmacion = false }) {
                        Text("Cancelar", color = Color.Gray)
                    }
                }
            )
        }

        if (mostrarBuscadorWeb) {
            BuscadorImagenesDialog(
                onDismiss = { mostrarBuscadorWeb = false },
                onImageSelected = { url ->
                    mostrarBuscadorWeb = false
                    existingImageUrl = url
                }
            )
        }
    }
}

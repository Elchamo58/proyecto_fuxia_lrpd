package com.upsjb.fuxia.vistasUI

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.modelo.Categoria
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarCategoriaUI(navController: NavController, categoriaId: String? = null) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var existingImageUrl by remember { mutableStateOf("") }
    var mostrarBuscadorWeb by remember { mutableStateOf(false) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    val fucsiaColor = Color(0xFFE91E63)
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val isEditing = categoriaId != null

    LaunchedEffect(categoriaId) {
        if (isEditing) {
            ManejadorRT.obtenerCategorias { cats ->
                cats.find { it.id == categoriaId }?.let {
                    nombre = it.nombre
                    descripcion = it.descripcion
                    existingImageUrl = it.imagenUrl
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isEditing) "Editar categoría" else "Registrar categoría", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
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
            BottomNavigationBar(navController, currentRoute = RutasNav.Categorias.ruta)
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
            Spacer(modifier = Modifier.height(16.dp))

            // Image Picker - CUADRADO - Abre buscador web directamente
            Box(
                modifier = Modifier
                    .size(180.dp)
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
                        Text(
                            "Imagen",
                            color = fucsiaColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            CustomTextField(
                label = "Nombre de la categoría",
                value = nombre,
                onValueChange = { nombre = it },
                placeholder = "Ej: Collares",
                isRequired = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            CustomTextField(
                label = "Descripción (opcional)",
                value = descripcion,
                onValueChange = { descripcion = it },
                placeholder = "Ej: Collares de acero, baño de oro, con dijes, etc.",
                singleLine = false,
                modifier = Modifier.height(150.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    if (nombre.isNotBlank()) {
                        val catData = Categoria(
                            id = if (isEditing) categoriaId ?: "" else "",
                            nombre = nombre,
                            descripcion = descripcion,
                            imagenUrl = existingImageUrl
                        )
                        
                        if (isEditing) {
                            ManejadorRT.actualizarCategoria(catData) { exito ->
                                if (exito) {
                                    Toast.makeText(context, "Categoría actualizada", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                }
                            }
                        } else {
                            ManejadorRT.agregarCategoria(catData) { exito ->
                                if (exito) {
                                    Toast.makeText(context, "Categoría guardada", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                }
                            }
                        }
                    } else {
                        Toast.makeText(context, "Ingrese el nombre", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor)
            ) {
                Text(if (isEditing) "Actualizar categoría" else "Guardar categoría", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(56.dp))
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

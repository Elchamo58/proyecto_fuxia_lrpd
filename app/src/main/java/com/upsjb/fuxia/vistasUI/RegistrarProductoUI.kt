package com.upsjb.fuxia.vistasUI

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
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
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.accesoDatos.ManejadorRT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarProductoUI(navController: NavController, productoId: String? = null) {
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var proveedor by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var existingImageUrl by remember { mutableStateOf("") }
    var mostrarBuscadorWeb by remember { mutableStateOf(false) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    var expandedCat by remember { mutableStateOf(false) }
    var expandedProv by remember { mutableStateOf(false) }

    var listaCategorias by remember { mutableStateOf(listOf<String>()) }
    var listaProveedores by remember { mutableStateOf(listOf<String>()) }

    val fucsiaColor = Color(0xFFE91E63)
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val isEditing = productoId != null

    LaunchedEffect(productoId) {
        ManejadorRT.obtenerCategorias { cats ->
            listaCategorias = cats.map { it.nombre }
        }
        ManejadorRT.obtenerProveedores { provs ->
            listaProveedores = provs.map { it.nombre }
        }
        
        if (isEditing) {
            ManejadorRT.obtenerProductos { prods ->
                prods.find { it.id == productoId }?.let {
                    nombre = it.nombre
                    categoria = it.categoria
                    codigo = it.codigo
                    precio = it.precio.toString()
                    cantidad = it.stock.toString()
                    proveedor = it.proveedor
                    descripcion = it.descripcion
                    existingImageUrl = it.imagenUrl
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (isEditing) "Editar producto" else "Registrar producto", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = fucsiaColor)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black,
                    navigationIconContentColor = fucsiaColor
                )
            )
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

            CustomTextField(label = "Nombre del producto", value = nombre, onValueChange = { nombre = it }, placeholder = "Ingresa el nombre", isRequired = true)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val categorias = listaCategorias
            Box(modifier = Modifier.fillMaxWidth()) {
                CustomDropdownField(
                    label = "Categoría", 
                    value = categoria, 
                    placeholder = "Selecciona categoría", 
                    isRequired = true,
                    onClick = { expandedCat = true }
                )
                DropdownMenu(
                    expanded = expandedCat,
                    onDismissRequest = { expandedCat = false },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    if (categorias.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No hay categorías registradas", color = Color.Gray, fontSize = 14.sp) },
                            onClick = { expandedCat = false }
                        )
                    } else {
                        categorias.forEach { selection ->
                            DropdownMenuItem(
                                text = { Text(selection) },
                                onClick = {
                                    categoria = selection
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            CustomTextField(label = "Código", value = codigo, onValueChange = { codigo = it }, placeholder = "Ingresa el código", isRequired = true)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CustomTextField(
                    label = "Precio (S/)", 
                    value = precio, 
                    onValueChange = { precio = it }, 
                    placeholder = "0.00", 
                    isRequired = true,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                CustomTextField(
                    label = "Cantidad", 
                    value = cantidad, 
                    onValueChange = { cantidad = it }, 
                    placeholder = "0", 
                    isRequired = true,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val proveedores = listaProveedores
            Box(modifier = Modifier.fillMaxWidth()) {
                CustomDropdownField(
                    label = "Proveedor", 
                    value = proveedor, 
                    placeholder = "Selecciona proveedor",
                    onClick = { expandedProv = true }
                )
                DropdownMenu(
                    expanded = expandedProv,
                    onDismissRequest = { expandedProv = false },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    if (proveedores.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No hay proveedores registrados", color = Color.Gray, fontSize = 14.sp) },
                            onClick = { expandedProv = false }
                        )
                    } else {
                        proveedores.forEach { selection ->
                            DropdownMenuItem(
                                text = { Text(selection) },
                                onClick = {
                                    proveedor = selection
                                    expandedProv = false
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            CustomTextField(
                label = "Descripción", 
                value = descripcion, 
                onValueChange = { descripcion = it }, 
                placeholder = "Ingresa una descripción del producto",
                singleLine = false,
                modifier = Modifier.height(100.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Guardar Button
            Button(
                onClick = {
                    val p = precio.toDoubleOrNull() ?: 0.0
                    val s = cantidad.toIntOrNull() ?: 0
                    
                    if (nombre.isBlank() || codigo.isBlank()) {
                        Toast.makeText(context, "Complete los campos obligatorios", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (s <= 0) {
                        Toast.makeText(context, "Tiene que agregar un producto", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val prodData = Producto(
                        id = if (isEditing) productoId!! else "",
                        nombre = nombre,
                        codigo = codigo,
                        categoria = categoria,
                        precio = p,
                        stock = s,
                        proveedor = proveedor,
                        descripcion = descripcion,
                        imagenUrl = existingImageUrl
                    )
                    
                    if (isEditing) {
                        ManejadorRT.actualizarProducto(prodData) { exito ->
                            if (exito) {
                                Toast.makeText(context, "Producto actualizado con éxito", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        }
                    } else {
                        ManejadorRT.agregarProducto(prodData) { exito ->
                            if (exito) {
                                Toast.makeText(context, "Producto guardado con éxito", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEditing) "Actualizar producto" else "Guardar producto", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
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

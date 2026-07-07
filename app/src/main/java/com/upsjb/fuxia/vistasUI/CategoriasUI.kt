package com.upsjb.fuxia.vistasUI

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Categoria
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasUI(navController: NavController) {
    val fucsiaColor = Color(0xFFE91E63)
    var categorias by remember { mutableStateOf(listOf<Categoria>()) }
    var productos by remember { mutableStateOf(listOf<Producto>()) }
    var searchQuery by remember { mutableStateOf("") }
    var itemAEliminar by remember { mutableStateOf<Categoria?>(null) }
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        ManejadorRT.obtenerCategorias { categorias = it }
        ManejadorRT.obtenerProductos { productos = it }
    }

    val filteredCategorias = categorias.filter {
        it.nombre.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Categorías", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        floatingActionButton = {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol == "Administrador" || rol == "Almacén") {
                FloatingActionButton(
                    onClick = { navController.navigate(RutasNav.RegistrarCategoria.ruta) },
                    containerColor = fucsiaColor,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Categoría")
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(navController, currentRoute = RutasNav.Categorias.ruta)
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar categoría...", color = Color.LightGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF8F8F8),
                    focusedContainerColor = Color(0xFFF8F8F8),
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    focusedBorderColor = fucsiaColor.copy(alpha = 0.5f)
                ),
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(filteredCategorias) { categoria ->
                    val productCount = productos.count { it.categoria == categoria.nombre }
                    val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(RutasNav.DetalleCategoria.ruta.replace("{categoriaId}", categoria.id))
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF5F5F5))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Image / Icon Box
                            Box(
                                modifier = Modifier
                                    .size(65.dp) // Un poco más grande para que se luzca
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFF0F3)), 
                                contentAlignment = Alignment.Center
                            ) {
                                if (categoria.imagenUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = categoria.imagenUrl,
                                        contentDescription = "Imagen de ${categoria.nombre}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        error = rememberVectorPainter(Icons.Default.Category),
                                        placeholder = rememberVectorPainter(Icons.Default.Category)
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Category,
                                        contentDescription = null,
                                        tint = fucsiaColor.copy(alpha = 0.6f),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = categoria.nombre,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = "$productCount productos",
                                    fontSize = 14.sp,
                                    color = fucsiaColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            if (rol == "Administrador" || rol == "Almacén") {
                                IconButton(onClick = { 
                                    navController.navigate(RutasNav.EditarCategoria.ruta.replace("{categoriaId}", categoria.id))
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.Gray, modifier = Modifier.size(20.dp))
                                }
                            }

                            if (rol == "Administrador") {
                                IconButton(onClick = {
                                    itemAEliminar = categoria
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = fucsiaColor, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (itemAEliminar != null) {
        val countAsociados = productos.count { it.categoria == itemAEliminar?.nombre }
        val tieneProductos = countAsociados > 0

        AlertDialog(
            onDismissRequest = { itemAEliminar = null },
            title = { Text(if (tieneProductos) "Acción bloqueada" else "Eliminar categoría") },
            text = { 
                if (tieneProductos) {
                    Text("No se puede eliminar la categoría \"${itemAEliminar?.nombre}\" porque tiene $countAsociados producto(s) asociado(s).")
                } else {
                    Text("¿Desea eliminar la categoría \"${itemAEliminar?.nombre}\"?")
                }
            },
            confirmButton = {
                if (tieneProductos) {
                    TextButton(onClick = { itemAEliminar = null }) {
                        Text("Entendido", color = fucsiaColor)
                    }
                } else {
                    TextButton(onClick = {
                        itemAEliminar?.let { cat ->
                            ManejadorRT.eliminarCategoria(cat.id) { exito ->
                                if (exito) {
                                    Toast.makeText(context, "Categoría eliminada", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        itemAEliminar = null
                    }) {
                        Text("Sí", color = fucsiaColor)
                    }
                }
            },
            dismissButton = {
                if (!tieneProductos) {
                    TextButton(onClick = { itemAEliminar = null }) {
                        Text("No", color = Color.Gray)
                    }
                }
            }
        )
    }
}

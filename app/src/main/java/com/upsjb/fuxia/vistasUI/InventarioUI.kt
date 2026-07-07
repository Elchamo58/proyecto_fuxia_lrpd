package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.R
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.navegacion.RutasNav
import android.widget.Toast
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventarioUI(navController: NavController) {
    var productos by remember { mutableStateOf(listOf<Producto>()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todos") }
    var itemAEliminar by remember { mutableStateOf<Producto?>(null) }
    val fucsiaColor = Color(0xFFE91E63)
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        ManejadorRT.obtenerProductos { productos = it }
    }

    val filteredProductos = productos.filter {
        val matchesSearch = it.nombre.contains(searchQuery, ignoreCase = true) || 
                          it.codigo.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "Normal" -> it.stock > 5
            "Stock bajo" -> it.stock in 1..5
            "Agotados" -> it.stock == 0
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario", fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                actions = {
                    IconButton(onClick = { /* TODO: Filter logic */ }) {
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = fucsiaColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol == "Administrador" || rol == "Almacén") {
                FloatingActionButton(
                    onClick = { navController.navigate(RutasNav.RegistrarProducto.ruta) },
                    containerColor = fucsiaColor,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Registrar Producto")
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(navController, currentRoute = RutasNav.Inventario.ruta)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Buscar producto...", color = Color.LightGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(25.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF8F8F8),
                    focusedContainerColor = Color(0xFFF8F8F8),
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    focusedBorderColor = fucsiaColor.copy(alpha = 0.5f)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filters
            val filters = listOf("Todos", "Normal", "Stock bajo", "Agotados")
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    FilterChip(
                        text = filter,
                        isSelected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        accentColor = fucsiaColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredProductos) { producto ->
                    InventoryItemCard(producto, fucsiaColor, navController, onEliminar = { itemAEliminar = it })
                }
            }
        }
    }

    if (itemAEliminar != null) {
        AlertDialog(
            onDismissRequest = { itemAEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Desea eliminar el producto \"${itemAEliminar?.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    itemAEliminar?.let { prod ->
                        ManejadorRT.eliminarProducto(prod.id) { exito ->
                            if (exito) {
                                Toast.makeText(context, "Producto eliminado", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    itemAEliminar = null
                }) {
                    Text("Sí", color = fucsiaColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemAEliminar = null }) {
                    Text("No", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit, accentColor: Color) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) accentColor else Color.White,
        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            color = if (isSelected) Color.White else Color(0xFFD81B60),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun InventoryItemCard(producto: Producto, fucsiaColor: Color, navController: NavController, onEliminar: (Producto) -> Unit) {
    val (statusText, statusColor, statusBg) = when {
        producto.stock == 0 -> Triple("Agotado", Color(0xFFD32F2F), Color(0xFFFFEBEE))
        producto.stock <= 5 -> Triple("Stock bajo", Color(0xFFF57C00), Color(0xFFFFF3E0))
        else -> Triple("Normal", Color(0xFF388E3C), Color(0xFFE8F5E9))
    }
    val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(RutasNav.DetalleProducto.ruta.replace("{productoId}", producto.id))
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFF5F5F5))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Image or Placeholder
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8F8F8)),
                    contentAlignment = Alignment.Center
                ) {
                    if (producto.imagenUrl.isNotEmpty()) {
                        AsyncImage(
                            model = producto.imagenUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Inventory,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = if (producto.nombre.isBlank()) "Sin nombre" else producto.nombre,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusBg
                        ) {
                            Text(
                                text = statusText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    
                    Text(
                        text = "Cód: ${producto.codigo}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "Stock: ${producto.stock} unidades",
                        fontSize = 12.sp,
                        color = if (producto.stock <= 5) statusColor else Color.Gray,
                        fontWeight = if (producto.stock <= 5) FontWeight.Bold else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "S/ ${String.format(Locale.US, "%.2f", producto.precio)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = fucsiaColor
                    )
                }
            }
            
            if (rol == "Administrador" || rol == "Almacén") {
                HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 1.dp, modifier = Modifier.padding(horizontal = 12.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { 
                        navController.navigate(RutasNav.EditarProducto.ruta.replace("{productoId}", producto.id))
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Editar", color = Color.Gray, fontSize = 13.sp)
                    }
                    
                    if (rol == "Administrador") {
                        TextButton(onClick = { onEliminar(producto) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = fucsiaColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Eliminar", color = fucsiaColor, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}



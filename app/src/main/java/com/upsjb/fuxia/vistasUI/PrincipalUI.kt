package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.navegacion.RutasNav

@Composable
fun PrincipalUI(navController: NavController) {
    val fucsiaColor = Color(0xFFE91E63)
    val nombreCompleto = Sesion.usuarioLogueado?.nombres ?: "Noemí"
    val primerNombre = nombreCompleto.split(" ").firstOrNull() ?: "Noemí"

    var productos by remember { mutableStateOf(listOf<Producto>()) }
    var proveedoresCount by remember { mutableIntStateOf(0) }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        ManejadorRT.obtenerProductos { productos = it }
        ManejadorRT.obtenerProveedores { provs ->
            proveedoresCount = provs.size
        }
    }

    val totalProductos = productos.size
    val stockBajo = productos.count { it.stock in 1..5 }
    val agotados = productos.count { it.stock == 0 }
    
    // Lógica del Buscador y Productos Recientes
    val productosFiltrados = if (searchText.isBlank()) {
        productos.takeLast(3).reversed()
    } else {
        productos.filter { it.nombre.contains(searchText, ignoreCase = true) }.reversed()
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController)
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Header: ¡Hola, Noemí! 👋
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "¡Hola, $primerNombre!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "👋", fontSize = 26.sp)
                    }
                    Text(
                        text = "Bienvenida de vuelta",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                
                Box {
                    IconButton(onClick = { navController.navigate(RutasNav.Alertas.ruta) }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notificaciones",
                            modifier = Modifier.size(28.dp),
                            tint = Color.Black
                        )
                    }
                    Surface(
                        color = fucsiaColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(10.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-8).dp, y = 8.dp)
                            .border(1.5.dp, Color.White, CircleShape)
                    ) {}
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Resumen General Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = fucsiaColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Resumen general", 
                        color = Color.White.copy(alpha = 0.9f), 
                        fontSize = 15.sp, 
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 2.dp, bottom = 16.dp)
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResumenItemDash(Modifier.weight(1f), totalProductos.toString(), "Total productos", Icons.Default.Inventory2, Color(0xFFE91E63))
                        ResumenItemDash(Modifier.weight(1f), stockBajo.toString(), "Stock bajo", Icons.Default.Warning, Color(0xFFFBC02D))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResumenItemDash(Modifier.weight(1f), agotados.toString(), "Agotados", Icons.Default.Cancel, Color(0xFFD32F2F))
                        ResumenItemDash(Modifier.weight(1f), proveedoresCount.toString(), "Proveedores", Icons.Default.LocalShipping, Color(0xFF4CAF50))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Search Bar
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar producto...", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = Color.Gray)
                        }
                    }
                },
                shape = RoundedCornerShape(25.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF8F8F8),
                    focusedContainerColor = Color(0xFFF8F8F8),
                    unfocusedBorderColor = Color(0xFFEEEEEE),
                    focusedBorderColor = fucsiaColor.copy(alpha = 0.5f)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Accesos rápidos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            
            Spacer(modifier = Modifier.height(16.dp))

            // Grid dinámico según rol
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Fila 1
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (rol == "Administrador" || rol == "Almacén") {
                        AccesoRapidoItem("Registrar\nproducto", Icons.Default.Add, Color(0xFFFFF0F3), fucsiaColor, Modifier.weight(1f)) {
                            navController.navigate(RutasNav.RegistrarProducto.ruta)
                        }
                    }
                    
                    AccesoRapidoItem("Inventario", Icons.Default.Inventory, Color(0xFFE3F2FD), Color(0xFF1E88E5), Modifier.weight(1f)) {
                        navController.navigate(RutasNav.Inventario.ruta)
                    }

                    if (rol == "Administrador" || rol == "Almacén") {
                        AccesoRapidoItem("Categorías", Icons.Default.LocalOffer, Color(0xFFF3E5F5), Color(0xFF8E24AA), Modifier.weight(1f)) {
                            navController.navigate(RutasNav.Categorias.ruta)
                        }
                    } else {
                        // Spacer para mantener el grid si solo hay 2 items
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                
                // Fila 2
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (rol == "Administrador" || rol == "Almacén") {
                        AccesoRapidoItem("Proveedores", Icons.Default.LocalShipping, Color(0xFFE8F5E9), Color(0xFF43A047), Modifier.weight(1f)) {
                            navController.navigate(RutasNav.Proveedores.ruta)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    AccesoRapidoItem("Alertas", Icons.Default.Notifications, Color(0xFFFFF3E0), Color(0xFFFB8C00), Modifier.weight(1f)) {
                        navController.navigate(RutasNav.Alertas.ruta)
                    }

                    if (rol == "Administrador") {
                        AccesoRapidoItem("Usuarios", Icons.Default.Group, Color(0xFFEDE7F6), Color(0xFF5E35B1), Modifier.weight(1f)) {
                            navController.navigate(RutasNav.Usuarios.ruta)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Productos Recientes / Resultados de Búsqueda
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (searchText.isBlank()) "Productos recientes" else "Resultados de búsqueda",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                if (searchText.isBlank()) {
                    Text(
                        text = "Ver todos >",
                        fontSize = 12.sp,
                        color = fucsiaColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { navController.navigate(RutasNav.Inventario.ruta) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (productosFiltrados.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                        Text("No se encontraron productos", color = Color.Gray)
                    }
                } else {
                    productosFiltrados.forEach { producto ->
                        RecentProductCard(producto, fucsiaColor) {
                            navController.navigate(RutasNav.DetalleProducto.ruta.replace("{productoId}", producto.id))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ResumenItemDash(modifier: Modifier, valor: String, etiqueta: String, icon: ImageVector, iconColor: Color) {
    Surface(
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = etiqueta,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = valor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.Black,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
fun RecentProductCard(producto: Producto, fucsiaColor: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF5F5F5))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF0F3)),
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
                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = fucsiaColor.copy(alpha = 0.5f))
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = producto.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                Row {
                    Text(text = "Stock: ", fontSize = 13.sp, color = Color.Gray)
                    Text(text = producto.stock.toString(), fontSize = 13.sp, color = if (producto.stock > 0) Color(0xFF4CAF50) else Color.Red, fontWeight = FontWeight.Bold)
                }
            }
            
            IconButton(onClick = onClick) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Ver detalle", tint = Color.Gray)
            }
        }
    }
}


@Composable
fun AccesoRapidoItem(label: String, icon: ImageVector, bgColor: Color, iconColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable { onClick() }
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Black,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

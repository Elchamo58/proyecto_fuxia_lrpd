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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.modelo.Proveedor
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProveedoresUI(navController: NavController) {
    val fucsiaColor = Color(0xFFE91E63)
    var proveedores by remember { mutableStateOf(listOf<Proveedor>()) }
    var productos by remember { mutableStateOf(listOf<Producto>()) }
    var searchQuery by remember { mutableStateOf("") }
    var itemAEliminar by remember { mutableStateOf<Proveedor?>(null) }
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        ManejadorRT.obtenerProveedores { proveedores = it }
        ManejadorRT.obtenerProductos { productos = it }
    }

    val filteredProveedores = proveedores.filter {
        it.nombre.contains(searchQuery, ignoreCase = true) || it.ruc.contains(searchQuery)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Proveedores", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol == "Administrador" || rol == "Almacén") {
                FloatingActionButton(
                    onClick = { navController.navigate(RutasNav.RegistrarProveedor.ruta) },
                    containerColor = fucsiaColor,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Proveedor")
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(navController, currentRoute = RutasNav.Proveedores.ruta)
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Buscador
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Buscar proveedor...", color = Color.LightGray) },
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
                items(filteredProveedores) { proveedor ->
                    val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(RutasNav.DetalleProveedor.ruta.replace("{proveedorId}", proveedor.id))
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
                            // Logo del proveedor
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFF0F3)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (proveedor.imagenUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = proveedor.imagenUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        placeholder = rememberVectorPainter(Icons.Default.Storefront),
                                        error = rememberVectorPainter(Icons.Default.Storefront)
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = fucsiaColor.copy(alpha = 0.6f),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = proveedor.nombre,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = proveedor.telefono, fontSize = 14.sp, color = Color.Gray)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = proveedor.correo, fontSize = 14.sp, color = Color.Gray)
                                }
                            }

                            Column {
                                if (rol == "Administrador" || rol == "Almacén") {
                                    IconButton(onClick = { 
                                        navController.navigate(RutasNav.EditarProveedor.ruta.replace("{proveedorId}", proveedor.id))
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.Gray, modifier = Modifier.size(20.dp))
                                    }
                                }
                                
                                if (rol == "Administrador") {
                                    IconButton(onClick = {
                                        itemAEliminar = proveedor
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
    }

    if (itemAEliminar != null) {
        val countAsociados = productos.count { it.proveedor == itemAEliminar?.nombre }
        val tieneProductos = countAsociados > 0

        AlertDialog(
            onDismissRequest = { itemAEliminar = null },
            title = { Text(if (tieneProductos) "Acción bloqueada" else "Eliminar proveedor") },
            text = { 
                if (tieneProductos) {
                    Text("No se puede eliminar el proveedor \"${itemAEliminar?.nombre}\" porque tiene $countAsociados producto(s) asociado(s).")
                } else {
                    Text("¿Desea eliminar el proveedor \"${itemAEliminar?.nombre}\"?")
                }
            },
            confirmButton = {
                if (tieneProductos) {
                    TextButton(onClick = { itemAEliminar = null }) {
                        Text("Entendido", color = fucsiaColor)
                    }
                } else {
                    TextButton(onClick = {
                        itemAEliminar?.let { prov ->
                            ManejadorRT.eliminarProveedor(prov.id) { exito ->
                                if (exito) {
                                    Toast.makeText(context, "Proveedor eliminado", Toast.LENGTH_SHORT).show()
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

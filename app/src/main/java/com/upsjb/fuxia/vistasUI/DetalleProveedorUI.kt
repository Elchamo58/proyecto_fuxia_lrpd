package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.modelo.Proveedor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleProveedorUI(navController: NavController, proveedorId: String) {
    var proveedor by remember { mutableStateOf<Proveedor?>(null) }
    var productos by remember { mutableStateOf(listOf<Producto>()) }
    val fucsiaColor = Color(0xFFE91E63)

    LaunchedEffect(proveedorId) {
        ManejadorRT.obtenerProveedores { provs ->
            proveedor = provs.find { it.id == proveedorId }
            ManejadorRT.obtenerProductos { prods ->
                // Filtramos por el nombre del proveedor (asegúrate que coincida)
                productos = prods.filter { it.proveedor == proveedor?.nombre }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detalle de Proveedor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        proveedor?.let { prov ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // 1. Imagen de Cabecera
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(Color(0xFFFFF0F3)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (prov.imagenUrl.isNotEmpty()) {
                            AsyncImage(
                                model = prov.imagenUrl,
                                contentDescription = prov.nombre,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = fucsiaColor.copy(alpha = 0.3f)
                            )
                        }
                    }
                }

                // 2. Información del Proveedor
                item {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = prov.nombre,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFFF5F5F5))
                        
                        InfoRow(Icons.Default.Badge, "RUC", prov.ruc)
                        InfoRow(Icons.Default.Person, "Contacto", prov.contacto)
                        InfoRow(Icons.Default.Phone, "Teléfono", prov.telefono)
                        InfoRow(Icons.Default.Email, "Correo", prov.correo)
                        InfoRow(Icons.Default.LocationOn, "Dirección", prov.direccion)
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "Productos suministrados (${productos.size})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // 3. Lista de Productos
                if (productos.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No tiene productos registrados", color = Color.Gray)
                        }
                    }
                } else {
                    items(productos) { producto ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
                            ProductoMiniCard(producto, fucsiaColor)
                        }
                    }
                }
                
                // Espacio final
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = fucsiaColor)
        }
    }
}

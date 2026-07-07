package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Producto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasUI(navController: NavController) {
    val fucsiaColor = Color(0xFFE91E63)
    var productos by remember { mutableStateOf(listOf<Producto>()) }
    
    LaunchedEffect(Unit) {
        ManejadorRT.obtenerProductos { productos = it }
    }
    
    val stockBajo = productos.filter { it.stock in 1..5 }
    val agotados = productos.filter { it.stock == 0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alertas de Stock", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        containerColor = Color(0xFFF8F8F8)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agotados.isNotEmpty()) {
                item {
                    Text("Agotados", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
                }
                items(agotados) { producto ->
                    AlertaItem(producto, "Sin stock", Color(0xFFD32F2F))
                }
            }
            
            if (stockBajo.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Stock Bajo", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
                }
                items(stockBajo) { producto ->
                    AlertaItem(producto, "Quedan ${producto.stock} unidades", Color(0xFFFBC02D))
                }
            }
            
            if (agotados.isEmpty() && stockBajo.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay alertas de stock", color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun AlertaItem(producto: Producto, mensaje: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.1f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = color)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(producto.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(mensaje, color = color, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

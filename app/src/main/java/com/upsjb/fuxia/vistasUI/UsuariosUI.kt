package com.upsjb.fuxia.vistasUI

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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upsjb.fuxia.accesoDatos.ManejadorRT
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.modelo.Usuario
import com.upsjb.fuxia.navegacion.RutasNav

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosUI(navController: NavController, viewModel: RegistroViewModel = viewModel()) {
    val rolSesion = Sesion.usuarioLogueado?.rol ?: "Vendedor"
    
    // Bloqueo de seguridad si alguien intenta entrar por URL o navegación forzada
    if (rolSesion != "Administrador") {
        LaunchedEffect(Unit) {
            navController.popBackStack()
        }
    }

    var usuarios by remember { mutableStateOf(listOf<Usuario>()) }
    val fucsiaColor = Color(0xFFE91E63)
    var showDeleteDialog by remember { mutableStateOf<Usuario?>(null) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        ManejadorRT.obtenerUsuarios { usuarios = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Usuarios", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = fucsiaColor)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    viewModel.limpiarCampos()
                    navController.navigate(RutasNav.Registro.ruta) 
                },
                containerColor = fucsiaColor,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Usuario")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (usuarios.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay usuarios registrados", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.padding(8.dp)) {
                    items(usuarios) { usuario ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // FOTO DEL USUARIO (Inicial)
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(if (usuario.estado == "Activo") Color(0xFFFFF0F3) else Color(0xFFF5F5F5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (usuario.nombres.firstOrNull() ?: 'U').toString().uppercase(),
                                        color = if (usuario.estado == "Activo") fucsiaColor else Color.Gray,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { navController.navigate("detalleUsuario/${usuario.id}") }
                                ) {
                                    Text(
                                        text = "${usuario.nombres} ${usuario.apellidos}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (usuario.estado == "Inactivo") Color.Gray else Color.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        // Etiqueta de Rol con fondo suave
                                        Surface(
                                            color = if (usuario.estado == "Activo") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .background(
                                                            if (usuario.estado == "Activo") Color(0xFF4CAF50) else Color.Red,
                                                            CircleShape
                                                        )
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (usuario.rol.isEmpty()) "Pendiente" else usuario.rol,
                                                    color = if (usuario.estado == "Activo") Color(0xFF2E7D32) else Color(0xFFC62828),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        
                                        Text(
                                            text = " • @${usuario.usuario}",
                                            color = Color.Gray,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                    
                                    Text(
                                        text = "DNI: ${usuario.dni}",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { 
                                            viewModel.cargarUsuario(usuario)
                                            navController.navigate(RutasNav.Registro.ruta) 
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color(0xFFBDBDBD), modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(
                                        onClick = { showDeleteDialog = usuario },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = fucsiaColor.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Desea eliminar el usuario \"${showDeleteDialog?.nombres} ${showDeleteDialog?.apellidos}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog?.id?.let { id ->
                            ManejadorRT.eliminarUsuario(id) {
                                showDeleteDialog = null
                            }
                        }
                    }
                ) {
                    Text("Sí", color = fucsiaColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("No", color = Color.Gray)
                }
            }
        )
    }
}

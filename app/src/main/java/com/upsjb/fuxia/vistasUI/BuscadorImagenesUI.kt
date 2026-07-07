package com.upsjb.fuxia.vistasUI

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun BuscadorImagenesDialog(
    onDismiss: () -> Unit,
    onImageSelected: (String) -> Unit
) {
    var urlPegada by remember { mutableStateOf("") }
    val fucsiaColor = Color(0xFFE91E63)
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Obtener Imagen",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Text("X", fontWeight = FontWeight.ExtraBold, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // OPCIÓN 1: IR A GOOGLE
                Text("1. Buscar en Internet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Busca la imagen que desees en Google Imágenes.", color = Color.Gray, fontSize = 12.sp)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=joyeria&tbm=isch"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ir a Google Imágenes")
                }

                Spacer(modifier = Modifier.height(40.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(40.dp))

                // OPCIÓN 2: PEGAR ENLACE DIRECTO
                Text("2. Pegar enlace de la imagen", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Copia el enlace de la imagen (debe terminar en .jpg, .png, etc.) y pégalo aquí.", color = Color.Gray, fontSize = 12.sp)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = urlPegada,
                    onValueChange = { urlPegada = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("https://ejemplo.com/imagen.jpg", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                
                if (urlPegada.isNotBlank()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { onImageSelected(urlPegada) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = fucsiaColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Confirmar y Guardar Imagen", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Cancelar", color = Color.Gray)
                }
            }
        }
    }
}

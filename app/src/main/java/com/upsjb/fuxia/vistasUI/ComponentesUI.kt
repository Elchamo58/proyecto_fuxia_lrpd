package com.upsjb.fuxia.vistasUI

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.upsjb.fuxia.navegacion.RutasNav

@Composable
fun BottomNavigationBar(navController: NavController, currentRoute: String = RutasNav.Principal.ruta) {
    val fucsiaColor = Color(0xFFE91E63)
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.height(80.dp)
    ) {
        NavigationBarItem(
            selected = currentRoute == RutasNav.Principal.ruta,
            onClick = { 
                if (currentRoute != RutasNav.Principal.ruta) {
                    navController.navigate(RutasNav.Principal.ruta) {
                        popUpTo(RutasNav.Principal.ruta) { inclusive = true }
                    }
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Inicio") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = fucsiaColor,
                selectedTextColor = fucsiaColor,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == RutasNav.Inventario.ruta,
            onClick = { 
                if (currentRoute != RutasNav.Inventario.ruta) {
                    navController.navigate(RutasNav.Inventario.ruta)
                }
            },
            icon = { Icon(Icons.Default.Inventory, contentDescription = null) },
            label = { Text("Inventario") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = fucsiaColor,
                selectedTextColor = fucsiaColor,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == RutasNav.Alertas.ruta,
            onClick = { 
                if (currentRoute != RutasNav.Alertas.ruta) {
                    navController.navigate(RutasNav.Alertas.ruta)
                }
            },
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            label = { Text("Alertas") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = fucsiaColor,
                selectedTextColor = fucsiaColor,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == RutasNav.Perfil.ruta,
            onClick = { 
                if (currentRoute != RutasNav.Perfil.ruta) {
                    navController.navigate(RutasNav.Perfil.ruta)
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Perfil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = fucsiaColor,
                selectedTextColor = fucsiaColor,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isRequired: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row {
            Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            if (isRequired) {
                Text(text = " *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Red)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFEEEEEE),
                focusedBorderColor = Color(0xFFE91E63)
            )
        )
    }
}

@Composable
fun CustomDropdownField(
    label: String,
    value: String,
    placeholder: String,
    isRequired: Boolean = false,
    onClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row {
            Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            if (isRequired) {
                Text(text = " *", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Red)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFFE91E63)) },
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = Color(0xFFEEEEEE),
                disabledTextColor = Color.Black,
                disabledPlaceholderColor = Color.LightGray,
                disabledTrailingIconColor = Color(0xFFE91E63)
            )
        )
    }
}

package com.upsjb.fuxia.modelo

data class Usuario(
    val id: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val dni: String = "",
    val telefono: String = "",
    val email: String = "",
    val usuario: String = "",
    val password: String = "",
    val rol: String = "", // Administrador, Almacén, Vendedor
    val estado: String = "Activo" // Activo, Inactivo
)

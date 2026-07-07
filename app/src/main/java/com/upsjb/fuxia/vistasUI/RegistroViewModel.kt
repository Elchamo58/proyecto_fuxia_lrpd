package com.upsjb.fuxia.vistasUI

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.upsjb.fuxia.modelo.Usuario

class RegistroViewModel : ViewModel() {
    var id by mutableStateOf<String?>(null)
    // Paso 1
    var nombres by mutableStateOf("")
    var apellidos by mutableStateOf("")
    var dni by mutableStateOf("")
    var telefono by mutableStateOf("")

    // Paso 2
    var email by mutableStateOf("")
    var usuario by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmarPassword by mutableStateOf("")
    var rol by mutableStateOf("Vendedor")
    var estado by mutableStateOf("Activo")

    fun obtenerUsuarioCompleto(): Usuario {
        return Usuario(
            id = id ?: "",
            nombres = nombres,
            apellidos = apellidos,
            dni = dni,
            telefono = telefono,
            email = email,
            usuario = usuario,
            password = password,
            rol = rol,
            estado = estado
        )
    }

    fun limpiarCampos() {
        id = null
        nombres = ""
        apellidos = ""
        dni = ""
        telefono = ""
        email = ""
        usuario = ""
        password = ""
        confirmarPassword = ""
        rol = "Vendedor"
        estado = "Activo"
    }

    fun cargarUsuario(usuario: Usuario) {
        id = usuario.id
        nombres = usuario.nombres
        apellidos = usuario.apellidos
        dni = usuario.dni
        telefono = usuario.telefono
        email = usuario.email
        this.usuario = usuario.usuario
        password = usuario.password
        confirmarPassword = usuario.password
        rol = usuario.rol
        estado = usuario.estado
    }
}

package com.upsjb.fuxia.modelo

data class Producto(
    val id: String = "",
    val codigo: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0,
    val categoria: String = "",
    val proveedor: String = "",
    val imagenUrl: String = ""
)

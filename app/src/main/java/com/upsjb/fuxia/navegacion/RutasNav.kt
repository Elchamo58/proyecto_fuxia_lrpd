package com.upsjb.fuxia.navegacion

sealed class RutasNav(val ruta:String) {

    object PantallaInicio: RutasNav("pantallaInicio")

    object Inicio: RutasNav("inicio")
    object Principal: RutasNav("principal")
    object Registro: RutasNav("registro")
    object RegistroPaso2: RutasNav("registroPaso2")
    object RegistroExitoso: RutasNav("registroExitoso")
    object Productos: RutasNav("productos")
    object Inventario: RutasNav("inventario")
    object Usuarios: RutasNav("usuarios")
    object RegistrarUsuario: RutasNav("registrarUsuario")
    object EditarUsuario: RutasNav("editarUsuario/{usuarioId}")
    object DetalleUsuario: RutasNav("detalleUsuario/{usuarioId}")
    object RegistrarProducto: RutasNav("registrarProducto")
    object EditarProducto: RutasNav("editarProducto/{productoId}")
    object DetalleProducto: RutasNav("detalleProducto/{productoId}")
    object Categorias: RutasNav("categorias")
    object RegistrarCategoria: RutasNav("registrarCategoria")
    object EditarCategoria: RutasNav("editarCategoria/{categoriaId}")
    object DetalleCategoria: RutasNav("detalleCategoria/{categoriaId}")
    object Proveedores: RutasNav("proveedores")
    object RegistrarProveedor: RutasNav("registrarProveedor")
    object EditarProveedor: RutasNav("editarProveedor/{proveedorId}")
    object DetalleProveedor: RutasNav("detalleProveedor/{proveedorId}")
    object Alertas: RutasNav("alertas")
    object Perfil: RutasNav("perfil")
    object CerrarSesion: RutasNav("cerrarSesion")
}
package com.upsjb.fuxia.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upsjb.fuxia.vistasUI.InicioUI
import com.upsjb.fuxia.vistasUI.PantallaInicioUI
import com.upsjb.fuxia.vistasUI.PrincipalUI
import com.upsjb.fuxia.vistasUI.RegistroUI
import com.upsjb.fuxia.vistasUI.RegistroPaso2UI
import com.upsjb.fuxia.vistasUI.RegistroExitosoUI
import com.upsjb.fuxia.vistasUI.RegistrarProductoUI
import com.upsjb.fuxia.vistasUI.RegistroViewModel
import com.upsjb.fuxia.vistasUI.ProductosUI
import com.upsjb.fuxia.vistasUI.InventarioUI
import com.upsjb.fuxia.vistasUI.UsuariosUI
import com.upsjb.fuxia.vistasUI.CategoriasUI
import com.upsjb.fuxia.vistasUI.RegistrarCategoriaUI
import com.upsjb.fuxia.vistasUI.ProveedoresUI
import com.upsjb.fuxia.vistasUI.RegistrarProveedorUI
import com.upsjb.fuxia.vistasUI.AlertasUI
import com.upsjb.fuxia.vistasUI.PerfilUI
import com.upsjb.fuxia.vistasUI.CerrarSesionUI
import com.upsjb.fuxia.vistasUI.DetalleProductoUI
import com.upsjb.fuxia.vistasUI.DetalleCategoriaUI
import com.upsjb.fuxia.vistasUI.DetalleProveedorUI
import com.upsjb.fuxia.vistasUI.DetalleUsuarioUI

@Composable
fun Navegacion(){

    val navController = rememberNavController()
    val registroViewModel: RegistroViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = RutasNav.PantallaInicio.ruta
    ){

        composable(RutasNav.PantallaInicio.ruta){
            PantallaInicioUI(navController)
        }

        composable(RutasNav.Inicio.ruta){
            InicioUI(navController)
        }

        composable(RutasNav.Principal.ruta){
            PrincipalUI(navController)
        }

        composable(RutasNav.Registro.ruta){
            RegistroUI(navController, registroViewModel)
        }

        composable(RutasNav.RegistroPaso2.ruta){
            RegistroPaso2UI(navController, registroViewModel)
        }

        composable(RutasNav.RegistroExitoso.ruta){
            RegistroExitosoUI(navController)
        }

        composable(RutasNav.Productos.ruta){
            ProductosUI(navController)
        }

        composable(RutasNav.Inventario.ruta){
            InventarioUI(navController)
        }

        composable(RutasNav.Usuarios.ruta){
            UsuariosUI(navController, registroViewModel)
        }

        composable(RutasNav.RegistrarUsuario.ruta){
            RegistroUI(navController, registroViewModel)
        }

        composable(RutasNav.EditarUsuario.ruta){
            RegistroUI(navController, registroViewModel)
        }

        composable(RutasNav.DetalleUsuario.ruta){ backStackEntry ->
            val usuarioId = backStackEntry.arguments?.getString("usuarioId")
            usuarioId?.let { DetalleUsuarioUI(navController, it) }
        }

        composable(RutasNav.RegistrarProducto.ruta){
            RegistrarProductoUI(navController)
        }

        composable(RutasNav.EditarProducto.ruta) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getString("productoId")
            RegistrarProductoUI(navController, productoId)
        }

        composable(RutasNav.Categorias.ruta){
            CategoriasUI(navController)
        }

        composable(RutasNav.RegistrarCategoria.ruta){
            RegistrarCategoriaUI(navController)
        }

        composable(RutasNav.EditarCategoria.ruta){ backStackEntry ->
            val categoriaId = backStackEntry.arguments?.getString("categoriaId")
            RegistrarCategoriaUI(navController, categoriaId)
        }

        composable(RutasNav.DetalleCategoria.ruta){ backStackEntry ->
            val categoriaId = backStackEntry.arguments?.getString("categoriaId")
            categoriaId?.let { DetalleCategoriaUI(navController, it) }
        }

        composable(RutasNav.Proveedores.ruta){
            ProveedoresUI(navController)
        }

        composable(RutasNav.RegistrarProveedor.ruta){
            RegistrarProveedorUI(navController)
        }

        composable(RutasNav.EditarProveedor.ruta){ backStackEntry ->
            val proveedorId = backStackEntry.arguments?.getString("proveedorId")
            RegistrarProveedorUI(navController, proveedorId)
        }

        composable(RutasNav.DetalleProveedor.ruta){ backStackEntry ->
            val proveedorId = backStackEntry.arguments?.getString("proveedorId")
            proveedorId?.let { DetalleProveedorUI(navController, it) }
        }

        composable(RutasNav.Alertas.ruta){
            AlertasUI(navController)
        }

        composable(RutasNav.Perfil.ruta){
            PerfilUI(navController)
        }

        composable(RutasNav.CerrarSesion.ruta){
            CerrarSesionUI(navController)
        }

        composable(RutasNav.DetalleProducto.ruta){ backStackEntry ->
            val productoId = backStackEntry.arguments?.getString("productoId")
            productoId?.let { DetalleProductoUI(navController, it) }
        }
    }
}
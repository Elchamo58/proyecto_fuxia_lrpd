package com.upsjb.fuxia.accesoDatos

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.upsjb.fuxia.modelo.Sesion
import com.upsjb.fuxia.modelo.Usuario
import com.upsjb.fuxia.modelo.Producto
import com.upsjb.fuxia.modelo.Categoria
import com.upsjb.fuxia.modelo.Proveedor

class ManejadorRT {
    companion object {
        private val db = FirebaseDatabase.getInstance().reference
        private val dbUsuarios = db.child("Usuarios")
        private val dbProductos = db.child("Productos")
        private val dbCategorias = db.child("Categorias")
        private val dbProveedores = db.child("Proveedores")

        fun verificarDniUnico(dni: String, idExcluido: String? = null, callback: (Boolean) -> Unit) {
            dbUsuarios.orderByChild("dni").equalTo(dni)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var existe = false
                        for (child in snapshot.children) {
                            if (child.key != idExcluido) {
                                existe = true
                                break
                            }
                        }
                        callback(!existe)
                    }
                    override fun onCancelled(error: DatabaseError) { callback(false) }
                })
        }

        fun registrarUsuario(usuario: Usuario, callback: (Boolean, String) -> Unit) {
            val usuarioLogueado = Sesion.usuarioLogueado
            // Permitir si es registro público (null) o si el logueado es Administrador
            if (usuarioLogueado != null && usuarioLogueado.rol != "Administrador") {
                return callback(false, "No tienes permisos para registrar usuarios")
            }
            // Primero verificamos el nombre de usuario
            dbUsuarios.orderByChild("usuario").equalTo(usuario.usuario)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            callback(false, "Ese nombre de usuario ya existe")
                        } else {
                            // Luego verificamos el correo electrónico
                            dbUsuarios.orderByChild("email").equalTo(usuario.email)
                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(emailSnapshot: DataSnapshot) {
                                        if (emailSnapshot.exists()) {
                                            callback(false, "El correo ya existe")
                                        } else {
                                            // Tercero verificamos el DNI
                                            dbUsuarios.orderByChild("dni").equalTo(usuario.dni)
                                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                                    override fun onDataChange(dniSnapshot: DataSnapshot) {
                                                        if (dniSnapshot.exists()) {
                                                            callback(false, "El DNI ya está registrado")
                                                        } else {
                                                            // Si todos son únicos, registramos
                                                            val clave = dbUsuarios.push().key
                                                            if (clave != null) {
                                                                val usuarioConId = usuario.copy(id = clave)
                                                                dbUsuarios.child(clave).setValue(usuarioConId)
                                                                    .addOnCompleteListener { task ->
                                                                        if (task.isSuccessful) {
                                                                            callback(true, "Usuario registrado correctamente")
                                                                        } else {
                                                                            callback(false, "Error al registrar: ${task.exception?.message}")
                                                                        }
                                                                    }
                                                            }
                                                        }
                                                    }

                                                    override fun onCancelled(error: DatabaseError) {
                                                        callback(false, "Error al verificar DNI: ${error.message}")
                                                    }
                                                })
                                        }
                                    }

                                    override fun onCancelled(error: DatabaseError) {
                                        callback(false, "Error al verificar correo: ${error.message}")
                                    }
                                })
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        callback(false, "Error al verificar usuario: ${error.message}")
                    }
                })
        }

        fun login(usuario: String, password: String, callback: (Usuario?, String?) -> Unit) {
            dbUsuarios.orderByChild("usuario").equalTo(usuario)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var usuarioEncontrado: Usuario? = null
                        var errorMsg: String? = null
                        
                        for (child in snapshot.children) {
                            val user = child.getValue(Usuario::class.java)
                            if (user?.password == password) {
                                if (user.estado == "Inactivo") {
                                    errorMsg = "Tu cuenta está desactivada. Contacta al administrador."
                                } else {
                                    usuarioEncontrado = user
                                }
                                break
                            }
                        }
                        
                        if (usuarioEncontrado == null && errorMsg == null) {
                            errorMsg = "Usuario o contraseña incorrectos"
                        }
                        
                        callback(usuarioEncontrado, errorMsg)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        callback(null, "Error de conexión: ${error.message}")
                    }
                })
        }

        fun obtenerUsuarios(callback: (List<Usuario>) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador") return callback(emptyList())
            
            dbUsuarios.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lista = mutableListOf<Usuario>()
                    for (child in snapshot.children) {
                        child.getValue(Usuario::class.java)?.let { usuario ->
                            lista.add(usuario.copy(id = child.key ?: ""))
                        }
                    }
                    callback(lista)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        fun eliminarUsuario(id: String, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol != "Administrador") return callback(false)
            dbUsuarios.child(id).removeValue().addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        fun actualizarUsuario(usuario: Usuario, callback: (Boolean, String) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol != "Administrador") return callback(false, "No tienes permisos")
            if (usuario.id.isEmpty()) return callback(false, "ID de usuario inválido")

            // Verificar DNI duplicado excluyendo el usuario actual
            dbUsuarios.orderByChild("dni").equalTo(usuario.dni)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var dniExiste = false
                        for (child in snapshot.children) {
                            if (child.key != usuario.id) {
                                dniExiste = true
                                break
                            }
                        }

                        if (dniExiste) {
                            callback(false, "El DNI ya está registrado")
                        } else {
                            // Verificar Usuario duplicado
                            dbUsuarios.orderByChild("usuario").equalTo(usuario.usuario)
                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(uSnapshot: DataSnapshot) {
                                        var usuarioExiste = false
                                        for (child in uSnapshot.children) {
                                            if (child.key != usuario.id) {
                                                usuarioExiste = true
                                                break
                                            }
                                        }

                                        if (usuarioExiste) {
                                            callback(false, "Ese nombre de usuario ya existe")
                                        } else {
                                            // Verificar Email duplicado
                                            dbUsuarios.orderByChild("email").equalTo(usuario.email)
                                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                                    override fun onDataChange(eSnapshot: DataSnapshot) {
                                                        var emailExiste = false
                                                        for (child in eSnapshot.children) {
                                                            if (child.key != usuario.id) {
                                                                emailExiste = true
                                                                break
                                                            }
                                                        }
                                                        if (emailExiste) {
                                                            callback(false, "El correo ya existe")
                                                        } else {
                                                            dbUsuarios.child(usuario.id).setValue(usuario).addOnCompleteListener {
                                                                if (it.isSuccessful) callback(true, "Usuario actualizado correctamente")
                                                                else callback(false, "Error al actualizar")
                                                            }
                                                        }
                                                    }
                                                    override fun onCancelled(error: DatabaseError) { callback(false, error.message) }
                                                })
                                        }
                                    }
                                    override fun onCancelled(error: DatabaseError) { callback(false, error.message) }
                                })
                        }
                    }
                    override fun onCancelled(error: DatabaseError) { callback(false, error.message) }
                })
        }

        // CRUD Productos
        fun agregarProducto(producto: Producto, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador" && rol != "Almacén") return callback(false)
            val key = dbProductos.push().key ?: return callback(false)
            val productoConId = producto.copy(id = key)
            dbProductos.child(key).setValue(productoConId).addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        fun obtenerProductos(callback: (List<Producto>) -> Unit) {
            dbProductos.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lista = mutableListOf<Producto>()
                    for (child in snapshot.children) {
                        child.getValue(Producto::class.java)?.let { lista.add(it) }
                    }
                    callback(lista)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        fun eliminarProducto(id: String, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol != "Administrador") return callback(false)
            dbProductos.child(id).removeValue().addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        fun actualizarProducto(producto: Producto, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador" && rol != "Almacén") return callback(false)
            if (producto.id.isEmpty()) return callback(false)
            dbProductos.child(producto.id).setValue(producto).addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        // CRUD Categorías
        fun agregarCategoria(categoria: Categoria, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador" && rol != "Almacén") return callback(false)
            val key = dbCategorias.push().key ?: return callback(false)
            val catConId = categoria.copy(id = key)
            dbCategorias.child(key).setValue(catConId).addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        fun obtenerCategorias(callback: (List<Categoria>) -> Unit) {
            dbCategorias.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lista = mutableListOf<Categoria>()
                    for (child in snapshot.children) {
                        child.getValue(Categoria::class.java)?.let { lista.add(it) }
                    }
                    callback(lista)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        fun eliminarCategoria(id: String, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol != "Administrador") return callback(false)
            dbCategorias.child(id).removeValue().addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        fun actualizarCategoria(categoria: Categoria, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador" && rol != "Almacén") return callback(false)
            if (categoria.id.isEmpty()) return callback(false)
            dbCategorias.child(categoria.id).setValue(categoria).addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        // CRUD Proveedores
        fun agregarProveedor(proveedor: Proveedor, callback: (Boolean, String) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador" && rol != "Almacén") return callback(false, "Permiso denegado")
            
            // Verificar RUC duplicado
            dbProveedores.orderByChild("ruc").equalTo(proveedor.ruc)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            callback(false, "El RUC ya está registrado")
                        } else {
                            // Verificar Teléfono duplicado
                            dbProveedores.orderByChild("telefono").equalTo(proveedor.telefono)
                                .addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(telSnapshot: DataSnapshot) {
                                        if (telSnapshot.exists()) {
                                            callback(false, "El teléfono ya está registrado para otro proveedor")
                                        } else {
                                            val key = dbProveedores.push().key ?: return callback(false, "Error al generar ID")
                                            val provConId = proveedor.copy(id = key)
                                            dbProveedores.child(key).setValue(provConId).addOnCompleteListener {
                                                if (it.isSuccessful) callback(true, "Proveedor guardado")
                                                else callback(false, "Error al guardar")
                                            }
                                        }
                                    }
                                    override fun onCancelled(error: DatabaseError) {
                                        callback(false, "Error: ${error.message}")
                                    }
                                })
                        }
                    }
                    override fun onCancelled(error: DatabaseError) {
                        callback(false, "Error: ${error.message}")
                    }
                })
        }

        fun obtenerProveedores(callback: (List<Proveedor>) -> Unit) {
            dbProveedores.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lista = mutableListOf<Proveedor>()
                    for (child in snapshot.children) {
                        child.getValue(Proveedor::class.java)?.let { lista.add(it) }
                    }
                    callback(lista)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        fun eliminarProveedor(id: String, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: "Vendedor"
            if (rol != "Administrador") return callback(false)
            dbProveedores.child(id).removeValue().addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }

        fun actualizarProveedor(proveedor: Proveedor, callback: (Boolean) -> Unit) {
            val rol = Sesion.usuarioLogueado?.rol ?: ""
            if (rol != "Administrador" && rol != "Almacén") return callback(false)
            if (proveedor.id.isEmpty()) return callback(false)
            dbProveedores.child(proveedor.id).setValue(proveedor).addOnCompleteListener {
                callback(it.isSuccessful)
            }
        }
    }
}

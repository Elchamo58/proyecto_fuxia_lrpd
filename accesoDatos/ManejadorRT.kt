package com.upsjb.fuxia.accesoDatos

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.upsjb.fuxia.modelo.Usuario
import com.upsjb.fuxia.modelo.Producto

class ManejadorRT {
    companion object {
        private val db = FirebaseDatabase.getInstance().reference
        private val dbUsuarios = db.child("Usuarios")
        private val dbProductos = db.child("Productos")

        fun registrarUsuario(usuario: Usuario, callback: (Boolean, String) -> Unit) {
            dbUsuarios.orderByChild("usuario").equalTo(usuario.usuario)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            callback(false, "Ese usuario ya existe")
                        } else {
                            val clave = dbUsuarios.push().key
                            if (clave != null) {
                                dbUsuarios.child(clave).setValue(usuario)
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
                        callback(false, "Error: ${error.message}")
                    }
                })
        }

        fun login(usuario: String, password: String, callback: (Usuario?) -> Unit) {
            dbUsuarios.orderByChild("usuario").equalTo(usuario)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var usuarioEncontrado: Usuario? = null
                        for (child in snapshot.children) {
                            val user = child.getValue(Usuario::class.java)
                            if (user?.password == password) {
                                if (user.estado == "Inactivo") {
                                    // Podríamos pasar un mensaje específico, pero por ahora retornamos null
                                    // o manejamos la lógica en el UI.
                                    usuarioEncontrado = null
                                } else {
                                    usuarioEncontrado = user
                                }
                                break
                            }
                        }
                        callback(usuarioEncontrado)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        callback(null)
                    }
                })
        }

        fun obtenerUsuarios(callback: (List<Usuario>) -> Unit) {
            dbUsuarios.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val lista = mutableListOf<Usuario>()
                    for (child in snapshot.children) {
                        child.getValue(Usuario::class.java)?.let { lista.add(it) }
                    }
                    callback(lista)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        // CRUD Productos
        fun agregarProducto(producto: Producto, callback: (Boolean) -> Unit) {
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
    }
}

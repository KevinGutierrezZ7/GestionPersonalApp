package com.equinoterapia.app.data.gestion

import android.content.Context
import android.content.SharedPreferences
class SessionManager(context: Context){
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    // Guardar que el usuario inició sesión
    fun guardarSesion(idUsuario: Int,email: String,rol: String) {
        val editor = prefs.edit()
        editor.putBoolean("isLoggedIn", true)
        editor.putInt("userId", idUsuario)
        editor.putString("userEmail", email)
        editor.putString("user_rol", rol)
        editor.apply()
    }

    // Función para obtener el ID en cualquier parte de la app
    fun getUserId(): Int {
        return prefs.getInt("userId", -1) // -1 significa que no se encontró
    }

    // Consultar si la sesión está activa
    fun estaLogueado(): Boolean {
        return prefs.getBoolean("isLoggedIn", false)
    }

    // Borrar la sesión (para el botón de cerrar sesión más adelante)
    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }

    fun obtenerRol(): String? {
        return prefs.getString("user_rol", null)
    }
}
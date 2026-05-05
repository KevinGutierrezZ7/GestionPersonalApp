package com.equinoterapia.app.ui.home

import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.equinoterapia.app.R
import com.equinoterapia.app.data.PersonaService
import com.equinoterapia.app.data.UsuarioService
import com.equinoterapia.app.databinding.ActivityRegisterBinding
import com.equinoterapia.app.domain.model.Persona
import com.equinoterapia.app.domain.model.Usuario
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonRegister.setOnClickListener {
            val nombre = binding.firstName.text.toString().trim()
            val apellidoPaterno = binding.lastName.text.toString().trim()
            val email = binding.registerEmail.text.toString().trim()
            val password = binding.registerPassword.text.toString().trim()
            val confirmPassword = binding.confirmPassword.text.toString().trim()
            val passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$".toRegex()
            when {
                TextUtils.isEmpty(nombre) -> {
                    binding.firstName.error = "El nombre es obligatorio"
                    binding.firstName.requestFocus()
                }
                TextUtils.isEmpty(apellidoPaterno) -> {
                    binding.lastName.error = "El apellido paterno es obligatorio"
                    binding.lastName.requestFocus()
                }
                TextUtils.isEmpty(email) -> {
                    Toast.makeText(this, "Por favor ingrese su correo electrónico", Toast.LENGTH_LONG).show()
                }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    binding.registerEmail.error = "Por favor, introduce una dirección de correo electrónico válida"
                    binding.registerEmail.requestFocus()
                }
                !password.matches(passwordRegex) -> {
                    Toast.makeText(this, "Usa al menos 8 caracteres, incluyendo letras y números. ¡Los símbolos también valen!", Toast.LENGTH_LONG).show()
                }
                TextUtils.isEmpty(password) -> {
                    Toast.makeText(this,"Por favor ingrese la contraseña", Toast.LENGTH_LONG).show()
                }
                password != confirmPassword -> {
                    Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    // --- BLOQUE PARA TU API ---
                    val email = binding.registerEmail.text.toString().trim()
                    val password = binding.registerPassword.text.toString().trim()
                    val nombre = binding.firstName.text.toString().trim()
                    val apellidoPaterno = binding.lastName.text.toString().trim()
                    val apellidoMaterno = binding.secondLastName.text.toString().trim()

                    ejecutarRegistroCompleto(nombre, apellidoPaterno,apellidoMaterno, email, password)
                }

            }
        }
        binding.loginLink.setOnClickListener {
            onBackPressed()
        }

    }
    private fun ejecutarRegistroCompleto(nombre: String, apellidoPaterno: String, apellidoMaterno: String, email: String, contra: String) {
        binding.loadingOverlay.visibility = android.view.View.VISIBLE
        binding.buttonRegister.isEnabled = false

        lifecycleScope.launch {
            try {
                val personaService = PersonaService()
                val usuarioService = UsuarioService()

                // 1. Intentar registrar Persona
                val nuevaPersona = Persona(nombre = nombre, apellidoPaterno = apellidoPaterno, apellidoMaterno = apellidoMaterno)
                val personaGuardada = personaService.registrarPersona(nuevaPersona)

                if (personaGuardada != null) {
                    // 2. Intentar registrar Usuario
                    val nuevoUsuario = Usuario(
                        email = email,
                        contrasena = contra,
                        estado = "ACTIVO",
                        idPersona = personaGuardada.id
                    )

                    val usuarioCreado = usuarioService.registrarUsuario(nuevoUsuario)

                    if (usuarioCreado != null) {
                        showToast("¡Registro exitoso!")
                        finish()
                    } else {
                        showToast("El correo ya está registrado.")
                        ocultarCarga()
                    }
                } else {
                    showToast("El servidor está tardando demasiado. Intenta más tarde.")
                    ocultarCarga()
                }

            } catch (e: java.net.UnknownHostException) {
                // Este error ocurre específicamente cuando no hay internet o no se encuentra el servidor
                showToast("Sin conexión a internet. Verifica tu red.")
                ocultarCarga()
            } catch (e: java.net.SocketTimeoutException) {
                // El servidor tardó mucho en responder
                showToast("El servidor está tardando demasiado. Intenta más tarde.")
                ocultarCarga()
            } catch (e: Exception) {
                // Cualquier otro error (Error 500, error de código, etc.)
                showToast("Error inesperado: ${e.localizedMessage ?: "Consulte al administrador"}")
                ocultarCarga()
            }
        }
    }
    private fun ocultarCarga() {
        binding.loadingOverlay.visibility = android.view.View.GONE
        binding.buttonRegister.isEnabled = true
    }
    private fun showToast(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
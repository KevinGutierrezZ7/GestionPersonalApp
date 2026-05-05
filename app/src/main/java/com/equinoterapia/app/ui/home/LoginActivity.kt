package com.equinoterapia.app.ui.home

import android.content.Intent
import android.content.IntentSender
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.equinoterapia.app.R
import com.equinoterapia.app.data.UsuarioService
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.databinding.ActivityLoginBinding
import com.equinoterapia.app.domain.model.Usuario
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val usuarioService = UsuarioService()

    // Configuración de Google One Tap
    private lateinit var oneTapClient: SignInClient
    private lateinit var signInRequest: BeginSignInRequest
    private val WEB_CLIENT_ID = "223564164141-e653d9fhch89p07au5gb03va2l9ml6r7.apps.googleusercontent.com"

    // Manejador del resultado de la ventana de Google
    private val oneTapLauncher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            try {
                val credential = oneTapClient.getSignInCredentialFromIntent(result.data)
                val idToken = credential.googleIdToken
                if (idToken != null) {
                    // ENVIAR TOKEN AL BACKEND
                    ejecutarLoginConGoogle(idToken)
                }
            } catch (e: ApiException) {
                Log.e("GoogleAuth", "Error al obtener credenciales: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        if (sessionManager.estaLogueado()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Inicializar Google One Tap
        setupGoogleOneTap()

        // 2. Intentar mostrar One Tap automáticamente al abrir la app
        displayOneTap()

        binding.buttonLogin.setOnClickListener {
            val email = binding.inputLayoutEmail.editText?.text.toString().trim()
            val password = binding.inputLayoutPassword.editText?.text.toString().trim()
            if (email.isNotEmpty() && password.isNotEmpty()) {
                ejecutarLogin(email, password)
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        binding.buttonRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupGoogleOneTap() {
        oneTapClient = Identity.getSignInClient(this)
        signInRequest = BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId(WEB_CLIENT_ID)
                    .setFilterByAuthorizedAccounts(false)
                    .build()
            )
            .setAutoSelectEnabled(true)
            .build()
    }

    private fun displayOneTap() {
        oneTapClient.beginSignIn(signInRequest)
            .addOnSuccessListener(this) { result ->
                try {
                    val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent.intentSender).build()
                    oneTapLauncher.launch(intentSenderRequest)
                } catch (e: Exception) {
                    Log.e("GoogleAuth", "No se pudo lanzar One Tap: ${e.message}")
                }
            }
            .addOnFailureListener(this) { e ->
                Log.d("GoogleAuth", "One Tap no disponible (posiblemente no hay cuentas de Google): ${e.message}")
            }
    }

    private fun ejecutarLoginConGoogle(token: String) {
        lifecycleScope.launch {
            //Toast.makeText(this@LoginActivity, "Validando cuenta de Google...", Toast.LENGTH_SHORT).show()

            val respuesta = usuarioService.hacerLoginGoogle(token)

            if (respuesta != null && respuesta.isSuccessful) {
                val usuario = respuesta.body()
                val userId = usuario?.id?.toInt() ?: -1
                val userEmail = usuario?.email ?: ""

                // Obtenemos el rol (igual que en tu login manual)
                val respuestaRol = usuarioService.obtenerRolUsuario(userId)
                var nombreRol = "USER"
                if (respuestaRol != null && respuestaRol.isSuccessful) {
                    nombreRol = respuestaRol.body()?.nombre ?: "USER"
                }

                // Guardar sesión y navegar
                val sessionManager = SessionManager(this@LoginActivity)
                sessionManager.guardarSesion(userId, userEmail, nombreRol)

                //Toast.makeText(this@LoginActivity, "Bienvenido con Google: $nombreRol", Toast.LENGTH_SHORT).show()

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } else {
                val errorBody = respuesta?.errorBody()?.string() ?: "Error desconocido"
                Log.e("GoogleAuth", "Error en el servidor: $errorBody")
                Toast.makeText(this@LoginActivity, "Error al autenticar con Google", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun ejecutarLogin(email: String, pass: String) {
        val loginData = Usuario(email = email, contrasena = pass)
        lifecycleScope.launch {
            val respuesta = usuarioService.hacerLogin(loginData)
            if (respuesta != null && respuesta.isSuccessful) {
                val usuario = respuesta.body()
                val userId = usuario?.id?.toInt() ?: -1
                val userEmail = usuario?.email ?: ""

                val respuestaRol = usuarioService.obtenerRolUsuario(userId)
                var nombreRol = "USER"
                if (respuestaRol != null && respuestaRol.isSuccessful) {
                    nombreRol = respuestaRol.body()?.nombre ?: "USER"
                }

                SessionManager(this@LoginActivity).guardarSesion(userId, userEmail, nombreRol)
                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this@LoginActivity, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        }
    }


}
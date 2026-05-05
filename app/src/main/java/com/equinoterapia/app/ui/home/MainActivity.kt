package com.equinoterapia.app.ui.home

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.equinoterapia.app.R
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager(this)
        initUi()
        configurarMenuPorRol()
        manejarDestinoInicial()
    }
    private fun manejarDestinoInicial() {
        val rol = sessionManager.obtenerRol()

        // Solo navegamos si estamos en el inicio por defecto y somos ADMIN
        if (rol == "ADMIN" && navController.currentDestination?.id == R.id.inicioFragment) {
            val navOptions = androidx.navigation.NavOptions.Builder()
                .setPopUpTo(R.id.inicioFragment, true) // Limpiamos el inicio del historial
                .build()

            navController.navigate(R.id.dashboardFragment, null, navOptions)
        }
    }
    private fun initUi(){
        initNavigation()
    }
    private fun initNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        navController = navHost.navController
        binding.bottomNavView.setupWithNavController(navController)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            // Cambiar el texto según el fragmento
            binding.tvToolbarTitle.text = when (destination.id) {
                R.id.inicioFragment -> "Inicio"
                R.id.datosPersonalesFragment -> "Datos Personales" // Nuevo
                R.id.datosAcademicosFragment -> "Datos Académicos" // Nuevo
                R.id.historialAsistenciaFragment -> "Mi Historial" // Nuevo
                R.id.capacitacionFragment -> "Capacitación"
                R.id.usuarioFragment -> "Perfil"
                R.id.gestionFragment -> "Gestión"
                R.id.asistenciaFragment -> "Asistencia"
                R.id.rolesFragment -> "Gestión de Personal"
                R.id.dashboardFragment -> "Dashboard"
                R.id.reportesFragment -> "Reportes"
                R.id.pacienteFragment -> "Gestión de Pacientes"
                else -> "App Equinoterapia"
            }

            // QUITAR EL MENU INFERIOR en el fragmento de roles
            when (destination.id) {
                R.id.pacienteFragment,
                R.id.rolesFragment,
                R.id.datosPersonalesFragment,
                R.id.datosAcademicosFragment,
                R.id.historialAsistenciaFragment -> {
                    binding.bottomNavView.visibility = View.GONE
                    // Si quieres ocultar el encabezado en roles, descomenta la línea de abajo:
                    // binding.toolbar.visibility = View.GONE
                    binding.btnBack.visibility = View.VISIBLE  //muestra el botón de retroceso
                }
                else -> {
                    binding.toolbar.visibility = View.VISIBLE
                    binding.bottomNavView.visibility = View.VISIBLE
                    binding.btnBack.visibility = View.GONE  //oculta el botón de retroceso
                }
            }

        }
    }
    private fun configurarMenuPorRol() {
        val rol = sessionManager.obtenerRol()

        // 1. Limpiamos y cargamos el menú completo desde el XML
        binding.bottomNavView.menu.clear()
        binding.bottomNavView.inflateMenu(R.menu.bottom_menu)

        val menu = binding.bottomNavView.menu

        // Ocultar siempre (si así lo deseas)
        menu.findItem(R.id.capacitacionFragment)?.isVisible = false

        // 2. Lógica de visibilidad Estricta
        if (rol == "ADMIN") {
            // El ADMIN NO debe ver Inicio ni Perfil
            menu.findItem(R.id.inicioFragment)?.isVisible = false
            menu.findItem(R.id.usuarioFragment)?.isVisible = false

            // El ADMIN SÍ debe ver Dashboard y Gestión
            menu.findItem(R.id.dashboardFragment)?.isVisible = true
            menu.findItem(R.id.gestionFragment)?.isVisible = true
        } else {
            // El USUARIO NORMAL NO debe ver Dashboard ni Gestión
            menu.findItem(R.id.dashboardFragment)?.isVisible = false
            menu.findItem(R.id.gestionFragment)?.isVisible = false
            menu.findItem(R.id.reportesFragment)?.isVisible = false

            // El USUARIO NORMAL SÍ debe ver Inicio y Perfil
            menu.findItem(R.id.inicioFragment)?.isVisible = true
            menu.findItem(R.id.usuarioFragment)?.isVisible = true
        }

        // 3. Importante: Primero configurar visibilidad, LUEGO vincular
        binding.bottomNavView.setupWithNavController(navController)
    }


}

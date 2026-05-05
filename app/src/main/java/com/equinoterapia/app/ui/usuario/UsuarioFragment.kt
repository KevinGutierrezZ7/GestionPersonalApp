package com.equinoterapia.app.ui.usuario

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.equinoterapia.app.R
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.databinding.FragmentUsuarioBinding
import com.equinoterapia.app.ui.asistencia.AsistenciaViewModel
import com.equinoterapia.app.ui.home.LoginActivity
import com.equinoterapia.app.ui.usuario.adapter.UsuarioAdapter
import com.equinoterapia.app.ui.usuario.datosPersonales.datosPersonalesViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class UsuarioFragment : Fragment() {

    // Cambiamos el Provider inyectado por el ViewModel siguiendo tu estructura
    private val usuarioViewModel: UsuarioViewModel by viewModels()
    private val asistenciaViewModel: AsistenciaViewModel by activityViewModels()
    private val datosPersonalesViewModel: datosPersonalesViewModel by viewModels()

    private lateinit var usuarioAdapter: UsuarioAdapter
    private var _binding: FragmentUsuarioBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()

    }

    private fun initUI() {
        initList()
        initUIState()
        setupListeners()
        asistenciaViewModel.cargarUltimoEstado()
        datosPersonalesViewModel.cargarDatosPersonales()
    }

    private fun initList() {
        usuarioAdapter = UsuarioAdapter { opcion ->
            // Comprobamos si el título es el de cerrar sesión
            if (opcion.titulo == "Cerrar sesión") {
                mostrarConfirmacionCierre()
            } else {
                // Para las demás opciones, seguimos navegando normalmente
                findNavController().navigate(opcion.navId)
            }
        }

        binding.rvOpcionesPerfil.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = usuarioAdapter
        }
    }

    private fun initUIState() {
        // Usamos viewLifecycleOwner para que sea más seguro
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Observamos las opciones del menú (Perfil)
                launch {
                    usuarioViewModel.opciones.collect { lista ->
                        usuarioAdapter.updateList(lista)
                    }
                }

                // Observamos el estado de la asistencia (Entrada/Salida)
                launch {
                    asistenciaViewModel.estadoAsistencia.collect { estado ->
                        binding.tvStatusAsistencia.text = estado
                    }
                }
                //Observamos los datos de la persona para el nombre
                launch {
                    datosPersonalesViewModel.personaData.collect { persona ->
                        persona?.let {
                            binding.tvUserName.text = "${it.nombre} ${it.apellidoPaterno}"
                        }
                    }
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnMarkAttendance.setOnClickListener {
            findNavController().navigate(R.id.action_usuarioFragment_to_asistenciaFragment)
        }

    }

    private fun cerrarSesion() {
        val sessionManager = SessionManager(requireContext())
        sessionManager.cerrarSesion()
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        activity?.finish()
    }

    private fun mostrarConfirmacionCierre() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Cerrar Sesión")
        builder.setMessage("¿Estás seguro de que deseas salir de la aplicación?")

        builder.setPositiveButton("Sí") { _, _ ->
            cerrarSesion()
        }

        builder.setNegativeButton("Cancelar") { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsuarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.equinoterapia.app.ui.gestion.roles

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope

import com.equinoterapia.app.databinding.FragmentDialogAsignarBinding
import com.equinoterapia.app.domain.model.Rol
import com.equinoterapia.app.domain.model.UsuarioDetalle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class DialogAsignarFragment : DialogFragment() {

    private val rolesViewModel: RolesViewModel by viewModels({ requireParentFragment() })
    private var _binding: FragmentDialogAsignarBinding? = null
    private val binding get() = _binding!!

    private var rolesList: List<Rol> = emptyList()
    private var idRolSeleccionado: Long? = null
    private var idUsuarioSeleccionado: Long? = null

    companion object {
        private const val ARG_USUARIO = "arg_usuario"
        fun newInstance(usuario: UsuarioDetalle) = DialogAsignarFragment().apply {
            arguments = Bundle().apply { putSerializable(ARG_USUARIO, usuario) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDialogAsignarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarDatosUsuario()
        initUI()
        observarViewModel()
        rolesViewModel.cargarRolesParaAsignacion()
    }

    private fun configurarDatosUsuario() {
        val usuario = arguments?.getSerializable(ARG_USUARIO) as? UsuarioDetalle
        usuario?.let {
            idUsuarioSeleccionado = it.idUsuario
            binding.tvNombreUsuarioDetalle.text = "Nombre: ${it.nombre} ${it.apellidoPaterno}"
            binding.tvCarreraUsuarioDetalle.text = "Carrera: ${it.carrera ?: "No asignada"}"
            binding.tvUniversidadUsuarioDetalle.text = "Universidad: ${it.universidad ?: "No asignada"}"
            binding.autoCompleteRoles.setText(it.nombreRol, false)
        }
    }

    private fun observarViewModel() {
        // 1. Escuchar los Roles para llenar el Spinner
        viewLifecycleOwner.lifecycleScope.launch {
            rolesViewModel.roles.collect { lista ->
                if (lista.isNotEmpty()) {
                    rolesList = lista
                    val nombres = lista.map { it.nombreRol ?: "" }
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, nombres)
                    binding.autoCompleteRoles.setAdapter(adapter)
                }
            }
        }

        // 2. Escuchar el estado de carga para el ProgressBar
        viewLifecycleOwner.lifecycleScope.launch {
            rolesViewModel.isLoading.collect { cargando ->
                if (cargando) {
                    binding.pbCargando.visibility = View.VISIBLE
                    binding.btnGuardarRol.visibility = View.INVISIBLE // Lo ocultamos pero mantiene el espacio
                    binding.btnCancelarAsignacion.isEnabled = false
                } else {
                    binding.pbCargando.visibility = View.GONE
                    binding.btnGuardarRol.visibility = View.VISIBLE
                    binding.btnCancelarAsignacion.isEnabled = true
                }
            }
        }
    }

    private fun initUI() {
        binding.autoCompleteRoles.setOnItemClickListener { _, _, position, _ ->
            idRolSeleccionado = rolesList[position].id
        }

        binding.btnCancelarAsignacion.setOnClickListener { dismiss() }

        binding.btnGuardarRol.setOnClickListener {
            val uId = idUsuarioSeleccionado
            val rId = idRolSeleccionado

            if (uId != null && rId != null) {
                rolesViewModel.asignarRol(uId, rId) { exito ->
                    if (exito) {
                        Toast.makeText(context, "Asignado correctamente", Toast.LENGTH_SHORT).show()
                        dismiss()
                    } else {
                        Toast.makeText(context, "Error al procesar", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Por favor selecciona un nuevo rol", Toast.LENGTH_SHORT).show()
            }
        }
    }
    override fun onStart() {
        super.onStart()
        // Accedemos a la ventana del diálogo
        dialog?.window?.let { window ->
            val params = window.attributes
            // Ajustamos el ancho al 90% de la pantalla (puedes cambiarlo a MATCH_PARENT)
            params.width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            params.height = WindowManager.LayoutParams.WRAP_CONTENT
            window.attributes = params

            window.setBackgroundDrawableResource(android.R.color.transparent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
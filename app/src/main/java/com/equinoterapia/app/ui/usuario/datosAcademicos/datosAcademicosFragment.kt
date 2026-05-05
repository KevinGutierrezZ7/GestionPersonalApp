package com.equinoterapia.app.ui.usuario.datosAcademicos

import android.R
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.equinoterapia.app.data.gestion.SessionManager
import com.equinoterapia.app.databinding.FragmentDatosAcademicosBinding
import com.equinoterapia.app.domain.model.Carrera
import com.equinoterapia.app.domain.model.Universidad
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class datosAcademicosFragment : Fragment() {

    private var _binding: FragmentDatosAcademicosBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private val DatosAcademicosViewModel by viewModels<datosAcademicosViewModel>()

    // Eliminamos la variable global de usuarioId de aquí

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDatosAcademicosBinding.inflate(inflater, container, false)
        sessionManager = SessionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Obtenemos el ID aquí, una vez que sessionManager ya existe
        val idUsuarioActivo = sessionManager.getUserId()

        setupObservers()
        binding.tilCarrera.isEnabled = false

        binding.etUniversity.setOnItemClickListener { parent, _, position, _ ->
            val nombreSeleccionado = parent.getItemAtPosition(position).toString()
            val universidad = DatosAcademicosViewModel.universidades.value.find {
                it.nombre == nombreSeleccionado
            }

            universidad?.let {
                binding.etCarrera.setText("")
                binding.tilCarrera.isEnabled = true
                DatosAcademicosViewModel.cargarCarreras(it.id)
            }
        }

        binding.etCarrera.setOnItemClickListener { parent, _, position, _ ->
            val nombreCarrera = parent.getItemAtPosition(position).toString()
            val carrera = DatosAcademicosViewModel.carreras.value.find { it.nombre == nombreCarrera }
            DatosAcademicosViewModel.carreraSeleccionadaId = carrera?.id
        }

        binding.btnGuardar.setOnClickListener {
            // Obtenemos el ID justo antes de guardar
            if (DatosAcademicosViewModel.carreraSeleccionadaId != null) {
                DatosAcademicosViewModel.guardarCarrera(idUsuarioActivo)
                Toast.makeText(requireContext(), "¡Datos actualizados!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Selecciona una carrera", Toast.LENGTH_SHORT).show()
            }
        }

        // Cargar datos al iniciar
        DatosAcademicosViewModel.cargarUniversidades()
        DatosAcademicosViewModel.cargarDatosUsuario(idUsuarioActivo)
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            DatosAcademicosViewModel.universidades.collect { lista ->
                if (lista.isNotEmpty()) {
                    actualizarInterfazUniversidades(lista)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            DatosAcademicosViewModel.datosGuardados.collect { datos ->
                datos?.let {
                    // Importante: false para que no se abra el dropdown solo
                    binding.etUniversity.setText(it.nombreUniversidad, false)
                    binding.etCarrera.setText(it.nombreCarrera, false)
                    binding.tilCarrera.isEnabled = true

                    it.idUniversidad?.let { idUni ->
                        DatosAcademicosViewModel.cargarCarreras(idUni)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            DatosAcademicosViewModel.carreras.collect { lista ->
                actualizarInterfazCarreras(lista)
            }
        }
    }

    private fun actualizarInterfazUniversidades(lista: List<Universidad>) {
        val nombresUniversidades = lista.map { it.nombre }
        val adapter = ArrayAdapter(requireContext(), R.layout.simple_dropdown_item_1line, nombresUniversidades)
        binding.etUniversity.setAdapter(adapter)
        binding.etUniversity.setOnClickListener { binding.etUniversity.showDropDown() }
    }

    private fun actualizarInterfazCarreras(lista: List<Carrera>) {
        val nombresCarreras = lista.map { it.nombre }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, nombresCarreras)
        binding.etCarrera.setAdapter(adapter)

        // Solo mostramos el dropDown si el usuario está interactuando,
        // no cuando se carga automáticamente la data.
        if (lista.isNotEmpty() && binding.etCarrera.hasFocus()) {
            binding.etCarrera.showDropDown()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
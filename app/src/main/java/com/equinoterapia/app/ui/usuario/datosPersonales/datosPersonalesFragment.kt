package com.equinoterapia.app.ui.usuario.datosPersonales

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.equinoterapia.app.R
import com.equinoterapia.app.databinding.FragmentDatosPersonalesBinding
import com.equinoterapia.app.domain.model.Persona
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.getValue

@AndroidEntryPoint
class datosPersonalesFragment : Fragment() {

    private val DatosPersonalesViewModel by viewModels<datosPersonalesViewModel>()
    private var _binding: FragmentDatosPersonalesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDatosPersonalesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
        DatosPersonalesViewModel.cargarDatosPersonales()
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 1. IMPORTANTE: Observar los datos para llenar el formulario
                launch {
                    DatosPersonalesViewModel.personaData.collect { persona ->
                        persona?.let {
                            binding.etFirstName.setText(it.nombre)
                            binding.etLastNameP.setText(it.apellidoPaterno)
                            binding.etLastNameM.setText(it.apellidoMaterno)
                            binding.etCedula.setText(it.cedula ?: "")
                            binding.etPhone.setText(it.celular ?: "")

                            // Si el server manda yyyy-MM-dd, aquí podrías convertir a dd/MM/yyyy para mostrar
                            binding.etBirthDate.setText(it.fechaNacimiento ?: "")
                        }
                    }
                }

                // 2. Observar el éxito de la actualización
                launch {
                    DatosPersonalesViewModel.updateSuccess.collect { success ->
                        when (success) {
                            true -> {
                                Toast.makeText(requireContext(), "¡Datos actualizados!", Toast.LENGTH_SHORT).show()
                                DatosPersonalesViewModel.resetUpdateStatus()
                            }
                            false -> {
                                Toast.makeText(requireContext(), "Error al guardar", Toast.LENGTH_SHORT).show()
                                DatosPersonalesViewModel.resetUpdateStatus()
                            }
                            else -> {}
                        }
                    }
                }
            }
        }
    }

    private fun setupListeners() {
        binding.etBirthDate.setOnClickListener { showOldStyleDatePicker() }
        binding.btnSave.setOnClickListener {
            val personaActualizada = Persona(
                nombre = binding.etFirstName.text.toString(),
                apellidoPaterno = binding.etLastNameP.text.toString(),
                apellidoMaterno = binding.etLastNameM.text.toString(),
                cedula = binding.etCedula.text.toString(),
                celular = binding.etPhone.text.toString(),
                fechaNacimiento = binding.etBirthDate.text.toString()
            )

            DatosPersonalesViewModel.guardarCambios(personaActualizada)
            //Toast.makeText(requireContext(), "Enviando datos...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showOldStyleDatePicker() {
        val calendar = Calendar.getInstance()
        val dateText = binding.etBirthDate.text.toString()

        // Intentamos parsear la fecha actual del EditText (yyyy-MM-dd) para que el calendario abra ahí
        if (dateText.isNotEmpty()) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                sdf.parse(dateText)?.let { calendar.time = it }
            } catch (e: Exception) { e.printStackTrace() }
        }

        val datePickerDialog = android.app.DatePickerDialog(
            requireContext(),
            R.style.MyDatePickerStyle,
            { _, year, month, day ->
                // *** CAMBIO AQUÍ: Formato yyyy-MM-dd con guiones ***
                val formattedDate = String.format("%d-%02d-%02d", year, month + 1, day)
                binding.etBirthDate.setText(formattedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
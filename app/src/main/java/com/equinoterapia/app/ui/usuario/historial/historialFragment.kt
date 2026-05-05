package com.equinoterapia.app.ui.usuario.historial

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.equinoterapia.app.databinding.FragmentHistorialBinding
import com.equinoterapia.app.ui.usuario.historial.adapter.HistorialAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class historialFragment : Fragment() {

    private var _binding: FragmentHistorialBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistorialViewModel by viewModels()
    private lateinit var historialAdapter: HistorialAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistorialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHistorialBinding.bind(view)

        setupRecyclerView()
        setupObservers()

        // Llamamos a cargar los datos
        viewModel.cargarHistorial()
    }

    private fun setupRecyclerView() {
        historialAdapter = HistorialAdapter()
        binding.rvHistorial.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = historialAdapter
        }
    }

    private fun setupObservers() {
        // Escuchar los cambios en la lista de asistencias
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.listaAsistencias.collect { lista ->
                historialAdapter.updateList(lista)

            }
        }
        // Escuchar los cambios en el total de horas
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.totalHoras.collect { totalHoras ->
                binding.tvTotalHoras.text = totalHoras
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}
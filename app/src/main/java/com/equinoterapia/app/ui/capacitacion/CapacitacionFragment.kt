package com.equinoterapia.app.ui.capacitacion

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.equinoterapia.app.databinding.FragmentCapacitacionBinding
import com.equinoterapia.app.ui.capacitacion.adapter.CapacitacionAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CapacitacionFragment : Fragment() {

    private val CapacitacionViewModel by viewModels<CapacitacionViewModel>()
    private lateinit var capacitacionAdapter: CapacitacionAdapter

    private var _binding: FragmentCapacitacionBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
    }



    private fun initUI() {
        initList()
        initUIState()
        //setupListeners()
    }

    private fun initList() {
        // Pasamos un lambda vacío por si luego quieres hacer clic en el item
        capacitacionAdapter = CapacitacionAdapter(onItemSelected = {
            Toast.makeText(context, it.titulo, Toast.LENGTH_SHORT).show()
        })

        binding.rvCapacitaciones.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = capacitacionAdapter
        }
    }
    private fun initUIState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                CapacitacionViewModel.capacitaciones.collect {
                    capacitacionAdapter.updateList(it)
                }
            }
        }
    }

//    private fun setupListeners() {
//        binding.fab.setOnClickListener {
//            // Ejemplo rápido: Añade un item fijo al presionar.
//            // Luego puedes cambiar esto por un Dialog con EditTexts.
//            CapacitacionViewModel.agregarCapacitacion("Nueva Clase", "Subtítulo de ejemplo")
//        }
//    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCapacitacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
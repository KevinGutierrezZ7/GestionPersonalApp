package com.equinoterapia.app.ui.gestion

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.equinoterapia.app.databinding.FragmentGestionBinding
import com.equinoterapia.app.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GestionFragment : Fragment() {

    private var _binding: FragmentGestionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initListeners()
    }

    private fun initListeners() {
        binding.cardRoles.setOnClickListener {
            // Navegamos al ID que pusiste en el nav_graph.xml
            findNavController().navigate(R.id.action_gestionFragment_to_rolesFragment)
        }

        binding.cardPacientes.setOnClickListener {
            findNavController().navigate(R.id.action_gestionFragment_to_pacienteFragment)
        }
    }

}




package com.equinoterapia.app.ui.gestion.paciente

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.equinoterapia.app.R
import com.equinoterapia.app.databinding.FragmentPacienteBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class PacienteFragment : Fragment() {

    private var _binding: FragmentPacienteBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
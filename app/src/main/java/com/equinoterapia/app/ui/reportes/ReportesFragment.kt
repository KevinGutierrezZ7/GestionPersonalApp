package com.equinoterapia.app.ui.reportes

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.equinoterapia.app.R
import com.equinoterapia.app.databinding.FragmentReportesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReportesFragment : Fragment() {

    private var _binding: FragmentReportesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportesBinding.inflate(inflater, container, false)
        return binding.root

    }

}
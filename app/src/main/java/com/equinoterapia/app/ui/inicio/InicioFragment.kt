package com.equinoterapia.app.ui.inicio

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.equinoterapia.app.databinding.FragmentInicioBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    // Inyectamos el ViewModel
    private val viewModel: InicioViewModel by viewModels()
    private lateinit var caballoAdapter: CaballoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
        collectUIState()
    }

    private fun initUI() {
        caballoAdapter = CaballoAdapter()
        binding.rvCaballos.apply {
            // lista en dos columnas
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = caballoAdapter
        }
    }

    private fun collectUIState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is InicioState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is InicioState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            caballoAdapter.updateList(state.caballos)
                        }
                        is InicioState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            // Aquí podrías mostrar un Toast o un mensaje de error
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
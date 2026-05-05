package com.equinoterapia.app.ui.gestion.roles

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
import com.equinoterapia.app.databinding.FragmentRolesBinding
import com.equinoterapia.app.domain.model.ResumenRol
import com.equinoterapia.app.ui.gestion.roles.adapter.GestionAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RolesFragment : Fragment() {

    private val rolesViewModel by viewModels<RolesViewModel>()
    private lateinit var gestionAdapter: GestionAdapter

    private var _binding: FragmentRolesBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
    }

    private fun initUI() {
        binding.searchViewUsuarios.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                rolesViewModel.filtrarUsuarios(newText ?: "")
                return true
            }
        })
        gestionAdapter = GestionAdapter(
            onItemSelected = { usuario ->
                DialogAsignarFragment.newInstance(usuario).show(childFragmentManager, "AsignarRolDialog")
            },
            onStatusChanged = { id, nuevoEstado -> rolesViewModel.actualizarEstado(id, nuevoEstado) }
        )
        binding.rvUsuarios.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = gestionAdapter
        }
        binding.swipeRefresh.setOnRefreshListener {
            rolesViewModel.cargarDatos()
        }

        // 3. Centralizar todos los Collect en un solo bloque repeatOnLifecycle
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observar lista de personal
                launch {
                    rolesViewModel.personal.collect { lista ->
                        gestionAdapter.submitList(lista)
                    }
                }
                // Observar contadores
                launch {
                    rolesViewModel.resumenRoles.collect { resumen ->
                        actualizarContadoresUI(resumen)
                    }
                }
                // Observar estado de carga para apagar el circulito
                launch {
                    rolesViewModel.isLoading.collect { cargando ->
                        binding.swipeRefresh.isRefreshing = cargando
                    }
                }
            }
        }

    }
    private fun actualizarContadoresUI(lista: List<ResumenRol>) {
        // Resetear a 0 primero por si algún rol no viene en la lista
        binding.tvCountVoluntarios.text = "VOLUNTARIOS (0)"
        binding.tvCountPasantes.text = "PASANTES (0)"
        binding.tvCountModalidad.text = "MODALIDAD DE GRADO (0)"
        binding.tvCountTrabajo.text = "TRABAJO DIRIGIDO (0)"

        lista.forEach { item ->
            when (item.idRol.toInt()) {
                3 -> binding.tvCountVoluntarios.text = "VOLUNTARIOS (${item.totalUsuarios})"
                4 -> binding.tvCountPasantes.text = "PASANTES (${item.totalUsuarios})"
                5 -> binding.tvCountModalidad.text = "MODALIDAD DE GRADO (${item.totalUsuarios})"
                6 -> binding.tvCountTrabajo.text = "TRABAJO DIRIGIDO (${item.totalUsuarios})"
            }
        }
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRolesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
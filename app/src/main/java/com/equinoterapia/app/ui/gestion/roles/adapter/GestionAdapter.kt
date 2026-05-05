package com.equinoterapia.app.ui.gestion.roles.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.equinoterapia.app.databinding.ItemUsuarioBinding
import com.equinoterapia.app.domain.model.UsuarioDetalle

class GestionAdapter(
    private val onItemSelected: (UsuarioDetalle) -> Unit,
    private val onStatusChanged: (Long, String) -> Unit
) : ListAdapter<UsuarioDetalle, GestionViewHolder>(UsuarioDiffCallback()) {

    // Ya no necesitas personalList ni updateList manual.
    // Para actualizar usas: adapter.submitList(nuevaLista)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GestionViewHolder {
        return GestionViewHolder(
            ItemUsuarioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: GestionViewHolder, position: Int) {
        holder.render(getItem(position), onItemSelected, onStatusChanged)
    }
}

// Clase para que el RecyclerView identifique qué cambió exactamente
class UsuarioDiffCallback : DiffUtil.ItemCallback<UsuarioDetalle>() {
    override fun areItemsTheSame(oldItem: UsuarioDetalle, newItem: UsuarioDetalle): Boolean {
        return oldItem.idUsuario == newItem.idUsuario
    }

    override fun areContentsTheSame(oldItem: UsuarioDetalle, newItem: UsuarioDetalle): Boolean {
        return oldItem == newItem
    }
}

class GestionViewHolder(private val binding: ItemUsuarioBinding) : RecyclerView.ViewHolder(binding.root) {

    fun render(
        usuario: UsuarioDetalle,
        onItemSelected: (UsuarioDetalle) -> Unit,
        onStatusChanged: (Long, String) -> Unit
    ) {
        val nombreCompleto = "${usuario.nombre ?: ""} ${usuario.apellidoPaterno ?: ""} ${usuario.apellidoMaterno ?: ""}"

        binding.tvNombre.text = nombreCompleto
        binding.tvEmail.text = usuario.email
        binding.tvRolActual.text = "Rol: ${usuario.nombreRol}"

        // IMPORTANTE: Limpiar listener antes de setear el estado para evitar bucles infinitos al reciclar vistas
        binding.switchEstado.setOnCheckedChangeListener(null)

        val esActivo = usuario.estado == "ACTIVO"
        binding.switchEstado.isChecked = esActivo
        actualizarEstiloVisual(esActivo)

        binding.switchEstado.setOnCheckedChangeListener { _, isChecked ->
            val stringEstado = if (isChecked) "ACTIVO" else "INACTIVO"
            actualizarEstiloVisual(isChecked)
            usuario.idUsuario?.let { onStatusChanged(it, stringEstado) }
        }

        binding.btnAsignar.setOnClickListener { onItemSelected(usuario) }
        binding.root.setOnClickListener { onItemSelected(usuario) }
    }

    private fun actualizarEstiloVisual(esActivo: Boolean) {
        if (esActivo) {
            binding.switchEstado.text = "Activo"
            binding.switchEstado.setTextColor(Color.parseColor("#4CAF50"))
            binding.root.alpha = 1.0f
        } else {
            binding.switchEstado.text = "Inactivo"
            binding.switchEstado.setTextColor(Color.parseColor("#757575"))
            binding.root.alpha = 0.6f
        }
    }
}
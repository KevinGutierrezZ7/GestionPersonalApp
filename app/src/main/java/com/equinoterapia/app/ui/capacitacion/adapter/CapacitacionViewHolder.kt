package com.equinoterapia.app.ui.capacitacion.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.equinoterapia.app.databinding.ItemCapacitacionBinding
import com.equinoterapia.app.domain.model.CapacitacionInfo

class CapacitacionViewHolder(view: View): RecyclerView.ViewHolder(view) {
    private val binding = ItemCapacitacionBinding.bind(view)

    fun render(info: CapacitacionInfo, onItemSelected: (CapacitacionInfo) -> Unit) {
        binding.tvTitulo.text = info.titulo
        binding.tvSubtitulo.text = info.subtitulo
        binding.ivCapacitacion.setImageResource(info.imagen)
        binding.parent.setOnClickListener { onItemSelected(info) }
    }
}
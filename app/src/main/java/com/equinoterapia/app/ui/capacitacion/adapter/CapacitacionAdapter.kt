package com.equinoterapia.app.ui.capacitacion.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.equinoterapia.app.R
import com.equinoterapia.app.domain.model.CapacitacionInfo

class CapacitacionAdapter(private var lista: List<CapacitacionInfo> = emptyList(),
                          private val onItemSelected: (CapacitacionInfo) -> Unit) :
    RecyclerView.Adapter<CapacitacionViewHolder>() {

    fun updateList(nuevaLista: List<CapacitacionInfo>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CapacitacionViewHolder {
        return CapacitacionViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_capacitacion, parent, false)
        )
    }

    override fun onBindViewHolder(holder: CapacitacionViewHolder, position: Int) {
        holder.render(lista[position], onItemSelected)
    }

    override fun getItemCount() = lista.size
}
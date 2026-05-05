package com.equinoterapia.app.ui.usuario.historial.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.equinoterapia.app.databinding.ItemAsistenciaBinding
import com.equinoterapia.app.domain.model.Asistencia

class HistorialAdapter(private var lista: List<Asistencia> = emptyList()) :
    RecyclerView.Adapter<HistorialAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAsistenciaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAsistenciaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        with(holder.binding) {
            txtFecha.text = item.fecha
            txtEntrada.text = item.horaEntrada
            txtSalida.text = item.horaSalida ?: "--:--"
        }
    }

    override fun getItemCount(): Int = lista.size

    fun updateList(newList: List<Asistencia>) {
        lista = newList
        notifyDataSetChanged()
    }
}
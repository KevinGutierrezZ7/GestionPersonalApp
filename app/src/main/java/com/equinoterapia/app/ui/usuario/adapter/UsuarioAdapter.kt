package com.equinoterapia.app.ui.usuario.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import com.equinoterapia.app.R
import androidx.recyclerview.widget.RecyclerView
import com.equinoterapia.app.domain.model.PerfilOpcion

class UsuarioAdapter(
    private var lista: List<PerfilOpcion> = emptyList(),
    private val onItemSelected: (PerfilOpcion) -> Unit
) : RecyclerView.Adapter<UsuarioViewHolder>() {

    fun updateList(nuevaLista: List<PerfilOpcion>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        return UsuarioViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_opcion_perfil, parent, false)
        )
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        holder.render(lista[position], onItemSelected)
    }

    override fun getItemCount() = lista.size
}
package com.equinoterapia.app.ui.usuario.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.equinoterapia.app.databinding.ItemOpcionPerfilBinding
import com.equinoterapia.app.domain.model.PerfilOpcion

class UsuarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val binding = ItemOpcionPerfilBinding.bind(view)

    fun render(opcion: PerfilOpcion, onItemSelected: (PerfilOpcion) -> Unit) {
        binding.tvTitulo.text = opcion.titulo
        binding.ivIcono.setImageResource(opcion.icono)
        // Manejamos el subtítulo: si es null, ocultamos el TextView
        if (opcion.subtitulo != null) {
            binding.tvSubtitulo.visibility = View.VISIBLE
            binding.tvSubtitulo.text = opcion.subtitulo
        } else {
            binding.tvSubtitulo.visibility = View.GONE
        }

        // Clic en el contenedor principal
        binding.root.setOnClickListener { onItemSelected(opcion) }
    }
}
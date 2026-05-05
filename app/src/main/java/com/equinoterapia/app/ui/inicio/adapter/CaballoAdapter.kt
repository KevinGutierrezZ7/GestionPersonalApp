package com.equinoterapia.app.ui.inicio

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.equinoterapia.app.core.Constants
import com.equinoterapia.app.databinding.ItemCaballosBinding
import com.equinoterapia.app.domain.model.Caballo

class CaballoAdapter(private var listaCaballos: List<Caballo> = emptyList()) :
    RecyclerView.Adapter<CaballoAdapter.CaballoViewHolder>() {

    fun updateList(newList: List<Caballo>) {
        val diffCallback = CaballoDiffCallback(listaCaballos, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        listaCaballos = newList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CaballoViewHolder {
        // Se usa ItemCaballosBinding porque el xml es item_caballos.xml
        val binding = ItemCaballosBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CaballoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CaballoViewHolder, position: Int) {
        holder.bind(listaCaballos[position])
    }

    override fun getItemCount(): Int = listaCaballos.size

    class CaballoViewHolder(private val binding: ItemCaballosBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(caballo: Caballo) {
            // Si esto sale en rojo, revisa el ID en el XML
            binding.txtNombre.text = caballo.nombre
            binding.txtDetalles.text = "${caballo.edad} años • ${caballo.sexo}"

            val urlImagenCompleta = "${Constants.BASE_URL}images/${caballo.imagenUrl}"

            Glide.with(binding.imgCaballo.context)
                .load(urlImagenCompleta)
                .placeholder(android.R.drawable.progress_indeterminate_horizontal)
                .error(android.R.drawable.stat_notify_error)
                .into(binding.imgCaballo)
        }
    }

    class CaballoDiffCallback(
        private val oldList: List<Caballo>,
        private val newList: List<Caballo>
    ) : DiffUtil.Callback() {
        override fun getOldListSize() = oldList.size
        override fun getNewListSize() = newList.size
        override fun areItemsTheSame(oldPos: Int, newPos: Int) = oldList[oldPos].id == newList[newPos].id
        override fun areContentsTheSame(oldPos: Int, newPos: Int) = oldList[oldPos] == newList[newPos]
    }
}
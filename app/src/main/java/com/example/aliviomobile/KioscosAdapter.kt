package com.example.aliviomobile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aliviomobile.data.KioskoPublicoDto

class KioscosAdapter(
    private var lista: List<KioskoPublicoDto>,
    private val onItemClick: (KioskoPublicoDto) -> Unit
) : RecyclerView.Adapter<KioscosAdapter.KioscoViewHolder>() {

    class KioscoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreKiosco)
        val tvEstado: TextView = view.findViewById(R.id.tvEstadoKiosco)
        val tvUbicacion: TextView = view.findViewById(R.id.tvUbicacionKiosco)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KioscoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kiosco_card, parent, false)
        return KioscoViewHolder(view)
    }

    override fun onBindViewHolder(holder: KioscoViewHolder, position: Int) {
        val item = lista[position]
        holder.tvNombre.text = item.nombre
        holder.tvUbicacion.text = item.ubicacion ?: "Sin ubicación"

        if (item.conectado) {
            holder.tvEstado.text = "● En línea"
            holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.status_green))
        } else {
            holder.tvEstado.text = "● Fuera de línea"
            holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.holo_red_dark))
        }

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<KioskoPublicoDto>) {
        this.lista = nuevaLista
        notifyDataSetChanged()
    }
}
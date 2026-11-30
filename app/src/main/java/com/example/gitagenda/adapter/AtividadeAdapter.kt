package com.example.gitagenda.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.gitagenda.data.Atividade
import com.example.gitagenda.databinding.ItemAtividadeBinding
import com.example.gitagenda.util.isoParaBr

class AtividadeAdapter(
    private var atividades: List<Atividade>,
    private val onClick: (Atividade) -> Unit
) : RecyclerView.Adapter<AtividadeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAtividadeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(atividades[position])
    }

    override fun getItemCount(): Int = atividades.size

    inner class ViewHolder(val binding: ItemAtividadeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(atividade: Atividade) {
            val uriTexto = atividade.imagemUri
            if (!uriTexto.isNullOrBlank()) {
                try {
                    binding.imgAtividade.setImageURI(uriTexto.toUri())
                } catch (e: Exception) {
                    binding.imgAtividade.setImageResource(atividade.categoria.img)
                }
            } else {
                binding.imgAtividade.setImageResource(atividade.categoria.img)
            }
            binding.txtAtividadeTitulo.text = atividade.titulo
            binding.txtDataAtividade.text = atividade.data.isoParaBr()
            binding.root.setOnClickListener { onClick(atividade) }
        }
    }

    fun atualizarLista(novaLista: List<Atividade>) {
        atividades = novaLista
        notifyDataSetChanged()
    }
}
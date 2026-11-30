package com.example.gitagenda.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.example.gitagenda.R
import com.example.gitagenda.databinding.ItemDiaBinding
import com.example.gitagenda.util.hoje
import com.example.gitagenda.util.toIso
import com.google.android.material.color.MaterialColors
import java.util.Calendar

class DiaAdapter(
    private val onClick: (Calendar) -> Unit
) : RecyclerView.Adapter<DiaAdapter.ViewHolder>() {

    private var dias: List<Calendar> = emptyList()
    private var selecionadoIso: String = ""
    private var hojeIso: String = ""
    private var mesDestaque: Calendar? = null // null fica sem transparencia
    private var comAtividade: Set<String> = emptySet()

    fun atualizar(
        dias: List<Calendar>,
        selecionado: Calendar,
        mesDestaque: Calendar?,
        comAtividade: Set<String>
    ) {
        this.dias = dias
        this.selecionadoIso = selecionado.toIso()
        this.hojeIso = hoje().toIso()
        this.mesDestaque = mesDestaque
        this.comAtividade = comAtividade
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDiaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(dias[position])
    override fun getItemCount(): Int = dias.size

    inner class ViewHolder(private val binding: ItemDiaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onClick(dias[pos])
            }
        }

        fun bind(dia: Calendar) {
            val view = binding.root
            val iso = dia.toIso()
            val destaque = mesDestaque
            val foraDoMes = destaque != null && (dia.get(Calendar.YEAR) != destaque.get(Calendar.YEAR) || dia.get(Calendar.MONTH) != destaque.get(Calendar.MONTH))
            val ehSelecionado = iso == selecionadoIso
            val ehHoje = iso == hojeIso

            binding.txtDia.text = dia.get(Calendar.DAY_OF_MONTH).toString()
            binding.txtDia.setBackgroundResource(
                when {
                    ehSelecionado -> R.drawable.bg_dia_selecionado
                    ehHoje -> R.drawable.bg_dia_hoje
                    else -> 0
                }
            )

            val corNormal = MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurface)
            binding.txtDia.setTextColor(
                when {
                    ehSelecionado -> MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnPrimary)
                    foraDoMes -> ColorUtils.setAlphaComponent(corNormal, 100)
                    else -> corNormal
                }
            )

            binding.ponto.visibility = if (comAtividade.contains(iso)) View.VISIBLE else View.INVISIBLE
        }
    }
}
package com.example.gitagenda.model

//cria as categorias de atividades padrão da agenda
import com.example.gitagenda.R
enum class Categoria(val rotulo: String, val img: Int ) {
    TRABALHO("Trabalho",R.drawable.trabalho),
    ESTUDO("Estudo",R.drawable.estudo),
    PESSOAL("Pessoal",R.drawable.pessoal),
    DEV("Dev",R.drawable.dev)
}
package com.example.gitagenda.model

//cria as categorias de atividades padrão da agenda
enum class Categoria(val rotulo: String) {
    TRABALHO("Trabalho"),
    ESTUDO("Estudo"),
    PESSOAL("Pessoal"),
    DEV("Dev")
}
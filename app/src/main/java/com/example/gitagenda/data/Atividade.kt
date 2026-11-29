package com.example.gitagenda.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gitagenda.model.Categoria
import java.io.Serializable

//o que cada atividade criada no calendário requer
@Entity(tableName = "atividade")
data class Atividade(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val descricao: String = "",
    val data: String, // "2026-11-28" (ISO) ordena e filtra por período
    val categoria: Categoria = Categoria.PESSOAL, //pega a categoria a qual aquela atividade pertence
    val repositorioId: Int? = null,   //vínculo com a tabela repositorio
    val sprintId: Int? = null,        //vínculo com a sprint
    val concluida: Boolean = false
): Serializable
package com.example.gitagenda.data

import androidx.room.*

@Dao
interface AtividadeDao {
    @Insert
    suspend fun inserir(atividade: Atividade)

    @Update
    suspend fun atualizar(atividade: Atividade)

    @Delete
    suspend fun deletar(atividade: Atividade)

    @Query("SELECT * FROM atividade WHERE data BETWEEN :inicio AND :fim ORDER BY data, id")
    suspend fun listarPorPeriodo(inicio: String, fim: String): List<Atividade>
}
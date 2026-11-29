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

    @Query("SELECT * FROM atividade ORDER BY data")
    suspend fun listarTodos(): List<Atividade>

    @Query("SELECT * FROM atividade WHERE data BETWEEN :inicio AND :fim ORDER BY data, id")
    suspend fun listarPorPeriodo(inicio: String, fim: String): List<Atividade>

    @Query("SELECT * FROM repositorio WHERE id = :id")
    suspend fun  buscarPorId(id: Int): Atividade?
}
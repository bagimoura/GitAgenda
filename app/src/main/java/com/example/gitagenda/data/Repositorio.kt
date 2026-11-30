package com.example.gitagenda.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "repositorio")
data class Repositorio(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val dono: String,
    val nomeRepositorio: String,
    val urlGithub: String,
    val readMe: String? = null,

): Serializable

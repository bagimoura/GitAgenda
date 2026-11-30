package com.example.gitagenda.data

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Room

@Database(entities = [Repositorio::class, Atividade::class], version = 4, exportSchema = false)
abstract class GitAgendaDatabase: RoomDatabase() {
    abstract fun repositorioDao() : RepositorioDao
    abstract fun atividadeDao(): AtividadeDao

    companion object{
        @Volatile
        private var INSTANCE: GitAgendaDatabase? = null

        fun getInstance(context: Context): GitAgendaDatabase{
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GitAgendaDatabase::class.java,
                    "git_agenda_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
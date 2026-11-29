package com.example.gitagenda.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gitagenda.R
import com.example.gitagenda.data.Atividade
import com.example.gitagenda.data.Repositorio
import com.example.gitagenda.databinding.ActivityDetalhesRepositorioBinding
import androidx.core.net.toUri

class DetalhesRepositorioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalhesRepositorioBinding
    private lateinit var repositorio: Repositorio
    private lateinit var atividade: Atividade

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalhesRepositorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadData()
        setupViews()
        setupListeners()
    }
    private fun loadData(){
        repositorio = intent.getSerializableExtra("repositorio") as Repositorio
        atividade = intent.getSerializableExtra("atividade") as Atividade
    }
    private fun setupViews() {
        binding.txtTituloRepositorio.text = atividade.titulo
        binding.txtReadMe.text = repositorio.readMe
        binding.txtData.text = atividade.data
        binding.txtNomeRepositorio.text = repositorio.nomeRepositorio
    }
    private fun setupListeners() {
        binding.btnAbrirGithub.setOnClickListener {
            val urlDestino = repositorio.urlGithub.ifBlank {
                "https://github.com/${repositorio.nomeRepositorio}"
            }

            try {
                val intentNavegador = Intent(Intent.ACTION_VIEW, urlDestino.toUri())
                startActivity(intentNavegador)
            } catch (e: Exception) {
                Toast.makeText(this, R.string.erro_abrir_link, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
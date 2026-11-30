package com.example.gitagenda.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gitagenda.databinding.ActivityMainBinding
import com.example.gitagenda.adapter.AtividadeAdapter
import com.example.gitagenda.data.GitAgendaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AtividadeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = AtividadeAdapter(emptyList()) { atividade ->
            val intent = Intent(this, DetalhesAtividadeActivity::class.java)
            intent.putExtra("atividade", atividade)
            startActivity(intent)
        }
        binding.listaTarefas.layoutManager = LinearLayoutManager(this)
        binding.listaTarefas.adapter = adapter

        setupListeners()
    }
    private fun setupListeners() {
        binding.buttonSincronizarGithub.setOnClickListener {
            val intent = Intent(this, SincronizarGithubActivity::class.java)
            startActivity(intent)
        }

        binding.buttonAdicionar.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }
    }
    private fun carregarAtividades() {
        //busca no banco
        val banco = GitAgendaDatabase.getInstance(this)
        val dao = banco.atividadeDao()

        //coroutine
        lifecycleScope.launch {
            val lista = dao.listarTodos()
            adapter.atualizarLista(lista)
            atualizarEstadoVazio(lista.isEmpty())
        }
    }

    private fun atualizarEstadoVazio(vazia: Boolean) {
        binding.textoListaVazia.visibility = if (vazia) View.VISIBLE else View.GONE
        binding.listaTarefas.visibility = if (vazia) View.GONE else View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        carregarAtividades()
    }
}
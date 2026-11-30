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
import androidx.lifecycle.lifecycleScope
import com.example.gitagenda.data.GitAgendaDatabase
import com.example.gitagenda.data.GitHubService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
        binding.txtData.text = atividade.data
        binding.txtNomeRepositorio.text = repositorio.nomeRepositorio
        if (repositorio.readMe.isNullOrBlank()) {
            binding.txtReadMe.text = getString(R.string.msg_carregando_readme)
            carregarReadMeDoGithub()
        } else {
            binding.txtReadMe.text = repositorio.readMe
        }
    }
    private fun carregarReadMeDoGithub() {
        val prefs = getSharedPreferences("gitagenda_prefs", MODE_PRIVATE)
        val tokenSalvo = prefs.getString("github_token", null)
        val repoDao = GitAgendaDatabase.getInstance(this).repositorioDao()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val conteudo = GitHubService.buscarReadMe(repositorio.dono,repositorio.nomeRepositorio, tokenSalvo)

                if (conteudo != null) {
                    val textoFinal = if (conteudo.isNullOrBlank()) {
                        getString(R.string.msg_sem_readme)
                    } else {
                        conteudo
                    }
                    repositorio = repositorio.copy(readMe = textoFinal)
                    repoDao.atualizar(repositorio)

                    withContext(Dispatchers.Main) {
                        binding.txtReadMe.text = repositorio.readMe
                    }
                }
            } catch (e: GitHubService.RateLimitException) {
                withContext(Dispatchers.Main) {
                    binding.txtReadMe.text = getString(R.string.erro_limite_api_github)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.txtReadMe.text = getString(R.string.msg_sem_readme)
                }
            }
        }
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
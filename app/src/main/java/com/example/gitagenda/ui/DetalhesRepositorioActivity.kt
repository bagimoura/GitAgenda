package com.example.gitagenda.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.gitagenda.R
import com.example.gitagenda.data.Atividade
import com.example.gitagenda.data.Repositorio
import com.example.gitagenda.databinding.ActivityDetalhesRepositorioBinding
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gitagenda.data.GitAgendaDatabase
import com.example.gitagenda.data.GitHubService
import com.example.gitagenda.util.isoParaBr
import io.noties.markwon.Markwon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetalhesRepositorioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalhesRepositorioBinding
    private lateinit var repositorio: Repositorio
    private lateinit var atividade: Atividade
    private lateinit var markwon: Markwon // esse markwon aq serve pra fazer a formatacao do ream.me q nao tava funcionando antes

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalhesRepositorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val raiz = binding.root
        val pl = raiz.paddingLeft
        val pt = raiz.paddingTop
        val pr = raiz.paddingRight
        val pb = raiz.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(pl + bars.left, pt + bars.top, pr + bars.right, pb + bars.bottom)
            insets
        }

        markwon = Markwon.create(this)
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
        binding.txtData.text = atividade.data.isoParaBr()
        binding.txtNomeRepositorio.text = repositorio.nomeRepositorio
        val semReadmeMsg = getString(R.string.msg_sem_readme)
        val textoAtual = repositorio.readMe
        if (textoAtual.isNullOrBlank() || textoAtual == semReadmeMsg) {
            binding.txtReadMe.text = getString(R.string.msg_carregando_readme)
            carregarReadMeDoGithub()
        } else {
            markwon.setMarkdown(binding.txtReadMe, textoAtual)
        }
    }
    private fun carregarReadMeDoGithub() {
        val prefs = getSharedPreferences("gitagenda_prefs", MODE_PRIVATE)
        val tokenSalvo = prefs.getString("github_token", null)
        val repoDao = GitAgendaDatabase.getInstance(this).repositorioDao()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val conteudo = GitHubService.buscarReadMe(repositorio.dono,repositorio.nomeRepositorio, tokenSalvo)

                withContext(Dispatchers.Main) {
                    if (!conteudo.isNullOrBlank()) {
                        repositorio = repositorio.copy(readMe = conteudo)
                        markwon.setMarkdown(binding.txtReadMe, conteudo)
                        launch(Dispatchers.IO) {
                            repoDao.atualizar(repositorio)
                        }
                    } else {
                        binding.txtReadMe.text = getString(R.string.msg_sem_readme)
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
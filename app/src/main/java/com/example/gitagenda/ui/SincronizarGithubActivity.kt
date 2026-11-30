package com.example.gitagenda.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gitagenda.R
import com.example.gitagenda.data.GitAgendaDatabase
import com.example.gitagenda.databinding.ActivitySincronizarGithubBinding
import com.example.gitagenda.data.GitHubService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SincronizarGithubActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySincronizarGithubBinding
    private var usuarioSalvo: String = ""
    private var tokenSalvo: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySincronizarGithubBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadData()
        setupViews()
        setupListeners()
    }
    private fun loadData() {
        val prefs = getSharedPreferences("git_agenda_prefs", MODE_PRIVATE)
        usuarioSalvo = prefs.getString("github_usuario", "") ?: ""
        tokenSalvo = prefs.getString("github_token", "") ?: ""
    }
    private fun setupViews() {
        binding.edtUsuarioGithub.setText(usuarioSalvo)
        binding.edtTokenGithub.setText(tokenSalvo)
    }

    private fun setupListeners() {
        binding.btnVoltar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                finish()
            }
        })

        binding.btnSincronizar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val usuario = binding.edtUsuarioGithub.text.toString().trim()
                val token = binding.edtTokenGithub.text.toString().trim()

                if (usuario.isEmpty()) {
                    binding.layoutUsuarioGithub.error = getString(R.string.erro_usuario_vazio)
                    return
                }

                val prefs = getSharedPreferences("git_agenda_prefs", MODE_PRIVATE)
                prefs.edit()
                    .putString("github_usuario", usuario)
                    .putString("github_token", token)
                    .apply()

                sincronizarDadosGithub(usuario, token.ifEmpty { null })
            }
        })
    }

    private fun sincronizarDadosGithub(usuario: String, token: String?) {
        val db = GitAgendaDatabase.getInstance(this)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val repositoriosApi = GitHubService.buscarRepositoriosDoUsuario(usuario, token)

                for (repo in repositoriosApi) {
                    val existente = db.repositorioDao().buscarPorNome(repo.nomeRepositorio)
                    val repoId = if (existente == null) {
                        db.repositorioDao().inserir(repo)
                    } else {
                        existente.id
                    }
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@SincronizarGithubActivity,
                        R.string.msg_sincronizacao_sucesso,
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            } catch (e: GitHubService.RateLimitException) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@SincronizarGithubActivity,
                        R.string.erro_limite_api,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@SincronizarGithubActivity,
                        R.string.erro_sincronizacao_github,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
package com.example.gitagenda.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.gitagenda.R
import com.example.gitagenda.data.Atividade
import com.example.gitagenda.data.GitAgendaDatabase
import com.example.gitagenda.data.Repositorio
import com.example.gitagenda.databinding.ActivityDetalhesAtividadeBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import android.content.DialogInterface
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gitagenda.util.isoParaBr


class DetalhesAtividadeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetalhesAtividadeBinding
    private var repositorio: Repositorio? = null
    private lateinit var atividade: Atividade


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalhesAtividadeBinding.inflate(layoutInflater)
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

        loadData()
        setupViews()
        setupListeners()
    }
    override fun onResume(){
        super.onResume()
        atualizarDadosDoBanco()
    }
    private fun loadData(){
        atividade = intent.getSerializableExtra("atividade") as Atividade
        if(atividade.repositorioId != null){
            val dao = GitAgendaDatabase.getInstance(this).repositorioDao()
            lifecycleScope.launch(Dispatchers.IO) {
                val repoEncontrado = dao.buscarPorId(atividade.repositorioId!!)

                withContext(Dispatchers.Main) {
                    repositorio = repoEncontrado
                    if (repoEncontrado != null) {
                        binding.txtLinkRepositorio.visibility = View.VISIBLE
                        binding.txtLinkRepositorio.text = repoEncontrado.nomeRepositorio
                    }
                }
            }
        }
    }
    private fun atualizarDadosDoBanco() {
        val db = GitAgendaDatabase.getInstance(this)
        lifecycleScope.launch(Dispatchers.IO) {
            val atividadeAtualizada = db.atividadeDao().buscarPorId(atividade.id)
            if (atividadeAtualizada != null) {
                atividade = atividadeAtualizada
            }

            var repoEncontrado: Repositorio? = null
            val repoId = atividade.repositorioId
            if (repoId != null) {
                repoEncontrado = db.repositorioDao().buscarPorId(repoId)
            }

            withContext(Dispatchers.Main) {
                setupViews()
                repositorio = repoEncontrado
                if (repoEncontrado != null) {
                    binding.txtLinkRepositorio.visibility = View.VISIBLE
                    binding.txtLinkRepositorio.text = repoEncontrado.nomeRepositorio
                } else {
                    binding.txtLinkRepositorio.visibility = View.GONE
                }
            }
        }
    }
    private fun setupViews() {
        binding.txtDetalheTitulo.text = atividade.titulo
        binding.txtDetalheData.text = atividade.data.isoParaBr()
        binding.txtDetalheAnotacoes.text = atividade.descricao
        val uriTexto = atividade.imagemUri
        if (!uriTexto.isNullOrBlank()) {
            try {
                binding.imgDetalheCategoria.setImageURI(uriTexto.toUri())
            } catch (e: Exception) {
                binding.imgDetalheCategoria.setImageResource(atividade.categoria.img)
            }
        } else {
            binding.imgDetalheCategoria.setImageResource(atividade.categoria.img)
        }
    }
    private fun setupListeners() {
        binding.txtLinkRepositorio.setOnClickListener {
            repositorio?.let { repo ->
                val intent = Intent(this, DetalhesRepositorioActivity::class.java)
                intent.putExtra("repositorio", repo)
                intent.putExtra("atividade", atividade)
                startActivity(intent)
            }
        }
        binding.btnEditarAtividade.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            intent.putExtra("atividade_editar", atividade)
            startActivity(intent)
            finish()
        }
        binding.btnExcluirAtividade.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.btn_excluir)
                .setMessage(R.string.msg_confirmar_exclusao)
                .setPositiveButton(android.R.string.ok, object : DialogInterface.OnClickListener {
                    override fun onClick(dialog: DialogInterface?, which: Int) {
                        excluirAtividade()
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }
    private fun excluirAtividade() {
        val dao = GitAgendaDatabase.getInstance(this).atividadeDao()
        lifecycleScope.launch(Dispatchers.IO) {
            dao.deletar(atividade)
            finish()
        }
    }
}
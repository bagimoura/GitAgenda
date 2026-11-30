package com.example.gitagenda.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gitagenda.R
import com.example.gitagenda.data.Atividade
import com.example.gitagenda.data.GitAgendaDatabase
import com.example.gitagenda.data.Repositorio
import com.example.gitagenda.databinding.ActivityCadastroBinding
import com.example.gitagenda.model.Categoria
import com.example.gitagenda.util.*
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class CadastroActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCadastroBinding
    private var atividadeEdicao: Atividade? = null
    private var listaRepositorios: List<Repositorio> = emptyList()
    private var repositorioIdSelecionado: Int? = null
    private var categoriaSelecionada: Categoria = Categoria.PESSOAL
    private var dataSelecionada: Calendar = hoje() //a data é um dia selecionado no calendario

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadData()
        //restaura a data se a tela for recriada
        savedInstanceState?.getString("data_selecionada")
            ?.let { calendarDeIso(it) }
            ?.let { dataSelecionada = it }
        setupViews()
        setupListeners()
    }

    private fun loadData() {
        atividadeEdicao = intent.getSerializableExtra("atividade_editar") as? Atividade
        repositorioIdSelecionado = atividadeEdicao?.repositorioId
        categoriaSelecionada = atividadeEdicao?.categoria ?: Categoria.PESSOAL
        dataSelecionada = calendarDeIso(atividadeEdicao?.data) ?: calendarDeIso(intent.getStringExtra("EXTRA_DATA")) ?: hoje()

        val repoDao = GitAgendaDatabase.getInstance(this).repositorioDao()
        lifecycleScope.launch(Dispatchers.IO) {
            listaRepositorios = repoDao.listarTodos()
            withContext(Dispatchers.Main) {
                configurarDropdownRepositorios()
            }
        }
    }

    private fun configurarDropdownCategorias() {
        val categorias = Categoria.entries.toTypedArray()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            categorias.map { it.rotulo }
        )
        binding.actvCadastroCategoria.setAdapter(adapter)
        binding.actvCadastroCategoria.setText(categoriaSelecionada.rotulo, false)
    }

    private fun configurarDropdownRepositorios() {
        val opcoes = mutableListOf(getString(R.string.opcao_sem_repositorio))
        opcoes.addAll(listaRepositorios.map { it.nomeRepositorio })

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            opcoes
        )
        binding.actvCadastroRepositorio.setAdapter(adapter)

        val repoAtual = listaRepositorios.find { it.id == repositorioIdSelecionado }
        if (repoAtual != null) {
            binding.actvCadastroRepositorio.setText(repoAtual.nomeRepositorio, false)
        } else {
            binding.actvCadastroRepositorio.setText(getString(R.string.opcao_sem_repositorio), false)
        }
    }

    private fun setupViews() {
        configurarDropdownCategorias()
        binding.edtCadastroData.setText(dataSelecionada.toBr())

        val atividade = atividadeEdicao
        if (atividade != null) {
            binding.txtTituloCadastro.text = getString(R.string.titulo_editar_atividade)
            binding.edtCadastroTitulo.setText(atividade.titulo)
            binding.edtCadastroDescricao.setText(atividade.descricao)
        }
    }

    private fun setupListeners() {
        binding.edtCadastroData.setOnClickListener { abrirSeletorData() }
        binding.actvCadastroCategoria.setOnItemClickListener(object : AdapterView.OnItemClickListener {
            override fun onItemClick(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                categoriaSelecionada = Categoria.entries.toTypedArray()[position]
            }
        })
        binding.actvCadastroRepositorio.setOnItemClickListener(object : AdapterView.OnItemClickListener {
            override fun onItemClick(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                repositorioIdSelecionado = if (position == 0) {
                    null
                } else {
                    listaRepositorios[position - 1].id
                }
            }
        })
        binding.btnSalvarAtividade.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                salvarAtividade()
            }
        })
    }

    private fun abrirSeletorData() {
        val seletor = MaterialDatePicker.Builder.datePicker()
            .setSelection(dataSelecionada.paraMillisUtc())
            .build()
        seletor.addOnPositiveButtonClickListener { millis ->
            dataSelecionada = calendarDeMillisUtc(millis)
            binding.edtCadastroData.setText(dataSelecionada.toBr())
        }
        seletor.show(supportFragmentManager, "seletor_data")
    }

    private fun salvarAtividade() {
        val titulo = binding.edtCadastroTitulo.text.toString().trim()
        val descricao = binding.edtCadastroDescricao.text.toString().trim()
        val data = dataSelecionada.toIso()   // sempre "2026-11-28"

        if (titulo.isEmpty()) {
            Toast.makeText(this, R.string.msg_preencher_campos, Toast.LENGTH_SHORT).show()
            return
        }

        val dao = GitAgendaDatabase.getInstance(this).atividadeDao()
        lifecycleScope.launch(Dispatchers.IO) {
            val existente = atividadeEdicao
            if (existente == null) {
                val novaAtividade = Atividade(
                    titulo = titulo,
                    descricao = descricao,
                    data = data,
                    categoria = categoriaSelecionada,
                    repositorioId = repositorioIdSelecionado
                )
                dao.inserir(novaAtividade)
            } else {
                val atividadeAtualizada = existente.copy(
                    titulo = titulo,
                    descricao = descricao,
                    data = data,
                    categoria = categoriaSelecionada,
                    repositorioId = repositorioIdSelecionado
                )
                dao.atualizar(atividadeAtualizada)
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(this@CadastroActivity, R.string.msg_atividade_salva, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("data_selecionada", dataSelecionada.toIso())
    }
}
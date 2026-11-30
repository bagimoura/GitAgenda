package com.example.gitagenda.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gitagenda.R
import com.example.gitagenda.adapter.AtividadeAdapter
import com.example.gitagenda.adapter.DiaAdapter
import com.example.gitagenda.data.GitAgendaDatabase
import com.example.gitagenda.databinding.ActivityMainBinding
import com.example.gitagenda.model.ModoCalendario
import com.example.gitagenda.util.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AtividadeAdapter
    private lateinit var diaAdapter: DiaAdapter
    private var modo = ModoCalendario.MES
    private var diaSelecionado: Calendar = hoje()
    private val localePtBr: Locale = Locale.forLanguageTag("pt-BR")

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

        //manter dia e modo
        savedInstanceState?.let {
            calendarDeIso(it.getString("dia"))?.let { d -> diaSelecionado = d }
            it.getString("modo")?.let { m -> modo = ModoCalendario.valueOf(m) }
        }
        binding.modoSelect.check(idDoChip(modo))

        //lista de atividades do dia
        adapter = AtividadeAdapter(emptyList()) { atividade ->
            val intent = Intent(this, DetalhesAtividadeActivity::class.java)
            intent.putExtra("atividade", atividade)
            startActivity(intent)
        }
        binding.listaTarefas.layoutManager = LinearLayoutManager(this)
        binding.listaTarefas.adapter = adapter

        //grade do calendário
        diaAdapter = DiaAdapter { dia ->
            diaSelecionado = dia.copia()
            carregarAtividades()
        }
        binding.gradeCalendario.layoutManager = GridLayoutManager(this, 7)
        binding.gradeCalendario.adapter = diaAdapter

        configurarListeners()
    }

    private fun configurarListeners() {
        binding.modoSelect.setOnCheckedStateChangeListener { _, ids ->
            modo = when (ids.firstOrNull()) {
                R.id.chipSemana -> ModoCalendario.SEMANA
                R.id.chipDia -> ModoCalendario.DIA
                else -> ModoCalendario.MES
            }
            carregarAtividades()
        }
        binding.btnAnterior.setOnClickListener { navegar(-1) }
        binding.btnProximo.setOnClickListener { navegar(1) }

        binding.buttonSincronizarGithub.setOnClickListener {
            startActivity(Intent(this, SincronizarGithubActivity::class.java))
        }

        binding.buttonAdicionar.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            intent.putExtra("EXTRA_DATA", diaSelecionado.toIso())   // "2026-11-28"
            startActivity(intent)
        }
    }

    private fun navegar(direcao: Int) {
        val nova = diaSelecionado.copia()
        when (modo) {
            ModoCalendario.MES -> nova.add(Calendar.MONTH, direcao)   // 31/03 - 1 mês = 28/02
            ModoCalendario.SEMANA -> nova.add(Calendar.DAY_OF_MONTH, 7 * direcao)
            ModoCalendario.DIA -> nova.add(Calendar.DAY_OF_MONTH, direcao)
        }
        diaSelecionado = nova
        carregarAtividades()
    }

    //dias que aparecem na grade para o modo atual
    private fun diasVisiveis(): List<Calendar> {
        val inicio = diaSelecionado.copia()
        val quantidade = when (modo) {
            ModoCalendario.MES -> {
                inicio.set(Calendar.DAY_OF_MONTH, 1)
                inicio.voltarAoDomingo()
                42
            }
            ModoCalendario.SEMANA -> {
                inicio.voltarAoDomingo()
                7
            }
            ModoCalendario.DIA -> 1
        }
        return List(quantidade) { i ->
            inicio.copia().apply { add(Calendar.DAY_OF_MONTH, i) }
        }
    }

    private fun carregarAtividades() {
        val dias = diasVisiveis()
        val dao = GitAgendaDatabase.getInstance(this).atividadeDao()

        lifecycleScope.launch {
            //consulta só para o período visível
            val atividades = dao.listarPorPeriodo(dias.first().toIso(), dias.last().toIso())
            val comAtividade = atividades.map { it.data }.toSet()
            val doDia = atividades.filter { it.data == diaSelecionado.toIso() }

            atualizarCabecalho(dias)
            diaAdapter.atualizar(
                dias = dias,
                selecionado = diaSelecionado,
                mesDestaque = if (modo == ModoCalendario.MES) diaSelecionado else null,
                comAtividade = comAtividade
            )
            adapter.atualizarLista(doDia)
            atualizarEstadoVazio(doDia.isEmpty())
        }
    }

    private fun atualizarCabecalho(dias: List<Calendar>) {
        val mostraGrade = modo != ModoCalendario.DIA
        binding.gradeCalendario.isVisible = mostraGrade
        binding.cabecalhoSemana.isVisible = mostraGrade

        val titulo = when (modo) {
            ModoCalendario.MES -> formatar(diaSelecionado, "MMMM 'de' yyyy")
            ModoCalendario.SEMANA ->
                "${formatar(dias.first(), "d MMM")} – ${formatar(dias.last(), "d MMM yyyy")}"
            ModoCalendario.DIA -> formatar(diaSelecionado, "EEEE, d 'de' MMMM")
        }
        binding.txtPeriodo.text = titulo.replaceFirstChar { it.uppercase() }
        binding.txtDiaSelecionado.text =
            getString(R.string.atividades_do_dia, diaSelecionado.toBr())
    }

    private fun formatar(data: Calendar, padrao: String): String = SimpleDateFormat(padrao, localePtBr).format(data.time)

    private fun idDoChip(m: ModoCalendario) = when (m) {
        ModoCalendario.MES -> R.id.chipMes
        ModoCalendario.SEMANA -> R.id.chipSemana
        ModoCalendario.DIA -> R.id.chipDia
    }

    private fun atualizarEstadoVazio(vazia: Boolean) {
        binding.textoListaVazia.visibility = if (vazia) View.VISIBLE else View.GONE
        binding.listaTarefas.visibility = if (vazia) View.GONE else View.VISIBLE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("dia", diaSelecionado.toIso())
        outState.putString("modo", modo.name)
    }

    override fun onResume() {
        super.onResume()
        carregarAtividades()
    }
}
package com.example.fittrack

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import kotlin.math.roundToInt

class ProgressoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progresso)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }
        findViewById<Button>(R.id.btnVazioNovo).setOnClickListener {
            startActivity(Intent(this, CadastroTreinoActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        atualizar()
    }

    private fun atualizar() {
        val todos = TreinoDao(this).listar()
        val semana = Semana.daSemana(todos)

        // Meta da semana: dias treinados x meta
        preencherCartaoMeta(this, todos) { atualizar() }

        val vazia = semana.isEmpty()
        findViewById<View>(R.id.cartaoSemanaVazia).visibility = if (vazia) View.VISIBLE else View.GONE
        findViewById<View>(R.id.conteudoSemana).visibility = if (vazia) View.GONE else View.VISIBLE

        if (!vazia) {
            preencherDias(semana)
            preencherGrupos(semana)
            preencherIntensidade(semana)
            preencherConcluidos(semana)
        }

        val kmTotal = todos.filter { Grupos.ehCardio(it.grupoMuscular) }.sumOf { it.distancia }
        findViewById<TextView>(R.id.txtTotalGeral).text = buildString {
            append("Desde o início: ${todos.size} ${if (todos.size == 1) "treino registrado" else "treinos registrados"}")
            if (kmTotal > 0) append(" · ${formatarKm(kmTotal)} km de cardio")
        }
    }

    /** Cada dia da semana em que houve treino, com os exercícios feitos nele. */
    private fun preencherDias(semana: List<Treino>) {
        val container = findViewById<LinearLayout>(R.id.containerDias)
        container.removeAllViews()
        val porDia = semana.groupBy { Semana.dataDe(it) }
        for (dia in Semana.dias()) {
            val treinosDoDia = porDia[dia] ?: continue
            val linha = LayoutInflater.from(this).inflate(R.layout.item_dia_treino, container, false)
            linha.findViewById<TextView>(R.id.txtDia).text = Semana.rotulo(dia)
            linha.findViewById<TextView>(R.id.txtExercicios).text =
                treinosDoDia.joinToString(", ") { it.exercicio }
            container.addView(linha)
        }
    }

    /** Map<String, Int>: quantos exercícios de cada grupo muscular nesta semana. */
    private fun preencherGrupos(semana: List<Treino>) {
        val exerciciosPorGrupo = mutableMapOf<String, Int>()
        for (t in semana) {
            exerciciosPorGrupo[t.grupoMuscular] = exerciciosPorGrupo.getOrDefault(t.grupoMuscular, 0) + 1
        }
        val ordenados = exerciciosPorGrupo.entries.sortedByDescending { it.value }
        val pcts = porcentagens(ordenados.map { it.value })
        val barras = ordenados.mapIndexed { i, (grupo, qtd) ->
            Barra(
                nome = grupo,
                valor = "$qtd ${if (qtd == 1) "exercício" else "exercícios"} · ${pcts[i]}%",
                porcento = pcts[i],
                cor = Grupos.cor(grupo),
                grupoDoSelo = grupo
            )
        }
        preencherBarras(findViewById(R.id.containerGrupos), barras)
    }

    /** Quantos treinos leves, moderados e intensos nesta semana (escala de cinza). */
    private fun preencherIntensidade(semana: List<Treino>) {
        val niveis = listOf(
            Triple("Leve", "Leves", R.color.int_leve),
            Triple("Moderada", "Moderados", R.color.int_moderada),
            Triple("Intensa", "Intensos", R.color.int_intensa)
        )
        val qtds = niveis.map { (nivel, _, _) -> semana.count { it.intensidade == nivel } }
        val pcts = porcentagens(qtds)
        val barras = niveis.mapIndexed { i, (_, rotulo, cor) ->
            Barra(rotulo, "${qtds[i]} ${if (qtds[i] == 1) "treino" else "treinos"} · ${pcts[i]}%", pcts[i], cor)
        }
        preencherBarras(findViewById(R.id.containerIntensidade), barras)
    }

    /** Treinos salvos com "Terminei o treino" ligado. */
    private fun preencherConcluidos(semana: List<Treino>) {
        val total = semana.size
        val feitos = semana.count { it.concluido }
        val pct = (feitos * 100.0 / total).roundToInt()
        findViewById<TextView>(R.id.txtConcluidos).text =
            "Você terminou $feitos de $total ${if (total == 1) "treino" else "treinos"} nesta semana ($pct%)."
        findViewById<ProgressBar>(R.id.progressConcluidos).progress = pct
    }
}

package com.example.fittrack

import android.animation.ObjectAnimator
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate

/** Selo redondo do grupo muscular: ícone na cor do grupo sobre o fundo suave. */
fun pintarSelo(img: ImageView, grupo: String) {
    val ctx = img.context
    img.setImageResource(Grupos.icone(grupo))
    img.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, Grupos.cor(grupo)))
    img.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, Grupos.corSuave(grupo)))
}

/** Pergunta antes de excluir; ao confirmar, apaga do banco e chama [aoExcluir]. */
fun confirmarExclusao(activity: AppCompatActivity, t: Treino, aoExcluir: () -> Unit) {
    val dialogo = MaterialAlertDialogBuilder(activity)
        .setTitle("Excluir treino?")
        .setMessage("\"${t.exercicio}\" será apagado do seu histórico. Não dá para desfazer.")
        .setPositiveButton("Excluir") { _, _ ->
            TreinoDao(activity).excluir(t.id)
            aoExcluir()
        }
        .setNegativeButton("Cancelar", null)
        .show()
    // Vermelho só para excluir
    dialogo.getButton(DialogInterface.BUTTON_POSITIVE)
        .setTextColor(ContextCompat.getColor(activity, R.color.perigo))
}

/** Porcentagens inteiras que somam exatamente 100 (método do maior resto). */
fun porcentagens(quantidades: List<Int>): List<Int> {
    val total = quantidades.sum()
    if (total == 0) return quantidades.map { 0 }
    val exatas = quantidades.map { it * 100.0 / total }
    val resultado = exatas.map { it.toInt() }.toMutableList()
    var falta = 100 - resultado.sum()
    for (i in exatas.indices.sortedByDescending { exatas[it] - exatas[it].toInt() }) {
        if (falta == 0) break
        resultado[i]++
        falta--
    }
    return resultado
}

/**
 * Preenche o cartão "Meta da semana" (layout cartao_meta): dias treinados x meta,
 * frase, barra e os 7 dias da semana. [aoMudarMeta] é chamado depois que a meta muda.
 */
fun preencherCartaoMeta(activity: AppCompatActivity, treinos: List<Treino>, aoMudarMeta: () -> Unit) {
    val meta = Meta.dias(activity)
    val diasTreinados = Semana.diasTreinados(treinos)
    val feitos = diasTreinados.size

    val numero = activity.findViewById<TextView>(R.id.txtMetaNumero)
    val frase = activity.findViewById<TextView>(R.id.txtMetaFrase)
    val barra = activity.findViewById<ProgressBar>(R.id.progressMeta)
    val btnAlterar = activity.findViewById<Button>(R.id.btnAlterarMeta)
    val btnDefinir = activity.findViewById<Button>(R.id.btnDefinirMeta)

    if (meta == 0) {
        numero.text = "Defina sua meta"
        numero.textSize = 22f
        frase.text = "Escolha quantos dias por semana você quer treinar e acompanhe aqui."
        barra.visibility = View.GONE
        btnAlterar.visibility = View.GONE
        btnDefinir.visibility = View.VISIBLE
    } else {
        numero.text = "$feitos de $meta ${if (meta == 1) "dia" else "dias"}"
        numero.textSize = 28f
        val faltam = meta - feitos
        frase.text = when {
            faltam <= 0 -> "Meta batida! Continue assim."
            faltam == 1 -> "Falta 1 dia de treino para bater a meta desta semana."
            else -> "Faltam $faltam dias de treino para bater a meta desta semana."
        }
        barra.visibility = View.VISIBLE
        animarBarra(barra, minOf(100, feitos * 100 / meta))
        btnAlterar.visibility = View.VISIBLE
        btnDefinir.visibility = View.GONE
    }

    val pedir = View.OnClickListener { Meta.pedir(activity) { aoMudarMeta() } }
    btnAlterar.setOnClickListener(pedir)
    btnDefinir.setOnClickListener(pedir)

    preencherSemana(activity.findViewById(R.id.containerSemana), diasTreinados)
}

/**
 * Os 7 dias (segunda a domingo): treinou = círculo cheio em tinta; hoje = anel e negrito;
 * dia passado sem treino = círculo cinza claro; dia que ainda não chegou = sem círculo.
 * (O azul fica só para o que dá para tocar.)
 */
private fun preencherSemana(container: LinearLayout, treinados: Set<LocalDate>) {
    container.removeAllViews()
    val ctx = container.context
    val hoje = Semana.hoje()
    fun cor(@ColorRes id: Int) = ContextCompat.getColor(ctx, id)

    for (dia in Semana.dias()) {
        val item = LayoutInflater.from(ctx).inflate(R.layout.item_dia, container, false)
        val numero = item.findViewById<TextView>(R.id.txtNumeroDia)
        val nome = item.findViewById<TextView>(R.id.txtNomeDia)
        numero.text = dia.dayOfMonth.toString()
        nome.text = Semana.nomeCurto(dia)

        val treinou = dia in treinados
        when {
            treinou -> {
                numero.backgroundTintList = ColorStateList.valueOf(cor(R.color.tinta))
                numero.setTextColor(cor(R.color.sobre_tinta))
            }
            dia == hoje -> {
                numero.setBackgroundResource(R.drawable.bg_circulo_anel)
                numero.setTextColor(cor(R.color.tinta))
            }
            dia.isAfter(hoje) -> {
                numero.background = null
                numero.setTextColor(cor(R.color.tinta_suave))
            }
            else -> {
                numero.backgroundTintList = ColorStateList.valueOf(cor(R.color.neutro_suave))
                numero.setTextColor(cor(R.color.tinta_suave))
            }
        }
        if (dia == hoje) {
            numero.setTypeface(numero.typeface, Typeface.BOLD)
            nome.setTypeface(nome.typeface, Typeface.BOLD)
            nome.setTextColor(cor(R.color.tinta))
        }

        item.contentDescription = "${Semana.nomeLongo(dia)}, dia ${dia.dayOfMonth}: " +
            if (treinou) "treinou" else "sem treino"
        container.addView(item)
    }
}

/** Uma linha de gráfico de barras. */
data class Barra(
    val nome: String,
    val valor: String,
    val porcento: Int,
    @ColorRes val cor: Int,
    val grupoDoSelo: String? = null
)

/** Desenha as barras (ProgressBar) com a porcentagem de cada linha. */
fun preencherBarras(container: LinearLayout, barras: List<Barra>) {
    container.removeAllViews()
    val ctx = container.context
    for (b in barras) {
        val linha = LayoutInflater.from(ctx).inflate(R.layout.item_barra, container, false)
        val selo = linha.findViewById<ImageView>(R.id.imgGrupo)
        if (b.grupoDoSelo != null) pintarSelo(selo, b.grupoDoSelo) else selo.visibility = View.GONE
        linha.findViewById<TextView>(R.id.txtNome).text = b.nome
        linha.findViewById<TextView>(R.id.txtValor).text = b.valor
        val barra = linha.findViewById<ProgressBar>(R.id.barra)
        barra.progressTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, b.cor))
        animarBarra(barra, b.porcento)
        linha.contentDescription = "${b.nome}: ${b.valor}"
        container.addView(linha)
    }
}

/** A barra enche do zero até o valor (respeita a opção do sistema de remover animações). */
private fun animarBarra(barra: ProgressBar, alvo: Int) {
    barra.max = 100
    ObjectAnimator.ofInt(barra, "progress", 0, alvo).apply {
        duration = 600
        interpolator = DecelerateInterpolator(2f)
        start()
    }
}

/** Um passo do guia de uso: número, título e explicação. */
fun preencherPasso(item: View, numero: Int, titulo: String, explicacao: String) {
    item.findViewById<TextView>(R.id.txtNumero).text = numero.toString()
    item.findViewById<TextView>(R.id.txtPergunta).text = titulo
    item.findViewById<TextView>(R.id.txtResposta).text = explicacao
}

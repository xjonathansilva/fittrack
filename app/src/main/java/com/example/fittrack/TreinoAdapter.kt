package com.example.fittrack

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat

/**
 * Adapter da ListView de treinos (List<Treino>). Cada linha tem os botões
 * de editar (lápis) e excluir (lixeira), sempre visíveis.
 */
class TreinoAdapter(
    private val context: Context,
    private val treinos: List<Treino>,
    private val aoEditar: (Treino) -> Unit,
    private val aoExcluir: (Treino) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = treinos.size
    override fun getItem(position: Int): Treino = treinos[position]
    override fun getItemId(position: Int): Long = treinos[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_treino, parent, false)
        val t = treinos[position]

        pintarSelo(view.findViewById<ImageView>(R.id.imgGrupo), t.grupoMuscular)
        view.findViewById<TextView>(R.id.txtExercicio).text = t.exercicio
        view.findViewById<TextView>(R.id.txtDetalhes).text = buildString {
            append(t.grupoMuscular).append(" · ").append(t.intensidade)
            if (t.aquecimento) append(" · com aquecimento")
        }
        view.findViewById<TextView>(R.id.txtValor).text = when {
            Grupos.ehCardio(t.grupoMuscular) -> "${formatarKm(t.distancia)} km"
            t.carga > 0 -> "${formatarNumero(t.carga)} kg"
            else -> ""
        }

        val status = view.findViewById<TextView>(R.id.txtStatus)
        if (t.concluido) {
            status.text = "Terminado"
            status.setTextColor(cor(R.color.sucesso))
            status.backgroundTintList = ColorStateList.valueOf(cor(R.color.sucesso_suave))
            status.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check, 0, 0, 0)
            status.compoundDrawableTintList = ColorStateList.valueOf(cor(R.color.sucesso))
        } else {
            status.text = "Não terminado"
            status.setTextColor(cor(R.color.tinta_suave))
            status.backgroundTintList = ColorStateList.valueOf(cor(R.color.neutro_suave))
            status.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
        }

        view.findViewById<TextView>(R.id.txtData).text =
            Semana.dataDe(t)?.let { Semana.rotulo(it) } ?: "Sem data"

        view.findViewById<ImageButton>(R.id.btnEditar).apply {
            contentDescription = "Editar ${t.exercicio}"
            setOnClickListener { aoEditar(t) }
        }
        view.findViewById<ImageButton>(R.id.btnExcluir).apply {
            contentDescription = "Excluir ${t.exercicio}"
            setOnClickListener { aoExcluir(t) }
        }
        return view
    }

    private fun cor(id: Int) = ContextCompat.getColor(context, id)
}

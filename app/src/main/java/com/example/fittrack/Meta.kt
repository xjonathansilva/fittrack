package com.example.fittrack

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Meta do atleta: quantos dias por semana ele quer treinar (guardada no aparelho). */
object Meta {
    private const val PREFERENCIAS = "fittrack"
    private const val CHAVE = "meta_dias_semana"

    /** 0 quando o atleta ainda não definiu a meta. */
    fun dias(context: Context): Int =
        context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE).getInt(CHAVE, 0)

    fun salvar(context: Context, dias: Int) {
        context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)
            .edit().putInt(CHAVE, dias).apply()
    }

    /** Pergunta a meta (1 a 7 dias) e salva. */
    fun pedir(activity: AppCompatActivity, aoSalvar: (Int) -> Unit) {
        val opcoes = (1..7).map { n ->
            when (n) {
                1 -> "1 dia por semana"
                7 -> "7 dias (todos os dias)"
                else -> "$n dias por semana"
            }
        }.toTypedArray()
        var escolhido = dias(activity).takeIf { it > 0 } ?: 3

        MaterialAlertDialogBuilder(activity)
            .setTitle("Quantos dias por semana você quer treinar?")
            .setSingleChoiceItems(opcoes, escolhido - 1) { _, indice -> escolhido = indice + 1 }
            .setPositiveButton("Salvar meta") { _, _ ->
                salvar(activity, escolhido)
                aoSalvar(escolhido)
            }
            .setNegativeButton("Agora não", null)
            .show()
    }
}

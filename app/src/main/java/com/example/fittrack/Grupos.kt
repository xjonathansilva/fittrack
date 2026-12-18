package com.example.fittrack

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import java.text.NumberFormat
import java.util.Locale

/** Grupos musculares, com a cor e o ícone que cada um usa em todo o app. */
object Grupos {
    const val CARDIO = "Cardio"
    const val OUTRA = "Outra"

    /** Grupos fixos. */
    val nomes = listOf("Peito", "Costas", "Pernas", "Ombros", "Braços", CARDIO)

    /** Opções do Spinner: os grupos fixos + "Outra" (atividade digitada pelo atleta). */
    val opcoes = nomes + OUTRA

    /** Cardio é medido em distância (km), não em carga (kg). */
    fun ehCardio(grupo: String): Boolean = grupo == CARDIO

    @ColorRes
    fun cor(grupo: String): Int = when (grupo) {
        "Peito" -> R.color.g_peito
        "Costas" -> R.color.g_costas
        "Pernas" -> R.color.g_pernas
        "Ombros" -> R.color.g_ombros
        "Braços" -> R.color.g_bracos
        CARDIO -> R.color.g_cardio
        else -> R.color.g_outra
    }

    @ColorRes
    fun corSuave(grupo: String): Int = when (grupo) {
        "Peito" -> R.color.g_peito_suave
        "Costas" -> R.color.g_costas_suave
        "Pernas" -> R.color.g_pernas_suave
        "Ombros" -> R.color.g_ombros_suave
        "Braços" -> R.color.g_bracos_suave
        CARDIO -> R.color.g_cardio_suave
        else -> R.color.g_outra_suave
    }

    @DrawableRes
    fun icone(grupo: String): Int = when {
        ehCardio(grupo) -> R.drawable.ic_run
        grupo in nomes -> R.drawable.ic_fitness
        else -> R.drawable.ic_star
    }
}

private val formatoNumero = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR"))
private val formatoKm = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).apply {
    maximumFractionDigits = 2
}

/** 4380 -> "4.380" */
fun formatarNumero(valor: Int): String = formatoNumero.format(valor)

/** 5.5 -> "5,5" */
fun formatarKm(valor: Double): String = formatoKm.format(valor)

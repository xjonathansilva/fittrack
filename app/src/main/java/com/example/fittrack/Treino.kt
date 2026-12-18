package com.example.fittrack

import java.io.Serializable
import java.time.LocalDate

data class Treino(
    val id: Int = 0,
    val exercicio: String,
    val grupoMuscular: String,
    val carga: Int,
    val intensidade: String,
    val aquecimento: Boolean,
    val concluido: Boolean,
    /** Distância em km (só Cardio; nos outros grupos fica 0). */
    val distancia: Double = 0.0,
    /** Dia do treino no formato ISO (ex.: "2026-11-26"). */
    val data: String = LocalDate.now().toString()
) : Serializable

package com.example.fittrack

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** A semana vai de segunda a domingo. */
object Semana {
    private val nomesCurtos = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
    private val nomesLongos = listOf("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo")
    private val diaMes = DateTimeFormatter.ofPattern("dd/MM")
    private val completa = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun hoje(): LocalDate = LocalDate.now()
    fun inicio(): LocalDate = hoje().with(DayOfWeek.MONDAY)
    fun dias(): List<LocalDate> = (0L..6L).map { inicio().plusDays(it) }

    fun nomeCurto(dia: LocalDate): String = nomesCurtos[dia.dayOfWeek.value - 1]
    fun nomeLongo(dia: LocalDate): String = nomesLongos[dia.dayOfWeek.value - 1]

    fun dataDe(t: Treino): LocalDate? = runCatching { LocalDate.parse(t.data) }.getOrNull()

    /** Treinos com data entre a segunda e o domingo desta semana. */
    fun daSemana(treinos: List<Treino>): List<Treino> {
        val ini = inicio()
        val fim = ini.plusDays(6)
        return treinos.filter { t ->
            val d = dataDe(t)
            d != null && !d.isBefore(ini) && !d.isAfter(fim)
        }
    }

    /** Dias desta semana em que o atleta registrou pelo menos um treino. */
    fun diasTreinados(treinos: List<Treino>): Set<LocalDate> =
        daSemana(treinos).mapNotNull { dataDe(it) }.toSet()

    /** "Hoje", "Ontem" ou "Seg, 24/11". */
    fun rotulo(dia: LocalDate): String = when (dia) {
        hoje() -> "Hoje"
        hoje().minusDays(1) -> "Ontem"
        else -> "${nomeCurto(dia)}, ${dia.format(diaMes)}"
    }

    fun dataCompleta(dia: LocalDate): String = dia.format(completa)
}

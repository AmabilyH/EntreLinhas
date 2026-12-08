package br.edu.ifpe.entrelinhas.ui.util

import java.util.Calendar

// inicio inclusivo, fim exclusivo, em milissegundos, no fuso do aparelho.
data class Periodo(val inicio: Long, val fim: Long)

val TodoPeriodo = Periodo(0L, Long.MAX_VALUE)

fun periodoDoMes(ano: Int, mes: Int): Periodo {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, ano)
    cal.set(Calendar.MONTH, mes - 1)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val inicio = cal.timeInMillis

    cal.add(Calendar.MONTH, 1)
    val fim = cal.timeInMillis
    return Periodo(inicio, fim)
}

fun periodoDoAno(ano: Int): Periodo {
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, ano)
    cal.set(Calendar.MONTH, Calendar.JANUARY)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val inicio = cal.timeInMillis

    cal.add(Calendar.YEAR, 1)
    val fim = cal.timeInMillis
    return Periodo(inicio, fim)
}

fun periodoDoMesAtual(): Periodo {
    val cal = Calendar.getInstance()
    val ano = cal.get(Calendar.YEAR)
    val mes = cal.get(Calendar.MONTH) + 1
    return periodoDoMes(ano, mes)
}

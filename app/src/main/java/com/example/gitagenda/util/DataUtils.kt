package com.example.gitagenda.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

fun hoje(): Calendar = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 12)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

fun Calendar.copia(): Calendar = clone() as Calendar

//2026-11-28 no banco
fun Calendar.toIso(): String = String.format(
    Locale.ROOT, "%04d-%02d-%02d",
    get(Calendar.YEAR), get(Calendar.MONTH) + 1, get(Calendar.DAY_OF_MONTH)
)

//28/11/2026 na exibição
fun Calendar.toBr(): String = String.format(
    Locale.ROOT, "%02d/%02d/%04d",
    get(Calendar.DAY_OF_MONTH), get(Calendar.MONTH) + 1, get(Calendar.YEAR)
)

fun Calendar.voltarAoDomingo() {
    add(Calendar.DAY_OF_MONTH, -(get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY))
}

//valida as datas (31/02 devolve null)
fun criarData(ano: Int, mes: Int, dia: Int): Calendar? {
    val validador = Calendar.getInstance()
    validador.clear()
    validador.isLenient = false
    validador.set(ano, mes - 1, dia)
    try {
        validador.timeInMillis //força a validação
    } catch (e: IllegalArgumentException) {
        return null
    }
    return Calendar.getInstance().apply {
        clear()
        set(ano, mes - 1, dia, 12, 0, 0)
    }
}

//devolve null se for nulo, mal formatado ou inexistente
fun calendarDeIso(texto: String?): Calendar? {
    val partes = texto?.split("-") ?: return null
    if (partes.size != 3) return null
    val ano = partes[0].toIntOrNull() ?: return null
    val mes = partes[1].toIntOrNull() ?: return null
    val dia = partes[2].toIntOrNull() ?: return null
    return criarData(ano, mes, dia)
}

fun String.isoParaBr(): String = calendarDeIso(this)?.toBr() ?: this

fun Calendar.paraMillisUtc(): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(get(Calendar.YEAR), get(Calendar.MONTH), get(Calendar.DAY_OF_MONTH))
    return utc.timeInMillis
}

fun calendarDeMillisUtc(millis: Long): Calendar {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.timeInMillis = millis
    return criarData(
        utc.get(Calendar.YEAR), utc.get(Calendar.MONTH) + 1, utc.get(Calendar.DAY_OF_MONTH)
    ) ?: hoje()
}
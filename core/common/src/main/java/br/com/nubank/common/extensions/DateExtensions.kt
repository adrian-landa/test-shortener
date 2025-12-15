package br.com.nubank.common.extensions

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toSimpleDate(): String {
    val formatter = SimpleDateFormat("MM/dd/yyyy", Locale.US)
    return formatter.format(Date(this))
}
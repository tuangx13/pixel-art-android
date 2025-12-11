package com.codefun.pixelart.utils

import java.text.SimpleDateFormat
import java.util.Locale

fun String.formatDate(
    oldFormat : String = "yyyy-MM-dd",
    newFormat : String = "dd/MM/yyyy"
): String {
    return try {
        val sdf = SimpleDateFormat(oldFormat, Locale.US)
        val parse = sdf.parse(this)
        sdf.applyPattern(newFormat)
        sdf.format(parse)
    } catch (e: Throwable) {
        ""
    }
}
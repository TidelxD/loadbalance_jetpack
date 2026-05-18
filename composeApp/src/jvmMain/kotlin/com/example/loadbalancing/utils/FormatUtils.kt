package com.example.loadbalancing.utils

import java.util.Locale

object FormatUtils {
    fun number(value: Double, decimals: Int = 2): String =
        "%.${decimals}f".format(Locale.US, value)

    fun percent(value: Double, decimals: Int = 1): String =
        "${number(value, decimals)}%"
}

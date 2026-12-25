package com.aksell.jibman

import java.util.Calendar
import kotlin.math.abs

object Fa {
    private val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun num(n: Long): String {
        val s = abs(n).toString()
        val sb = StringBuilder()
        if (n < 0) sb.append('-')
        for ((i, ch) in s.withIndex()) {
            if (i > 0 && (s.length - i) % 3 == 0) sb.append('٬')
            sb.append(digits[ch - '0'])
        }
        return sb.toString()
    }

    fun num(n: Int): String = num(n.toLong())

    /** Short format like the screenshots: ۵۰۰ هزار، ۲ میلیون، ۴/۹ میلیون، ۵۵۵/۶ هزار */
    fun short(amount: Long): String {
        val a = abs(amount)
        return when {
            a >= 1_000_000_000L -> trim(amount / 100_000_000.0 / 10.0) + " میلیارد"
            a >= 1_000_000L -> trim(amount / 100_000.0 / 10.0) + " میلیون"
            a >= 1_000L -> trim(amount / 100.0 / 10.0) + " هزار"
            else -> num(amount) + " تومان"
        }
    }

    private fun trim(v: Double): String {
        val rounded = Math.round(v * 10) / 10.0
        val whole = rounded.toLong()
        val frac = Math.round((rounded - whole) * 10).toInt()
        return if (frac == 0) num(whole) else num(whole) + "/" + num(frac.toLong())
    }

    fun parseAmount(text: String): Long {
        var s = text.trim()
        var mult = 1L
        if (s.contains("میلیون")) { mult = 1_000_000L; s = s.replace("میلیون", "") }
        if (s.contains("هزار")) { mult = 1_000L; s = s.replace("هزار", "") }
        s = s.replace("تومان", "").replace("٬", "").replace(",", "").replace(" ", "")
        val sb = StringBuilder()
        for (ch in s) {
            when {
                ch in '0'..'9' -> sb.append(ch)
                ch in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                ch == '/' || ch == '.' -> sb.append('.')
            }
        }
        val v = sb.toString().toDoubleOrNull() ?: return 0L
        return Math.round(v * mult)
    }

    fun daysUntil(millis: Long): Int {
        fun startOfDay(t: Long): Long {
            val c = Calendar.getInstance()
            c.timeInMillis = t
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            return c.timeInMillis
        }
        val diff = startOfDay(millis) - startOfDay(System.currentTimeMillis())
        return Math.round(diff / 86_400_000.0).toInt()
    }

    fun dueText(millis: Long): String {
        val d = daysUntil(millis)
        return when {
            d < -1 -> num(-d) + " روز گذشته"
            d == -1 -> "دیروز سررسید"
            d == 0 -> "امروز سررسید"
            d == 1 -> "فردا سررسید"
            else -> num(d) + " روز دیگر"
        }
    }

    fun dayOfMonth(millis: Long): Int {
        val c = Calendar.getInstance()
        c.timeInMillis = millis
        return c.get(Calendar.DAY_OF_MONTH)
    }
}

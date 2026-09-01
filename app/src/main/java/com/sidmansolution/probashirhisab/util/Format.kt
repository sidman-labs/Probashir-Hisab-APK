package com.sidmansolution.probashirhisab.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CurrencyUtil {
    /** Currency code → symbol, exactly like the demo's currSym(). */
    fun symbol(code: String): String = when (code) {
        "BDT" -> "৳"
        "QAR" -> "﷼"
        "SAR" -> "﷼"
        "AED" -> "د.إ"
        "KWD" -> "د.ك"
        "MYR" -> "RM "
        "SGD" -> "S$"
        "GBP" -> "£"
        "USD" -> "$"
        "OMR" -> "﷼"
        "BHD" -> "BD "
        else -> "$code "
    }

    /** Indian-style grouping like the demo's toLocaleString('en-IN'): 1,00,000 */
    fun fmt(n: Double): String {
        val neg = n < 0
        val v = Math.abs(n).toLong()
        val s = v.toString()
        val sb = StringBuilder()
        when {
            s.length <= 3 -> sb.append(s)
            else -> {
                val last3 = s.substring(s.length - 3)
                val rest = s.substring(0, s.length - 3)
                val grouped = rest.toCharArray().let { chars ->
                    val out = StringBuilder()
                    var i = 0
                    while (i < chars.size) {
                        val remain = chars.size - i
                        out.append(chars[i])
                        if (remain > 2 && (remain - 1) % 2 == 0 && i < chars.size - 1) out.append(',')
                        i++
                    }
                    // simpler: rebuild below
                    out.toString()
                }
                sb.append(groupIndian(rest)).append(',').append(last3)
            }
        }
        return (if (neg) "-" else "") + sb.toString()
    }

    private fun groupIndian(s: String): String {
        if (s.length <= 2) return s
        val sb = StringBuilder()
        val first = s.length % 2
        if (first == 0) {
            sb.append(s[0]).append(s[1])
            var i = 2
            while (i < s.length) { sb.append(',').append(s[i]).append(s[i + 1]); i += 2 }
        } else {
            sb.append(s[0])
            var i = 1
            while (i < s.length) { sb.append(',').append(s[i]).append(s[i + 1]); i += 2 }
        }
        return sb.toString()
    }
}

object DateUtil {
    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayIso(): String = iso.format(Date())

    fun todayMinus(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return iso.format(cal.time)
    }

    /** Bengali short date like the demo's bn-BD format: ১ জানু, ২০২৬ — rendered via BanglaDigits. */
    private val monthsBn = arrayOf(
        "জানু", "ফেব্রু", "মার্চ", "এপ্রি", "মে", "জুন",
        "জুলা", "আগ", "সেপ্ট", "অক্টো", "নভে", "ডিসে"
    )
    private val monthsBnLong = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun fmtShort(isoDate: String): String {
        if (isoDate.isBlank()) return ""
        return try {
            val d = iso.parse(isoDate) ?: return isoDate
            val cal = Calendar.getInstance().apply { time = d }
            "${BanglaDigits.to(cal.get(Calendar.DAY_OF_MONTH))} ${monthsBn[cal.get(Calendar.MONTH)]} ${BanglaDigits.to(cal.get(Calendar.YEAR))}"
        } catch (_: Exception) { isoDate }
    }

    fun fmtLong(cal: Calendar): String =
        "${BanglaDigits.to(cal.get(Calendar.DAY_OF_MONTH))} ${monthsBnLong[cal.get(Calendar.MONTH)]} ${BanglaDigits.to(cal.get(Calendar.YEAR))}"
}

object BanglaDigits {
    private val bn = arrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    /** Convert any Latin digits inside the string to Bengali digits. */
    fun to(s: String): String = buildString {
        for (c in s) append(if (c in '0'..'9') bn[c - '0'] else c)
    }

    fun to(n: Int): String = to(n.toString())
    fun to(n: Long): String = to(n.toString())

    /** Count "টি" style counts: e.g. 5 টি */
    fun count(n: Int): String = "${to(n)} টি"
}

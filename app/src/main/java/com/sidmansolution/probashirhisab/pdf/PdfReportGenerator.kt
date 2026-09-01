package com.sidmansolution.probashirhisab.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.sidmansolution.probashirhisab.R
import com.sidmansolution.probashirhisab.data.Txn
import com.sidmansolution.probashirhisab.data.UserRow
import com.sidmansolution.probashirhisab.util.CurrencyUtil
import com.sidmansolution.probashirhisab.util.DateUtil
import java.io.File

data class ReportOptions(
    val includeIncome: Boolean,
    val includeExpense: Boolean,
    val includeRemit: Boolean,
    val includeSavings: Boolean,
    val includeDetails: Boolean,
    val fromDate: String?,   // ISO or null
    val toDate: String?
)

/**
 * Generates an A4 PDF report that mirrors the demo's print layout:
 * navy gradient header, colored summary cards, striped details table, footer.
 * Bengali text is rendered with the bundled Hind Siliguri font.
 */
object PdfReportGenerator {

    // A4 @ 72dpi
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 40f

    fun generate(context: Context, user: UserRow, txns: List<Txn>, options: ReportOptions): File {
        val hind = ResourcesCompat.getFont(context, R.font.hind_siliguri_regular) ?: Typeface.SANS_SERIF
        val hindBold = ResourcesCompat.getFont(context, R.font.hind_siliguri_bold) ?: Typeface.DEFAULT_BOLD

        val filtered = txns.filter { t ->
            (options.fromDate == null || t.date >= options.fromDate) &&
            (options.toDate == null || t.date <= options.toDate)
        }

        val inc = filtered.filter { it.type == "income" }
        val exp = filtered.filter { it.type == "expense" }
        val rem = filtered.filter { it.type == "remittance" }
        val incSum = inc.sumOf { it.amount }
        val expSum = exp.sumOf { it.amount }
        val remSum = rem.sumOf { it.amount }
        val net = incSum - expSum - remSum

        val currency = CurrencyUtil.symbol(user.currency)
        val periodText = if (options.fromDate != null || options.toDate != null) {
            val f = options.fromDate?.let { DateUtil.fmtShort(it) } ?: "শুরু"
            val t = options.toDate?.let { DateUtil.fmtShort(it) } ?: "আজ পর্যন্ত"
            "$f — $t"
        } else "সকল সময়"

        val doc = PdfDocument()
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create())
        var canvas = page.canvas
        var pageNo = 1
        var y = MARGIN

        fun newPage() {
            doc.finishPage(page)
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo).create())
            canvas = page.canvas
            y = MARGIN
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_H - MARGIN - 20) newPage()
        }

        fun paint(color: Int, textSize: Float, bold: Boolean = false): Paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                this.textSize = textSize
                typeface = if (bold) hindBold else hind
            }

        // ═══ HEADER ═══
        val headerRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 110f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                headerRect.left, 0f, headerRect.right, headerRect.bottom,
                Color.rgb(13, 71, 161), Color.rgb(21, 101, 192), Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 12f, 12f, headerPaint)
        canvas.drawText("🌍 প্রবাসীর হিসাব", MARGIN + 24, y + 44f, paint(Color.WHITE, 24f, bold = true))
        canvas.drawText("আর্থিক রিপোর্ট", MARGIN + 24, y + 68f, paint(Color.argb(204, 255, 255, 255), 13f))
        // user info right-aligned
        val namePaint = paint(Color.WHITE, 14f, bold = true)
        val nameW = namePaint.measureText(user.name)
        canvas.drawText(user.name, PAGE_W - MARGIN - 24 - nameW, y + 44f, namePaint)
        val infoText = "📍 ${user.country} | 💰 ${user.currency}"
        val infoPaint = paint(Color.argb(191, 255, 255, 255), 12f)
        val infoW = infoPaint.measureText(infoText)
        canvas.drawText(infoText, PAGE_W - MARGIN - 24 - infoW, y + 68f, infoPaint)
        // period line
        canvas.drawText("📅 সময়কাল: $periodText", MARGIN + 24, y + 96f, paint(Color.argb(217, 255, 255, 255), 12f))
        y += 130f

        // ═══ SUMMARY CARDS ═══
        data class Card(val label: String, val amount: String, val count: String, val bg: Int, val edge: Int, val textCol: Int)
        val cards = buildList {
            if (options.includeIncome) add(Card("💰 মোট আয়", "$currency${CurrencyUtil.fmt(incSum)}", "${inc.size} টি লেনদেন", Color.rgb(232, 245, 233), Color.rgb(0, 149, 62), Color.rgb(0, 149, 62)))
            if (options.includeExpense) add(Card("💸 মোট খরচ", "$currency${CurrencyUtil.fmt(expSum)}", "${exp.size} টি লেনদেন", Color.rgb(255, 235, 238), Color.rgb(198, 40, 40), Color.rgb(198, 40, 40)))
            if (options.includeRemit) add(Card("🌍 মোট রেমিট্যান্স", "$currency${CurrencyUtil.fmt(remSum)}", "${rem.size} টি লেনদেন", Color.rgb(227, 242, 253), Color.rgb(21, 101, 192), Color.rgb(21, 101, 192)))
            if (options.includeSavings) add(Card("🏦 নেট সঞ্চয়", "${if (net < 0) "-" else ""}$currency${CurrencyUtil.fmt(net)}", "আয় − খরচ − রেমিট্যান্স", Color.rgb(255, 248, 225), Color.rgb(255, 179, 0), if (net >= 0) Color.rgb(255, 179, 0) else Color.rgb(198, 40, 40)))
        }
        cards.chunked(2).forEach { rowCards ->
            ensureSpace(80f)
            val cardW = (PAGE_W - 2 * MARGIN - 12f) / 2
            rowCards.forEachIndexed { i, card ->
                val left = MARGIN + i * (cardW + 12f)
                val rect = RectF(left, y, left + cardW, y + 72f)
                canvas.drawRoundRect(rect, 10f, 10f, Paint().apply { this.color = card.bg })
                canvas.drawRect(left, y, left + 4f, y + 72f, Paint().apply { this.color = card.edge })
                canvas.drawText(card.label, left + 16f, y + 24f, paint(Color.rgb(84, 110, 138), 11f, bold = true))
                canvas.drawText(card.amount, left + 16f, y + 48f, paint(card.textCol, 20f, bold = true))
                canvas.drawText(card.count, left + 16f, y + 64f, paint(Color.rgb(144, 164, 174), 10f))
            }
            y += 84f
        }
        y += 10f

        // ═══ DETAILS TABLE ═══
        if (options.includeDetails && filtered.isNotEmpty()) {
            ensureSpace(60f)
            canvas.drawText("📋 বিস্তারিত লেনদেন তালিকা (${filtered.size} টি)", MARGIN, y + 14f, paint(Color.rgb(26, 35, 64), 14f, bold = true))
            y += 26f
            // reset filter for row numbering
            val cols = floatArrayOf(MARGIN, MARGIN + 85f, MARGIN + 175f, MARGIN + 355f, MARGIN + 435f, PAGE_W - MARGIN)
            val headers = arrayOf("তারিখ", "ধরন", "বিবরণ", "নোট", "পরিমাণ")

            fun drawHeaderRow() {
                ensureSpace(30f)
                val hdrRect = RectF(MARGIN, y, PAGE_W - MARGIN, y + 26f)
                canvas.drawRoundRect(hdrRect, 4f, 4f, Paint().apply { this.color = Color.rgb(21, 101, 192) })
                canvas.drawText(headers[0], cols[0] + 8f, y + 18f, paint(Color.WHITE, 11f, bold = true))
                canvas.drawText(headers[1], cols[1], y + 18f, paint(Color.WHITE, 11f, bold = true))
                canvas.drawText(headers[2], cols[2], y + 18f, paint(Color.WHITE, 11f, bold = true))
                canvas.drawText(headers[3], cols[3], y + 18f, paint(Color.WHITE, 11f, bold = true))
                val amt = "পরিমাণ"
                val amtPaint = paint(Color.WHITE, 11f, bold = true)
                canvas.drawText(amt, PAGE_W - MARGIN - 8f - amtPaint.measureText(amt), y + 18f, amtPaint)
                y += 26f
            }
            drawHeaderRow()

            val rowPaint = Paint().apply { this.color = Color.rgb(233, 238, 243) }
            filtered.forEachIndexed { index, t ->
                ensureSpace(28f)
                if (index % 2 == 1) {
                    canvas.drawRect(MARGIN, y, PAGE_W - MARGIN, y + 26f, rowPaint)
                }
                val linePaint = Paint().apply { this.color = Color.rgb(229, 231, 235); strokeWidth = 1f }
                canvas.drawLine(MARGIN, y + 26f, PAGE_W - MARGIN, y + 26f, linePaint)

                val typeText = when (t.type) { "income" -> "💰 আয়"; "expense" -> "💸 খরচ"; else -> "🌍 রেমিট্যান্স" }
                val amtColor = when (t.type) { "income" -> Color.rgb(0, 149, 62); "expense" -> Color.rgb(198, 40, 40); else -> Color.rgb(21, 101, 192) }
                val detail = buildString { append(t.label); t.sub?.let { append(" · ").append(it) } }
                val note = t.note?.takeIf { it.isNotBlank() } ?: "—"
                val amtText = "${t.sign()}$currency${CurrencyUtil.fmt(t.amount)}"

                val detailPaint = paint(Color.rgb(55, 65, 81), 11f)
                val notePaint = paint(Color.rgb(107, 114, 128), 11f)
                val amtPaint = paint(amtColor, 11f, bold = true)

                fun ellipsize(p: Paint, text: String, maxWidth: Float): String {
                    var s = text
                    while (p.measureText(s) > maxWidth && s.length > 1) s = s.substring(0, s.length - 1)
                    return if (s != text) s.substring(0, s.length.coerceAtLeast(0)) + "…" else s
                }

                canvas.drawText(DateUtil.fmtShort(t.date), cols[0] + 8f, y + 17f, paint(Color.rgb(55, 65, 81), 11f))
                canvas.drawText(typeText, cols[1], y + 17f, paint(Color.rgb(26, 35, 64), 11f))
                canvas.drawText(ellipsize(detailPaint, detail, cols[3] - cols[2] - 8f), cols[2], y + 17f, detailPaint)
                canvas.drawText(ellipsize(notePaint, note, cols[4] - cols[3] - 8f), cols[3], y + 17f, notePaint)
                canvas.drawText(amtText, PAGE_W - MARGIN - 8f - amtPaint.measureText(amtText), y + 17f, amtPaint)
                y += 26f
            }
        }

        // ═══ FOOTER on last page ═══
        ensureSpace(50f)
        y = PAGE_H - MARGIN - 34f
        val linePaint = Paint().apply { this.color = Color.rgb(229, 231, 235); strokeWidth = 1f }
        canvas.drawLine(MARGIN, y - 12f, PAGE_W - MARGIN, y - 12f, linePaint)
        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val footerPaint = paint(Color.rgb(144, 164, 174), 10f)
        val footerText = "© $year প্রবাসীর হিসাব | Developed by: SidMan Solution — এই রিপোর্টটি স্বয়ংক্রিয়ভাবে তৈরি করা হয়েছে"
        canvas.drawText(footerText, (PAGE_W - footerPaint.measureText(footerText)) / 2, y, footerPaint)

        doc.finishPage(page)

        // Save to cache for sharing
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "probashir_hisab_report_${System.currentTimeMillis()}.pdf")
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
        return file
    }

    /** Open the share sheet with the generated PDF. */
    fun share(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "প্রবাসীর হিসাব — আর্থিক রিপোর্ট")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "রিপোর্ট শেয়ার করুন"))
    }

    /** Offer PDF viewer / printer apps. */
    fun openOrPrint(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            share(context, file) // no PDF viewer → fall back to share sheet
        }
    }
}

package com.bassemfetsi.jgrade.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import com.bassemfetsi.jgrade.R
import com.bassemfetsi.jgrade.domain.*
import java.io.OutputStream

/** A4 results summary. Contains no personal information. */
object ReportExporter {
    private const val WIDTH = 595
    private const val HEIGHT = 842
    private const val MARGIN = 40f
    private const val BOTTOM = HEIGHT - 50f

    fun write(
        context: Context, spec: Specialization, grades: Map<String, Grades>,
        threshold: Double, out: OutputStream,
    ) {
        val doc = PdfDocument()
        try {
            var number = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, number).create())
            var canvas: Canvas = page.canvas
            var y = MARGIN

            fun paint(size: Float, color: Int = Color.rgb(0x17, 0x23, 0x34), bold: Boolean = false) =
                TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = size
                    this.color = color
                    typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                }

            /** Draws a wrapped label and an optional right-hand value, adding pages as needed. */
            fun line(text: String, p: TextPaint, value: String = "", valuePaint: TextPaint = p) {
                val textWidth = (WIDTH - 2 * MARGIN - if (value.isEmpty()) 0f else 150f).toInt()
                val layout = StaticLayout.Builder.obtain(text, 0, text.length, p, textWidth).build()
                if (y + layout.height > BOTTOM) {
                    doc.finishPage(page)
                    number++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, number).create())
                    canvas = page.canvas
                    y = MARGIN
                }
                canvas.save()
                canvas.translate(MARGIN, y)
                layout.draw(canvas)
                canvas.restore()
                if (value.isNotEmpty()) {
                    valuePaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(value, WIDTH - MARGIN, y + layout.getLineBaseline(0), valuePaint)
                }
                y += layout.height + 4f
            }

            fun status(a: Average) = context.getString(
                when (a.status) {
                    Status.EMPTY -> R.string.status_empty
                    Status.PROVISIONAL -> R.string.status_provisional
                    Status.FINAL -> R.string.status_final
                }
            )

            fun average(label: String, a: Average) {
                val color = when {
                    a.value == null -> Color.GRAY
                    GradeEngine.passes(a.value, threshold) -> Color.rgb(0x1B, 0x7F, 0x3B)
                    else -> Color.rgb(0xC0, 0x36, 0x2C)
                }
                line(
                    "$label (${status(a)}, ${a.completed}/${a.total})", paint(11f, bold = true),
                    GradeEngine.format(a.value), paint(12f, color, true),
                )
            }

            val navy = Color.rgb(0x14, 0x2B, 0x4A)
            line("J-GRADE", paint(24f, navy, true))
            line(context.getString(R.string.report_title), paint(13f, navy))
            line(spec.name, paint(15f, navy, true))
            y += 8f
            spec.semesters.forEach { semester ->
                val result = GradeEngine.semester(semester, grades)
                y += 8f
                line(context.getString(R.string.semester_n, semester.number), paint(13f, navy, true))
                result.subjects.forEach {
                    line(
                        it.subject.name, paint(10f),
                        context.getString(R.string.coefficient_short, it.subject.coefficient) +
                            "      " + GradeEngine.format(it.grade),
                        paint(10f),
                    )
                }
                average(context.getString(R.string.semester_average), result.average)
            }
            y += 12f
            spec.years.forEach {
                average(context.getString(R.string.annual_average, it), GradeEngine.year(spec, it, grades))
            }
            average(context.getString(R.string.overall_average), GradeEngine.overall(spec, grades))
            y += 16f
            line(context.getString(R.string.report_disclaimer), paint(9f, Color.GRAY))
            line(context.getString(R.string.developed_by), paint(9f, Color.GRAY))
            doc.finishPage(page)
            doc.writeTo(out)
        } finally {
            doc.close()
        }
    }
}

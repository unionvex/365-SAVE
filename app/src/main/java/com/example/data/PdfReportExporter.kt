package com.example.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.domain.AnalyticsSnapshot
import com.example.domain.ChallengeCalendar
import com.example.domain.SavingMethod
import com.example.domain.SavingPlan
import java.io.OutputStream

object PdfReportExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 44f

    fun writeReport(
        outputStream: OutputStream,
        displayName: String,
        plan: SavingPlan,
        savingMethod: SavingMethod,
        snapshot: AnalyticsSnapshot,
        plan1Records: List<SavingsRecordEntity>,
        plan2Records: List<Plan2RecordEntity>
    ) {
        val doc = PdfDocument()
        try {
            val bgPaint = Paint().apply { color = 0xFFF6F5EF.toInt() }
            val cardPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
            val borderPaint = Paint().apply {
                color = 0xFFE6E5DD.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF123B35.toInt()
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF176B65.toInt()
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF183D38.toInt()
                textSize = 10.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF858D87.toInt()
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF176B65.toInt()
                style = Paint.Style.FILL
            }

            val stats = snapshot.stats
            var pageNum = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            var page = doc.startPage(pageInfo)
            var canvas = page.canvas

            fun drawBackground(c: Canvas) {
                c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
            }

            drawBackground(canvas)
            var y = MARGIN + 18f

            canvas.drawText("365 SAVE — 2027", MARGIN, y, titlePaint)
            y += 18f
            val owner = if (displayName.isNotBlank()) "Personal Report · $displayName" else "Personal Savings Report"
            canvas.drawText("$owner · ${plan.numberLabel}: ${plan.title} · ${savingMethod.title}", MARGIN, y, mutedPaint)
            y += 8f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
            y += 22f

            val boxTop = y
            val boxHeight = 92f
            canvas.drawRoundRect(MARGIN, boxTop, PAGE_WIDTH - MARGIN, boxTop + boxHeight, 12f, 12f, cardPaint)
            canvas.drawRoundRect(MARGIN, boxTop, PAGE_WIDTH - MARGIN, boxTop + boxHeight, 12f, 12f, borderPaint)

            val colW = (PAGE_WIDTH - 2 * MARGIN) / 3f
            val countLabel = if (plan == SavingPlan.PICK_ANY_NUMBER) "NUMBERS SAVED" else "COMPLETED DAYS"
            val summaryItems = listOf(
                "TOTAL SAVED" to ChallengeCalendar.formatInr(stats.totalSaved),
                "REMAINING TARGET" to ChallengeCalendar.formatInr(stats.remainingTarget),
                "PROGRESS" to ChallengeCalendar.formatPercent(stats.progressPercent),
                countLabel to "${stats.completedDays} / ${ChallengeCalendar.TOTAL_DAYS}",
                "CURRENT STREAK" to "${stats.currentStreak} days",
                "LONGEST STREAK" to "${stats.longestStreak} days"
            )
            summaryItems.forEachIndexed { idx, (label, value) ->
                val col = idx % 3
                val row = idx / 3
                val x = MARGIN + 16f + col * colW
                val ry = boxTop + 26f + row * 40f
                canvas.drawText(label, x, ry, mutedPaint)
                canvas.drawText(value, x, ry + 16f, headingPaint)
            }
            y = boxTop + boxHeight + 28f

            canvas.drawText(
                if (plan == SavingPlan.PICK_ANY_NUMBER) "Monthly Overview (Even Pace Guide)" else "Monthly Breakdown",
                MARGIN, y, headingPaint
            )
            y += 14f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
            y += 16f

            canvas.drawText("Month", MARGIN, y, mutedPaint)
            canvas.drawText("Days", MARGIN + 120f, y, mutedPaint)
            canvas.drawText("Saved", MARGIN + 200f, y, mutedPaint)
            canvas.drawText(if (plan == SavingPlan.PICK_ANY_NUMBER) "Pace Guide" else "Target", MARGIN + 290f, y, mutedPaint)
            canvas.drawText("Completion", MARGIN + 390f, y, mutedPaint)
            y += 8f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
            y += 16f

            for (m in snapshot.monthlySummaries) {
                canvas.drawText(m.name, MARGIN, y, bodyPaint)
                canvas.drawText("${m.completedDays}/${m.totalDays}", MARGIN + 120f, y, bodyPaint)
                canvas.drawText(ChallengeCalendar.formatInr(m.savedAmount), MARGIN + 200f, y, bodyPaint)
                canvas.drawText(ChallengeCalendar.formatInr(m.targetAmount), MARGIN + 290f, y, mutedPaint)
                canvas.drawText(ChallengeCalendar.formatPercent(m.progressPercent), MARGIN + 390f, y, bodyPaint)

                val barX = MARGIN + 440f
                val barW = 66f
                canvas.drawRoundRect(barX, y - 7f, barX + barW, y - 2f, 2.5f, 2.5f, borderPaint)
                if (m.progressFraction > 0f) {
                    canvas.drawRoundRect(barX, y - 7f, barX + barW * m.progressFraction, y - 2f, 2.5f, 2.5f, accentPaint)
                }
                y += 20f
            }

            y += 18f
            val entryCount = if (plan == SavingPlan.PICK_ANY_NUMBER) plan2Records.size else plan1Records.size
            canvas.drawText("Confirmed Entries ($entryCount)", MARGIN, y, headingPaint)
            y += 14f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
            y += 16f

            fun nextPageIfNeeded() {
                if (y > PAGE_HEIGHT - MARGIN - 24f) {
                    doc.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                    page = doc.startPage(pageInfo)
                    canvas = page.canvas
                    drawBackground(canvas)
                    y = MARGIN + 16f
                    canvas.drawText("Confirmed Entries (cont. · Page $pageNum)", MARGIN, y, headingPaint)
                    y += 18f
                }
            }

            if (entryCount == 0) {
                canvas.drawText("No savings entries have been recorded yet for ${plan.title}.", MARGIN, y, mutedPaint)
            } else if (plan == SavingPlan.REVERSE_DAILY) {
                for (r in plan1Records.sortedBy { it.dayOfYear }) {
                    nextPageIfNeeded()
                    val methodTitle = SavingMethod.fromId(r.savingMethod).shortTitle
                    canvas.drawText("Day ${r.dayOfYear} · ${r.dateKey}", MARGIN, y, bodyPaint)
                    canvas.drawText(ChallengeCalendar.formatInr(r.amount), MARGIN + 170f, y, bodyPaint)
                    canvas.drawText(methodTitle, MARGIN + 250f, y, mutedPaint)
                    if (r.note.isNotBlank()) canvas.drawText(r.note.take(36), MARGIN + 340f, y, mutedPaint)
                    y += 17f
                }
            } else {
                for (r in plan2Records.sortedBy { it.challengeDay }) {
                    nextPageIfNeeded()
                    val methodTitle = SavingMethod.fromId(r.savingMethod).shortTitle
                    canvas.drawText("Day ${r.challengeDay} · ${r.dateKey}", MARGIN, y, bodyPaint)
                    canvas.drawText("Picked ${ChallengeCalendar.formatInr(r.selectedNumber)}", MARGIN + 170f, y, bodyPaint)
                    canvas.drawText(methodTitle, MARGIN + 270f, y, mutedPaint)
                    if (r.note.isNotBlank()) canvas.drawText(r.note.take(30), MARGIN + 360f, y, mutedPaint)
                    y += 17f
                }
            }

            canvas.drawText(
                "Generated locally on device by 365 SAVE — 2027. No data left your phone.",
                MARGIN,
                PAGE_HEIGHT - 24f,
                mutedPaint
            )

            doc.finishPage(page)
            doc.writeTo(outputStream)
        } finally {
            doc.close()
        }
    }
}

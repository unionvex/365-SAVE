package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import com.example.domain.ChallengeCalendar
import com.example.domain.DashboardStats
import com.example.domain.SavingPlan
import java.io.File
import java.io.FileOutputStream

object ShareCardRenderer {

    private const val CARD_W = 1080
    private const val CARD_H = 1350

    fun renderBitmap(
        displayName: String,
        stats: DashboardStats,
        isYearEndCard: Boolean
    ): Bitmap {
        val bitmap = createBitmap(CARD_W, CARD_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Exact v2.0 palette (flat, gradient-free)
        val bgColor = if (isYearEndCard) 0xFF123B35.toInt() else 0xFFF6F5EF.toInt()
        val cardColor = if (isYearEndCard) 0xFF176B65.toInt() else 0xFFFFFFFF.toInt()
        val borderColor = if (isYearEndCard) 0xFF2A847D.toInt() else 0xFFE6E5DD.toInt()
        val textPrimary = if (isYearEndCard) 0xFFF6F5EF.toInt() else 0xFF183D38.toInt()
        val textSecondary = if (isYearEndCard) 0xFFB8E4DB.toInt() else 0xFF858D87.toInt()
        val accent = 0xFFC8DE55.toInt()
        val track = if (isYearEndCard) 0xFF123B35.toInt() else 0xFFECEBE4.toInt()
        val tickColor = if (isYearEndCard) 0xFF176B65.toInt() else 0xFFFFFFFF.toInt()

        canvas.drawColor(bgColor)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardColor }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val frame = RectF(72f, 72f, CARD_W - 72f, CARD_H - 72f)
        canvas.drawRoundRect(frame, 48f, 48f, cardPaint)
        canvas.drawRoundRect(frame, 48f, 48f, borderPaint)

        val contentLeft = 148f
        val contentRight = CARD_W - 148f
        val contentWidth = contentRight - contentLeft
        val cx = CARD_W / 2f

        // Header: Architectural interlocking S-fold mark (matches BrandLogo.kt)
        val tileSize = 96f
        val tileLeft = cx - tileSize / 2f
        val tileTop = 148f
        val tileRect = RectF(tileLeft, tileTop, tileLeft + tileSize, tileTop + tileSize)
        val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF123B35.toInt()
        }
        canvas.drawRoundRect(tileRect, tileSize * 0.27f, tileSize * 0.27f, tilePaint)

        val pad = tileSize * 0.18f
        val lx = tileRect.left + pad
        val ly = tileRect.top + pad
        val lw = tileSize - pad * 2f
        val lh = tileSize - pad * 2f

        val upperRibbon = Path().apply {
            moveTo(lx + lw * 0.24f, ly + lh * 0.44f)
            cubicTo(lx + lw * 0.14f, ly + lh * 0.30f, lx + lw * 0.24f, ly + lh * 0.12f, lx + lw * 0.46f, ly + lh * 0.12f)
            lineTo(lx + lw * 0.78f, ly + lh * 0.12f)
            cubicTo(lx + lw * 0.80f, ly + lh * 0.24f, lx + lw * 0.70f, ly + lh * 0.32f, lx + lw * 0.56f, ly + lh * 0.32f)
            lineTo(lx + lw * 0.43f, ly + lh * 0.32f)
            cubicTo(lx + lw * 0.36f, ly + lh * 0.32f, lx + lw * 0.35f, ly + lh * 0.40f, lx + lw * 0.42f, ly + lh * 0.44f)
            lineTo(lx + lw * 0.57f, ly + lh * 0.51f)
            lineTo(lx + lw * 0.45f, ly + lh * 0.57f)
            close()
        }
        val lowerRibbon = Path().apply {
            moveTo(lx + lw * 0.76f, ly + lh * 0.56f)
            cubicTo(lx + lw * 0.86f, ly + lh * 0.70f, lx + lw * 0.76f, ly + lh * 0.88f, lx + lw * 0.54f, ly + lh * 0.88f)
            lineTo(lx + lw * 0.22f, ly + lh * 0.88f)
            cubicTo(lx + lw * 0.20f, ly + lh * 0.76f, lx + lw * 0.30f, ly + lh * 0.68f, lx + lw * 0.44f, ly + lh * 0.68f)
            lineTo(lx + lw * 0.57f, ly + lh * 0.68f)
            cubicTo(lx + lw * 0.64f, ly + lh * 0.68f, lx + lw * 0.65f, ly + lh * 0.60f, lx + lw * 0.58f, ly + lh * 0.56f)
            lineTo(lx + lw * 0.43f, ly + lh * 0.49f)
            lineTo(lx + lw * 0.55f, ly + lh * 0.43f)
            close()
        }
        val lowerMarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB8E4DB.toInt()
            style = Paint.Style.FILL
        }
        val upperMarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.FILL
        }
        canvas.drawPath(lowerRibbon, lowerMarkPaint)
        canvas.drawPath(upperRibbon, upperMarkPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 36f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 24f
            letterSpacing = 0.10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val heroNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 132f
            letterSpacing = -0.02f
            fontFeatureSettings = "tnum"
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 2f
        }

        canvas.drawText("365 SAVE", cx, 304f, brandPaint)
        val planTag = "${stats.plan.numberLabel} · ${stats.plan.shortTitle.uppercase()}"
        canvas.drawText(
            if (isYearEndCard) "2027 CHALLENGE COMPLETED" else planTag,
            cx,
            348f,
            labelPaint
        )
        canvas.drawText(
            if (displayName.isNotBlank()) displayName else "Small Savings. Big Milestones.",
            cx,
            426f,
            headingPaint
        )

        canvas.drawLine(contentLeft, 488f, contentRight, 488f, divPaint)

        // Hero total saved section (Swiss-editorial ledger hierarchy)
        canvas.drawText("TOTAL SAVED", cx, 594f, labelPaint)
        canvas.drawText(ChallengeCalendar.formatInr(stats.totalSaved), cx, 728f, heroNumPaint)
        canvas.drawText("of ₹66,795 target", cx, 784f, bodyPaint)

        // Horizontal quartile-notched progress bar
        val barTop = 858f
        val barHeight = 28f
        val barRadius = barHeight / 2f
        val barRect = RectF(contentLeft, barTop, contentRight, barTop + barHeight)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = track }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(barRect, barRadius, barRadius, trackPaint)

        val clampedProgress = stats.progressFraction.coerceIn(0f, 1f)
        if (clampedProgress > 0f) {
            val fillWidth = (contentWidth * clampedProgress).coerceAtLeast(barHeight)
            val fillRect = RectF(contentLeft, barTop, (contentLeft + fillWidth).coerceAtMost(contentRight), barTop + barHeight)
            canvas.drawRoundRect(fillRect, barRadius, barRadius, fillPaint)
        }

        val notchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tickColor
            strokeWidth = 4f
        }
        listOf(0.25f, 0.50f, 0.75f).forEach { q ->
            val nx = contentLeft + contentWidth * q
            canvas.drawLine(nx, barTop, nx, barTop + barHeight, notchPaint)
        }

        val pctLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 30f
            fontFeatureSettings = "tnum"
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val pctRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 24f
            fontFeatureSettings = "tnum"
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "${ChallengeCalendar.formatPercent(stats.progressPercent)} complete",
            contentLeft,
            barTop + barHeight + 48f,
            pctLeftPaint
        )
        canvas.drawText(
            "${stats.completedDays} / 365",
            contentRight,
            barTop + barHeight + 46f,
            pctRightPaint
        )

        canvas.drawLine(contentLeft, 1004f, contentRight, 1004f, divPaint)

        // 3-column metrics strip separated by hairlines
        val col1X = contentLeft + contentWidth / 6f
        val col2X = cx
        val col3X = contentRight - contentWidth / 6f
        canvas.drawLine(contentLeft + contentWidth / 3f, 1036f, contentLeft + contentWidth / 3f, 1146f, divPaint)
        canvas.drawLine(contentLeft + contentWidth * 2f / 3f, 1036f, contentLeft + contentWidth * 2f / 3f, 1146f, divPaint)

        val metricValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 44f
            fontFeatureSettings = "tnum"
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val metricLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 20f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("${stats.completedDays}", col1X, 1086f, metricValue)
        canvas.drawText(
            if (stats.plan == SavingPlan.PICK_ANY_NUMBER) "NUMBERS" else "DAYS SAVED",
            col1X,
            1128f,
            metricLabel
        )

        canvas.drawText("${stats.currentStreak}d", col2X, 1086f, metricValue)
        canvas.drawText("STREAK", col2X, 1128f, metricLabel)

        canvas.drawText(ChallengeCalendar.formatInr(stats.remainingTarget), col3X, 1086f, metricValue)
        canvas.drawText("REMAINING", col3X, 1128f, metricLabel)

        canvas.drawText(
            if (isYearEndCard) "365 days of quiet discipline · 2027" else "365 SAVE — 2027 Edition",
            cx,
            1228f,
            bodyPaint
        )

        return bitmap
    }

    fun shareCard(
        context: Context,
        displayName: String,
        stats: DashboardStats,
        isYearEndCard: Boolean
    ) {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "365_save_2027_progress.png")
        val bitmap = renderBitmap(displayName, stats, isYearEndCard)
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        } finally {
            bitmap.recycle()
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val summaryText = buildSummaryText(displayName, stats, isYearEndCard)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, summaryText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share My Journey"))
    }

    fun buildSummaryText(
        displayName: String,
        stats: DashboardStats,
        isYearEndCard: Boolean
    ): String {
        val header = if (isYearEndCard) {
            "I completed the 365 SAVE — 2027 Challenge (${stats.plan.title})!"
        } else {
            val who = if (displayName.isNotBlank()) "$displayName's " else "My "
            "${who}365 SAVE — 2027 (${stats.plan.title})"
        }
        val progressUnit = if (stats.plan == SavingPlan.PICK_ANY_NUMBER) "Numbers saved" else "Days saved"
        return "$header\n" +
            "Saved: ${ChallengeCalendar.formatInr(stats.totalSaved)} / ₹66,795 (${ChallengeCalendar.formatPercent(stats.progressPercent)})\n" +
            "$progressUnit: ${stats.completedDays} / 365\n" +
            "Current streak: ${stats.currentStreak} days"
    }
}

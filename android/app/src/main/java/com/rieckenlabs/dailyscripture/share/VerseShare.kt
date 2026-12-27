package com.rieckenlabs.dailyscripture.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.rieckenlabs.dailyscripture.data.Verse
import java.io.File
import java.io.FileOutputStream

object VerseShare {
    fun shareText(context: Context, verses: List<Verse>) {
        val body = verses.joinToString("\n\n") { verse ->
            buildString {
                append(verse.traditionEnum.displayName)
                append('\n')
                verse.hebrew?.let {
                    append(it)
                    append('\n')
                }
                append(verse.text)
                append('\n')
                append(verse.reference)
            }
        } + "\n\nDaily Scripture · © 2026 Riecken Labs LLC"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "Share verse"))
    }

    fun shareCard(context: Context, verse: Verse) {
        val bitmap = renderCard(verse)
        val dir = File(context.cacheDir, "shares").apply { mkdirs() }
        val file = File(dir, "verse-card.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "${verse.text}\n${verse.reference}\n\nDaily Scripture · © 2026 Riecken Labs LLC",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share verse card"))
    }

    fun renderCard(verse: Verse): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFFF6F1E7.toInt())
        val accent = when (verse.traditionEnum) {
            com.rieckenlabs.dailyscripture.data.Tradition.BIBLE -> 0xFF3D6FBF.toInt()
            com.rieckenlabs.dailyscripture.data.Tradition.QURAN -> 0xFF2A8F86.toInt()
            com.rieckenlabs.dailyscripture.data.Tradition.TANAKH -> 0xFFC9842A.toInt()
        }
        val bar = Paint().apply { color = accent }
        canvas.drawRect(0f, 0f, 28f, height.toFloat(), bar)
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 42f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(verse.traditionEnum.displayName, 80f, 120f, title)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1C1A16.toInt()
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        var y = 220f
        verse.hebrew?.let { hebrew ->
            val hebrewPaint = Paint(body).apply { textAlign = Paint.Align.RIGHT }
            wrap(hebrew, hebrewPaint, width - 160).forEach { line ->
                canvas.drawText(line, (width - 80).toFloat(), y, hebrewPaint)
                y += 64f
            }
            y += 24f
        }
        wrap(verse.text, body, width - 160).forEach { line ->
            canvas.drawText(line, 80f, y, body)
            y += 64f
        }
        val ref = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6B6458.toInt()
            textSize = 36f
        }
        canvas.drawText(verse.reference, 80f, height - 140f, ref)
        val footer = Paint(ref).apply { textSize = 28f }
        canvas.drawText("Daily Scripture · © 2026 Riecken Labs LLC", 80f, height - 80f, footer)
        return bitmap
    }

    private fun wrap(text: String, paint: Paint, maxWidth: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val trial = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(trial) <= maxWidth) {
                current = trial
            } else {
                if (current.isNotEmpty()) lines += current
                current = word
            }
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }
}

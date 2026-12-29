package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import java.io.File
import java.io.FileOutputStream

object CardExporterAndShare {

    fun shareText(
        context: Context,
        title: String,
        text: String,
        language: AppLanguage = AppLanguage.KISWAHILI
    ) {
        val footer = if (language == AppLanguage.KISWAHILI) {
            "— Imetumwa kupitia Muumini (aljumahtz)"
        } else {
            "— Shared via Muumini (by aljumahtz)"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$text\n\n$footer")
        }
        val chooserTitle = if (language == AppLanguage.KISWAHILI) "Shiriki kwa" else "Share via"
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(ClipboardManager::class.java) ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    /** Copies a picked gallery photo into persistent internal filesDir so saved greeting cards keep their photo. */
    fun copyPhotoToLocalStorage(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "greeting_photos").apply { mkdirs() }
            val dest = File(dir, "photo_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 0) dest.absolutePath else null
        }.getOrNull()
    }

    private fun renderGreetingBitmap(
        context: Context,
        title: String,
        arabicPhrase: String,
        message: String,
        recipientName: String,
        senderName: String,
        occasion: String,
        style: CardBackgroundStyle,
        photoUri: Uri? = null,
        photoPath: String? = null,
        language: AppLanguage = AppLanguage.KISWAHILI
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgRes = when (style) {
            CardBackgroundStyle.EMERALD_LANTERNS -> R.drawable.img_greeting_eid_emerald_1798196901307
            CardBackgroundStyle.GOLD_DAWN -> R.drawable.img_greeting_gold_dawn_1798196902943
            CardBackgroundStyle.NIGHT_MOSQUE -> R.drawable.img_hero_mosque_night_1798196902061
            CardBackgroundStyle.QURAN_LATTICE -> R.drawable.img_quran_art_banner_1798196902952
        }
        val bgBitmap = BitmapFactory.decodeResource(context.resources, bgRes)
        if (bgBitmap != null) {
            val scale = maxOf(width.toFloat() / bgBitmap.width, height.toFloat() / bgBitmap.height)
            val drawW = (bgBitmap.width * scale).toInt()
            val drawH = (bgBitmap.height * scale).toInt()
            val left = (width - drawW) / 2
            val top = (height - drawH) / 2
            canvas.drawBitmap(bgBitmap, null, Rect(left, top, left + drawW, top + drawH), null)
        }

        val isLight = style == CardBackgroundStyle.GOLD_DAWN
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                if (isLight) Color.argb(60, 250, 247, 240) else Color.argb(120, 4, 30, 22),
                if (isLight) Color.argb(110, 242, 232, 210) else Color.argb(190, 4, 24, 18),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)

        // Ornate double gold frame
        val goldHex = if (isLight) Color.parseColor("#B89122") else Color.parseColor("#E5C158")
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            color = goldHex
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 28f, 28f, framePaint)
        framePaint.strokeWidth = 1.5f
        framePaint.alpha = 180
        canvas.drawRoundRect(RectF(60f, 60f, width - 60f, height - 60f), 20f, 20f, framePaint)

        val amiri = ResourcesCompat.getFont(context, R.font.amiri)
        val playfair = ResourcesCompat.getFont(context, R.font.playfair_display)
        val jakarta = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans)

        val goldColor = if (isLight) Color.parseColor("#7D5F0B") else Color.parseColor("#F3D57A")
        val textColor = if (isLight) Color.parseColor("#112921") else Color.parseColor("#F8F4EC")
        val mutedColor = if (isLight) Color.parseColor("#4D635B") else Color.parseColor("#C7D8D0")

        // Decode optional custom photo (from saved file path or picked content URI)
        val userPhoto: Bitmap? = runCatching {
            when {
                !photoPath.isNullOrBlank() && File(photoPath).exists() ->
                    BitmapFactory.decodeFile(photoPath)
                photoUri != null ->
                    context.contentResolver.openInputStream(photoUri)?.use { BitmapFactory.decodeStream(it) }
                else -> null
            }
        }.getOrNull()

        var topCursorY = 200f
        if (userPhoto != null) {
            val cx = width / 2f
            val cy = 225f
            val radius = 105f
            canvas.save()
            val clipPath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            val pScale = maxOf((radius * 2f) / userPhoto.width, (radius * 2f) / userPhoto.height)
            val pw = userPhoto.width * pScale
            val ph = userPhoto.height * pScale
            canvas.drawBitmap(
                userPhoto,
                null,
                RectF(cx - pw / 2f, cy - ph / 2f, cx + pw / 2f, cy + ph / 2f),
                null
            )
            canvas.restore()
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                color = goldHex
                strokeWidth = 5f
            }
            canvas.drawCircle(cx, cy, radius + 3f, ringPaint)
            topCursorY = 385f
        }

        // Occasion pill text
        val occPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = 28f
            letterSpacing = 0.14f
            typeface = jakarta
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(occasion.uppercase(), width / 2f, topCursorY, occPaint)

        // Arabic Calligraphy
        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = if (userPhoto != null) 72f else 84f
            typeface = amiri
        }
        var nextY = drawCenteredTextBlock(canvas, arabicPhrase, arabicPaint, width - 180, topCursorY + 42f)

        // Headline
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = if (userPhoto != null) 46f else 54f
            typeface = playfair
        }
        nextY = drawCenteredTextBlock(canvas, title, titlePaint, width - 180, nextY + 24f)

        if (recipientName.isNotBlank()) {
            val recPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = goldColor
                textSize = 36f
                typeface = playfair
            }
            val greetingSalutation = if (language == AppLanguage.KISWAHILI) {
                "Mpendwa $recipientName,"
            } else {
                "Dear $recipientName,"
            }
            nextY = drawCenteredTextBlock(canvas, greetingSalutation, recPaint, width - 200, nextY + 22f)
        }

        // Main greeting body
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = if (userPhoto != null) 32f else 36f
            typeface = jakarta
        }
        nextY = drawCenteredTextBlock(canvas, message, bodyPaint, width - 200, nextY + 34f, lineMult = 1.32f)

        if (senderName.isNotBlank()) {
            val sendPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = goldColor
                textSize = 32f
                typeface = playfair
            }
            val closing = if (language == AppLanguage.KISWAHILI) {
                "Kwa dua njema,\n$senderName"
            } else {
                "With warm prayers,\n$senderName"
            }
            drawCenteredTextBlock(canvas, closing, sendPaint, width - 200, minOf(maxOf(nextY + 42f, 1020f), 1120f))
        }

        // Footer branding
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 24f
            typeface = jakarta
            textAlign = Paint.Align.CENTER
        }
        val brandLine = if (language == AppLanguage.KISWAHILI) {
            "Muumini • Imetengenezwa na aljumahtz"
        } else {
            "Muumini • Developed by aljumahtz"
        }
        canvas.drawText(brandLine, width / 2f, height - 92f, brandPaint)
        return bitmap
    }

    /**
     * Renders a crisp 1080x1350 PNG greeting card and shares it via Android native Sharesheet.
     */
    fun exportAndShareGreetingCard(
        context: Context,
        title: String,
        arabicPhrase: String,
        message: String,
        recipientName: String,
        senderName: String,
        occasion: String,
        style: CardBackgroundStyle,
        photoUri: Uri? = null,
        photoPath: String? = null,
        language: AppLanguage = AppLanguage.KISWAHILI
    ): File {
        val bitmap = renderGreetingBitmap(
            context, title, arabicPhrase, message, recipientName, senderName,
            occasion, style, photoUri, photoPath, language
        )
        val dir = File(context.cacheDir, "greetings").apply { mkdirs() }
        val file = File(dir, "islamic_wish_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$arabicPhrase\n$title\n\n$message")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserTitle = if (language == AppLanguage.KISWAHILI) "Shiriki Kadi ya Salamu" else "Share Greeting Card"
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
        return file
    }

    /**
     * Exports a 1080x1350 PNG greeting card directly to Pictures/IslamicWishesTZ via MediaStore (zero extra permissions on API 29+).
     */
    fun saveGreetingCardToGallery(
        context: Context,
        title: String,
        arabicPhrase: String,
        message: String,
        recipientName: String,
        senderName: String,
        occasion: String,
        style: CardBackgroundStyle,
        photoUri: Uri? = null,
        photoPath: String? = null,
        language: AppLanguage = AppLanguage.KISWAHILI
    ): Boolean {
        return runCatching {
            val bitmap = renderGreetingBitmap(
                context, title, arabicPhrase, message, recipientName, senderName,
                occasion, style, photoUri, photoPath, language
            )
            val fileName = "Muumini_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Muumini")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(itemUri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(itemUri, values, null, null)
                true
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "Muumini"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
                true
            }
        }.getOrDefault(false)
    }

    private fun drawCenteredTextBlock(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        maxWidth: Int,
        startY: Float,
        lineMult: Float = 1.15f
    ): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, lineMult)
            .build()
        canvas.save()
        canvas.translate((canvas.width - maxWidth) / 2f, startY)
        layout.draw(canvas)
        canvas.restore()
        return startY + layout.height
    }
}

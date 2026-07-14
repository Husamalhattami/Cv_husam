package com.example.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.CvData
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object PdfGenerator {

    private const val PAGE_WIDTH = 595 // Standard A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // Standard A4 height in points (72 dpi)

    fun generateCvPdf(context: Context, cv: CvData): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        try {
            when (cv.templateId) {
                "template_minimal" -> drawMinimalTemplate(context, canvas, cv)
                "template_modern" -> drawModernTemplate(context, canvas, cv)
                else -> drawBlueTemplate(context, canvas, cv) // "template_blue" is default
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        pdfDocument.finishPage(page)

        // Save to cache directory first
        val fileName = "CV_${cv.name.replace(" ", "_")}.pdf"
        val cacheFile = File(context.cacheDir, fileName)
        try {
            FileOutputStream(cacheFile).use { out ->
                pdfDocument.writeTo(out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }

        pdfDocument.close()
        return cacheFile
    }

    /**
     * Copy the generated PDF to the public Downloads folder so the user can access it easily.
     */
    fun saveToDownloads(context: Context, pdfFile: File, displayName: String): Uri? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            Uri.parse("content://media/external/file")
        }

        val uri = resolver.insert(collection, contentValues)
        if (uri != null) {
            try {
                resolver.openOutputStream(uri).use { outStream ->
                    if (outStream != null) {
                        pdfFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outStream)
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                }
                return uri
            } catch (e: Exception) {
                e.printStackTrace()
                resolver.delete(uri, null, null)
            }
        }
        return null
    }

    // ==========================================
    // 1. TEMPLATE: BLUE (FALANI STYLE - IMAGE 3)
    // ==========================================
    private fun drawBlueTemplate(context: Context, canvas: Canvas, cv: CvData) {
        val sidebarWidth = 208f // ~35% of 595
        val mainWidth = PAGE_WIDTH - sidebarWidth // ~387f
        
        // Colors
        val navyColor = Color.parseColor("#1B2B4E")
        val sidebarBg = Color.parseColor("#28416E")
        val goldColor = Color.parseColor("#C4A054")
        val textDark = Color.parseColor("#222222")
        val textGray = Color.parseColor("#666666")

        // 1. TOP POLYGONAL BANNER
        val bannerPaint = Paint().apply {
            color = navyColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 130f, bannerPaint)

        // Slanted decorative polygon inside banner
        val slantPaint = Paint().apply {
            color = Color.parseColor("#14203B")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val slantPath = Path().apply {
            moveTo(0f, 130f)
            lineTo(PAGE_WIDTH * 0.75f, 130f)
            lineTo(PAGE_WIDTH * 0.65f, 0f)
            lineTo(0f, 0f)
            close()
        }
        canvas.drawPath(slantPath, slantPaint)

        // Draw profile image inside hexagonal frame
        val profileX = PAGE_WIDTH - 75f
        val profileY = 65f
        val profileRadius = 42f

        val hexOutlinePaint = Paint().apply {
            color = goldColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        fun drawHexagonPath(cx: Float, cy: Float, r: Float): Path {
            return Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.866f, cy - r * 0.5f)
                lineTo(cx + r * 0.866f, cy + r * 0.5f)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.866f, cy + r * 0.5f)
                lineTo(cx - r * 0.866f, cy - r * 0.5f)
                close()
            }
        }

        // Draw Gold Hexagon frame
        val outerHexPath = drawHexagonPath(profileX, profileY, profileRadius + 4f)
        canvas.drawPath(outerHexPath, hexOutlinePaint)

        val innerHexPath = drawHexagonPath(profileX, profileY, profileRadius)
        val whitePaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL; isAntiAlias = true }
        canvas.drawPath(innerHexPath, whitePaint)

        // Draw photo or fallback person silhouette clipped to hexagon
        var imageDrawn = false
        if (!cv.imageUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(cv.imageUri)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = 2
                    }
                    val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                    if (bitmap != null) {
                        canvas.save()
                        canvas.clipPath(innerHexPath)
                        // Draw bitmap centered
                        val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
                        val dstRect = RectF(profileX - profileRadius, profileY - profileRadius, profileX + profileRadius, profileY + profileRadius)
                        canvas.drawBitmap(bitmap, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
                        canvas.restore()
                        imageDrawn = true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!imageDrawn) {
            // Silhouette fallback
            canvas.save()
            canvas.clipPath(innerHexPath)
            val fallbackPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.FILL; isAntiAlias = true }
            canvas.drawRect(profileX - profileRadius, profileY - profileRadius, profileX + profileRadius, profileY + profileRadius, fallbackPaint)
            val silhouettePaint = Paint().apply { color = Color.parseColor("#9e9e9e"); style = Paint.Style.FILL; isAntiAlias = true }
            canvas.drawCircle(profileX, profileY - 6f, 13f, silhouettePaint)
            val path = Path().apply {
                arcTo(profileX - 22f, profileY + 5f, profileX + 22f, profileY + 45f, 180f, 180f, false)
                close()
            }
            canvas.drawPath(path, silhouettePaint)
            canvas.restore()
        }

        // Name & Job Title (RTL Text on Left of image)
        val namePaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val jobPaint = TextPaint().apply {
            color = goldColor
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val textLimitWidth = PAGE_WIDTH - 150f
        val nameLayout = createRtlStaticLayout(cv.name, namePaint, textLimitWidth.toInt())
        canvas.save()
        canvas.translate(20f, 40f)
        nameLayout.draw(canvas)
        canvas.restore()

        if (cv.jobTitle.isNotEmpty()) {
            val jobLayout = createRtlStaticLayout(cv.jobTitle, jobPaint, textLimitWidth.toInt())
            canvas.save()
            canvas.translate(20f, 45f + nameLayout.height)
            jobLayout.draw(canvas)
            canvas.restore()
        }

        // --- DRAW SIDEBAR (RIGHT COLUMN - 35% WIDTH) ---
        val sidebarPaint = Paint().apply {
            color = sidebarBg
            style = Paint.Style.FILL
        }
        canvas.drawRect(PAGE_WIDTH - sidebarWidth, 130f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), sidebarPaint)

        var sidebarY = 145f
        val sidebarTextPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 9.5f
            isAntiAlias = true
        }

        fun drawSidebarHeader(title: String, iconType: String) {
            sidebarY += 10f
            drawVectorIcon(canvas, iconType, PAGE_WIDTH - 20f, sidebarY, goldColor)
            val headerPaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            drawRtlTextSingleLine(canvas, title, PAGE_WIDTH - 38f, sidebarY + 9f, headerPaint)
            sidebarY += 16f
            canvas.drawLine(PAGE_WIDTH - sidebarWidth + 12f, sidebarY, PAGE_WIDTH - 12f, sidebarY, Paint().apply { color = Color.parseColor("#33FFFFFF"); strokeWidth = 1f })
            sidebarY += 10f
        }

        // 1. Personal Info
        drawSidebarHeader("الاتصال", "phone")
        if (cv.phone.isNotEmpty()) {
            drawVectorIcon(canvas, "phone", PAGE_WIDTH - 22f, sidebarY, Color.WHITE)
            drawRtlTextSingleLine(canvas, cv.phone, PAGE_WIDTH - 36f, sidebarY + 9f, sidebarTextPaint)
            sidebarY += 18f
        }
        if (cv.email.isNotEmpty()) {
            drawVectorIcon(canvas, "email", PAGE_WIDTH - 22f, sidebarY, Color.WHITE)
            drawRtlTextSingleLine(canvas, cv.email, PAGE_WIDTH - 36f, sidebarY + 9f, sidebarTextPaint)
            sidebarY += 18f
        }
        if (cv.address.isNotEmpty()) {
            drawVectorIcon(canvas, "location", PAGE_WIDTH - 22f, sidebarY, Color.WHITE)
            drawRtlTextSingleLine(canvas, cv.address, PAGE_WIDTH - 36f, sidebarY + 9f, sidebarTextPaint)
            sidebarY += 18f
        }
        if (cv.website.isNotEmpty()) {
            drawVectorIcon(canvas, "globe", PAGE_WIDTH - 22f, sidebarY, Color.WHITE)
            drawRtlTextSingleLine(canvas, cv.website, PAGE_WIDTH - 36f, sidebarY + 9f, sidebarTextPaint)
            sidebarY += 18f
        }

        sidebarY += 8f

        // 2. Skills
        if (cv.skills.isNotEmpty()) {
            drawSidebarHeader("المهارات", "gear")
            val barBgPaint = Paint().apply { color = Color.parseColor("#33FFFFFF"); style = Paint.Style.FILL }
            val barActivePaint = Paint().apply { color = goldColor; style = Paint.Style.FILL }
            
            for (skill in cv.skills) {
                drawRtlTextSingleLine(canvas, skill.name, PAGE_WIDTH - 16f, sidebarY + 8f, sidebarTextPaint)
                sidebarY += 14f
                // Progress Bar
                canvas.drawRect(PAGE_WIDTH - sidebarWidth + 16f, sidebarY, PAGE_WIDTH - 16f, sidebarY + 4f, barBgPaint)
                val filledWidth = (sidebarWidth - 32f) * skill.level.coerceIn(0f, 1f)
                canvas.drawRect(PAGE_WIDTH - sidebarWidth + 16f, sidebarY, PAGE_WIDTH - sidebarWidth + 16f + filledWidth, sidebarY + 4f, barActivePaint)
                sidebarY += 12f
            }
        }

        sidebarY += 8f

        // 3. Languages
        if (cv.languages.isNotEmpty()) {
            drawSidebarHeader("اللغات", "globe")
            
            val ringBgPaint = Paint().apply { color = Color.parseColor("#22FFFFFF"); style = Paint.Style.STROKE; strokeWidth = 3f; isAntiAlias = true }
            val ringActivePaint = Paint().apply { color = goldColor; style = Paint.Style.STROKE; strokeWidth = 3f; isAntiAlias = true }
            val pctPaint = TextPaint().apply { color = Color.WHITE; textSize = 8.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }

            for (lang in cv.languages) {
                // Draw dynamic ring progress
                val percentVal = when (lang.level) {
                    1 -> 20
                    2 -> 40
                    3 -> 60
                    4 -> 80
                    else -> 99
                }
                
                val rx = PAGE_WIDTH - (sidebarWidth / 2f)
                val ry = sidebarY + 22f
                val rectF = RectF(rx - 16f, ry - 16f, rx + 16f, ry + 16f)
                canvas.drawArc(rectF, 0f, 360f, false, ringBgPaint)
                canvas.drawArc(rectF, -90f, percentVal * 3.6f, false, ringActivePaint)
                
                // Pct text centered inside ring
                val pctStr = "$percentVal%"
                canvas.drawText(pctStr, rx - pctPaint.measureText(pctStr)/2f, ry + 3f, pctPaint)
                
                // Lang details
                val langLabelPaint = TextPaint().apply { color = Color.WHITE; textSize = 10f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
                canvas.drawText(lang.name, rx - langLabelPaint.measureText(lang.name)/2f, ry + 28f, langLabelPaint)
                
                if (lang.proficiency.isNotEmpty()) {
                    val profPaint = TextPaint().apply { color = Color.parseColor("#B0C4DE"); textSize = 7.5f; isAntiAlias = true }
                    canvas.drawText(lang.proficiency, rx - profPaint.measureText(lang.proficiency)/2f, ry + 36f, profPaint)
                }
                sidebarY += 56f
            }
        }

        // --- DRAW MAIN CONTENT (LEFT COLUMN - 65% WIDTH) ---
        var mainY = 145f

        fun drawMainSectionHeader(title: String) {
            mainY += 12f
            
            // Polygonal navy backplate
            val backPaint = Paint().apply { color = navyColor; style = Paint.Style.FILL; isAntiAlias = true }
            val path = Path().apply {
                moveTo(20f, mainY)
                lineTo(mainWidth - 10f, mainY)
                lineTo(mainWidth - 10f, mainY + 24f)
                lineTo(35f, mainY + 24f) // angle slant
                close()
            }
            canvas.drawPath(path, backPaint)

            // White triangle on the left slant
            val whiteTriPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL; isAntiAlias = true }
            val triPath = Path().apply {
                moveTo(20f, mainY)
                lineTo(35f, mainY)
                lineTo(20f, mainY + 24f)
                close()
            }
            canvas.drawPath(triPath, whiteTriPaint)

            val headerTextPaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText(title, mainWidth - 22f - headerTextPaint.measureText(title), mainY + 16f, headerTextPaint)
            mainY += 34f
        }

        val textPaint = TextPaint().apply { color = textDark; textSize = 9.5f; isAntiAlias = true }
        val grayPaint = TextPaint().apply { color = textGray; textSize = 8.5f; isAntiAlias = true }

        // 1. About Me Summary
        if (cv.summary.isNotEmpty()) {
            drawMainSectionHeader("نبذة عني")
            val summaryLayout = createRtlStaticLayout(cv.summary, textPaint, (mainWidth - 30f).toInt())
            canvas.save()
            canvas.translate(20f, mainY)
            summaryLayout.draw(canvas)
            canvas.restore()
            mainY += summaryLayout.height + 15f
        }

        // 2. Experience
        if (cv.experience.isNotEmpty()) {
            drawMainSectionHeader("الخبرات المهنية")
            val bulletPaint = Paint().apply { color = navyColor; style = Paint.Style.FILL; isAntiAlias = true }
            val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

            for (exp in cv.experience) {
                // timeline dot and vertical line
                canvas.drawCircle(25f, mainY + 5f, 3.5f, bulletPaint)
                canvas.drawLine(25f, mainY + 10f, 25f, mainY + 55f, linePaint)

                // Exp header (RTL)
                val titleLayout = createRtlStaticLayout(exp.title, TextPaint(textPaint).apply { typeface = Typeface.DEFAULT_BOLD }, (mainWidth - 45f).toInt())
                canvas.save()
                canvas.translate(35f, mainY)
                titleLayout.draw(canvas)
                canvas.restore()

                // Date aligned Left of Main Column
                val datePaint = TextPaint().apply { color = goldColor; textSize = 9f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
                canvas.drawText(exp.duration, 35f, mainY + 11f, datePaint)

                mainY += titleLayout.height + 2f
                val compLayout = createRtlStaticLayout(exp.company, grayPaint, (mainWidth - 45f).toInt())
                canvas.save()
                canvas.translate(35f, mainY)
                compLayout.draw(canvas)
                canvas.restore()
                mainY += compLayout.height + 4f

                if (exp.responsibilities.isNotEmpty()) {
                    val respLayout = createRtlStaticLayout(exp.responsibilities, TextPaint(grayPaint).apply { textSize = 8.5f }, (mainWidth - 55f).toInt())
                    canvas.save()
                    canvas.translate(45f, mainY)
                    respLayout.draw(canvas)
                    canvas.restore()
                    mainY += respLayout.height + 6f
                }
                mainY += 10f
            }
        }

        // 3. Education
        if (cv.education.isNotEmpty()) {
            drawMainSectionHeader("التعليم")
            val bulletPaint = Paint().apply { color = goldColor; style = Paint.Style.FILL; isAntiAlias = true }
            val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

            for (edu in cv.education) {
                canvas.drawCircle(25f, mainY + 5f, 3.5f, bulletPaint)
                canvas.drawLine(25f, mainY + 10f, 25f, mainY + 45f, linePaint)

                val degLayout = createRtlStaticLayout(edu.degree, TextPaint(textPaint).apply { typeface = Typeface.DEFAULT_BOLD }, (mainWidth - 45f).toInt())
                canvas.save()
                canvas.translate(35f, mainY)
                degLayout.draw(canvas)
                canvas.restore()

                canvas.drawText(edu.gradYear, 35f, mainY + 11f, TextPaint().apply { color = goldColor; textSize = 9f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true })

                mainY += degLayout.height + 2f
                val schoolLayout = createRtlStaticLayout(edu.school, grayPaint, (mainWidth - 45f).toInt())
                canvas.save()
                canvas.translate(35f, mainY)
                schoolLayout.draw(canvas)
                canvas.restore()
                mainY += schoolLayout.height + 14f
            }
        }

        // 4. Additional Info
        if (cv.additionalInfo.isNotEmpty()) {
            drawMainSectionHeader("المشاركات الاجتماعية والدورات")
            val dotPaint = Paint().apply { color = goldColor; style = Paint.Style.FILL; isAntiAlias = true }
            for (info in cv.additionalInfo) {
                canvas.drawCircle(30f, mainY + 5f, 2f, dotPaint)
                val infoLayout = createRtlStaticLayout(info, textPaint, (mainWidth - 45f).toInt())
                canvas.save()
                canvas.translate(40f, mainY)
                infoLayout.draw(canvas)
                canvas.restore()
                mainY += infoLayout.height + 6f
            }
        }
    }

    // ==========================================
    // 2. TEMPLATE: MODERN (SELMY SALEH STYLE - IMAGE 2)
    // ==========================================
    private fun drawModernTemplate(context: Context, canvas: Canvas, cv: CvData) {
        val navyColor = Color.parseColor("#0F1E36")
        val tealAccent = Color.parseColor("#0E828A")
        val textDark = Color.parseColor("#222222")
        val textGray = Color.parseColor("#666666")

        // 1. WAVE TOP BANNER
        val wavePaint = Paint().apply { color = navyColor; style = Paint.Style.FILL; isAntiAlias = true }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 120f, wavePaint)
        
        // Draw bottom curved wave path over standard navy banner
        val curvePaint = Paint().apply { color = Color.parseColor("#0B172A"); style = Paint.Style.FILL; isAntiAlias = true }
        val wavePath = Path().apply {
            moveTo(0f, 120f)
            quadTo(PAGE_WIDTH * 0.35f, 90f, PAGE_WIDTH * 0.45f, 120f)
            lineTo(PAGE_WIDTH.toFloat(), 120f)
            lineTo(PAGE_WIDTH.toFloat(), 0f)
            lineTo(0f, 0f)
            close()
        }
        canvas.drawPath(wavePath, curvePaint)

        // Draw profile image overlapping on Left (RTL)
        val profileX = 75f
        val profileY = 60f
        val profileRadius = 38f

        // White border
        val borderPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 3f; isAntiAlias = true }
        canvas.drawCircle(profileX, profileY, profileRadius, borderPaint)

        // draw photo
        var imageDrawn = false
        if (!cv.imageUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(cv.imageUri)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                    if (bitmap != null) {
                        canvas.save()
                        val clipPath = Path().apply { addCircle(profileX, profileY, profileRadius - 1.5f, Path.Direction.CW) }
                        canvas.clipPath(clipPath)
                        val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
                        val dstRect = RectF(profileX - profileRadius, profileY - profileRadius, profileX + profileRadius, profileY + profileRadius)
                        canvas.drawBitmap(bitmap, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
                        canvas.restore()
                        imageDrawn = true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!imageDrawn) {
            val bgPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.FILL; isAntiAlias = true }
            canvas.drawCircle(profileX, profileY, profileRadius - 1.5f, bgPaint)
            val silhouettePaint = Paint().apply { color = Color.parseColor("#9e9e9e"); style = Paint.Style.FILL; isAntiAlias = true }
            canvas.drawCircle(profileX, profileY - 5f, 11f, silhouettePaint)
            val path = Path().apply {
                arcTo(profileX - 20f, profileY + 5f, profileX + 20f, profileY + 40f, 180f, 180f, false)
                close()
            }
            canvas.drawPath(path, silhouettePaint)
        }

        // Name & Title
        val namePaint = TextPaint().apply { color = Color.WHITE; textSize = 22f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
        val titlePaint = TextPaint().apply { color = tealAccent; textSize = 11.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }

        val nameLayout = createRtlStaticLayout(cv.name, namePaint, (PAGE_WIDTH - 150).toInt())
        canvas.save()
        canvas.translate(130f, 35f)
        nameLayout.draw(canvas)
        canvas.restore()

        if (cv.jobTitle.isNotEmpty()) {
            val titleLayout = createRtlStaticLayout(cv.jobTitle, titlePaint, (PAGE_WIDTH - 150).toInt())
            canvas.save()
            canvas.translate(130f, 40f + nameLayout.height)
            titleLayout.draw(canvas)
            canvas.restore()
        }

        // --- SUB-HEADER: SUMMARY & CONTACTSPLIT (y = 135f) ---
        var subY = 135f
        
        fun drawSectionUnderline(title: String, tx: Float, ty: Float, color: Int) {
            val secHeaderPaint = TextPaint().apply { this.color = navyColor; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
            canvas.drawText(title, tx - secHeaderPaint.measureText(title), ty, secHeaderPaint)
            canvas.drawRect(tx - 24f, ty + 4f, tx, ty + 5.5f, Paint().apply { setColor(color) })
        }

        // Summary on Right (60% width), Contact on Left (40% width)
        val rightColWidth = (PAGE_WIDTH - 50f) * 0.6f // ~327f
        val leftColWidth = (PAGE_WIDTH - 50f) * 0.4f // ~218f

        // Right Column Title & Text
        drawSectionUnderline("نبذة عني", PAGE_WIDTH - 25f, subY + 12f, tealAccent)
        val summaryPaint = TextPaint().apply { color = textDark; textSize = 9.5f; isAntiAlias = true }
        val sumLayout = createRtlStaticLayout(cv.summary, summaryPaint, rightColWidth.toInt())
        canvas.save()
        canvas.translate(PAGE_WIDTH - rightColWidth - 25f, subY + 24f)
        sumLayout.draw(canvas)
        canvas.restore()

        // Left Column Title & Text
        drawSectionUnderline("معلومات التواصل", leftColWidth + 25f, subY + 12f, tealAccent)
        var contactY = subY + 24f
        val contactTextPaint = TextPaint().apply { color = textDark; textSize = 9f; isAntiAlias = true }
        
        if (cv.phone.isNotEmpty()) {
            drawVectorIcon(canvas, "phone", 25f + leftColWidth, contactY, tealAccent)
            drawRtlTextSingleLine(canvas, cv.phone, 25f + leftColWidth - 14f, contactY + 9f, contactTextPaint)
            contactY += 15f
        }
        if (cv.email.isNotEmpty()) {
            drawVectorIcon(canvas, "email", 25f + leftColWidth, contactY, tealAccent)
            drawRtlTextSingleLine(canvas, cv.email, 25f + leftColWidth - 14f, contactY + 9f, contactTextPaint)
            contactY += 15f
        }
        if (cv.address.isNotEmpty()) {
            drawVectorIcon(canvas, "location", 25f + leftColWidth, contactY, tealAccent)
            drawRtlTextSingleLine(canvas, cv.address, 25f + leftColWidth - 14f, contactY + 9f, contactTextPaint)
            contactY += 15f
        }

        val splitHeight = Math.max(sumLayout.height + 30f, contactY - subY)
        
        // Vertical divider
        canvas.drawLine(leftColWidth + 35f, subY + 8f, leftColWidth + 35f, subY + splitHeight - 4f, Paint().apply { color = Color.parseColor("#DDDDDD"); strokeWidth = 1f })

        // --- BODY SPLIT: EXPERIENCE & EDUCATION/SKILLS (y = 135f + splitHeight) ---
        var bodyY = subY + splitHeight + 15f
        canvas.drawLine(25f, bodyY, PAGE_WIDTH - 25f, bodyY, Paint().apply { color = Color.parseColor("#EEEEEE"); strokeWidth = 1f })
        bodyY += 15f

        // Right side (60% width): Experience
        // Left side (40% width): Education, Skills, Languages, Awards
        var rightY = bodyY
        var leftY = bodyY

        // --- DRAW RIGHT: EXPERIENCE ---
        drawSectionUnderline("الخبرات المهنية", PAGE_WIDTH - 25f, rightY + 12f, tealAccent)
        rightY += 24f
        
        val bulletPaint = Paint().apply { color = tealAccent; style = Paint.Style.FILL; isAntiAlias = true }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        for (exp in cv.experience) {
            canvas.drawCircle(PAGE_WIDTH - rightColWidth - 20f, rightY + 6f, 3f, bulletPaint)
            canvas.drawLine(PAGE_WIDTH - rightColWidth - 20f, rightY + 11f, PAGE_WIDTH - rightColWidth - 20f, rightY + 80f, linePaint)

            val expTitlePaint = TextPaint().apply { color = textDark; textSize = 10f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
            val expTitleLayout = createRtlStaticLayout(exp.title, expTitlePaint, (rightColWidth - 20f).toInt())
            canvas.save()
            canvas.translate(PAGE_WIDTH - rightColWidth - 10f, rightY)
            expTitleLayout.draw(canvas)
            canvas.restore()

            rightY += expTitleLayout.height + 2f
            
            // Subtitle
            val subStr = "${exp.company}  |  ${exp.duration}"
            val subLayout = createRtlStaticLayout(subStr, TextPaint().apply { color = tealAccent; textSize = 8.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }, (rightColWidth - 20f).toInt())
            canvas.save()
            canvas.translate(PAGE_WIDTH - rightColWidth - 10f, rightY)
            subLayout.draw(canvas)
            canvas.restore()
            rightY += subLayout.height + 4f

            if (exp.responsibilities.isNotEmpty()) {
                val respLines = exp.responsibilities.split("\n")
                for (line in respLines) {
                    if (line.trim().isEmpty()) continue
                    val itemLayout = createRtlStaticLayout("- " + line.trim(), TextPaint().apply { color = textGray; textSize = 8.5f; isAntiAlias = true }, (rightColWidth - 30f).toInt())
                    canvas.save()
                    canvas.translate(PAGE_WIDTH - rightColWidth, rightY)
                    itemLayout.draw(canvas)
                    canvas.restore()
                    rightY += itemLayout.height + 3f
                }
            }
            rightY += 12f
        }

        // --- DRAW LEFT: EDUCATION, SKILLS, LANGUAGES ---
        // 1. Education
        drawSectionUnderline("التعليم", leftColWidth + 15f, leftY + 12f, tealAccent)
        leftY += 24f
        for (edu in cv.education) {
            val eduLayout = createRtlStaticLayout(edu.degree, TextPaint().apply { color = textDark; textSize = 9.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }, leftColWidth.toInt())
            canvas.save()
            canvas.translate(25f, leftY)
            eduLayout.draw(canvas)
            canvas.restore()
            leftY += eduLayout.height + 2f

            val eduSubStr = "${edu.school}  (${edu.gradYear})"
            val eduSubLayout = createRtlStaticLayout(eduSubStr, TextPaint().apply { color = textGray; textSize = 8.5f; isAntiAlias = true }, leftColWidth.toInt())
            canvas.save()
            canvas.translate(25f, leftY)
            eduSubLayout.draw(canvas)
            canvas.restore()
            leftY += eduSubLayout.height + 10f
        }

        leftY += 6f

        // 2. Skills
        if (cv.skills.isNotEmpty()) {
            drawSectionUnderline("المهارات", leftColWidth + 15f, leftY + 12f, tealAccent)
            leftY += 24f
            val dotPaint = Paint().apply { color = tealAccent; style = Paint.Style.FILL; isAntiAlias = true }
            for (skill in cv.skills) {
                canvas.drawCircle(leftColWidth + 5f, leftY + 5f, 2f, dotPaint)
                canvas.drawText(skill.name, leftColWidth - 6f - contactTextPaint.measureText(skill.name), leftY + 9f, contactTextPaint)
                leftY += 15f
            }
        }

        leftY += 6f

        // 3. Languages
        if (cv.languages.isNotEmpty()) {
            drawSectionUnderline("اللغات", leftColWidth + 15f, leftY + 12f, tealAccent)
            leftY += 24f
            val activeDotPaint = Paint().apply { color = tealAccent; style = Paint.Style.FILL; isAntiAlias = true }
            val inactiveDotPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.FILL; isAntiAlias = true }

            for (lang in cv.languages) {
                canvas.drawText(lang.name, leftColWidth + 5f - contactTextPaint.measureText(lang.name), leftY + 8f, contactTextPaint)
                // Draw 5 dots representing proficiency level
                val dotStartX = 30f
                for (i in 0 until 5) {
                    val paint = if (i < lang.level) activeDotPaint else inactiveDotPaint
                    canvas.drawCircle(dotStartX + (i * 8f), leftY + 5f, 2.5f, paint)
                }
                leftY += 18f
            }
        }

        leftY += 6f

        // 4. Awards
        if (cv.additionalInfo.isNotEmpty()) {
            drawSectionUnderline("الجوائز والمشاركات", leftColWidth + 15f, leftY + 12f, tealAccent)
            leftY += 24f
            val squarePaint = Paint().apply { color = tealAccent; style = Paint.Style.FILL; isAntiAlias = true }
            for (info in cv.additionalInfo) {
                canvas.drawRect(leftColWidth + 4f, leftY + 3f, leftColWidth + 8f, leftY + 7f, squarePaint)
                val infoLayout = createRtlStaticLayout(info, contactTextPaint, (leftColWidth - 10f).toInt())
                canvas.save()
                canvas.translate(25f, leftY)
                infoLayout.draw(canvas)
                canvas.restore()
                leftY += infoLayout.height + 6f
            }
        }
    }

    // ==========================================
    // 3. TEMPLATE: MINIMAL (JONATHAN PATTERSON STYLE - IMAGE 1)
    // ==========================================
    private fun drawMinimalTemplate(context: Context, canvas: Canvas, cv: CvData) {
        val darkBlue = Color.parseColor("#102A45")
        val accentGold = Color.parseColor("#C4A054")
        val textDark = Color.parseColor("#222222")
        val textGray = Color.parseColor("#666666")

        val sidebarWidth = PAGE_WIDTH * 0.35f // 208f
        val mainWidth = PAGE_WIDTH - sidebarWidth // 387f

        // --- DRAW HEADER AREA (y = 20f) ---
        // Name & Job title on Main side
        val namePaint = TextPaint().apply { color = darkBlue; textSize = 24f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
        val nameLayout = createRtlStaticLayout(cv.name, namePaint, (mainWidth - 30f).toInt())
        canvas.save()
        canvas.translate(20f, 35f)
        nameLayout.draw(canvas)
        canvas.restore()

        if (cv.jobTitle.isNotEmpty()) {
            val titlePaint = TextPaint().apply { color = textDark; textSize = 13f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }
            val titleLayout = createRtlStaticLayout(cv.jobTitle, titlePaint, (mainWidth - 30f).toInt())
            canvas.save()
            canvas.translate(20f, 40f + nameLayout.height)
            titleLayout.draw(canvas)
            canvas.restore()
        }

        // Top Right Crescent background with circle portrait
        val crescentPaint = Paint().apply { color = darkBlue; style = Paint.Style.FILL; isAntiAlias = true }
        canvas.drawCircle(PAGE_WIDTH - 20f, 40f, 80f, crescentPaint)

        // Circle Photo Overlapping
        val profileX = PAGE_WIDTH - 70f
        val profileY = 65f
        val profileRadius = 36f

        val whiteBorderPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 3f; isAntiAlias = true }
        canvas.drawCircle(profileX, profileY, profileRadius, whiteBorderPaint)

        // draw photo
        var imageDrawn = false
        if (!cv.imageUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(cv.imageUri)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                    val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                    if (bitmap != null) {
                        canvas.save()
                        val clipPath = Path().apply { addCircle(profileX, profileY, profileRadius - 1.5f, Path.Direction.CW) }
                        canvas.clipPath(clipPath)
                        val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
                        val dstRect = RectF(profileX - profileRadius, profileY - profileRadius, profileX + profileRadius, profileY + profileRadius)
                        canvas.drawBitmap(bitmap, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
                        canvas.restore()
                        imageDrawn = true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!imageDrawn) {
            val bgPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.FILL; isAntiAlias = true }
            canvas.drawCircle(profileX, profileY, profileRadius - 1.5f, bgPaint)
            val silhouettePaint = Paint().apply { color = Color.parseColor("#9e9e9e"); style = Paint.Style.FILL; isAntiAlias = true }
            canvas.drawCircle(profileX, profileY - 5f, 10f, silhouettePaint)
            val path = Path().apply {
                arcTo(profileX - 18f, profileY + 5f, profileX + 18f, profileY + 38f, 180f, 180f, false)
                close()
            }
            canvas.drawPath(path, silhouettePaint)
        }

        // --- DRAW SIDEBAR (RIGHT COLUMN CARD WITH ROUNDED TOP CORNERS) ---
        val sidebarRect = RectF(PAGE_WIDTH - sidebarWidth + 10f, 140f, PAGE_WIDTH - 10f, PAGE_HEIGHT - 30f)
        val bgPaint = Paint().apply { color = darkBlue; style = Paint.Style.FILL; isAntiAlias = true }
        canvas.drawRoundRect(sidebarRect, 15f, 15f, bgPaint)

        var sidebarY = 160f
        val sbHeaderPaint = TextPaint().apply { color = Color.WHITE; textSize = 11f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
        val sbBodyPaint = TextPaint().apply { color = Color.parseColor("#EAEAEA"); textSize = 8.5f; isAntiAlias = true }

        // 1. About me
        canvas.drawText("نبذة عني", PAGE_WIDTH - 25f - sbHeaderPaint.measureText("نبذة عني"), sidebarY, sbHeaderPaint)
        sidebarY += 12f
        val sumLayout = createRtlStaticLayout(cv.summary, sbBodyPaint, (sidebarWidth - 35f).toInt())
        canvas.save()
        canvas.translate(PAGE_WIDTH - sidebarWidth + 20f, sidebarY)
        sumLayout.draw(canvas)
        canvas.restore()
        sidebarY += sumLayout.height + 20f

        // 2. Contact details
        canvas.drawText("الاتصال", PAGE_WIDTH - 25f - sbHeaderPaint.measureText("الاتصال"), sidebarY, sbHeaderPaint)
        sidebarY += 12f
        if (cv.phone.isNotEmpty()) {
            drawVectorIcon(canvas, "phone", PAGE_WIDTH - 25f, sidebarY, accentGold)
            drawRtlTextSingleLine(canvas, cv.phone, PAGE_WIDTH - 38f, sidebarY + 8f, sbBodyPaint)
            sidebarY += 16f
        }
        if (cv.email.isNotEmpty()) {
            drawVectorIcon(canvas, "email", PAGE_WIDTH - 25f, sidebarY, accentGold)
            drawRtlTextSingleLine(canvas, cv.email, PAGE_WIDTH - 38f, sidebarY + 8f, sbBodyPaint)
            sidebarY += 16f
        }
        if (cv.address.isNotEmpty()) {
            drawVectorIcon(canvas, "location", PAGE_WIDTH - 25f, sidebarY, accentGold)
            drawRtlTextSingleLine(canvas, cv.address, PAGE_WIDTH - 38f, sidebarY + 8f, sbBodyPaint)
            sidebarY += 16f
        }
        if (cv.website.isNotEmpty()) {
            drawVectorIcon(canvas, "globe", PAGE_WIDTH - 25f, sidebarY, accentGold)
            drawRtlTextSingleLine(canvas, cv.website, PAGE_WIDTH - 38f, sidebarY + 8f, sbBodyPaint)
            sidebarY += 16f
        }

        sidebarY += 14f

        // 3. Skills
        if (cv.skills.isNotEmpty()) {
            canvas.drawText("المهارات", PAGE_WIDTH - 25f - sbHeaderPaint.measureText("المهارات"), sidebarY, sbHeaderPaint)
            sidebarY += 12f
            val dotPaint = Paint().apply { color = accentGold; style = Paint.Style.FILL; isAntiAlias = true }
            for (skill in cv.skills) {
                canvas.drawCircle(PAGE_WIDTH - 22f, sidebarY + 4f, 2f, dotPaint)
                drawRtlTextSingleLine(canvas, skill.name, PAGE_WIDTH - 32f, sidebarY + 8f, sbBodyPaint)
                sidebarY += 14f
            }
        }

        sidebarY += 14f

        // 4. Languages
        if (cv.languages.isNotEmpty()) {
            canvas.drawText("اللغات", PAGE_WIDTH - 25f - sbHeaderPaint.measureText("اللغات"), sidebarY, sbHeaderPaint)
            sidebarY += 14f

            val ringBgPaint = Paint().apply { color = Color.parseColor("#22FFFFFF"); style = Paint.Style.STROKE; strokeWidth = 2.5f; isAntiAlias = true }
            val ringActivePaint = Paint().apply { color = accentGold; style = Paint.Style.STROKE; strokeWidth = 2.5f; isAntiAlias = true }
            val pctPaint = TextPaint().apply { color = Color.WHITE; textSize = 8f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true }

            for (lang in cv.languages) {
                val percentage = when (lang.level) {
                    1 -> 0.2f
                    2 -> 0.4f
                    3 -> 0.6f
                    4 -> 0.8f
                    else -> 1.0f
                }
                
                val rx = PAGE_WIDTH - (sidebarWidth / 2f)
                val ry = sidebarY + 18f
                val rectF = RectF(rx - 14f, ry - 14f, rx + 14f, ry + 14f)
                canvas.drawArc(rectF, 0f, 360f, false, ringBgPaint)
                canvas.drawArc(rectF, -90f, percentage * 360f, false, ringActivePaint)
                
                val pctStr = "${(percentage*100).toInt()}%"
                canvas.drawText(pctStr, rx - pctPaint.measureText(pctStr)/2f, ry + 3f, pctPaint)

                canvas.drawText(lang.name, rx - sbBodyPaint.measureText(lang.name)/2f, ry + 25f, sbBodyPaint)
                sidebarY += 46f
            }
        }

        // --- DRAW MAIN CONTENT (LEFT COLUMN - 65% WIDTH) ---
        var mainY = 140f
        val bodyTextPaint = TextPaint().apply { color = textDark; textSize = 9.5f; isAntiAlias = true }

        fun drawPillHeader(title: String) {
            mainY += 15f
            
            val pillPaint = Paint().apply { color = darkBlue; style = Paint.Style.STROKE; strokeWidth = 1.2f; isAntiAlias = true }
            val textPaint = TextPaint().apply { color = darkBlue; textSize = 10.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
            
            val textWidth = textPaint.measureText(title)
            val rect = RectF(mainWidth - textWidth - 30f, mainY, mainWidth - 10f, mainY + 22f)
            canvas.drawRoundRect(rect, 11f, 11f, pillPaint)
            
            canvas.drawText(title, mainWidth - textWidth - 20f, mainY + 15f, textPaint)
            mainY += 34f
        }

        // 1. Experience
        if (cv.experience.isNotEmpty()) {
            drawPillHeader("الخبرات المهنية")
            for (exp in cv.experience) {
                val titleLayout = createRtlStaticLayout(exp.title, TextPaint(bodyTextPaint).apply { typeface = Typeface.DEFAULT_BOLD }, (mainWidth - 30f).toInt())
                canvas.save()
                canvas.translate(20f, mainY)
                titleLayout.draw(canvas)
                canvas.restore()

                // Date aligned Left
                val datePaint = TextPaint().apply { color = textGray; textSize = 8.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
                canvas.drawText(exp.duration, 20f, mainY + 11f, datePaint)
                mainY += titleLayout.height + 2f

                // Company
                val compPaint = TextPaint().apply { color = accentGold; textSize = 9.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
                val compLayout = createRtlStaticLayout(exp.company, compPaint, (mainWidth - 30f).toInt())
                canvas.save()
                canvas.translate(20f, mainY)
                compLayout.draw(canvas)
                canvas.restore()
                mainY += compLayout.height + 4f

                if (exp.responsibilities.isNotEmpty()) {
                    val respLines = exp.responsibilities.split("\n")
                    for (line in respLines) {
                        if (line.trim().isEmpty()) continue
                        val itemLayout = createRtlStaticLayout("• " + line.trim(), bodyTextPaint, (mainWidth - 40f).toInt())
                        canvas.save()
                        canvas.translate(20f, mainY)
                        itemLayout.draw(canvas)
                        canvas.restore()
                        mainY += itemLayout.height + 3f
                    }
                }
                mainY += 10f
            }
        }

        // 2. Education
        if (cv.education.isNotEmpty()) {
            drawPillHeader("التعليم")
            for (edu in cv.education) {
                val degLayout = createRtlStaticLayout(edu.degree, TextPaint(bodyTextPaint).apply { typeface = Typeface.DEFAULT_BOLD }, (mainWidth - 30f).toInt())
                canvas.save()
                canvas.translate(20f, mainY)
                degLayout.draw(canvas)
                canvas.restore()

                // Year
                canvas.drawText(edu.gradYear, 20f, mainY + 11f, TextPaint().apply { color = textGray; textSize = 8.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true })
                mainY += degLayout.height + 2f

                val schoolLayout = createRtlStaticLayout(edu.school, TextPaint().apply { color = textGray; textSize = 9f; isAntiAlias = true }, (mainWidth - 30f).toInt())
                canvas.save()
                canvas.translate(20f, mainY)
                schoolLayout.draw(canvas)
                canvas.restore()
                mainY += schoolLayout.height + 10f
            }
        }

        // 3. Additional Info
        if (cv.additionalInfo.isNotEmpty()) {
            drawPillHeader("المراجع والشهادات")
            val bulletPaint = Paint().apply { color = accentGold; style = Paint.Style.FILL; isAntiAlias = true }
            for (info in cv.additionalInfo) {
                canvas.drawCircle(mainWidth - 15f, mainY + 5f, 2f, bulletPaint)
                val infoLayout = createRtlStaticLayout(info, bodyTextPaint, (mainWidth - 35f).toInt())
                canvas.save()
                canvas.translate(20f, mainY)
                infoLayout.draw(canvas)
                canvas.restore()
                mainY += infoLayout.height + 6f
            }
        }
    }

    // ==========================================
    // LAYOUT & ARABIC TEXT HELPERS
    // ==========================================

    private fun createRtlStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE) // Arabic right-aligned wrapping
                .setLineSpacing(0f, 1.15f)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, width, Layout.Alignment.ALIGN_OPPOSITE, 1.15f, 0f, false)
        }
    }

    private fun createCenteredStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.15f)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, width, Layout.Alignment.ALIGN_CENTER, 1.15f, 0f, false)
        }
    }

    private fun drawRtlTextSingleLine(canvas: Canvas, text: String, rightX: Float, baselineY: Float, paint: TextPaint) {
        val width = paint.measureText(text)
        canvas.drawText(text, rightX - width, baselineY, paint)
    }

    private fun drawVectorIcon(canvas: Canvas, type: String, rightX: Float, topY: Float, color: Int) {
        val paint = Paint().apply {
            this.color = color
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val strokePaint = Paint().apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            isAntiAlias = true
        }

        canvas.save()
        // Center of the 12x12 icon box
        val cx = rightX - 6f
        val cy = topY + 6f

        when (type) {
            "person" -> {
                canvas.drawCircle(cx, cy - 3f, 3f, paint)
                val path = Path().apply {
                    arcTo(cx - 5f, cy + 1f, cx + 5f, cy + 10f, 180f, 180f, false)
                    close()
                }
                canvas.drawPath(path, paint)
            }
            "phone" -> {
                val path = Path().apply {
                    moveTo(cx - 3f, cy - 5f)
                    lineTo(cx + 3f, cy - 5f)
                    lineTo(cx + 4f, cy - 3f)
                    lineTo(cx + 2f, cy)
                    lineTo(cx - 2f, cy)
                    lineTo(cx - 4f, cy - 3f)
                    close()
                }
                canvas.drawPath(path, strokePaint)
                canvas.drawRect(cx - 1.5f, cy + 1f, cx + 1.5f, cy + 4f, paint)
            }
            "email" -> {
                canvas.drawRect(cx - 5f, cy - 3.5f, cx + 5f, cy + 3.5f, strokePaint)
                val path = Path().apply {
                    moveTo(cx - 5f, cy - 3.5f)
                    lineTo(cx, cy + 0.5f)
                    lineTo(cx + 5f, cy - 3.5f)
                }
                canvas.drawPath(path, strokePaint)
            }
            "location" -> {
                canvas.drawCircle(cx, cy - 2f, 3.5f, strokePaint)
                canvas.drawCircle(cx, cy - 2f, 1f, paint)
                val path = Path().apply {
                    moveTo(cx - 3.5f, cy - 1f)
                    lineTo(cx, cy + 5f)
                    lineTo(cx + 3.5f, cy - 1f)
                }
                canvas.drawPath(path, paint)
            }
            "gear" -> {
                canvas.drawCircle(cx, cy, 2.5f, strokePaint)
                for (i in 0 until 8) {
                    val angle = i * Math.PI / 4
                    val x1 = cx + (3.5f * Math.cos(angle)).toFloat()
                    val y1 = cy + (3.5f * Math.sin(angle)).toFloat()
                    val x2 = cx + (5f * Math.cos(angle)).toFloat()
                    val y2 = cy + (5f * Math.sin(angle)).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, strokePaint)
                }
            }
            "globe" -> {
                canvas.drawCircle(cx, cy, 5f, strokePaint)
                canvas.drawLine(cx - 5f, cy, cx + 5f, cy, strokePaint)
                canvas.drawLine(cx, cy - 5f, cx, cy + 5f, strokePaint)
            }
            "education" -> {
                val path = Path().apply {
                    moveTo(cx, cy - 4f)
                    lineTo(cx + 6f, cy - 1f)
                    lineTo(cx, cy + 2f)
                    lineTo(cx - 6f, cy - 1f)
                    close()
                }
                canvas.drawPath(path, paint)
                val pathStand = Path().apply {
                    moveTo(cx - 3.5f, cy + 1f)
                    lineTo(cx - 3.5f, cy + 4f)
                    quadTo(cx, cy + 6f, cx + 3.5f, cy + 4f)
                    lineTo(cx + 3.5f, cy + 1f)
                }
                canvas.drawPath(pathStand, strokePaint)
            }
            "briefcase" -> {
                canvas.drawRect(cx - 5f, cy - 2f, cx + 5f, cy + 4f, strokePaint)
                canvas.drawRect(cx - 2f, cy - 4f, cx + 2f, cy - 2f, strokePaint)
                canvas.drawLine(cx - 5f, cy + 1f, cx + 5f, cy + 1f, strokePaint)
            }
            "star" -> {
                val path = Path()
                val radiusOuter = 5.5f
                val radiusInner = 2.5f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) radiusOuter else radiusInner
                    val angle = i * Math.PI / 5 - Math.PI / 2
                    val px = cx + (r * Math.cos(angle)).toFloat()
                    val py = cy + (r * Math.sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                canvas.drawPath(path, paint)
            }
            else -> {
                canvas.drawCircle(cx, cy, 3f, paint)
            }
        }
        canvas.restore()
    }
}

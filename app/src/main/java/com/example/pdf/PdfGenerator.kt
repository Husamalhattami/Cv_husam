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
    // 1. TEMPLATE: BLUE ELEGANT (The Attached Image Design)
    // ==========================================
    private fun drawBlueTemplate(context: Context, canvas: Canvas, cv: CvData) {
        val sidebarWidth = 208f // ~35% of 595
        val mainWidth = PAGE_WIDTH - sidebarWidth // ~387f
        
        // Colors
        val sidebarColor = Color.parseColor("#122a46") // Rich Dark Blue
        val accentGold = Color.parseColor("#c5a059") // Warm gold
        val mainTitleColor = Color.parseColor("#122a46")
        
        // --- DRAW SIDEBAR ---
        val sidebarPaint = Paint().apply {
            color = sidebarColor
            style = Paint.Style.FILL
        }
        canvas.drawRect(PAGE_WIDTH - sidebarWidth, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), sidebarPaint)

        // Draw profile image circular frame
        val profileX = PAGE_WIDTH - (sidebarWidth / 2f)
        val profileY = 85f
        val profileRadius = 52f

        // Golden double circles
        val goldCirclePaint = Paint().apply {
            color = accentGold
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }
        canvas.drawCircle(profileX, profileY, profileRadius + 3.5f, goldCirclePaint)
        canvas.drawCircle(profileX, profileY, profileRadius + 6f, goldCirclePaint)

        // Draw profile image (or fallback placeholder)
        var imageDrawn = false
        if (!cv.imageUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(cv.imageUri)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = 2 // Resize to save memory
                    }
                    val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                    if (bitmap != null) {
                        // Create circular scaled bitmap
                        val circularBitmap = getCircularBitmap(bitmap, (profileRadius * 2).toInt())
                        canvas.drawBitmap(
                            circularBitmap, 
                            profileX - profileRadius, 
                            profileY - profileRadius, 
                            Paint(Paint.FILTER_BITMAP_FLAG)
                        )
                        imageDrawn = true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!imageDrawn) {
            // Fallback placeholder icon of a person
            val placeholderPaint = Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawCircle(profileX, profileY, profileRadius, placeholderPaint)
            // Draw a simple person silhouette
            val silhouettePaint = Paint().apply {
                color = Color.parseColor("#9e9e9e")
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            canvas.drawCircle(profileX, profileY - 8f, 15f, silhouettePaint)
            val path = Path().apply {
                arcTo(profileX - 25f, profileY + 5f, profileX + 25f, profileY + 50f, 180f, 180f, false)
                close()
            }
            canvas.drawPath(path, silhouettePaint)
        }

        // Sidebar Content Y Pointer
        var sidebarY = 175f

        // Section Helper
        fun drawSidebarHeader(title: String, iconType: String) {
            sidebarY += 15f
            // Blue header backplate
            val headerPaint = Paint().apply {
                color = Color.parseColor("#1f4165")
                style = Paint.Style.FILL
            }
            val rectPath = Path().apply {
                addRoundRect(
                    PAGE_WIDTH - sidebarWidth + 10f, sidebarY, PAGE_WIDTH - 10f, sidebarY + 28f,
                    floatArrayOf(14f, 14f, 14f, 14f, 14f, 14f, 14f, 14f), Path.Direction.CW
                )
            }
            canvas.drawPath(rectPath, headerPaint)

            // Text inside header
            val textPaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            // Icon
            drawVectorIcon(canvas, iconType, PAGE_WIDTH - 28f, sidebarY + 7f, Color.WHITE)
            
            // Text (Aligned right)
            canvas.drawText(title, PAGE_WIDTH - 50f - textPaint.measureText(title), sidebarY + 18f, textPaint)
            
            sidebarY += 38f
        }

        // 1. PERSONAL INFO
        drawSidebarHeader("المعلومات الشخصية", "person")

        val sidebarTextPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }
        val infoIconColor = accentGold

        if (cv.phone.isNotEmpty()) {
            drawVectorIcon(canvas, "phone", PAGE_WIDTH - 24f, sidebarY, infoIconColor)
            drawRtlTextSingleLine(canvas, cv.phone, PAGE_WIDTH - 35f, sidebarY + 8f, sidebarTextPaint)
            sidebarY += 22f
        }
        if (cv.email.isNotEmpty()) {
            drawVectorIcon(canvas, "email", PAGE_WIDTH - 24f, sidebarY, infoIconColor)
            drawRtlTextSingleLine(canvas, cv.email, PAGE_WIDTH - 35f, sidebarY + 8f, sidebarTextPaint)
            sidebarY += 22f
        }
        if (cv.address.isNotEmpty()) {
            drawVectorIcon(canvas, "location", PAGE_WIDTH - 24f, sidebarY, infoIconColor)
            drawRtlTextSingleLine(canvas, cv.address, PAGE_WIDTH - 35f, sidebarY + 8f, sidebarTextPaint)
            sidebarY += 22f
        }

        // 2. SKILLS
        if (cv.skills.isNotEmpty()) {
            drawSidebarHeader("المهارات", "gear")
            
            val bulletPaint = Paint().apply {
                color = accentGold
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            for (skill in cv.skills) {
                // Bullet
                canvas.drawCircle(PAGE_WIDTH - 20f, sidebarY + 5f, 2.5f, bulletPaint)
                
                // Multi-line skill text if long
                val layout = createRtlStaticLayout(skill.name, sidebarTextPaint, (sidebarWidth - 35f).toInt())
                canvas.save()
                canvas.translate(PAGE_WIDTH - sidebarWidth + 12f, sidebarY)
                layout.draw(canvas)
                canvas.restore()
                
                sidebarY += layout.height + 8f
            }
        }

        // 3. LANGUAGES
        if (cv.languages.isNotEmpty()) {
            drawSidebarHeader("اللغات", "globe")
            
            val activeDotPaint = Paint().apply {
                color = accentGold
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            val inactiveDotPaint = Paint().apply {
                color = Color.parseColor("#4f6b8c")
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            for (lang in cv.languages) {
                // Name
                drawRtlTextSingleLine(canvas, lang.name, PAGE_WIDTH - 20f, sidebarY + 8f, sidebarTextPaint)
                
                // Proficiency under it
                if (lang.proficiency.isNotEmpty()) {
                    val profPaint = TextPaint(sidebarTextPaint).apply {
                        color = Color.parseColor("#b0c4de")
                        textSize = 8f
                    }
                    drawRtlTextSingleLine(canvas, lang.proficiency, PAGE_WIDTH - 20f, sidebarY + 18f, profPaint)
                }

                // Level Dots (Draw 5 dots, aligned left-ish of sidebar)
                val dotStartX = PAGE_WIDTH - sidebarWidth + 15f
                for (i in 0 until 5) {
                    val dotPaint = if (i < lang.level) activeDotPaint else inactiveDotPaint
                    canvas.drawCircle(dotStartX + (i * 9f), sidebarY + 12f, 3f, dotPaint)
                }

                sidebarY += 28f
            }
        }

        // --- DRAW MAIN CONTENT (LEFT SIDE) ---
        var mainY = 55f
        val mainTextPaint = TextPaint().apply {
            color = Color.parseColor("#333333")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }

        // 1. NAME & JOB TITLE
        val namePaint = TextPaint().apply {
            color = mainTitleColor
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val nameLayout = createRtlStaticLayout(cv.name, namePaint, (mainWidth - 45f).toInt())
        canvas.save()
        canvas.translate(20f, mainY)
        nameLayout.draw(canvas)
        canvas.restore()
        
        mainY += nameLayout.height + 4f

        if (cv.jobTitle.isNotEmpty()) {
            val titlePaint = TextPaint().apply {
                color = accentGold
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val titleLayout = createRtlStaticLayout(cv.jobTitle, titlePaint, (mainWidth - 45f).toInt())
            canvas.save()
            canvas.translate(20f, mainY)
            titleLayout.draw(canvas)
            canvas.restore()
            mainY += titleLayout.height + 15f
        } else {
            mainY += 15f
        }

        // 2. PROFESSIONAL SUMMARY
        if (cv.summary.isNotEmpty()) {
            val summaryTextPaint = TextPaint().apply {
                color = Color.parseColor("#555555")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                isAntiAlias = true
            }
            
            // Draw custom golden quotes
            val quotePaint = Paint().apply {
                color = accentGold
                style = Paint.Style.STROKE
                strokeWidth = 1f
                isAntiAlias = true
            }
            // Quote start
            canvas.drawText("“", mainWidth - 28f, mainY + 8f, TextPaint().apply {
                color = accentGold
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            })

            val summaryLayout = createRtlStaticLayout(cv.summary, summaryTextPaint, (mainWidth - 55f).toInt())
            canvas.save()
            canvas.translate(25f, mainY + 5f)
            summaryLayout.draw(canvas)
            canvas.restore()

            mainY += summaryLayout.height + 25f
        }

        // Main Section Header Helper
        fun drawMainHeader(title: String, iconType: String) {
            mainY += 15f
            
            // Banner blue rect
            val bannerPaint = Paint().apply {
                color = sidebarColor
                style = Paint.Style.FILL
            }
            canvas.drawRect(20f, mainY, mainWidth - 10f, mainY + 22f, bannerPaint)

            // Gold slanted stripe at the left edge of banner
            val goldStripePaint = Paint().apply {
                color = accentGold
                style = Paint.Style.FILL
            }
            canvas.drawRect(12f, mainY, 17f, mainY + 22f, goldStripePaint)

            // Section text (White)
            val headerTextPaint = TextPaint().apply {
                color = Color.WHITE
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            
            // Icon
            drawVectorIcon(canvas, iconType, mainWidth - 26f, mainY + 4f, Color.WHITE)

            // Draw text aligned right within banner
            canvas.drawText(title, mainWidth - 45f - headerTextPaint.measureText(title), mainY + 15f, headerTextPaint)

            mainY += 32f
        }

        // 3. EDUCATION SECTION
        if (cv.education.isNotEmpty()) {
            drawMainHeader("المؤهل الدراسي", "education")

            val labelPaint = TextPaint().apply {
                color = Color.parseColor("#666666")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val valPaint = TextPaint().apply {
                color = Color.parseColor("#222222")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                isAntiAlias = true
            }

            for (edu in cv.education) {
                // Table layout representing: الشهادة: الدراسه المتوسطة, المدرسة: ...
                var rowY = mainY
                
                // Draw decorative left vertical line and circle
                val linePaint = Paint().apply {
                    color = accentGold
                    strokeWidth = 1f
                    style = Paint.Style.STROKE
                }
                canvas.drawCircle(25f, rowY + 5f, 3.5f, Paint().apply { color = sidebarColor; isAntiAlias = true })
                canvas.drawCircle(25f, rowY + 5f, 2f, Paint().apply { color = accentGold; isAntiAlias = true })
                
                // 1. Degree
                canvas.drawText("الشهادة:", mainWidth - 85f, rowY + 10f, labelPaint)
                canvas.drawText(edu.degree, mainWidth - 165f - valPaint.measureText(edu.degree), rowY + 10f, valPaint)
                
                rowY += 16f
                // 2. School
                canvas.drawText("اسم المؤسسة:", mainWidth - 85f, rowY + 10f, labelPaint)
                canvas.drawText(edu.school, mainWidth - 165f - valPaint.measureText(edu.school), rowY + 10f, valPaint)

                rowY += 16f
                // 3. Grad Year
                canvas.drawText("سنة التخرج:", mainWidth - 85f, rowY + 10f, labelPaint)
                canvas.drawText(edu.gradYear, mainWidth - 165f - valPaint.measureText(edu.gradYear), rowY + 10f, valPaint)

                mainY = rowY + 28f
            }
        }

        // 4. EXPERIENCE SECTION
        if (cv.experience.isNotEmpty()) {
            drawMainHeader("الخبرات العملية", "briefcase")

            val labelPaint = TextPaint().apply {
                color = Color.parseColor("#666666")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val valPaint = TextPaint().apply {
                color = Color.parseColor("#222222")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                isAntiAlias = true
            }

            for (exp in cv.experience) {
                var rowY = mainY

                // Left decorative circle
                canvas.drawCircle(25f, rowY + 5f, 3.5f, Paint().apply { color = sidebarColor; isAntiAlias = true })
                canvas.drawCircle(25f, rowY + 5f, 2f, Paint().apply { color = accentGold; isAntiAlias = true })

                // Job Title
                canvas.drawText("المسمى الوظيفي:", mainWidth - 95f, rowY + 10f, labelPaint)
                canvas.drawText(exp.title, mainWidth - 165f - valPaint.measureText(exp.title), rowY + 10f, valPaint)

                rowY += 16f
                // Company / Location
                canvas.drawText("مكان العمل:", mainWidth - 95f, rowY + 10f, labelPaint)
                canvas.drawText(exp.company, mainWidth - 165f - valPaint.measureText(exp.company), rowY + 10f, valPaint)

                rowY += 16f
                // Duration
                canvas.drawText("مدة العمل:", mainWidth - 95f, rowY + 10f, labelPaint)
                canvas.drawText(exp.duration, mainWidth - 165f - valPaint.measureText(exp.duration), rowY + 10f, valPaint)

                rowY += 20f

                // Responsibilities
                if (exp.responsibilities.isNotEmpty()) {
                    canvas.drawText("المهام والمسؤوليات:", mainWidth - 110f, rowY + 8f, labelPaint)
                    rowY += 14f

                    val respLines = exp.responsibilities.split("\n")
                    val bulletPaint = Paint().apply {
                        color = sidebarColor
                        style = Paint.Style.FILL
                        isAntiAlias = true
                    }
                    val respTextPaint = TextPaint(valPaint).apply { textSize = 9f }

                    for (line in respLines) {
                        if (line.trim().isEmpty()) continue
                        // Bullet point aligned to the right
                        canvas.drawCircle(mainWidth - 25f, rowY + 4f, 2f, bulletPaint)

                        // Multi-line wrap
                        val layout = createRtlStaticLayout(line.trim(), respTextPaint, (mainWidth - 55f).toInt())
                        canvas.save()
                        canvas.translate(20f, rowY - 2f)
                        layout.draw(canvas)
                        canvas.restore()

                        rowY += layout.height + 6f
                    }
                }

                mainY = rowY + 18f
            }
        }

        // 5. ADDITIONAL INFO SECTION
        if (cv.additionalInfo.isNotEmpty()) {
            drawMainHeader("المعلومات الإضافية", "star")

            val infoTextPaint = TextPaint(mainTextPaint).apply {
                color = Color.parseColor("#333333")
                textSize = 9.5f
            }
            val bulletPaint = Paint().apply {
                color = accentGold
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            for (info in cv.additionalInfo) {
                // Bullet
                canvas.drawCircle(mainWidth - 25f, mainY + 5f, 2f, bulletPaint)

                val layout = createRtlStaticLayout(info, infoTextPaint, (mainWidth - 55f).toInt())
                canvas.save()
                canvas.translate(20f, mainY)
                layout.draw(canvas)
                canvas.restore()

                mainY += layout.height + 6f
            }
        }

        // --- DRAW BOTTOM STRIPES (DECORATIVE) ---
        val bottomPathBlue = Path().apply {
            moveTo(0f, PAGE_HEIGHT.toFloat())
            lineTo(mainWidth, PAGE_HEIGHT.toFloat())
            lineTo(mainWidth - 50f, PAGE_HEIGHT - 12f)
            lineTo(0f, PAGE_HEIGHT - 35f)
            close()
        }
        val bottomBluePaint = Paint().apply {
            color = sidebarColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawPath(bottomPathBlue, bottomBluePaint)

        val bottomPathGold = Path().apply {
            moveTo(0f, PAGE_HEIGHT - 35f)
            lineTo(mainWidth - 50f, PAGE_HEIGHT - 12f)
            lineTo(mainWidth - 40f, PAGE_HEIGHT - 12f)
            lineTo(0f, PAGE_HEIGHT - 40f)
            close()
        }
        val bottomGoldPaint = Paint().apply {
            color = accentGold
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawPath(bottomPathGold, bottomGoldPaint)
    }

    // ==========================================
    // 2. TEMPLATE: MINIMAL (Classic Black & White Professional)
    // ==========================================
    private fun drawMinimalTemplate(context: Context, canvas: Canvas, cv: CvData) {
        val margin = 40f
        val usableWidth = PAGE_WIDTH - (margin * 2)
        var y = 50f

        val darkPaint = Color.BLACK
        val grayPaintColor = Color.parseColor("#555555")

        // 1. Header (Centered Name)
        val namePaint = TextPaint().apply {
            color = darkPaint
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val nameLayout = createCenteredStaticLayout(cv.name, namePaint, usableWidth.toInt())
        canvas.save()
        canvas.translate(margin, y)
        nameLayout.draw(canvas)
        canvas.restore()
        y += nameLayout.height + 5f

        // Job Title
        if (cv.jobTitle.isNotEmpty()) {
            val titlePaint = TextPaint().apply {
                color = Color.parseColor("#444444")
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val titleLayout = createCenteredStaticLayout(cv.jobTitle, titlePaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            titleLayout.draw(canvas)
            canvas.restore()
            y += titleLayout.height + 12f
        }

        // Contact info (Single line centered)
        val contactItems = ArrayList<String>()
        if (cv.phone.isNotEmpty()) contactItems.add(cv.phone)
        if (cv.email.isNotEmpty()) contactItems.add(cv.email)
        if (cv.address.isNotEmpty()) contactItems.add(cv.address)
        
        val contactText = contactItems.joinToString("  |  ")
        if (contactText.isNotEmpty()) {
            val contactPaint = TextPaint().apply {
                color = grayPaintColor
                textSize = 9f
                isAntiAlias = true
            }
            val contactLayout = createCenteredStaticLayout(contactText, contactPaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            contactLayout.draw(canvas)
            canvas.restore()
            y += contactLayout.height + 15f
        }

        // Divider
        val linePaint = Paint().apply {
            color = Color.parseColor("#dddddd")
            strokeWidth = 1f
        }
        canvas.drawLine(margin, y, PAGE_WIDTH - margin, y, linePaint)
        y += 15f

        // Text Paints
        val sectionTitlePaint = TextPaint().apply {
            color = darkPaint
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val textPaint = TextPaint().apply {
            color = Color.parseColor("#222222")
            textSize = 9.5f
            isAntiAlias = true
        }

        fun drawSectionHeader(title: String) {
            canvas.drawText(title, PAGE_WIDTH - margin - sectionTitlePaint.measureText(title), y + 10f, sectionTitlePaint)
            y += 16f
            canvas.drawLine(margin, y, PAGE_WIDTH - margin, y, linePaint)
            y += 12f
        }

        // Summary
        if (cv.summary.isNotEmpty()) {
            drawSectionHeader("الخلاصة المهنية")
            val summaryLayout = createRtlStaticLayout(cv.summary, textPaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            summaryLayout.draw(canvas)
            canvas.restore()
            y += summaryLayout.height + 20f
        }

        // Education
        if (cv.education.isNotEmpty()) {
            drawSectionHeader("المؤهلات العلمية")
            for (edu in cv.education) {
                val text = "${edu.degree} - ${edu.school} (${edu.gradYear})"
                val layout = createRtlStaticLayout(text, textPaint, usableWidth.toInt())
                canvas.save()
                canvas.translate(margin, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 8f
            }
            y += 12f
        }

        // Experience
        if (cv.experience.isNotEmpty()) {
            drawSectionHeader("الخبرات المهنية")
            for (exp in cv.experience) {
                val headerText = "${exp.title}  |  ${exp.company}  |  ${exp.duration}"
                val headerLayout = createRtlStaticLayout(headerText, TextPaint(textPaint).apply { typeface = Typeface.DEFAULT_BOLD }, usableWidth.toInt())
                canvas.save()
                canvas.translate(margin, y)
                headerLayout.draw(canvas)
                canvas.restore()
                y += headerLayout.height + 4f

                if (exp.responsibilities.isNotEmpty()) {
                    val respLines = exp.responsibilities.split("\n")
                    for (line in respLines) {
                        if (line.trim().isEmpty()) continue
                        val itemLayout = createRtlStaticLayout("• " + line.trim(), textPaint, (usableWidth - 15f).toInt())
                        canvas.save()
                        canvas.translate(margin, y)
                        itemLayout.draw(canvas)
                        canvas.restore()
                        y += itemLayout.height + 4f
                    }
                }
                y += 10f
            }
            y += 10f
        }

        // Skills & Languages (Two Column in Minimal)
        if (cv.skills.isNotEmpty() || cv.languages.isNotEmpty()) {
            drawSectionHeader("المهارات واللغات")
            
            var skillsText = cv.skills.joinToString(" ، ") { it.name }
            if (cv.languages.isNotEmpty()) {
                val langText = cv.languages.joinToString(" ، ") { "${it.name} (${it.proficiency})" }
                skillsText += "\nاللغات: $langText"
            }

            val layout = createRtlStaticLayout(skillsText, textPaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 20f
        }
    }

    // ==========================================
    // 3. TEMPLATE: MODERN (Teal Timeline Modern Layout)
    // ==========================================
    private fun drawModernTemplate(context: Context, canvas: Canvas, cv: CvData) {
        // Simple elegant design with Left sidebar / Accent block
        val accentColor = Color.parseColor("#008080") // Teal
        val margin = 35f
        var y = 45f
        val usableWidth = PAGE_WIDTH - (margin * 2)

        // Top Teal Header bar
        val barPaint = Paint().apply {
            color = accentColor
            style = Paint.Style.FILL
        }
        canvas.drawRect(margin, y, PAGE_WIDTH - margin, y + 8f, barPaint)
        y += 22f

        // Name
        val namePaint = TextPaint().apply {
            color = Color.parseColor("#2a2a2a")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val nameLayout = createRtlStaticLayout(cv.name, namePaint, usableWidth.toInt())
        canvas.save()
        canvas.translate(margin, y)
        nameLayout.draw(canvas)
        canvas.restore()
        y += nameLayout.height + 4f

        // Job Title
        if (cv.jobTitle.isNotEmpty()) {
            val titlePaint = TextPaint().apply {
                color = accentColor
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val titleLayout = createRtlStaticLayout(cv.jobTitle, titlePaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            titleLayout.draw(canvas)
            canvas.restore()
            y += titleLayout.height + 12f
        }

        // Contact Row
        val contactItems = ArrayList<String>()
        if (cv.phone.isNotEmpty()) contactItems.add(cv.phone)
        if (cv.email.isNotEmpty()) contactItems.add(cv.email)
        if (cv.address.isNotEmpty()) contactItems.add(cv.address)
        
        val contactText = contactItems.joinToString("  •  ")
        if (contactText.isNotEmpty()) {
            val contactPaint = TextPaint().apply {
                color = Color.parseColor("#666666")
                textSize = 8.5f
                isAntiAlias = true
            }
            val contactLayout = createRtlStaticLayout(contactText, contactPaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            contactLayout.draw(canvas)
            canvas.restore()
            y += contactLayout.height + 15f
        }

        canvas.drawLine(margin, y, PAGE_WIDTH - margin, y, Paint().apply { color = Color.parseColor("#e0e0e0"); strokeWidth = 1f })
        y += 15f

        val sectionTitlePaint = TextPaint().apply {
            color = Color.parseColor("#2a2a2a")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyTextPaint = TextPaint().apply {
            color = Color.parseColor("#333333")
            textSize = 9.5f
            isAntiAlias = true
        }

        fun drawSection(title: String) {
            // Draw standard modern accent square
            val rectPaint = Paint().apply { color = accentColor; style = Paint.Style.FILL }
            canvas.drawRect(PAGE_WIDTH - margin - 6f, y + 2f, PAGE_WIDTH - margin, y + 12f, rectPaint)

            canvas.drawText(title, PAGE_WIDTH - margin - 12f - sectionTitlePaint.measureText(title), y + 11f, sectionTitlePaint)
            y += 18f
        }

        // Summary
        if (cv.summary.isNotEmpty()) {
            drawSection("الملخص المهني")
            val summaryLayout = createRtlStaticLayout(cv.summary, bodyTextPaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            summaryLayout.draw(canvas)
            canvas.restore()
            y += summaryLayout.height + 18f
        }

        // Experience with side bar timeline
        if (cv.experience.isNotEmpty()) {
            drawSection("الخبرة المهنية")
            val timelineX = margin + 10f
            
            for (exp in cv.experience) {
                // Timeline bullet
                canvas.drawCircle(timelineX, y + 6f, 3f, Paint().apply { color = accentColor; isAntiAlias = true })

                // Content
                val headerText = "${exp.title}  -  ${exp.company}  |  ${exp.duration}"
                val headerLayout = createRtlStaticLayout(headerText, TextPaint(bodyTextPaint).apply { typeface = Typeface.DEFAULT_BOLD }, (usableWidth - 20f).toInt())
                canvas.save()
                canvas.translate(margin + 20f, y)
                headerLayout.draw(canvas)
                canvas.restore()
                y += headerLayout.height + 4f

                if (exp.responsibilities.isNotEmpty()) {
                    val respLines = exp.responsibilities.split("\n")
                    for (line in respLines) {
                        if (line.trim().isEmpty()) continue
                        val itemLayout = createRtlStaticLayout("- " + line.trim(), bodyTextPaint, (usableWidth - 30f).toInt())
                        canvas.save()
                        canvas.translate(margin + 25f, y)
                        itemLayout.draw(canvas)
                        canvas.restore()
                        y += itemLayout.height + 4f
                    }
                }
                y += 12f
            }
            y += 8f
        }

        // Education
        if (cv.education.isNotEmpty()) {
            drawSection("المؤهلات الدراسية")
            for (edu in cv.education) {
                canvas.drawCircle(margin + 10f, y + 6f, 3f, Paint().apply { color = accentColor; isAntiAlias = true })
                val text = "${edu.degree}  -  ${edu.school}  (${edu.gradYear})"
                val layout = createRtlStaticLayout(text, bodyTextPaint, (usableWidth - 20f).toInt())
                canvas.save()
                canvas.translate(margin + 20f, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 8f
            }
            y += 12f
        }

        // Skills
        if (cv.skills.isNotEmpty()) {
            drawSection("المهارات الأساسية")
            val skillItems = cv.skills.joinToString("   •   ") { it.name }
            val layout = createRtlStaticLayout(skillItems, bodyTextPaint, usableWidth.toInt())
            canvas.save()
            canvas.translate(margin, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 15f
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
                // Simple handset shape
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
                // Envelope
                canvas.drawRect(cx - 5f, cy - 3.5f, cx + 5f, cy + 3.5f, strokePaint)
                val path = Path().apply {
                    moveTo(cx - 5f, cy - 3.5f)
                    lineTo(cx, cy + 0.5f)
                    lineTo(cx + 5f, cy - 3.5f)
                }
                canvas.drawPath(path, strokePaint)
            }
            "location" -> {
                // Pin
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
                // Graduation cap
                val path = Path().apply {
                    moveTo(cx, cy - 4f)
                    lineTo(cx + 6f, cy - 1f)
                    lineTo(cx, cy + 2f)
                    lineTo(cx - 6f, cy - 1f)
                    close()
                }
                canvas.drawPath(path, paint)
                // Bottom stand
                val pathStand = Path().apply {
                    moveTo(cx - 3.5f, cy + 1f)
                    lineTo(cx - 3.5f, cy + 4f)
                    quadTo(cx, cy + 6f, cx + 3.5f, cy + 4f)
                    lineTo(cx + 3.5f, cy + 1f)
                }
                canvas.drawPath(pathStand, strokePaint)
            }
            "briefcase" -> {
                // Briefcase outline and handle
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
                // Default bullet
                canvas.drawCircle(cx, cy, 3f, paint)
            }
        }
        canvas.restore()
    }

    private fun getCircularBitmap(srcBitmap: Bitmap, size: Int): Bitmap {
        val squareBitmap = if (srcBitmap.width >= srcBitmap.height) {
            Bitmap.createBitmap(
                srcBitmap,
                srcBitmap.width / 2 - srcBitmap.height / 2,
                0,
                srcBitmap.height,
                srcBitmap.height
            )
        } else {
            Bitmap.createBitmap(
                srcBitmap,
                0,
                srcBitmap.height / 2 - srcBitmap.width / 2,
                srcBitmap.width,
                srcBitmap.width
            )
        }

        val dstBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(dstBitmap)
        val paint = Paint().apply {
            isAntiAlias = true
        }
        val rect = Rect(0, 0, size, size)

        canvas.drawARGB(0, 0, 0, 0)
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        
        val srcRect = Rect(0, 0, squareBitmap.width, squareBitmap.height)
        canvas.drawBitmap(squareBitmap, srcRect, rect, paint)
        
        return dstBitmap
    }
}

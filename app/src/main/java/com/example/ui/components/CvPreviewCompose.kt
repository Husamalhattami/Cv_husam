package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.model.CvData
import com.example.model.CvEducation
import com.example.model.CvExperience
import com.example.model.CvLanguage
import com.example.model.CvSkill

// Colors matching the templates
val ColorBlueDark = Color(0xFF122C4B) // Dark blue (Patterson & Salma)
val ColorAccentGold = Color(0xFFC4A054) // Gold
val ColorContentBg = Color(0xFFFAFAFA)
val ColorTextDark = Color(0xFF222222)
val ColorTextGray = Color(0xFF666666)

// Hexagon Shape for Template 3 (Falani)
val HexagonShape = GenericShape { size, _ ->
    moveTo(size.width * 0.5f, 0f)
    lineTo(size.width, size.height * 0.25f)
    lineTo(size.width, size.height * 0.75f)
    lineTo(size.width * 0.5f, size.height)
    lineTo(0f, size.height * 0.75f)
    lineTo(0f, size.height * 0.25f)
    close()
}

@Composable
fun CvTemplatePreview(
    cv: CvData,
    modifier: Modifier = Modifier
) {
    // Force RTL layout direction for Arabic CV templates
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 6.dp
        ) {
            when (cv.templateId) {
                "template_minimal" -> MinimalTemplateView(cv) // Jonathan Patterson Style
                "template_modern" -> ModernTemplateView(cv)   // Selmy Saleh Style
                else -> BlueTemplateView(cv)                  // Falani Style (Default Blue)
            }
        }
    }
}

// ==========================================
// 1. TEMPLATE BLUE (FALANI STYLE - IMAGE 3)
// ==========================================
@Composable
fun BlueTemplateView(cv: CvData) {
    val navyColor = Color(0xFF1B2B4E)
    val sidebarBg = Color(0xFF28416E)
    val goldColor = Color(0xFFC4A054)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .widthIn(max = 600.dp)
            .heightIn(min = 720.dp)
    ) {
        // Top Banner Area (Polygonal)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(navyColor)
        ) {
            // Background Canvas drawing decorative polygonal lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(size.width * 0.75f, size.height)
                    lineTo(size.width * 0.65f, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(path, color = Color(0xFF14203B))
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Name & Title on Right
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = cv.name.ifEmpty { "الاسم الكامل هنا" },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (cv.jobTitle.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = cv.jobTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = goldColor
                        )
                    }
                }

                // Angled Photo Frame on Left (Hexagon shape)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(100.dp)
                ) {
                    // Outer Hexagon Gold Frame
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(goldColor, HexagonShape)
                            .padding(2.dp)
                            .background(Color.White, HexagonShape)
                            .padding(2.dp)
                    ) {
                        if (!cv.imageUri.isNullOrEmpty()) {
                            Image(
                                painter = rememberAsyncImagePainter(model = Uri.parse(cv.imageUri)),
                                contentDescription = "صورة شخصية",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(HexagonShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFE0E0E0), HexagonShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(45.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Two-Column Layout Below Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            // Left Column (White background, main content) - 65% width
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // 1. About Me
                if (cv.summary.isNotEmpty()) {
                    FalaniSectionHeader("نبذة عني")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = cv.summary,
                        fontSize = 10.5.sp,
                        color = ColorTextDark,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 2. Experience
                if (cv.experience.isNotEmpty()) {
                    FalaniSectionHeader("الخبرات المهنية")
                    Spacer(modifier = Modifier.height(8.dp))
                    cv.experience.forEach { exp ->
                        FalaniTimelineItem(
                            title = exp.title,
                            subtitle = exp.company,
                            date = exp.duration,
                            bulletColor = navyColor
                        ) {
                            if (exp.responsibilities.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = exp.responsibilities,
                                    fontSize = 9.sp,
                                    color = ColorTextGray,
                                    lineHeight = 13.sp,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 3. Education
                if (cv.education.isNotEmpty()) {
                    FalaniSectionHeader("التعليم")
                    Spacer(modifier = Modifier.height(8.dp))
                    cv.education.forEach { edu ->
                        FalaniTimelineItem(
                            title = edu.degree,
                            subtitle = edu.school,
                            date = edu.gradYear,
                            bulletColor = goldColor
                        ) {}
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 4. Additional Info
                if (cv.additionalInfo.isNotEmpty()) {
                    FalaniSectionHeader("المشاركات الاجتماعية والدورات")
                    Spacer(modifier = Modifier.height(8.dp))
                    cv.additionalInfo.forEach { info ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp, end = 8.dp)
                                    .size(4.dp)
                                    .background(goldColor, CircleShape)
                            )
                            Text(
                                text = info,
                                fontSize = 10.sp,
                                color = ColorTextDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Right Column (Solid medium blue background) - 35% width
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .background(sidebarBg)
                    .padding(vertical = 16.dp, horizontal = 12.dp)
            ) {
                // 1. Contact (الاتصال)
                FalaniSidebarHeader("الاتصال", Icons.Default.Phone)
                Spacer(modifier = Modifier.height(10.dp))

                if (cv.phone.isNotEmpty()) {
                    FalaniSidebarContactItem(Icons.Default.Call, cv.phone)
                }
                if (cv.email.isNotEmpty()) {
                    FalaniSidebarContactItem(Icons.Default.Email, cv.email)
                }
                if (cv.address.isNotEmpty()) {
                    FalaniSidebarContactItem(Icons.Default.LocationOn, cv.address)
                }
                if (cv.website.isNotEmpty()) {
                    FalaniSidebarContactItem(Icons.Default.Language, cv.website)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 2. Skills (المهارات الشخصية والفنية)
                if (cv.skills.isNotEmpty()) {
                    FalaniSidebarHeader("المهارات", Icons.Default.Star)
                    Spacer(modifier = Modifier.height(10.dp))
                    cv.skills.forEach { skill ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = skill.name,
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            // Simple linear skill bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(Color(0x33FFFFFF), RoundedCornerShape(2.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(skill.level.coerceIn(0f, 1f))
                                        .height(4.dp)
                                        .background(goldColor, RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Languages (اللغات)
                if (cv.languages.isNotEmpty()) {
                    FalaniSidebarHeader("اللغات", Icons.Default.Translate)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Display languages in a horizontal-ish wrap grid of rings
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        cv.languages.forEach { lang ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Circular Progress Gauge Ring
                                val percentVal = when (lang.level) {
                                    1 -> 20
                                    2 -> 40
                                    3 -> 60
                                    4 -> 80
                                    else -> 99
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(45.dp)
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        // Gray background circle
                                        drawArc(
                                            color = Color(0x22FFFFFF),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 3.dp.toPx())
                                        )
                                        // Gold progress circle
                                        drawArc(
                                            color = goldColor,
                                            startAngle = -90f,
                                            sweepAngle = (percentVal / 100f) * 360f,
                                            useCenter = false,
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = "$percentVal%",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lang.name,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                if (lang.proficiency.isNotEmpty()) {
                                    Text(
                                        text = lang.proficiency,
                                        fontSize = 8.sp,
                                        color = Color(0xFFB0C4DE)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FalaniSectionHeader(title: String) {
    // Top styled polygonal header bar
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(Color(0xFF1B2B4E), RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Cut standard triangle from left
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(30f, 0f)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path, color = Color.White)
        }
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
        )
    }
}

@Composable
fun FalaniSidebarHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFC4A054),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
    Spacer(modifier = Modifier.height(4.dp))
    HorizontalDivider(color = Color(0x33FFFFFF), thickness = 1.dp)
}

@Composable
fun FalaniSidebarContactItem(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 8.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun FalaniTimelineItem(
    title: String,
    subtitle: String,
    date: String,
    bulletColor: Color,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Left timeline line & dots
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(bulletColor, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(35.dp)
                    .background(Color.LightGray)
            )
        }

        // Details
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextDark
                )
                Text(
                    text = date,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorAccentGold
                )
            }
            Text(
                text = subtitle,
                fontSize = 9.5.sp,
                color = ColorTextGray
            )
            content()
        }
    }
}


// ==========================================
// 2. TEMPLATE MODERN (SELMY SALEH STYLE - IMAGE 2)
// ==========================================
@Composable
fun ModernTemplateView(cv: CvData) {
    val navyHeader = Color(0xFF0F1E36)
    val tealAccent = Color(0xFF0E828A)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .widthIn(max = 600.dp)
            .heightIn(min = 720.dp)
    ) {
        // Curved Top Navy Banner (using generic generic wave shape or clean Canvas layout)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(navyHeader)
        ) {
            // Draw a beautiful soft arc cut-off at bottom left on the canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(0f, size.height)
                    quadraticTo(size.width * 0.3f, size.height * 0.7f, size.width * 0.45f, size.height)
                    lineTo(size.width, size.height)
                    lineTo(size.width, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(path, color = Color(0xFF0B172A))
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Profile Photo on the Left overlapping
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(90.dp)
                        .border(3.dp, Color.White, CircleShape)
                        .background(Color.White, CircleShape)
                ) {
                    if (!cv.imageUri.isNullOrEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(model = Uri.parse(cv.imageUri)),
                            contentDescription = "صورة شخصية",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFE0E0E0), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }

                // Name & Title on Right
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = cv.name.ifEmpty { "الاسم الكامل هنا" },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Start
                    )
                    if (cv.jobTitle.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = cv.jobTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tealAccent,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }

        // Sub-Header Row: Split "نبذة عني" on the Right and "معلومات التواصل" on the Left
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Right Section - Summary (60% width)
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .padding(end = 12.dp)
            ) {
                ModernHeaderTitle("نبذة عني")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = cv.summary.ifEmpty { "تفاصيل النبذة الشخصية..." },
                    fontSize = 10.sp,
                    color = ColorTextDark,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Start
                )
            }

            // Divider line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(80.dp)
                    .background(Color.LightGray)
                    .align(Alignment.CenterVertically)
            )

            // Left Section - Contact (40% width)
            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .padding(start = 12.dp)
            ) {
                ModernHeaderTitle("معلومات التواصل")
                Spacer(modifier = Modifier.height(6.dp))
                if (cv.phone.isNotEmpty()) {
                    ModernContactRow(Icons.Default.Phone, cv.phone)
                }
                if (cv.email.isNotEmpty()) {
                    ModernContactRow(Icons.Default.Email, cv.email)
                }
                if (cv.address.isNotEmpty()) {
                    ModernContactRow(Icons.Default.LocationOn, cv.address)
                }
            }
        }

        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Body split columns
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            // Right Column (Main content: Experience) - 60% width
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .padding(start = 16.dp, end = 12.dp, top = 16.dp, bottom = 16.dp)
            ) {
                ModernHeaderTitle("الخبرات المهنية")
                Spacer(modifier = Modifier.height(12.dp))

                if (cv.experience.isNotEmpty()) {
                    cv.experience.forEach { exp ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Teal Timeline Circle & Line
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(tealAccent, CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.5.dp)
                                        .height(100.dp)
                                        .background(Color.LightGray)
                                )
                            }

                            // Exp Details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exp.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorTextDark
                                )
                                Text(
                                    text = "${exp.company}  |  ${exp.duration}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tealAccent
                                )
                                if (exp.responsibilities.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val lines = exp.responsibilities.split("\n")
                                    lines.forEach { line ->
                                        if (line.trim().isNotEmpty()) {
                                            Row(
                                                modifier = Modifier.padding(top = 2.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text("• ", fontSize = 9.sp, color = tealAccent)
                                                Text(
                                                    text = line.trim(),
                                                    fontSize = 9.sp,
                                                    color = ColorTextGray,
                                                    lineHeight = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                } else {
                    Text("أضف خبراتك العملية في شاشة التعديل", fontSize = 10.sp, color = Color.Gray)
                }
            }

            // Left Column (Sidebar: Education, Skills, Languages) - 40% width
            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .padding(start = 12.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
            ) {
                // 1. Education
                ModernHeaderTitle("التعليم")
                Spacer(modifier = Modifier.height(8.dp))
                if (cv.education.isNotEmpty()) {
                    cv.education.forEach { edu ->
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            Text(
                                text = edu.degree,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorTextDark
                            )
                            Text(
                                text = "${edu.school}  (${edu.gradYear})",
                                fontSize = 8.5.sp,
                                color = ColorTextGray
                            )
                        }
                    }
                } else {
                    Text("أضف مؤهلاتك العلمية", fontSize = 9.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Skills
                ModernHeaderTitle("المهارات")
                Spacer(modifier = Modifier.height(8.dp))
                if (cv.skills.isNotEmpty()) {
                    cv.skills.forEach { skill ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(4.dp)
                                    .background(tealAccent, CircleShape)
                            )
                            Text(
                                text = skill.name,
                                fontSize = 9.sp,
                                color = ColorTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Languages
                ModernHeaderTitle("اللغات")
                Spacer(modifier = Modifier.height(8.dp))
                if (cv.languages.isNotEmpty()) {
                    cv.languages.forEach { lang ->
                        Column(modifier = Modifier.padding(bottom = 6.dp)) {
                            Text(
                                text = lang.name,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorTextDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            // Row of teal small dots representing proficiency level
                            Row {
                                for (i in 1..5) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .size(5.dp)
                                            .background(
                                                color = if (i <= lang.level) tealAccent else Color.LightGray,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Awards/Honors (الجوائز والمميزات)
                if (cv.additionalInfo.isNotEmpty()) {
                    ModernHeaderTitle("الجوائز والمشاركات")
                    Spacer(modifier = Modifier.height(8.dp))
                    cv.additionalInfo.forEach { info ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp, end = 6.dp)
                                    .size(3.5.dp)
                                    .background(tealAccent, RoundedCornerShape(1.dp))
                            )
                            Text(
                                text = info,
                                fontSize = 8.5.sp,
                                color = ColorTextDark,
                                lineHeight = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernHeaderTitle(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F1E36)
    )
    Spacer(modifier = Modifier.height(2.dp))
    Box(
        modifier = Modifier
            .width(24.dp)
            .height(2.dp)
            .background(Color(0xFF0E828A))
    )
}

@Composable
fun ModernContactRow(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF0E828A),
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 8.5.sp,
            color = ColorTextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start
        )
    }
}


// ==========================================
// 3. TEMPLATE MINIMAL (JONATHAN PATTERSON STYLE - IMAGE 1)
// ==========================================
@Composable
fun MinimalTemplateView(cv: CvData) {
    val darkBlue = Color(0xFF102A45)
    val accentGold = Color(0xFFC4A054)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .widthIn(max = 600.dp)
            .heightIn(min = 720.dp)
    ) {
        // Styled Top Header Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Name & Title on Right (RTL)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = cv.name.ifEmpty { "الاسم الكامل هنا" },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = darkBlue,
                    letterSpacing = 1.sp
                )
                if (cv.jobTitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = cv.jobTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextDark
                    )
                }
            }

            // Right curve background with circle portrait overlapping
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(100.dp)
            ) {
                // Background dark crescent curve
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = darkBlue,
                        startAngle = -30f,
                        sweepAngle = 180f,
                        useCenter = true,
                        size = Size(size.width * 1.2f, size.height * 1.2f),
                        topLeft = Offset(-size.width * 0.1f, -size.height * 0.1f)
                    )
                }

                // Profile image circular frame
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .border(3.dp, Color.White, CircleShape)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!cv.imageUri.isNullOrEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(model = Uri.parse(cv.imageUri)),
                            contentDescription = "صورة شخصية",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFE0E0E0), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }
            }
        }

        // Two-Column Layout Below Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
        ) {
            // Right Side Sidebar (Solid Dark Blue card with rounded top corners) - 35% width
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp)
                    .background(darkBlue, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .padding(vertical = 16.dp, horizontal = 10.dp)
            ) {
                // 1. About Me (نبذة عني)
                Text(
                    text = "نبذة عني",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = cv.summary.ifEmpty { "الخلاصة المهنية هنا..." },
                    fontSize = 8.5.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 2. Contact Details
                Text(
                    text = "الاتصال",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (cv.phone.isNotEmpty()) {
                    PattersonContactItem(Icons.Default.Phone, cv.phone)
                }
                if (cv.email.isNotEmpty()) {
                    PattersonContactItem(Icons.Default.Email, cv.email)
                }
                if (cv.address.isNotEmpty()) {
                    PattersonContactItem(Icons.Default.LocationOn, cv.address)
                }
                if (cv.website.isNotEmpty()) {
                    PattersonContactItem(Icons.Default.Language, cv.website)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Skills (with nice bullet points)
                if (cv.skills.isNotEmpty()) {
                    Text(
                        text = "المهارات",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    cv.skills.forEach { skill ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(4.dp)
                                    .background(accentGold, CircleShape)
                            )
                            Text(
                                text = skill.name,
                                fontSize = 8.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Languages (with semi-circular / circular progress rings)
                if (cv.languages.isNotEmpty()) {
                    Text(
                        text = "اللغات",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        cv.languages.forEach { lang ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val percentage = when (lang.level) {
                                    1 -> 0.2f
                                    2 -> 0.4f
                                    3 -> 0.6f
                                    4 -> 0.8f
                                    else -> 1.0f
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(35.dp)
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawArc(
                                            color = Color(0x22FFFFFF),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 2.5.dp.toPx())
                                        )
                                        drawArc(
                                            color = accentGold,
                                            startAngle = -90f,
                                            sweepAngle = percentage * 360f,
                                            useCenter = false,
                                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = "${(percentage * 100).toInt()}%",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lang.name,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Left Side Column (Main Content: Experience & Education) - 65% width
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // 1. Experience Section
                if (cv.experience.isNotEmpty()) {
                    PattersonSectionHeader("الخبرات المهنية")
                    Spacer(modifier = Modifier.height(12.dp))
                    cv.experience.forEach { exp ->
                        Column(modifier = Modifier.padding(bottom = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = exp.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = darkBlue
                                )
                                Text(
                                    text = exp.duration,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorTextGray
                                )
                            }
                            Text(
                                text = exp.company,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentGold
                            )
                            if (exp.responsibilities.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                val bulletPoints = exp.responsibilities.split("\n")
                                bulletPoints.forEach { line ->
                                        if (line.trim().isNotEmpty()) {
                                            Row(
                                                modifier = Modifier.padding(top = 2.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text("• ", fontSize = 9.sp, color = darkBlue)
                                                Text(
                                                    text = line.trim(),
                                                    fontSize = 8.5.sp,
                                                    color = ColorTextDark,
                                                    lineHeight = 11.sp
                                                )
                                            }
                                        }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Education Section
                if (cv.education.isNotEmpty()) {
                    PattersonSectionHeader("التعليم")
                    Spacer(modifier = Modifier.height(12.dp))
                    cv.education.forEach { edu ->
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = edu.degree,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = darkBlue
                                )
                                Text(
                                    text = edu.gradYear,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorTextGray
                                )
                            }
                            Text(
                                text = edu.school,
                                fontSize = 9.sp,
                                color = ColorTextGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Additional Info
                if (cv.additionalInfo.isNotEmpty()) {
                    PattersonSectionHeader("المراجع والشهادات")
                    Spacer(modifier = Modifier.height(12.dp))
                    cv.additionalInfo.forEach { info ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp, end = 6.dp)
                                    .size(3.5.dp)
                                    .background(accentGold, CircleShape)
                            )
                            Text(
                                text = info,
                                fontSize = 9.sp,
                                color = ColorTextDark,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PattersonSectionHeader(title: String) {
    // Beautiful pill/capsule outline badge header
    Box(
        modifier = Modifier
            .border(1.2.dp, Color(0xFF102A45), RoundedCornerShape(50.dp))
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF102A45)
        )
    }
}

@Composable
fun PattersonContactItem(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFC4A054),
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 8.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}

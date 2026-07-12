package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.model.CvData
import com.example.model.CvEducation
import com.example.model.CvExperience
import com.example.model.CvLanguage
import com.example.model.CvSkill

// Colors matching the design
val BlueDark = Color(0xFF122a46)
val BlueHeaderBack = Color(0xFF1f4165)
val AccentGold = Color(0xFFc5a059)
val MainContentBg = Color(0xFFFAFAFA)
val TextDark = Color(0xFF333333)
val TextGray = Color(0xFF666666)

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
                "template_minimal" -> MinimalTemplateView(cv)
                "template_modern" -> ModernTemplateView(cv)
                else -> BlueTemplateView(cv) // template_blue is default
            }
        }
    }
}

// ==========================================
// 1. BLUE ELEGANT TEMPLATE (Attached Design)
// ==========================================
@Composable
fun BlueTemplateView(cv: CvData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MainContentBg)
            .widthIn(max = 600.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 720.dp)
        ) {
            // Main content (Left/65% of screen width)
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                // Name
                Text(
                    text = cv.name.ifEmpty { "الاسم الكامل" },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BlueDark,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Job Title
                if (cv.jobTitle.isNotEmpty()) {
                    Text(
                        text = cv.jobTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Summary
                if (cv.summary.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "“",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            text = cv.summary,
                            fontSize = 10.sp,
                            color = Color(0xFF555555),
                            lineHeight = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Education Section
                if (cv.education.isNotEmpty()) {
                    MainSectionHeader("المؤهل الدراسي", Icons.Default.School)
                    Spacer(modifier = Modifier.height(10.dp))
                    cv.education.forEach { edu ->
                        EducationRow(edu)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Experience Section
                if (cv.experience.isNotEmpty()) {
                    MainSectionHeader("الخبرات العملية", Icons.Default.Work)
                    Spacer(modifier = Modifier.height(10.dp))
                    cv.experience.forEach { exp ->
                        ExperienceRow(exp)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Additional Info
                if (cv.additionalInfo.isNotEmpty()) {
                    MainSectionHeader("المعلومات الإضافية", Icons.Default.Star)
                    Spacer(modifier = Modifier.height(10.dp))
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
                                    .background(AccentGold, CircleShape)
                            )
                            Text(
                                text = info,
                                fontSize = 10.sp,
                                color = TextDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Sidebar (Right/35% of screen width)
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .background(BlueDark)
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Picture Frame
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(85.dp)
                ) {
                    // Outer gold double borders
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.5.dp, AccentGold, CircleShape)
                            .padding(2.5.dp)
                            .border(1.dp, AccentGold, CircleShape)
                    )
                    
                    // Image or default placeholder icon
                    if (!cv.imageUri.isNullOrEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(model = Uri.parse(cv.imageUri)),
                            contentDescription = "صورة شخصية",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .background(Color.White, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Personal Info Header
                SidebarSectionHeader("المعلومات الشخصية", Icons.Default.Person)
                Spacer(modifier = Modifier.height(10.dp))

                // Contact details
                if (cv.phone.isNotEmpty()) {
                    SidebarContactItem(Icons.Default.Phone, cv.phone)
                }
                if (cv.email.isNotEmpty()) {
                    SidebarContactItem(Icons.Default.Email, cv.email)
                }
                if (cv.address.isNotEmpty()) {
                    SidebarContactItem(Icons.Default.LocationOn, cv.address)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Skills
                if (cv.skills.isNotEmpty()) {
                    SidebarSectionHeader("المهارات", Icons.Default.Settings)
                    Spacer(modifier = Modifier.height(10.dp))
                    cv.skills.forEach { skill ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp, end = 6.dp)
                                    .size(4.dp)
                                    .background(AccentGold, CircleShape)
                            )
                            Text(
                                text = skill.name,
                                fontSize = 9.sp,
                                color = Color.White,
                                lineHeight = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Languages
                if (cv.languages.isNotEmpty()) {
                    SidebarSectionHeader("اللغات", Icons.Default.Language)
                    Spacer(modifier = Modifier.height(10.dp))
                    cv.languages.forEach { lang ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = lang.name,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            if (lang.proficiency.isNotEmpty()) {
                                Text(
                                    text = lang.proficiency,
                                    fontSize = 7.5.sp,
                                    color = Color(0xFFB0C4DE)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            // Dots level representation
                            Row(
                                horizontalArrangement = Arrangement.Start
                            ) {
                                for (i in 1..5) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .size(5.dp)
                                            .background(
                                                color = if (i <= lang.level) AccentGold else Color(0xFF4F6B8C),
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Draw decorative bottom curves (Canvas)
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.65f)
                .height(30.dp)
        ) {
            val width = size.width
            val height = size.height

            val bluePath = Path().apply {
                moveTo(0f, height)
                lineTo(width, height)
                lineTo(width - 40f, height - 10f)
                lineTo(0f, height - 25f)
                close()
            }
            drawPath(bluePath, color = BlueDark)

            val goldPath = Path().apply {
                moveTo(0f, height - 25f)
                lineTo(width - 40f, height - 10f)
                lineTo(width - 32f, height - 10f)
                lineTo(0f, height - 29f)
                close()
            }
            drawPath(goldPath, color = AccentGold)
        }
    }
}

@Composable
fun SidebarSectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .background(BlueHeaderBack, RoundedCornerShape(4.dp))
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SidebarContactItem(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AccentGold,
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 8.5.sp,
            color = Color.White,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MainSectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(BlueDark)
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun EducationRow(edu: CvEducation) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Decorative left timeline dot and line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .border(1.5.dp, AccentGold, CircleShape)
                    .padding(1.5.dp)
                    .background(BlueDark, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(35.dp)
                    .background(Color.LightGray)
            )
        }

        // Edu content table style
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("الشهادة:", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.width(65.dp))
                Text(edu.degree, fontSize = 9.5.sp, fontWeight = FontWeight.Normal, color = TextDark)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
                Text("المؤسسة:", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.width(65.dp))
                Text(edu.school, fontSize = 9.5.sp, fontWeight = FontWeight.Normal, color = TextDark)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
                Text("سنة التخرج:", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.width(65.dp))
                Text(edu.gradYear, fontSize = 9.5.sp, fontWeight = FontWeight.Normal, color = TextDark)
            }
        }
    }
}

@Composable
fun ExperienceRow(exp: CvExperience) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Decorative left timeline dot and line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .border(1.5.dp, AccentGold, CircleShape)
                    .padding(1.5.dp)
                    .background(BlueDark, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(90.dp)
                    .background(Color.LightGray)
            )
        }

        // Experience details
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("الوظيفة:", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.width(75.dp))
                Text(exp.title, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
                Text("مكان العمل:", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.width(75.dp))
                Text(exp.company, fontSize = 9.5.sp, fontWeight = FontWeight.Normal, color = TextDark)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
                Text("مدة العمل:", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray, modifier = Modifier.width(75.dp))
                Text(exp.duration, fontSize = 9.5.sp, fontWeight = FontWeight.Normal, color = TextDark)
            }

            if (exp.responsibilities.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("المهام والمسؤوليات:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextGray)
                val respLines = exp.responsibilities.split("\n")
                respLines.forEach { line ->
                    if (line.trim().isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, start = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp, end = 6.dp)
                                    .size(3.dp)
                                    .background(BlueDark, CircleShape)
                            )
                            Text(
                                text = line.trim(),
                                fontSize = 8.5.sp,
                                color = TextDark,
                                lineHeight = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. MINIMALIST TEMPLATE (Classic Professional)
// ==========================================
@Composable
fun MinimalTemplateView(cv: CvData) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(24.dp)
            .widthIn(max = 600.dp)
            .heightIn(min = 720.dp)
    ) {
        // Center aligned Header
        Text(
            text = cv.name.ifEmpty { "الاسم الكامل" },
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        if (cv.jobTitle.isNotEmpty()) {
            Text(
                text = cv.jobTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF444444),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Contact Row
        val contactList = mutableListOf<String>()
        if (cv.phone.isNotEmpty()) contactList.add(cv.phone)
        if (cv.email.isNotEmpty()) contactList.add(cv.email)
        if (cv.address.isNotEmpty()) contactList.add(cv.address)
        
        if (contactList.isNotEmpty()) {
            Text(
                text = contactList.joinToString("   |   "),
                fontSize = 9.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFFE0E0E0))
        Spacer(modifier = Modifier.height(16.dp))

        // Professional Summary
        if (cv.summary.isNotEmpty()) {
            MinimalSectionHeader("الخلاصة المهنية")
            Text(
                text = cv.summary,
                fontSize = 10.sp,
                color = Color(0xFF333333),
                lineHeight = 15.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Education
        if (cv.education.isNotEmpty()) {
            MinimalSectionHeader("المؤهلات العلمية")
            cv.education.forEach { edu ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${edu.degree} - ${edu.school}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    Text(
                        text = edu.gradYear,
                        fontSize = 10.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Experience
        if (cv.experience.isNotEmpty()) {
            MinimalSectionHeader("الخبرات المهنية")
            cv.experience.forEach { exp ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${exp.title}  |  ${exp.company}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = exp.duration,
                            fontSize = 9.5.sp,
                            color = Color.DarkGray
                        )
                    }
                    if (exp.responsibilities.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        val lines = exp.responsibilities.split("\n")
                        lines.forEach { line ->
                            if (line.trim().isNotEmpty()) {
                                Row(modifier = Modifier.fillMaxWidth().padding(start = 6.dp, top = 2.dp)) {
                                    Text("• ", fontSize = 9.sp, color = Color.Black)
                                    Text(line.trim(), fontSize = 9.sp, color = Color(0xFF333333), lineHeight = 13.sp)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Skills
        if (cv.skills.isNotEmpty()) {
            MinimalSectionHeader("المهارات والقدرات")
            val skillsText = cv.skills.joinToString("   •   ") { it.name }
            Text(
                text = skillsText,
                fontSize = 9.5.sp,
                color = Color(0xFF333333),
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun MinimalSectionHeader(title: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(3.dp))
        HorizontalDivider(color = Color.Black, thickness = 1.dp)
        Spacer(modifier = Modifier.height(6.dp))
    }
}

// ==========================================
// 3. MODERN ACCENT TEMPLATE (Teal Modern Theme)
// ==========================================
@Composable
fun ModernTemplateView(cv: CvData) {
    val tealAccent = Color(0xFF008080)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(24.dp)
            .widthIn(max = 600.dp)
            .heightIn(min = 720.dp)
    ) {
        // Top Modern colored bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(tealAccent)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // Name
        Text(
            text = cv.name.ifEmpty { "الاسم الكامل" },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        // Job
        if (cv.jobTitle.isNotEmpty()) {
            Text(
                text = cv.jobTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = tealAccent,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Contact info in modern tag row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = mutableListOf<String>()
            if (cv.phone.isNotEmpty()) items.add(cv.phone)
            if (cv.email.isNotEmpty()) items.add(cv.email)
            if (cv.address.isNotEmpty()) items.add(cv.address)
            
            Text(
                text = items.joinToString("   •   "),
                fontSize = 9.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFFEEEEEE))
        Spacer(modifier = Modifier.height(16.dp))

        // Summary
        if (cv.summary.isNotEmpty()) {
            ModernSectionHeader("الملخص المهني", tealAccent)
            Text(
                text = cv.summary,
                fontSize = 10.sp,
                color = Color(0xFF333333),
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Experience
        if (cv.experience.isNotEmpty()) {
            ModernSectionHeader("الخبرة المهنية", tealAccent)
            cv.experience.forEach { exp ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    // Timeline indicator
                    Box(
                        modifier = Modifier
                            .padding(top = 5.dp, end = 10.dp)
                            .size(6.dp)
                            .background(tealAccent, CircleShape)
                    )
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${exp.title}  -  ${exp.company}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = exp.duration,
                                fontSize = 9.5.sp,
                                color = tealAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (exp.responsibilities.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            val lines = exp.responsibilities.split("\n")
                            lines.forEach { line ->
                                if (line.trim().isNotEmpty()) {
                                    Text(
                                        text = "- " + line.trim(),
                                        fontSize = 9.sp,
                                        color = Color(0xFF444444),
                                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Education
        if (cv.education.isNotEmpty()) {
            ModernSectionHeader("المؤهلات العلمية", tealAccent)
            cv.education.forEach { edu ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Box(
                        modifier = Modifier
                            .padding(top = 5.dp, end = 10.dp)
                            .size(6.dp)
                            .background(tealAccent, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${edu.degree}  -  ${edu.school}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = edu.gradYear,
                                fontSize = 9.5.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Skills
        if (cv.skills.isNotEmpty()) {
            ModernSectionHeader("المهارات الأساسية", tealAccent)
            val skillText = cv.skills.joinToString("   •   ") { it.name }
            Text(
                text = skillText,
                fontSize = 9.5.sp,
                color = Color(0xFF333333),
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun ModernSectionHeader(title: String, accentColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 12.dp)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
    }
}

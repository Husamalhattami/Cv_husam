package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CvData
import com.example.ui.components.CvTemplatePreview
import com.example.viewmodel.CvViewModel
import com.example.viewmodel.PdfExportState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    viewModel: CvViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cvState by viewModel.currentCv.collectAsState()
    val cv = cvState ?: return

    val exportState by viewModel.pdfExportState.collectAsState()

    val templates = listOf(
        TemplateOption("template_blue", "الأزرق الأنيق", "القالب المرفق بصحبة شريط جانبي وتفاصيل ذهبية"),
        TemplateOption("template_minimal", "الكلاسيكي البسيط", "تصميم أسود وأبيض رسمي ومباشر"),
        TemplateOption("template_modern", "العصري الحديث", "تصميم عصري مزود بخطوط زمنية وتفاصيل فيروزية")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("معاينة وتصدير السيرة الذاتية", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Export/Download Button
                    Button(
                        onClick = { viewModel.exportToPdf(context) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تحميل كملف PDF عالي الجودة", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Template Selector Area
            Text(
                text = "اختر قالب السيرة الذاتية:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Horizontal Template Chips list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                templates.forEach { option ->
                    val isSelected = cv.templateId == option.id
                    val imageRes = when (option.id) {
                        "template_blue" -> R.drawable.cv_template_blue
                        "template_minimal" -> R.drawable.cv_template_minimal
                        "template_modern" -> R.drawable.cv_template_modern
                        else -> R.drawable.cv_template_blue
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setTemplate(option.id) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // High quality thumbnail
                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = option.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = option.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Section Label for Preview
            Text(
                text = "معاينة السيرة المباشرة (تظهر التعديلات فوراً):",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Actual Composable CV Rendering
            CvTemplatePreview(
                cv = cv,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )
        }
    }

    // EXPORT PROGRESS OVERLAY
    if (exportState is PdfExportState.Exporting) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("جاري توليد ملف PDF فائق الجودة...", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("يتم تطبيق الألوان وتنسيق المقاييس والخطوط", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }

    // SUCCESS DIALOG
    if (exportState is PdfExportState.Success) {
        val success = exportState as PdfExportState.Success
        AlertDialog(
            onDismissRequest = { viewModel.resetExportState() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تم تصدير الـ PDF بنجاح!", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text("تم حفظ سيرتك الذاتية الاحترافية بجودة عالية في مجلد التنزيلات العام:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = success.fileName,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("يمكنك فتح الملف مباشرة أو مشاركته مع الآخرين أو جهات التوظيف الآن.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        openPdfFile(context, success.uri)
                    }
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("عرض الملف")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            sharePdfFile(context, success.uri, success.fileName)
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = { viewModel.resetExportState() }) {
                        Text("إغلاق")
                    }
                }
            }
        )
    }

    // ERROR DIALOG
    if (exportState is PdfExportState.Error) {
        val errorMsg = (exportState as PdfExportState.Error).message
        AlertDialog(
            onDismissRequest = { viewModel.resetExportState() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("فشل التصدير")
                }
            },
            text = { Text(errorMsg) },
            confirmButton = {
                Button(onClick = { viewModel.resetExportState() }) {
                    Text("حسناً")
                }
            }
        )
    }
}

data class TemplateOption(
    val id: String,
    val name: String,
    val description: String
)

// ==========================================
// VIEW / INTENT SHARE HELPERS
// ==========================================
private fun openPdfFile(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "افتح ملف الـ PDF"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun sharePdfFile(context: Context, uri: Uri, title: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "شارك السيرة الذاتية"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

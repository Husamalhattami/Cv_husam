package com.example.ui.screens

import android.content.Context
import android.net.Uri
import java.io.InputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.model.CvData
import com.example.model.CvEducation
import com.example.model.CvExperience
import com.example.model.CvLanguage
import com.example.model.CvSkill
import com.example.ui.components.CvTemplatePreview
import com.example.viewmodel.CvViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: CvViewModel,
    onBack: () -> Unit,
    onNavigateToPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cvState by viewModel.currentCv.collectAsState()
    val cv = cvState ?: return

    var activeTab by remember { mutableIntStateOf(0) }
    val tabsList = listOf("الحساب", "التعليم", "الخبرة", "المهارات", "اللغات", "إضافي")

    // Layout configuration: side-by-side on wide screens (tablets), tabbed on phones
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 800.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "تعديل البيانات: ${cv.title}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    },
                    actions = {
                        // Preview Button for Phone users
                        if (!isWideScreen) {
                            Button(
                                onClick = onNavigateToPreview,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("المعاينة والتصدير", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // FORM EDITOR COLUMN (Appears on left, or fills screen)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp)
                ) {
                    // Category Selection Chips
                    ScrollableTabRow(
                        selectedTabIndex = activeTab,
                        edgePadding = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tabsList.forEachIndexed { index, title ->
                            Tab(
                                selected = activeTab == index,
                                onClick = { activeTab = index },
                                text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Active Tab Content
                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            0 -> PersonalInfoTab(cv, viewModel, context)
                            1 -> EducationTab(cv, viewModel)
                            2 -> ExperienceTab(cv, viewModel)
                            3 -> SkillsTab(cv, viewModel)
                            4 -> LanguagesTab(cv, viewModel)
                            5 -> AdditionalInfoTab(cv, viewModel)
                        }
                    }
                }

                // SIDE-BY-SIDE PREVIEW COLUMN (Only on Wide Screens / Tablets)
                if (isWideScreen) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "المعاينة المباشرة (تعديل فوري)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Button(onClick = onNavigateToPreview) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تصدير PDF", fontSize = 12.sp)
                                }
                            }
                            
                            // Interactive Preview inside Scrollable Container
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                CvTemplatePreview(
                                    cv = cv,
                                    modifier = Modifier.padding(bottom = 32.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. PERSONAL INFO TAB
// ==========================================
@Composable
fun PersonalInfoTab(cv: CvData, viewModel: CvViewModel, context: Context) {
    var name by remember(cv.name) { mutableStateOf(cv.name) }
    var jobTitle by remember(cv.jobTitle) { mutableStateOf(cv.jobTitle) }
    var summary by remember(cv.summary) { mutableStateOf(cv.summary) }
    var phone by remember(cv.phone) { mutableStateOf(cv.phone) }
    var email by remember(cv.email) { mutableStateOf(cv.email) }
    var address by remember(cv.address) { mutableStateOf(cv.address) }
    var website by remember(cv.website) { mutableStateOf(cv.website) }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val localUri = copyUriToInternalStorage(context, uri)
            viewModel.updatePersonalInfo(
                name = name, jobTitle = jobTitle, summary = summary,
                phone = phone, email = email, address = address, website = website,
                imageUri = localUri?.toString()
            )
        }
    }

    // Debounced or direct saver helper
    fun savePersonalInfoChanges() {
        viewModel.updatePersonalInfo(
            name = name, jobTitle = jobTitle, summary = summary,
            phone = phone, email = email, address = address, website = website,
            imageUri = cv.imageUri
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile picture circle
        Box(
            modifier = Modifier
                .size(100.dp)
                .clickable {
                    photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
        ) {
            if (!cv.imageUri.isNullOrEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(model = Uri.parse(cv.imageUri)),
                    contentDescription = "الصورة الشخصية",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("أضف صورة", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; savePersonalInfoChanges() },
            label = { Text("الاسم الكامل") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = jobTitle,
            onValueChange = { jobTitle = it; savePersonalInfoChanges() },
            label = { Text("المسمى الوظيفي") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = summary,
            onValueChange = { summary = it; savePersonalInfoChanges() },
            label = { Text("نبذة مختصرة / الملخص المهني") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("معلومات الاتصال والموقع", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it; savePersonalInfoChanges() },
            label = { Text("رقم الهاتف") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; savePersonalInfoChanges() },
            label = { Text("البريد الإلكتروني") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = address,
            onValueChange = { address = it; savePersonalInfoChanges() },
            label = { Text("العنوان / مكان الإقامة") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = website,
            onValueChange = { website = it; savePersonalInfoChanges() },
            label = { Text("الموقع الإلكتروني / رابط لينكد إن") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ==========================================
// 2. EDUCATION TAB
// ==========================================
@Composable
fun EducationTab(cv: CvData, viewModel: CvViewModel) {
    val educationList = remember(cv.education) { cv.education.toMutableStateList() }

    fun saveChanges() {
        viewModel.updateEducationList(educationList.toList())
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Button(
            onClick = {
                educationList.add(CvEducation(degree = "الدرجة العلمية", school = "المؤسسة التعليمية", gradYear = "سنة التخرج"))
                saveChanges()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.School, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("إضافة مؤهل دراسي جديد")
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(educationList) { index, edu ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("المؤهل #${index + 1}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            IconButton(
                                onClick = {
                                    educationList.removeAt(index)
                                    saveChanges()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = edu.degree,
                            onValueChange = {
                                educationList[index] = edu.copy(degree = it)
                                saveChanges()
                            },
                            label = { Text("المؤهل / الشهادة (مثال: بكالوريوس مبيعات)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = edu.school,
                            onValueChange = {
                                educationList[index] = edu.copy(school = it)
                                saveChanges()
                            },
                            label = { Text("اسم المدرسة / الكلية / الجامعة") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = edu.gradYear,
                            onValueChange = {
                                educationList[index] = edu.copy(gradYear = it)
                                saveChanges()
                            },
                            label = { Text("سنة التخرج") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. EXPERIENCE TAB
// ==========================================
@Composable
fun ExperienceTab(cv: CvData, viewModel: CvViewModel) {
    val experienceList = remember(cv.experience) { cv.experience.toMutableStateList() }

    fun saveChanges() {
        viewModel.updateExperienceList(experienceList.toList())
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Button(
            onClick = {
                experienceList.add(CvExperience(title = "المسمى الوظيفي", company = "اسم الجهة المشغلة", duration = "من تاريخ - إلى تاريخ", responsibilities = ""))
                saveChanges()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Work, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("إضافة خبرة عملية جديدة")
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(experienceList) { index, exp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الخبرة #${index + 1}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            IconButton(
                                onClick = {
                                    experienceList.removeAt(index)
                                    saveChanges()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = exp.title,
                            onValueChange = {
                                experienceList[index] = exp.copy(title = it)
                                saveChanges()
                            },
                            label = { Text("المسمى الوظيفي (مثال: مسؤول مبيعات)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = exp.company,
                            onValueChange = {
                                experienceList[index] = exp.copy(company = it)
                                saveChanges()
                            },
                            label = { Text("جهة أو مكان العمل") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = exp.duration,
                            onValueChange = {
                                experienceList[index] = exp.copy(duration = it)
                                saveChanges()
                            },
                            label = { Text("مدة العمل (مثال: 2021 - حتى الآن)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = exp.responsibilities,
                            onValueChange = {
                                experienceList[index] = exp.copy(responsibilities = it)
                                saveChanges()
                            },
                            label = { Text("المهام والمسؤوليات (كل سطر يمثل نقطة)") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. SKILLS TAB
// ==========================================
@Composable
fun SkillsTab(cv: CvData, viewModel: CvViewModel) {
    val skillsList = remember(cv.skills) { cv.skills.toMutableStateList() }
    var newSkillName by remember { mutableStateOf("") }

    fun saveChanges() {
        viewModel.updateSkillsList(skillsList.toList())
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newSkillName,
                onValueChange = { newSkillName = it },
                label = { Text("أضف مهارة جديدة (مثال: قيادة الفريق)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (newSkillName.isNotBlank()) {
                        skillsList.add(CvSkill(name = newSkillName.trim()))
                        newSkillName = ""
                        saveChanges()
                    }
                },
                modifier = Modifier.height(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("المهارات المضافة (${skillsList.size}):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(skillsList) { index, skill ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(skill.name, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                skillsList.removeAt(index)
                                saveChanges()
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. LANGUAGES TAB
// ==========================================
@Composable
fun LanguagesTab(cv: CvData, viewModel: CvViewModel) {
    val languagesList = remember(cv.languages) { cv.languages.toMutableStateList() }
    
    var newLangName by remember { mutableStateOf("") }
    var newLangProficiency by remember { mutableStateOf("اللغة الأم") }
    var newLangLevel by remember { mutableIntStateOf(5) }

    fun saveChanges() {
        viewModel.updateLanguagesList(languagesList.toList())
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("إضافة لغة جديدة", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = newLangName,
                    onValueChange = { newLangName = it },
                    label = { Text("اسم اللغة (مثال: الإنجليزية)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = newLangProficiency,
                    onValueChange = { newLangProficiency = it },
                    label = { Text("مستوى الإتقان (مثال: ممتاز، متوسط)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("تقييم الإتقان (1-5 نقاط):", fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Slider(
                        value = newLangLevel.toFloat(),
                        onValueChange = { newLangLevel = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3,
                        modifier = Modifier.width(140.dp)
                    )
                    Text("$newLangLevel/5", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Button(
                    onClick = {
                        if (newLangName.isNotBlank()) {
                            languagesList.add(
                                CvLanguage(
                                    name = newLangName.trim(),
                                    proficiency = newLangProficiency.trim(),
                                    level = newLangLevel
                                )
                            )
                            newLangName = ""
                            newLangProficiency = "ممتاز"
                            newLangLevel = 5
                            saveChanges()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Language, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إضافة اللغة")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("اللغات المضافة:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(languagesList) { index, lang ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lang.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${lang.proficiency}  |  التقييم: ${lang.level}/5", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        }
                        IconButton(
                            onClick = {
                                languagesList.removeAt(index)
                                saveChanges()
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. ADDITIONAL INFO TAB
// ==========================================
@Composable
fun AdditionalInfoTab(cv: CvData, viewModel: CvViewModel) {
    val infoList = remember(cv.additionalInfo) { cv.additionalInfo.toMutableStateList() }
    var newItemText by remember { mutableStateOf("") }

    fun saveChanges() {
        viewModel.updateAdditionalInfoList(infoList.toList())
    }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newItemText,
                onValueChange = { newItemText = it },
                label = { Text("أضف ميزة / بند إضافي (مثال: رخصة قيادة عمومية)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (newItemText.isNotBlank()) {
                        infoList.add(newItemText.trim())
                        newItemText = ""
                        saveChanges()
                    }
                },
                modifier = Modifier.height(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("البنود المضافة (${infoList.size}):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(infoList) { index, info ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(info, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                infoList.removeAt(index)
                                saveChanges()
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// LOCAL STORAGE IMAGE SAVER HELPER
// ==========================================
private fun copyUriToInternalStorage(context: Context, uri: Uri): Uri? {
    return try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        if (inputStream != null) {
            val file = File(context.filesDir, "profile_pic_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(file)
        } else {
            null
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

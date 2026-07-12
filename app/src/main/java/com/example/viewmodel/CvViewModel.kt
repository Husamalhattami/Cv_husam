package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CvDatabase
import com.example.data.CvRepository
import com.example.model.CvData
import com.example.model.CvEducation
import com.example.model.CvExperience
import com.example.model.CvLanguage
import com.example.model.CvSkill
import com.example.pdf.PdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface PdfExportState {
    object Idle : PdfExportState
    object Exporting : PdfExportState
    data class Success(val uri: Uri, val fileName: String) : PdfExportState
    data class Error(val message: String) : PdfExportState
}

class CvViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CvRepository
    
    // UI state for the list of saved CVs
    val allCvs: StateFlow<List<CvData>>

    // The CV currently being edited/previewed
    private val _currentCv = MutableStateFlow<CvData?>(null)
    val currentCv: StateFlow<CvData?> = _currentCv.asStateFlow()

    // Export state
    private val _pdfExportState = MutableStateFlow<PdfExportState>(PdfExportState.Idle)
    val pdfExportState: StateFlow<PdfExportState> = _pdfExportState.asStateFlow()

    init {
        val database = CvDatabase.getDatabase(application)
        repository = CvRepository(database.cvDao())
        
        allCvs = repository.allCvs
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // On first initialization, if no CVs exist, insert the sample CV automatically
        viewModelScope.launch {
            allCvs.first { true } // wait for first emission
            if (allCvs.value.isEmpty()) {
                val sample = CvData.createSampleCv()
                repository.saveCv(sample)
            }
        }
    }

    fun selectCv(cv: CvData) {
        _currentCv.value = cv
    }

    fun clearCurrentCv() {
        _currentCv.value = null
        _pdfExportState.value = PdfExportState.Idle
    }

    fun createNewCv(title: String = "سيرة ذاتية جديدة") {
        val newCv = CvData(
            title = title,
            name = "الاسم الكامل",
            jobTitle = "المسمى الوظيفي",
            templateId = "template_blue"
        )
        viewModelScope.launch {
            val newId = repository.saveCv(newCv)
            val insertedCv = repository.getCvById(newId)
            _currentCv.value = insertedCv
        }
    }

    fun duplicateCv(cv: CvData) {
        viewModelScope.launch {
            val duplicated = cv.copy(
                id = 0, // Reset for auto-increment
                title = "${cv.title} (نسخة)",
                lastModified = System.currentTimeMillis()
            )
            repository.saveCv(duplicated)
        }
    }

    fun deleteCv(id: Long) {
        viewModelScope.launch {
            repository.deleteCvById(id)
            if (_currentCv.value?.id == id) {
                _currentCv.value = null
            }
        }
    }

    fun updateCurrentCv(updated: CvData) {
        _currentCv.value = updated
        // Auto-save changes to Room on editing
        viewModelScope.launch {
            repository.saveCv(updated)
        }
    }

    // Helper functions to easily modify nested lists
    fun updatePersonalInfo(
        name: String,
        jobTitle: String,
        summary: String,
        phone: String,
        email: String,
        address: String,
        website: String,
        imageUri: String?
    ) {
        _currentCv.value?.let { current ->
            val updated = current.copy(
                name = name,
                jobTitle = jobTitle,
                summary = summary,
                phone = phone,
                email = email,
                address = address,
                website = website,
                imageUri = imageUri
            )
            updateCurrentCv(updated)
        }
    }

    fun updateEducationList(list: List<CvEducation>) {
        _currentCv.value?.let { current ->
            updateCurrentCv(current.copy(education = list))
        }
    }

    fun updateExperienceList(list: List<CvExperience>) {
        _currentCv.value?.let { current ->
            updateCurrentCv(current.copy(experience = list))
        }
    }

    fun updateSkillsList(list: List<CvSkill>) {
        _currentCv.value?.let { current ->
            updateCurrentCv(current.copy(skills = list))
        }
    }

    fun updateLanguagesList(list: List<CvLanguage>) {
        _currentCv.value?.let { current ->
            updateCurrentCv(current.copy(languages = list))
        }
    }

    fun updateAdditionalInfoList(list: List<String>) {
        _currentCv.value?.let { current ->
            updateCurrentCv(current.copy(additionalInfo = list))
        }
    }

    fun setTemplate(templateId: String) {
        _currentCv.value?.let { current ->
            updateCurrentCv(current.copy(templateId = templateId))
        }
    }

    fun resetExportState() {
        _pdfExportState.value = PdfExportState.Idle
    }

    fun exportToPdf(context: Context) {
        val cv = _currentCv.value ?: return
        _pdfExportState.value = PdfExportState.Exporting

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. Generate local PDF file
                val cacheFile = PdfGenerator.generateCvPdf(context, cv)
                if (cacheFile != null && cacheFile.exists()) {
                    // 2. Save it to Downloads
                    val displayName = "CV_${cv.name.replace(" ", "_")}_${System.currentTimeMillis() / 1000}.pdf"
                    val publicUri = PdfGenerator.saveToDownloads(context, cacheFile, displayName)
                    
                    withContext(Dispatchers.Main) {
                        if (publicUri != null) {
                            _pdfExportState.value = PdfExportState.Success(publicUri, displayName)
                        } else {
                            _pdfExportState.value = PdfExportState.Error("فشل حفظ الملف في المجلد العام Downloads")
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _pdfExportState.value = PdfExportState.Error("فشل إنشاء ملف الـ PDF")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    _pdfExportState.value = PdfExportState.Error(e.localizedMessage ?: "حدث خطأ غير متوقع أثناء التصدير")
                }
            }
        }
    }
}

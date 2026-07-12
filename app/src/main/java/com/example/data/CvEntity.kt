package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.CvData

@Entity(tableName = "cvs")
data class CvEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val name: String,
    val jobTitle: String,
    val summary: String,
    val phone: String,
    val email: String,
    val address: String,
    val website: String,
    val imageUri: String?,
    val templateId: String,
    val educationJson: String,
    val experienceJson: String,
    val skillsJson: String,
    val languagesJson: String,
    val additionalInfoJson: String,
    val lastModified: Long
) {
    fun toCvData(): CvData {
        return CvData(
            id = id,
            title = title,
            name = name,
            jobTitle = jobTitle,
            summary = summary,
            phone = phone,
            email = email,
            address = address,
            website = website,
            imageUri = imageUri,
            templateId = templateId,
            education = CvData.deserializeEducation(educationJson),
            experience = CvData.deserializeExperience(experienceJson),
            skills = CvData.deserializeSkills(skillsJson),
            languages = CvData.deserializeLanguages(languagesJson),
            additionalInfo = CvData.deserializeAdditional(additionalInfoJson),
            lastModified = lastModified
        )
    }

    companion object {
        fun fromCvData(data: CvData): CvEntity {
            return CvEntity(
                id = data.id,
                title = data.title,
                name = data.name,
                jobTitle = data.jobTitle,
                summary = data.summary,
                phone = data.phone,
                email = data.email,
                address = data.address,
                website = data.website,
                imageUri = data.imageUri,
                templateId = data.templateId,
                educationJson = CvData.serializeEducation(data.education),
                experienceJson = CvData.serializeExperience(data.experience),
                skillsJson = CvData.serializeSkills(data.skills),
                languagesJson = CvData.serializeLanguages(data.languages),
                additionalInfoJson = CvData.serializeAdditional(data.additionalInfo),
                lastModified = data.lastModified
            )
        }
    }
}

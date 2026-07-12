package com.example.data

import com.example.model.CvData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CvRepository(private val cvDao: CvDao) {
    val allCvs: Flow<List<CvData>> = cvDao.getAllCvs().map { entities ->
        entities.map { it.toCvData() }
    }

    suspend fun getCvById(id: Long): CvData? {
        return cvDao.getCvById(id)?.toCvData()
    }

    suspend fun saveCv(cv: CvData): Long {
        // Automatically update the modified timestamp on save
        val entity = CvEntity.fromCvData(cv.copy(lastModified = System.currentTimeMillis()))
        return cvDao.insertCv(entity)
    }

    suspend fun deleteCvById(id: Long) {
        cvDao.deleteCvById(id)
    }
}

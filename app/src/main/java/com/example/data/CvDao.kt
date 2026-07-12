package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CvDao {
    @Query("SELECT * FROM cvs ORDER BY lastModified DESC")
    fun getAllCvs(): Flow<List<CvEntity>>

    @Query("SELECT * FROM cvs WHERE id = :id")
    suspend fun getCvById(id: Long): CvEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCv(cv: CvEntity): Long

    @Query("DELETE FROM cvs WHERE id = :id")
    suspend fun deleteCvById(id: Long)
}

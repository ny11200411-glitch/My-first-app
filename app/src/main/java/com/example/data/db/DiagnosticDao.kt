package com.example.data.db

import androidx.room.*
import com.example.data.model.DiagnosticRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosticDao {
    @Query("SELECT * FROM diagnostic_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<DiagnosticRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DiagnosticRecord): Long

    @Delete
    suspend fun deleteRecord(record: DiagnosticRecord)

    @Query("DELETE FROM diagnostic_records WHERE id = :id")
    suspend fun deleteRecordById(id: Int)

    @Query("DELETE FROM diagnostic_records")
    suspend fun clearAllRecords()
}

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diagnostic_records")
data class DiagnosticRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val age: Int,
    val gender: String,
    val symptoms: String, // Comma-separated list of symptoms
    val predictedCondition: String,
    val confidence: Int,
    val severity: String, // "Low", "Medium", "High", "Emergency"
    val description: String,
    val predictionJson: String // Serialized GeminiDiseasePrediction JSON
)

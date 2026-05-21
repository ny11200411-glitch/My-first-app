package com.example.data.api

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiSystemInstruction? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiSystemInstruction(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

/**
 * Structured content returned by Gemini for disease prediction.
 */
@JsonClass(generateAdapter = true)
data class GeminiDiseasePrediction(
    val condition: String,
    val confidence: Int,
    val severity: String, // "Low", "Medium", "High", "Emergency"
    val description: String,
    val standardSymptoms: List<String>,
    val matchedSymptoms: List<String>,
    val medicalTips: List<String>,
    val recommendedSpecialist: String,
    val lifestyleSuggestions: List<String>,
    val urgencyMessage: String,
    val disclaimer: String
)

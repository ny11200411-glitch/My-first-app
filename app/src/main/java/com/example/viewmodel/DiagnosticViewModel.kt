package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.GeminiDiseasePrediction
import com.example.data.api.RetrofitClient
import com.example.data.db.AppDatabase
import com.example.data.model.DiagnosticRecord
import com.example.data.repository.DiagnosticRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    Dashboard,
    Form,
    Result
}

sealed interface PredictState {
    object Idle : PredictState
    object Loading : PredictState
    data class Success(val prediction: GeminiDiseasePrediction) : PredictState
    data class Error(val message: String) : PredictState
}

class DiagnosticViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DiagnosticRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DiagnosticRepository(database.diagnosticDao())
    }

    // List of historic diagnostic records
    val historyRecords: StateFlow<List<DiagnosticRecord>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Navigation state
    private val _currentScreen = MutableStateFlow(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Prediction state
    private val _predictState = MutableStateFlow<PredictState>(PredictState.Idle)
    val predictState: StateFlow<PredictState> = _predictState.asStateFlow()

    // Active form inputs
    val ageInput = MutableStateFlow(28)
    val genderInput = MutableStateFlow("Male")
    val selectedSymptoms = MutableStateFlow<Set<String>>(emptySet())
    val customSymptomInput = MutableStateFlow("")
    val selectedMedicalTags = MutableStateFlow<Set<String>>(emptySet())

    // Currently viewed detailed prediction from history (allows viewing old results)
    private val _viewedPrediction = MutableStateFlow<GeminiDiseasePrediction?>(null)
    val viewedPrediction: StateFlow<GeminiDiseasePrediction?> = _viewedPrediction.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun setAge(age: Int) {
        ageInput.value = age.coerceIn(1, 120)
    }

    fun setGender(gender: String) {
        genderInput.value = gender
    }

    fun toggleSymptom(symptom: String) {
        val currentSet = selectedSymptoms.value
        selectedSymptoms.value = if (currentSet.contains(symptom)) {
            currentSet - symptom
        } else {
            currentSet + symptom
        }
    }

    fun toggleMedicalTag(tag: String) {
        val currentSet = selectedMedicalTags.value
        selectedMedicalTags.value = if (currentSet.contains(tag)) {
            currentSet - tag
        } else {
            currentSet + tag
        }
    }

    fun resetForm() {
        ageInput.value = 28
        genderInput.value = "Male"
        selectedSymptoms.value = emptySet()
        customSymptomInput.value = ""
        selectedMedicalTags.value = emptySet()
        _predictState.value = PredictState.Idle
        _viewedPrediction.value = null
    }

    /**
     * Launch prediction using symptoms and credentials gathered from inputs.
     */
    fun performDiagnosticAssessment() {
        val key = BuildConfig.GEMINI_API_KEY
        if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
            _predictState.value = PredictState.Error(
                "API Key is missing or invalid. Please configure GEMINI_API_KEY in the Google AI Studio Secrets Panel."
            )
            navigateTo(Screen.Result)
            return
        }

        viewModelScope.launch {
            _predictState.value = PredictState.Loading
            navigateTo(Screen.Result)

            // Gather all user's symptoms
            val baseSymptoms = selectedSymptoms.value.toList()
            val custom = customSymptomInput.value.trim()
            val finalSymptomsList = if (custom.isNotEmpty()) {
                baseSymptoms + custom
            } else {
                baseSymptoms
            }

            if (finalSymptomsList.isEmpty()) {
                _predictState.value = PredictState.Error("Please select or enter at least one symptom.")
                return@launch
            }

            val symptomsString = finalSymptomsList.joinToString(", ")
            val tagsString = selectedMedicalTags.value.joinToString(", ")

            val result = repository.predictDisease(
                apiKey = key,
                age = ageInput.value,
                gender = genderInput.value,
                symptoms = symptomsString,
                tags = tagsString.ifEmpty { "None reported" }
            )

            if (result != null) {
                _predictState.value = PredictState.Success(result)
                _viewedPrediction.value = result

                // Save to Room DB history automatically
                saveRecordToHistory(result, symptomsString)
            } else {
                _predictState.value = PredictState.Error(
                    "Network error or unable to parse diagnosis. Please try again or check your clinical internet connection."
                )
            }
        }
    }

    /**
     * View a saved record in the Result details view.
     */
    fun viewSavedRecord(record: DiagnosticRecord) {
        try {
            val parsed = RetrofitClient.parsePrediction(record.predictionJson)
            if (parsed != null) {
                _viewedPrediction.value = parsed
                _predictState.value = PredictState.Success(parsed)
                navigateTo(Screen.Result)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deleteRecord(recordId: Int) {
        viewModelScope.launch {
            repository.deleteRecordById(recordId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllRecords()
        }
    }

    private suspend fun saveRecordToHistory(prediction: GeminiDiseasePrediction, symptomsStr: String) {
        try {
            val jsonStr = RetrofitClient.predictionToJson(prediction) ?: ""

            val record = DiagnosticRecord(
                age = ageInput.value,
                gender = genderInput.value,
                symptoms = symptomsStr,
                predictedCondition = prediction.condition,
                confidence = prediction.confidence,
                severity = prediction.severity,
                description = prediction.description,
                predictionJson = jsonStr
            )
            repository.insertRecord(record)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

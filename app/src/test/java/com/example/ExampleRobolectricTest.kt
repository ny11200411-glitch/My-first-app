package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.api.GeminiDiseasePrediction
import com.example.data.api.RetrofitClient
import com.example.data.db.AppDatabase
import com.example.data.model.DiagnosticRecord
import com.example.viewmodel.DiagnosticViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.test.core.app.ActivityScenario

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `test main activity matches compose lifecycle and launches without crash`() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      assertNotNull(scenario)
    }
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Health hamper", appName)
  }

  @Test
  fun `viewmodel state and navigation test`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = DiagnosticViewModel(context as android.app.Application)
    
    // Initial State Check
    assertEquals(Screen.Dashboard, viewModel.currentScreen.value)
    assertEquals(28, viewModel.ageInput.value)
    assertEquals("Male", viewModel.genderInput.value)
    
    // Test Navigation Flow
    viewModel.navigateTo(Screen.Form)
    assertEquals(Screen.Form, viewModel.currentScreen.value)
    
    // Test Form input changes
    viewModel.setAge(45)
    viewModel.setGender("Female")
    viewModel.toggleSymptom("Fever")
    viewModel.toggleMedicalTag("High Blood Pressure")
    
    assertEquals(45, viewModel.ageInput.value)
    assertEquals("Female", viewModel.genderInput.value)
    assert(viewModel.selectedSymptoms.value.contains("Fever"))
    assert(viewModel.selectedMedicalTags.value.contains("High Blood Pressure"))
    
    // Test Resets
    viewModel.resetForm()
    assertEquals(28, viewModel.ageInput.value)
    assertEquals("Male", viewModel.genderInput.value)
    assert(viewModel.selectedSymptoms.value.isEmpty())
  }

  @Test
  fun `test database operations`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = AppDatabase.getDatabase(context)
    val dao = database.diagnosticDao()

    // Clear record database
    dao.clearAllRecords()

    val testPrediction = GeminiDiseasePrediction(
      condition = "Migraine",
      confidence = 85,
      severity = "Medium",
      description = "Severe throbbing headache",
      standardSymptoms = listOf("Headache", "Nausea"),
      matchedSymptoms = listOf("Headache"),
      medicalTips = listOf("Rest in dark room"),
      recommendedSpecialist = "Neurologist",
      lifestyleSuggestions = listOf("Reduce caffeine"),
      urgencyMessage = "Take meds",
      disclaimer = "AI Triage only"
    )

    val jsonPayload = RetrofitClient.predictionToJson(testPrediction) ?: ""

    val record = DiagnosticRecord(
      age = 30,
      gender = "Female",
      symptoms = "Headache",
      predictedCondition = "Migraine",
      confidence = 85,
      severity = "Medium",
      description = "Severe throbbing headache",
      predictionJson = jsonPayload
    )

    val insertedId = dao.insertRecord(record)
    assert(insertedId > 0)

    val allRecords = dao.getAllRecords().first()
    assertEquals(1, allRecords.size)
    assertEquals("Migraine", allRecords[0].predictedCondition)
    assertEquals("Female", allRecords[0].gender)
    assertEquals(jsonPayload, allRecords[0].predictionJson)

    // Clean up
    dao.deleteRecordById(allRecords[0].id)
    val afterDelete = dao.getAllRecords().first()
    assertEquals(0, afterDelete.size)
  }
}


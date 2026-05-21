package com.example

import com.example.data.api.GeminiDiseasePrediction
import com.example.data.api.RetrofitClient
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testMoshiInitializationAndParsing() {
    val samplePrediction = GeminiDiseasePrediction(
      condition = "Influenza",
      confidence = 90,
      severity = "Medium",
      description = "A common respiratory infection",
      standardSymptoms = listOf("Fever", "Chills"),
      matchedSymptoms = listOf("Fever"),
      medicalTips = listOf("Rest", "Fluids"),
      recommendedSpecialist = "Primary Care",
      lifestyleSuggestions = listOf("Sleep"),
      urgencyMessage = "Take care",
      disclaimer = "AI only"
    )

    // Test conversion to JSON
    val jsonString = RetrofitClient.predictionToJson(samplePrediction)
    assertNotNull("Serialized JSON should not be null", jsonString)
    assertTrue("JSON should contain Influenza", jsonString!!.contains("Influenza"))

    // Test conversion back from JSON
    val parsed = RetrofitClient.parsePrediction(jsonString)
    assertNotNull("Parsed object should not be null", parsed)
    assertEquals("Influenza", parsed!!.condition)
    assertEquals(90, parsed.confidence)
  }
}


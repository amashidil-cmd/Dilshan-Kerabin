package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    suspend fun generateHandoutContent(topic: String, category: String, classLevel: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: API Key is not configured in the Secrets Panel. Please set GEMINI_API_KEY to generate live AI content."
        }

        val prompt = """
            You are an elite, specialized English Tuition Instructor.
            Create a highly informative, educational, and engaging study material.
            
            Topic/Theme: $topic
            Category Type: $category (e.g. Vocabulary List, Grammar Sheets, Homework Drills)
            Target Grade/Level: $classLevel
            
            Please output a polished, comprehensive lesson notes sheet or worksheet.
            Adhere strictly to the requested category ($category). Use markdown styling with clear sections, interactive exercises, questions with blank areas e.g. [_____] for students to fill in, or essay writing prompts, and bullet points, making it immediate, pedagogical, and highly premium for tuition distribution. Keep it fully self-contained. Do not include self-reflections. Just output the handout itself.
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                // Optional system instruction
                val systemInstructionObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        put(JSONObject().apply { put("text", "You are an expert English teacher. Focus on academic spelling, syntax, grammar levels, vocabulary enrichment, and clear learning outcomes.") })
                    }
                    put("parts", partsArray)
                }
                put("systemInstruction", systemInstructionObj)
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val url = "$BASE_URL?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("Content-Type", "application/json")
                .build()

            val response = client.newCall(request).execute()
            val responseStr = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                Log.e(TAG, "Gemini API error code: ${response.code}, body: $responseStr")
                return@withContext "Error: Gemini API returned code ${response.code}"
            }

            val responseObject = JSONObject(responseStr)
            val candidates = responseObject.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val responseContent = candidate.optJSONObject("content")
                val parts = responseContent?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val part = parts.getJSONObject(0)
                    return@withContext part.optString("text", "Empty response text")
                }
            }
            return@withContext "Error: Could not parse response from Gemini API."
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini dispatch: ", e)
            return@withContext "Exception: ${e.localizedMessage ?: "Unknown network error. Check connectivity."}"
        }
    }
}

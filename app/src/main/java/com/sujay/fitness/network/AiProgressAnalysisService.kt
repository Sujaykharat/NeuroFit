package com.sujay.fitness.network

import android.util.Log
import com.sujay.fitness.BuildConfig
import com.sujay.fitness.data.ProgressInsight
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.*
import java.util.concurrent.TimeUnit

class AiProgressAnalysisService {

    private val tag = "AI_PROGRESS_SERVICE"

    private val client = HttpClient(OkHttp) {
        engine {
            config {
                connectTimeout(30, TimeUnit.SECONDS)
                readTimeout(60, TimeUnit.SECONDS)
                writeTimeout(30, TimeUnit.SECONDS)
            }
        }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; coerceInputValues = true })
        }
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient         = true
        encodeDefaults    = true
    }

    private val models = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-2.0-flash-lite"
    )

    suspend fun analyzeProgressStructured(prompt: String): ProgressInsight? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey.length < 20) return null

        for (model in models) {
            try {
                val result = callGeminiRest(apiKey, model, prompt)
                if (result != null) {
                    val structured = parseStructuredInsight(result)
                    if (structured != null) return structured
                }
            } catch (e: Exception) {
                Log.e(tag, "Model $model failed: ${e.message}")
            }
        }
        return null
    }

    private fun parseStructuredInsight(text: String): ProgressInsight? {
        return try {
            val raw = when {
                text.contains("```json") -> text.substringAfter("```json").substringBefore("```").trim()
                text.contains("```") -> text.substringAfter("```").substringBefore("```").trim()
                else -> text.trim()
            }
            json.decodeFromString<ProgressInsight>(raw)
        } catch (e: Exception) {
            Log.e(tag, "JSON Parse failed: ${e.message}")
            null
        }
    }

    suspend fun analyzeProgress(prompt: String): String? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey.length < 20) {
            return "API Key Missing. Please check your setup."
        }

        var lastError = "No attempt made"

        for ((index, model) in models.withIndex()) {
            if (index > 0) {
                val waitMs = index * 3000L
                Log.d(tag, "Waiting ${waitMs}ms before trying $model...")
                delay(waitMs)
            }
            Log.d(tag, "Trying model: $model")

            try {
                val result = callGeminiRest(apiKey, model, prompt)
                if (result != null) {
                    Log.d(tag, "✅ Success with $model")
                    return result
                }
            } catch (e: RateLimitException) {
                Log.w(tag, "⏳ $model rate limited — waiting 8s")
                delay(8000L)
                lastError = "Rate Limit Reached"
            } catch (e: AuthException) {
                Log.e(tag, "🔑 Auth failed: ${e.message}")
                return "Invalid API Key. Please verify in local.properties."
            } catch (e: Exception) {
                lastError = e.message ?: e::class.simpleName ?: "Unknown"
                Log.e(tag, "❌ $model failed: $lastError")
            }
        }

        return "Analysis failed: $lastError. Please try again later."
    }

    private suspend fun callGeminiRest(
        apiKey: String,
        model: String,
        prompt: String
    ): String? {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"

        val requestBody = buildJsonObject {
            putJsonArray("contents") {
                addJsonObject {
                    putJsonArray("parts") {
                        addJsonObject { put("text", prompt) }
                    }
                }
            }
            putJsonObject("generationConfig") {
                put("temperature", 0.7)
                put("maxOutputTokens", 2048)
            }
        }

        val response: HttpResponse = client.post(url) {
            parameter("key", apiKey)
            contentType(ContentType.Application.Json)
            setBody(requestBody.toString())
        }

        val body   = response.bodyAsText()
        val status = response.status.value
        Log.d(tag, "HTTP $status ← $model  (body: ${body.length} chars)")

        return when (status) {
            200  -> parseGeminiResponse(body)
            429  -> throw RateLimitException("429 on $model")
            401, 403 -> throw AuthException("Auth Error $status")
            else -> throw Exception("HTTP $status Error")
        }
    }

    private fun parseGeminiResponse(responseBody: String): String? {
        return try {
            val root = json.parseToJsonElement(responseBody).jsonObject

            if (root.containsKey("error")) {
                val msg = root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content
                Log.e(tag, "Error inside 200 body: $msg")
                return null
            }

            val text = root["candidates"]
                ?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("content")
                ?.jsonObject?.get("parts")
                ?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("text")
                ?.jsonPrimitive?.content

            text
        } catch (e: Exception) {
            Log.e(tag, "Parse failed: ${e.message}")
            null
        }
    }

    private class RateLimitException(message: String) : Exception(message)
    private class AuthException(message: String)      : Exception(message)
}

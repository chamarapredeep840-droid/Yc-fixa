package com.example.data.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun generateSensiConfig(phoneModel: String, weaponClass: String): GeminiSensiResponse? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiApiClient", "API key is missing or is placeholder.")
            return null
        }

        val prompt = """
            Create custom Free Fire game sensitivity settings, fire button size, and custom HUD guide details for the phone model: "$phoneModel" focusing on the weapon class: "$weaponClass".
            Return a strictly formatted JSON object with the following schema:
            {
               "phoneSummary": "A short 1-2 sentence assessment of $phoneModel's display response rate, refresh rate, and touch latency for Free Fire.",
               "recommendedDpi": 440,
               "fireButtonSize": 49,
               "general": 190,
               "redDot": 182,
               "scope2x": 174,
               "scope4x": 168,
               "sniper": 110,
               "freeLook": 145,
               "headshotTips": [
                  "Swipe fire button upward in a straight pattern for standard AR long-shots.",
                  "Deliver quick rotation drag-ups for close range shotgun taps."
               ],
               "customHudLayoutTips": "Keep fire button position slightly lower on the right side to maximize drag-up distance."
            }
            Make sure to return only valid JSON with no markdown wrapping or headers. Ensure the sensitivity levels are realistic for the new OB53 update which allows sensitivity up to 200 (General around 170-200, Sniper around 90-130, etc.).
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.7f
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = "You are an elite Free Fire ESP Coach & Game Settings Optimizer. You specialize in generating custom, highly optimized sensitivity and HUD setups for different smartphone devices to maximize drag-headshot performance."))
            )
        )

        return try {
            val response = service.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Parse jsonText to GeminiSensiResponse
                moshi.adapter(GeminiSensiResponse::class.java).fromJson(jsonText)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("GeminiApiClient", "Failed to generate sensitivity settings", e)
            null
        }
    }
}

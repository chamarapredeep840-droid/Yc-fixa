package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

// The structured response we request from Gemini
@JsonClass(generateAdapter = true)
data class GeminiSensiResponse(
    @Json(name = "phoneSummary") val phoneSummary: String,
    @Json(name = "recommendedDpi") val recommendedDpi: Int,
    @Json(name = "fireButtonSize") val fireButtonSize: Int,
    @Json(name = "general") val general: Int,
    @Json(name = "redDot") val redDot: Int,
    @Json(name = "scope2x") val scope2x: Int,
    @Json(name = "scope4x") val scope4x: Int,
    @Json(name = "sniper") val sniper: Int,
    @Json(name = "freeLook") val freeLook: Int,
    @Json(name = "headshotTips") val headshotTips: List<String>,
    @Json(name = "customHudLayoutTips") val customHudLayoutTips: String
)

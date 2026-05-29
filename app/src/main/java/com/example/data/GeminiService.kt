package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = 0.7f,
    val maxOutputTokens: Int? = 500
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    // A list of robust, highly scientific and motivational fallback tips in Bengali and English
    private val localMotivationalTips = listOf(
        "মনে রেখো, প্রতিবার ধূমপানের তীব্র ইচ্ছা মাত্র ৩ থেকে ৫ মিনিট স্থায়ী হয়। দীর্ঘশ্বাস নাও এবং স্থির থাকো। (Remember, each craving only lasts 3-5 minutes. Take deep breaths!)",
        "ধূমপান না করার সিদ্ধান্তের জন্য তোমার ফুসফুস ইতিমধ্যেই অক্সিজেন শোষণ দ্বিগুণ করতে শুরু করেছে। দারুণ কাজ করছ! (Your lungs are already recovering and breathing is getting easier. Keep going!)",
        "আজ তুমি যে সিগারেটটি এড়িয়ে চলেছ, সেটি তোমার জীবনকালকে আরও ১১ মিনিট বাড়িয়ে দিয়েছে। (Every single cigarette you avoid adds roughly 11 minutes back to your lifespan.)",
        "ধূমপানের ইচ্ছা হলে এখনই এক গ্লাস ঠান্ডা জল পান করো এবং একটু হাঁটাহাঁটি করো। ক্ষণিক স্বস্তি তোমার লক্ষ্যকে নষ্ট করতে দিও না। (Drink a glass of cold water and take a quick walk. Don't let a temporary urge ruin your long-term success.)",
        "Rupam-এর তৈরি এই অ্যাপটি তোমাকে মনে করিয়ে দিচ্ছে: সুস্থ ফুসফুস ও মুক্ত জীবনের চেয়ে সুন্দর আর কিছু নেই। (You are fighting for a healthier, smoke-free version of yourself. Stay strong!)",
        "তীব্র ইচ্ছা শুরু হলে ৪-৭-৮ ব্রিদিং টেকনিক ফলো করো: ৪ সেকেন্ড শ্বাস নাও, ৭ সেকেন্ড আটকে রাখো, ৮ সেকেন্ডে ছাড়ো। (Try the 4-7-8 breathing method: inhale for 4s, hold for 7s, exhale for 8s to beat the craving.)"
    )

    suspend fun getMotivationalMessage(quitTimeDays: Double, triggeredBy: String?, intensity: Int): String {
        // Safe check for API Key
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d("GeminiClient", "API key missing or empty. falling back to localized response.")
            return localMotivationalTips.random()
        }

        val triggerContext = triggeredBy ?: "সাধারণ ইচ্ছা (General Urge)"
        val intensityText = when (intensity) {
            1 -> "মৃদু (Mild)"
            2 -> "মাঝারি (Moderate)"
            else -> "তীব্র (Severe)"
        }

        val prompt = """
            You are Muktii AI Code Master, a compassionate and expert quit-smoking couch built inside an app tracked by the developer Rupam.
            A user is struggling with a craving.
            Their quit progress: ${String.format("%.2f", quitTimeDays)} days smoke-free.
            They are feeling a $intensityText intensity craving triggered by: $triggerContext.
            Write a powerful, empathetic, and urgent scientific distraction or motivational tip in highly readable Bengali (with some English translation lines or mixed in a modern casual style).
            Keep it strictly under 3 sentences. Be reassuring, encouraging, and provide 1 practical action to take RIGHT NOW.
            Mention "stay strong" or "Congratulations on your progress". Do not write markdown blocks or quotes. Just output the clean response.
        """.trimIndent()

        return try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.8f, maxOutputTokens = 200)
            )
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                ?: localMotivationalTips.random()
        } catch (e: Exception) {
            Log.e("GeminiClient", "Error fetching from Gemini API", e)
            localMotivationalTips.random()
        }
    }
}

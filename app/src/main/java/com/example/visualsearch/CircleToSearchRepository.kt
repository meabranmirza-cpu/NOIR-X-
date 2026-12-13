package com.example.visualsearch

import android.graphics.Bitmap
import com.example.assistant.NoirAssistantRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import org.json.JSONArray
import org.json.JSONObject

data class CircleSearchResult(
    val summary: String,
    val extractedText: String,
    val suggestedSearchQuery: String,
    val keyDetails: List<String>
)

class CircleToSearchRepository(
    private val assistantRepo: NoirAssistantRepository = NoirAssistantRepository()
) {

    private val schema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string("Clear visual identification and explanation of the selected region"),
            "extractedText" to Schema.string("Any visible text extracted verbatim from the cropped region, or empty string if none"),
            "suggestedSearchQuery" to Schema.string("Concise web search query for this visual or text selection"),
            "keyDetails" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 concise bullet points about the selected content"
            )
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryVisionModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackVisionModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    suspend fun analyzeSelection(croppedBitmap: Bitmap, userPrompt: String): CircleSearchResult {
        val scaled = scaleForPayload(croppedBitmap, maxDim = 1280)
        val promptContent = content {
            image(scaled)
            text(
                buildString {
                    append("Analyze this user-selected screen/image crop for NOIR Circle to Search. ")
                    append("Identify objects, UI, landmarks, products, or concepts, and extract any legible text accurately. ")
                    if (userPrompt.isNotBlank()) {
                        append("User question: ").append(userPrompt.trim())
                    }
                }
            )
        }

        val jsonText = assistantRepo.runWithFallback(
            primary = primaryVisionModel,
            fallback = fallbackVisionModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonText)
        val detailsArr = json.optJSONArray("keyDetails") ?: JSONArray()
        val details = (0 until detailsArr.length()).map { detailsArr.getString(it) }
        return CircleSearchResult(
            summary = json.optString("summary", ""),
            extractedText = json.optString("extractedText", ""),
            suggestedSearchQuery = json.optString("suggestedSearchQuery", ""),
            keyDetails = details
        )
    }

    private fun scaleForPayload(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}

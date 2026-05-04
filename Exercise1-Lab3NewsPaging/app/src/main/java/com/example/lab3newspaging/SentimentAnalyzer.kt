package com.example.lab3newspaging

import android.content.Context
import android.util.Log
import org.tensorflow.lite.support.label.Category
import org.tensorflow.lite.task.text.nlclassifier.NLClassifier

data class SentimentResult(
    val label: String,
    val score: Float,
    val color: Int
)

class SentimentAnalyzer(
    context: Context
) {
    private var classifier: NLClassifier? = null

    init {
        try {
            classifier = NLClassifier.createFromFile(context, "sentiment_model.tflite")
        } catch (e: Exception) {
            Log.e("SentimentAnalyzer", "Cannot load sentiment model", e)
        }
    }

    fun analyze(text: String?): SentimentResult {
        val inputText = text.orEmpty().trim()

        if (inputText.isEmpty()) {
            return SentimentResult(
                label = "Neutral",
                score = 0f,
                color = 0xFF616161.toInt()
            )
        }

        val results: List<Category> = try {
            classifier?.classify(inputText).orEmpty()
        } catch (e: Exception) {
            Log.e("SentimentAnalyzer", "Classification error", e)
            emptyList()
        }

        if (results.isEmpty()) {
            return SentimentResult(
                label = "Unknown",
                score = 0f,
                color = 0xFF616161.toInt()
            )
        }

        val bestResult = results.maxByOrNull { it.score }

        val rawLabel = bestResult?.label.orEmpty()
        val score = bestResult?.score ?: 0f

        val normalizedLabel = when {
            rawLabel.equals("true", ignoreCase = true) -> "Positive"
            rawLabel.equals("false", ignoreCase = true) -> "Negative"

            rawLabel.equals("1", ignoreCase = true) -> "Positive"
            rawLabel.equals("0", ignoreCase = true) -> "Negative"

            rawLabel.contains("LABEL_1", ignoreCase = true) -> "Positive"
            rawLabel.contains("LABEL_0", ignoreCase = true) -> "Negative"

            rawLabel.contains("positive", ignoreCase = true) -> "Positive"
            rawLabel.contains("negative", ignoreCase = true) -> "Negative"
            rawLabel.contains("neutral", ignoreCase = true) -> "Neutral"

            else -> rawLabel.ifBlank { "Unknown" }
        }

        val color = when (normalizedLabel) {
            "Positive" -> 0xFF2E7D32.toInt()
            "Negative" -> 0xFFC62828.toInt()
            "Neutral" -> 0xFF616161.toInt()
            else -> 0xFF455A64.toInt()
        }

        val percent = (score * 100).toInt()

        return SentimentResult(
            label = "$normalizedLabel $percent%",
            score = score,
            color = color
        )
    }

    fun close() {
        classifier?.close()
        classifier = null
    }
}
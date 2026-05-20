package com.nipunru.nsfwdetector

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.common.model.LocalModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.custom.CustomImageLabelerOptions

private const val TAG = "NSFWDetector"

object NSFWDetector {

    private const val LABEL_NSFW  = "nude"
    private const val LABEL_SAFE  = "nonnude"
    private const val DEFAULT_THRESHOLD: Float = 0.7F

    private val localModel = LocalModel.Builder()
        .setAssetManifestFilePath("automl/manifest.json")
        .build()

    private val labelerOptions = CustomImageLabelerOptions.Builder(localModel)
        .setConfidenceThreshold(0.0f)   // fetch all labels; we filter manually
        .setMaxResultCount(2)
        .build()

    private val labeler = ImageLabeling.getClient(labelerOptions)

    /**
     * Checks whether a [Bitmap] contains NSFW content.
     *
     * @param bitmap              The image to analyse.
     * @param confidenceThreshold Detection sensitivity (0.0–1.0, default 0.7).
     *                            Raise to be more lenient, lower to be stricter.
     * @param callback            Returns (isNSFW, confidence, originalBitmap).
     */
    fun isNSFW(
        bitmap: Bitmap,
        confidenceThreshold: Float = DEFAULT_THRESHOLD,
        callback: (isNSFW: Boolean, confidence: Float, bitmap: Bitmap) -> Unit
    ) {
        val threshold = confidenceThreshold.coerceIn(0f, 1f)
        val image = InputImage.fromBitmap(bitmap, 0)

        labeler.process(image)
            .addOnSuccessListener { labels ->
                try {
                    if (labels.isEmpty()) {
                        callback(false, 0f, bitmap)
                        return@addOnSuccessListener
                    }

                    val top = labels[0]
                    when (top.text) {
                        LABEL_NSFW -> {
                            // "nude" is the top label
                            val nsfw = top.confidence > threshold
                            callback(nsfw, top.confidence, bitmap)
                        }
                        LABEL_SAFE -> {
                            // "nonnude" is the top label — image is safe
                            callback(false, top.confidence, bitmap)
                        }
                        else -> callback(false, 0f, bitmap)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Label parsing error: ${e.localizedMessage}")
                    callback(false, 0f, bitmap)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "ML Kit labeling failed: ${e.localizedMessage}")
                callback(false, 0f, bitmap)
            }
    }

    /**
     * Release the ML Kit labeler.
     * Call this in onDestroy() to free memory.
     */
    fun close() {
        try {
            labeler.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing labeler: ${e.localizedMessage}")
        }
    }
}

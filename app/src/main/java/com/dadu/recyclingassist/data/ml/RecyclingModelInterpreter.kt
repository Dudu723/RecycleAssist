package com.dadu.recyclingassist.data.ml

import android.content.Context
import android.graphics.Bitmap
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.graphics.scale

@Singleton
class RecyclingModelInterpreter @Inject constructor(
    private val context: Context
) {
    private val ortEnvironment: OrtEnvironment = OrtEnvironment.getEnvironment()
    private var ortSession: OrtSession? = null

    // Model configuration
    private val modelName = "best.onnx"
    private val inputWidth = 640
    private val inputHeight = 640

    // Class labels for your recycling categories
    private val labels = listOf("cardboard", "glass", "metal", "paper", "plastic")

    // Recycle instructions map
    private val recyclingInstructions = mapOf(
        "cardboard" to "Flatten cardboard boxes before recycling. Remove any plastic or metal parts.",
        "glass" to "Rinse glass containers before recycling. Remove caps and lids.",
        "metal" to "Rinse metal containers before recycling. Crush if possible to save space.",
        "paper" to "Keep paper dry and clean. Remove any plastic wrapping or metal staples.",
        "plastic" to "Rinse plastic containers. Check the recycling number and follow local guidelines."
    )

    // Confidence threshold
    private val confidenceThreshold = 0.5f

    // Dynamically get input/output names
    private var inputName: String = "images"

    init {
        loadModel()
    }

    private fun loadModel() {
        try {
            // Try to open and read the file
            try {
                val inputStream = context.assets.open(modelName)
                val modelBytes = inputStream.readBytes()
                inputStream.close()

                // Try to create the session
                try {
                    val sessionOptions = OrtSession.SessionOptions()
                    sessionOptions.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)

                    ortSession = ortEnvironment.createSession(modelBytes, sessionOptions)
                } catch (e: Exception) {
                    // Error handling silently
                }
            } catch (e: Exception) {
                // Error handling silently
            }
        } catch (e: Exception) {
            // Error handling silently
        }
    }

    fun detectObject(bitmap: Bitmap): com.dadu.recyclingassist.domain.model.DetectionResult {
        if (ortSession == null) {
            return createDefaultResult("Model not loaded")
        }

        try {
            val inputTensor = preprocess(bitmap)

            // Run inference
            val inputs = mapOf(inputName to inputTensor)

            val output = ortSession?.run(inputs)

            // Process results
            val result = postprocess(output)

            // Close resources
            inputTensor.close()
            output?.close()

            return result
        } catch (e: Exception) {
            return createDefaultResult("Error: ${e.message}")
        }
    }

    private fun preprocess(bitmap: Bitmap): OnnxTensor {
        try {
            // Resize the bitmap to the required input dimensions
            val resizedBitmap = bitmap.scale(inputWidth, inputHeight)

            // Prepare input buffer
            val inputBuffer = FloatBuffer.allocate(1 * 3 * inputHeight * inputWidth)

            // Convert bitmap to normalized float values (0-1)
            // YOLO expects [batch, channels, height, width] format with RGB channels
            val batchSize = 1
            val channels = 3
            val shape = longArrayOf(batchSize.toLong(), channels.toLong(), inputHeight.toLong(), inputWidth.toLong())

            // Process pixel by pixel
            val intValues = IntArray(inputWidth * inputHeight)
            resizedBitmap.getPixels(intValues, 0, inputWidth, 0, 0, inputWidth, inputHeight)

            // Normalize pixel values and reorder to CHW format (from HWC)
            for (y in 0 until inputHeight) {
                for (x in 0 until inputWidth) {
                    val pixel = intValues[y * inputWidth + x]

                    // Extract RGB values and normalize to 0-1
                    val r = ((pixel shr 16) and 0xFF) / 255.0f
                    val g = ((pixel shr 8) and 0xFF) / 255.0f
                    val b = (pixel and 0xFF) / 255.0f
    
                    // CHW format (RGB order)
                    inputBuffer.put((0 * inputHeight * inputWidth) + (y * inputWidth) + x, r)
                    inputBuffer.put((1 * inputHeight * inputWidth) + (y * inputWidth) + x, g)
                    inputBuffer.put((2 * inputHeight * inputWidth) + (y * inputWidth) + x, b)
                }
            }

            return OnnxTensor.createTensor(ortEnvironment, inputBuffer, shape)
        } catch (e: Exception) {
            throw e
        }
    }

    private fun postprocess(output: OrtSession.Result?): com.dadu.recyclingassist.domain.model.DetectionResult {
        if (output == null) {
            return createDefaultResult("Unknown")
        }

        try {
            val outputNames = mutableListOf<String>()
            output?.let {
                for (i in 0 until it.size()) {
                    outputNames.add(ortSession?.outputNames?.elementAt(i) ?: "unknown")
                }
            }

            // Get the first output tensor
            val outputTensor = output.get(0) as? OnnxTensor

            if (outputTensor == null) {
                return createDefaultResult("Unknown")
            }

            // Get shape and data
            val shape = outputTensor.info.shape

            // Get the data as a FloatBuffer
            val floatBuffer = outputTensor.floatBuffer

            // Sample some values
            val sampleSize = Math.min(10, floatBuffer.capacity())
            val sampleValues = FloatArray(sampleSize)

            // Store original position
            val originalPosition = floatBuffer.position()
            floatBuffer.position(0)
            floatBuffer.get(sampleValues)
            floatBuffer.position(originalPosition) // Restore position

            // Find the class with the highest confidence
            var bestClassIndex = -1
            var bestConfidence = -1.0f

            // Number of classes to consider (your 5 recycling categories)
            val numClasses = labels.size

            // Try to determine the output format and parse accordingly
            if (shape.size == 2 && shape[1] >= numClasses) {
                // Likely a classification model output [1, n_classes]
                for (i in 0 until numClasses) {
                    val confidence = floatBuffer.get(i)

                    if (confidence > bestConfidence && confidence > confidenceThreshold) {
                        bestConfidence = confidence
                        bestClassIndex = i
                    }
                }
            } else if (shape.size >= 2) {
                // Could be a detection model - let's try to parse it

                // Approach 1: Output shape [1, n_classes+4, n_boxes] (older YOLO)
                if (shape.size == 3 && shape[1] >= numClasses + 4) {
                    val classDim = 1
                    val boxDim = 2
                    val boxCount = shape[boxDim].toInt()

                    for (box in 0 until boxCount) {
                        for (c in 0 until numClasses) {
                            val confidence = floatBuffer.get((c + 4) * boxCount + box)
                            if (confidence > bestConfidence && confidence > confidenceThreshold) {
                                bestConfidence = confidence
                                bestClassIndex = c
                            }
                        }
                    }
                }
                // Approach 2: Output shape [1, n_boxes, n_classes+4] (YOLOv8)
                else if (shape.size == 3 && shape[2] >= numClasses + 4) {
                    val boxCount = shape[1].toInt()

                    for (box in 0 until boxCount) {
                        for (c in 0 until numClasses) {
                            val idx = box * (numClasses + 4) + c + 4
                            if (idx < floatBuffer.capacity()) {
                                val confidence = floatBuffer.get(idx)
                                if (confidence > bestConfidence && confidence > confidenceThreshold) {
                                    bestConfidence = confidence
                                    bestClassIndex = c
                                }
                            }
                        }
                    }
                }
                // Approach 3: For YOLOv8-cls (classification variant)
                else if (floatBuffer.capacity() >= numClasses) {
                    for (c in 0 until numClasses) {
                        if (c < floatBuffer.capacity()) {
                            val confidence = floatBuffer.get(c)
                            if (confidence > bestConfidence && confidence > confidenceThreshold) {
                                bestConfidence = confidence
                                bestClassIndex = c
                            }
                        }
                    }
                }
            }

            if (bestClassIndex != -1) {
                val category = labels[bestClassIndex]
                return com.dadu.recyclingassist.domain.model.DetectionResult(
                    objectType = "Recyclable item",
                    recyclingCategory = category,
                    confidence = bestConfidence,
                    recyclingInstructions = recyclingInstructions[category] ?: "Recycle according to local guidelines."
                )
            }

            return createDefaultResult("Not recognized")

        } catch (e: Exception) {
            return createDefaultResult("Error: ${e.message}")
        }
    }

    private fun createDefaultResult(message: String): com.dadu.recyclingassist.domain.model.DetectionResult {
        return com.dadu.recyclingassist.domain.model.DetectionResult(
            objectType = message,
            recyclingCategory = "Unknown",
            confidence = 0.0f,
            recyclingInstructions = "Please try again with a clearer image."
        )
    }

    fun close() {
        try {
            ortSession?.close()
            ortEnvironment.close()
        } catch (e: Exception) {
            // Silent error handling
        }
    }
}
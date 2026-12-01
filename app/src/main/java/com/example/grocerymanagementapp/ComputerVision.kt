package com.example.grocerymanagementapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import androidx.core.graphics.get
import androidx.core.graphics.scale

class ComputerVision {

    fun classifyImage(image: Bitmap, imageSize: Int, cont: Context): MutableList<Detection> {

        val resized = image.scale(imageSize, imageSize)

        val buffer = ByteBuffer.allocateDirect(3 * imageSize * imageSize * 4).order(ByteOrder.nativeOrder())

        // Channel-first format: [1, 3, 640, 640]
        for (channel in 0 until 3) {
            for (y in 0 until 640) {
                for (x in 0 until 640) {

                    val pixel = resized[x, y]

                    val value = when (channel) {
                        0 -> Color.red(pixel)
                        1 -> Color.green(pixel)
                        else -> Color.blue(pixel)
                    }

                    buffer.putFloat(value / 255.0f)
                }
            }
        }

        buffer.rewind()

        val interpreter = loadModel(cont)

        val output = Array(1) {
            Array(12) {
                FloatArray(8400)
            }
        }

        interpreter.run(buffer, output)

        Log.d("YOLO", "Output size: ${output[0].size}")
        for (channel in 0 until 12) {

            var min = Float.MAX_VALUE
            var max = -Float.MAX_VALUE

            for (prediction in 0 until 8400) {

                val value = output[0][channel][prediction]

                min = minOf(min, value)
                max = maxOf(max, value)
            }

            Log.d(
                "YOLO",
                "Channel $channel: min=$min, max=$max"
            )
        }
        for (i in 0 until 10) {
            Log.d("YOLO", "Prediction $i: " + (0 until 12).joinToString {
                channel -> output[0][channel][i].toString()
            })
        }

        val labels = arrayOf(
            "Apple", "Banana", "Grape", "Kiwi",
            "Lettuce", "Mango", "Orange", "Watermelon"
        )

        val detections = mutableListOf<Detection>()

        val confidenceThreshold = 0.25f

        for (prediction in 0 until 8400) {

            var highestConfidence = 0f
            var predictedClass = -1

            // Find the highest-confidence class
            for (classIndex in 0 until 8) {

                val confidence = output[0][classIndex + 4][prediction]

                if (confidence > highestConfidence) {
                    highestConfidence = confidence
                    predictedClass = classIndex
                }
            }

            // Ignore weak predictions
            if (highestConfidence < confidenceThreshold) continue

            // Extract bounding box
            val x = output[0][0][prediction]
            val y = output[0][1][prediction]
            val width = output[0][2][prediction]
            val height = output[0][3][prediction]

            detections.add(
                Detection(
                    classId = predictedClass,
                    label = labels[predictedClass],
                    confidence = highestConfidence,
                    x = x,
                    y = y,
                    width = width,
                    height = height
                )
            )
        }

        val finalDetections = applyNMS(detections)

        for (detection in finalDetections) {

            Log.d("YOLO", """Object: ${detection.label}Confidence: ${detection.confidence}
                Bounding Box: ${detection.x}, ${detection.y},${detection.width}, ${detection.height}""".trimIndent())
        }

        interpreter.close()

        return detections
    }

    fun calculateIoU(a: Detection, b: Detection): Float {

        val left = maxOf(a.x, b.x)
        val top = maxOf(a.y, b.y)

        val right = minOf(a.x + a.width, b.x + b.width)
        val bottom = minOf(a.y + a.height, b.y + b.height)

        val intersection = maxOf(0f, right - left) *
                maxOf(0f, bottom - top)

        val areaA = a.width * a.height
        val areaB = b.width * b.height

        val union = areaA + areaB - intersection

        return if (union > 0f) intersection / union else 0f
    }

    fun applyNMS(detections: List<Detection>, iouThreshold: Float = 0.45f): List<Detection> {

        val finalDetections = mutableListOf<Detection>()

        // Process each class independently
        for (classId in 0 until 8) {

            val remaining = detections
                .filter { it.classId == classId }
                .sortedByDescending { it.confidence }
                .toMutableList()

            while (remaining.isNotEmpty()) {

                val best = remaining.removeAt(0)
                finalDetections.add(best)

                val iterator = remaining.iterator()

                while (iterator.hasNext()) {
                    val candidate = iterator.next()

                    if (calculateIoU(best, candidate) > iouThreshold) {
                        iterator.remove()
                    }
                }
            }
        }

        return finalDetections
    }

    fun loadModel(cont: Context): Interpreter {

        val fileDescriptor = cont.assets.openFd("best.tflite")

        val inputStream = fileDescriptor.createInputStream()

        val modelBuffer = inputStream.channel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)

        return Interpreter(modelBuffer)
    }



}
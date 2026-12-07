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
import android.graphics.Canvas
import android.graphics.Paint

class ComputerVision {

    fun classifyImage(image: Bitmap, imageSize: Int, cont: Context): MutableList<Detection> {

        val arraySize = 12

        val resized = image.scale(imageSize, imageSize)

        val buffer = ByteBuffer.allocateDirect(3 * imageSize * imageSize * 4).order(ByteOrder.nativeOrder())

        // Channel-first format: [1, 3, 640, 640]
        // Sorting the picture in RGB format
        // for each of the pixels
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

        // Provides the model to run
        val interpreter = loadModel(cont)

        // Runs the model, sets it in the output array
        val output = Array(1) { Array(arraySize) { FloatArray(8400) } }
        interpreter.run(buffer, output)


        for (channel in 0 until arraySize) {

            var min = Float.MAX_VALUE
            var max = -Float.MAX_VALUE

            for (prediction in 0 until 8400) {

                val value = output[0][channel][prediction]

                min = minOf(min, value)
                max = maxOf(max, value)
            }

        }

        // The array of labels for the foods currently implemented.
        // As the project progresses, this will be turned into a
        // file to keep up with all the items added
        val labels = arrayOf(
            "Apple", "Banana", "Grape", "Kiwi",
            "Lettuce", "Mango", "Orange", "Watermelon"
        )

        // Makes a list of Detection items, which will be
        // of everything detected in the photo
        val detections = mutableListOf<Detection>()

        // Omits anything under this threshold from the
        // 'detections' list
        val confidenceThreshold = .70f

        for (prediction in 0 until 8400) {

            var highestConfidence = 0f
            var predictedClass = -1

            // Find the highest confidence class
            for (classIndex in 0 until arraySize - 4) {

                val confidence = output[0][classIndex + 4][prediction]

                if (confidence > highestConfidence) {
                    highestConfidence = confidence
                    predictedClass = classIndex
                }
            }

            // Ignore weak predictions based on the
            // threshold set sooner
            if (highestConfidence < confidenceThreshold) continue

            // Extract bounding box
            val x = output[0][0][prediction]
            val y = output[0][1][prediction]
            val width = output[0][2][prediction]
            val height = output[0][3][prediction]

            // Finally, finish by adding the amount of Detections to the list
            detections.add(Detection(classId = predictedClass, label = labels[predictedClass],
                    confidence = highestConfidence, x = x, y = y, width = width, height = height))
        }

        // Applies non-maximum suppression; SHOULD remove
        // all the overlapping boxes (WIP)
        val finalDetections = applyNMS(detections, confidenceThreshold)

        // Prints (mainly for debugging the NMS)
        for (detection in finalDetections) {
            Log.d("YOLO", """Object: ${detection.label}Confidence: ${detection.confidence}Bounding Box: ${detection.x}, ${detection.y},${detection.width}, ${detection.height}""".trimIndent())
        }

        // Finalizes and closes everything opened
        // to prevent memory leak
        interpreter.close()

        return detections
    }

    // Calculates the Intersection over Union
    // for the bounding boxes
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

    // Find the non-maximum suppression
    fun applyNMS(detections: List<Detection>, iouThreshold: Float = 0.5f): List<Detection> {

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

    // Loads the model into the interpreter
    fun loadModel(cont: Context): Interpreter {

        val fileDescriptor = cont.assets.openFd("best.tflite")

        val inputStream = fileDescriptor.createInputStream()

        val modelBuffer = inputStream.channel.map(java.nio.channels.FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)

        return Interpreter(modelBuffer)
    }

    // Puts the red bounding boxes on a bitmap
    // to put on the screen (mainly for debugging)
    fun drawBoundingBoxes(bitmap: Bitmap, detections: List<Detection>): Bitmap {

        val mutableBitmap =
            bitmap.copy(Bitmap.Config.ARGB_8888, true)

        val canvas = Canvas(mutableBitmap)

        val boxPaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.STROKE
            strokeWidth = 5f
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.RED
            textSize = 40f
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        for (detection in detections) {

            // Convert normalized coordinates to pixels
            val centerX = detection.x * bitmap.width
            val centerY = detection.y * bitmap.height

            val boxWidth = detection.width * bitmap.width
            val boxHeight = detection.height * bitmap.height

            // Convert center coordinates to corner coordinates
            val left = centerX - boxWidth / 2f
            val top = centerY - boxHeight / 2f

            val right = centerX + boxWidth / 2f
            val bottom = centerY + boxHeight / 2f


            canvas.drawRect(
                left, top, right, bottom, boxPaint
            )

            canvas.drawText(
                "${detection.label} ${(detection.confidence * 100).toInt()}%",
                left,
                (top - 10f).coerceAtLeast(40f),
                textPaint
            )
        }

        return mutableBitmap
    }

}
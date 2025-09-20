package com.plantwhisperer.ai.tflite

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.IOException
import java.nio.MappedByteBuffer
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

class PlantClassifier(private val context: Context) {

    private lateinit var interpreter: Interpreter
    private val labels = mutableListOf<String>()
    private val inputSize = 224

    init {
        loadModel()
        loadLabels()
    }

    private fun loadModel() {
        val model = loadModelFile(context)
        interpreter = Interpreter(model)
    }

    private fun loadLabels() {
        try {
            val json = context.assets.open("data/plants.json").bufferedReader().readText()
            val map = com.google.gson.Gson().fromJson(json, Map::class.java)
            labels.addAll(map.keys)
        } catch (e: Exception) {
            labels.add("Неизвестное растение")
        }
    }

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val assetFile = context.assets.openFd("models/plant_classifier.tflite")
        val fileDescriptor = assetFile.fileDescriptor
        val startOffset = assetFile.startOffset
        val declaredLength = assetFile.declaredLength
        return context.contentResolver.openFileDescriptor(fileDescriptor, "r")?.fileChannel?.map(
            FileChannel.MapMode.READ_ONLY,
            startOffset,
            declaredLength
        ) ?: throw IOException("Не удалось открыть модель")
    }

    fun classify(bitmap: Bitmap): String {
        val tensorImage = TensorImage.fromBitmap(bitmap)
        val inputBuffer = TensorBuffer.createFixedSize(intArrayOf(1, inputSize, inputSize, 3), org.tensorflow.lite.DataType.FLOAT32)
        val processor = ImageProcessor.Builder()
            .add(ResizeOp(inputSize, inputSize, ResizeOp.ResizeMethod.BILINEAR))
            .add(org.tensorflow.lite.support.image.ops.NormalizeOp(127.5f, 127.5f))
            .build()

        val processedImage = processor.process(tensorImage)
        inputBuffer.loadBuffer(processedImage.byteBuffer)

        val outputBuffer = TensorBuffer.createFixedSize(intArrayOf(1, labels.size), org.tensorflow.lite.DataType.FLOAT32)
        interpreter.run(inputBuffer.buffer, outputBuffer.buffer.array())

        val probabilities = outputBuffer.floatArray
        val maxIndex = probabilities.indices.maxByOrNull { probabilities[it] } ?: 0

        return if (maxIndex < labels.size) labels[maxIndex] else "Неизвестное растение"
    }
}
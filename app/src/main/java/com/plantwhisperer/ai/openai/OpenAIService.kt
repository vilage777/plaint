package com.plantwhisperer.ai.openai

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class OpenAIService(private val firebaseFunctions: FirebaseFunctions = Firebase.functions) {

    suspend fun generateVoice(plantName: String, diagnosis: String): String {
        val callable = firebaseFunctions.getHttpsCallable("generatePlantVoice")
        val result = callable.call(mapOf("plantName" to plantName, "diagnosis" to diagnosis)).await()
        return result.data as String
    }
}
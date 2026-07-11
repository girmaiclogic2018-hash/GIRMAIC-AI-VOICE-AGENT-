package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionGuid: String = "default_session",
    val role: String, // "user" or "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "calculation_history")
data class CalculationHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val itemName: String,
    val hsCode: String,
    val declaredValue: Double,
    val freightAndInsurance: Double,
    val cifValue: Double,
    val dutyRate: Double,
    val dutyAmount: Double,
    val vatAmount: Double,
    val surtaxAmount: Double,
    val withholdingTaxAmount: Double,
    val totalTaxPayable: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val score: Int,
    val totalQuestions: Int,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)

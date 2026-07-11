package com.example.data.repository

import com.example.data.dao.CalculationDao
import com.example.data.dao.ChatMessageDao
import com.example.data.dao.QuizDao
import com.example.data.model.CalculationHistory
import com.example.data.model.ChatMessage
import com.example.data.model.QuizResult
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val chatMessageDao: ChatMessageDao,
    private val calculationDao: CalculationDao,
    private val quizDao: QuizDao
) {
    val allMessages: Flow<List<ChatMessage>> = chatMessageDao.getAllMessagesFlow()
    val allCalculations: Flow<List<CalculationHistory>> = calculationDao.getAllCalculationsFlow()
    val allQuizResults: Flow<List<QuizResult>> = quizDao.getAllQuizResultsFlow()

    suspend fun insertMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message)
    }

    suspend fun clearChatHistory() {
        chatMessageDao.clearHistory()
    }

    suspend fun insertCalculation(calc: CalculationHistory) {
        calculationDao.insertCalculation(calc)
    }

    suspend fun deleteCalculation(id: Long) {
        calculationDao.deleteCalculation(id)
    }

    suspend fun clearCalculations() {
        calculationDao.clearCalculations()
    }

    suspend fun insertQuizResult(result: QuizResult) {
        quizDao.insertQuizResult(result)
    }

    suspend fun clearQuizResults() {
        quizDao.clearQuizResults()
    }
}

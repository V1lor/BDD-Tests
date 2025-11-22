package com.example.testing_lab2.repository

import com.example.testing_lab2.entity.CalculationHistory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface CalculationHistoryRepository : JpaRepository<CalculationHistory, Long> {
    fun findByOperationAndCalculationTimestampAfter(
        operation: Char,
        timestamp: LocalDateTime
    ): List<CalculationHistory>
}
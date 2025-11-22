package com.example.testing_lab2.service

import com.example.testing_lab2.entity.CalculationHistory
import com.example.testing_lab2.repository.CalculationHistoryRepository
import org.springframework.stereotype.Service
import java.math.BigInteger
import java.time.LocalDateTime

@Service
class CalculatorService(
    private val repository: CalculationHistoryRepository
) {
    fun calculate(
        numA: String,
        radixA: Int,
        numB: String,
        radixB: Int,
        operation: Char
    ): String {
        val bigIntA = BigInteger(numA, radixA)
        val bigIntB = BigInteger(numB, radixB)

        val result = when (operation) {
            '+' -> bigIntA + bigIntB
            '-' -> bigIntA - bigIntB
            '*' -> bigIntA * bigIntB
            '/' -> {
                if (bigIntB == BigInteger.ZERO) {
                    throw ArithmeticException("Деление на ноль запрещено.")
                }
                bigIntA / bigIntB
            }
            else -> throw IllegalArgumentException("Неподдерживаемая операция: $operation")
        }

        val resultString = result.toString(10)

        val historyEntry = CalculationHistory(
            firstOperand = numA,
            firstOperandRadix = radixA,
            secondOperand = numB,
            secondOperandRadix = radixB,
            operation = operation,
            result = resultString
        )
        repository.save(historyEntry)

        return resultString
    }

    fun getHistory(operation: Char, afterTimestamp: LocalDateTime): List<CalculationHistory> {
        return repository.findByOperationAndCalculationTimestampAfter(operation, afterTimestamp)
    }
}
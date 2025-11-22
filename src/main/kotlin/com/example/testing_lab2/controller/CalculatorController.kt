package com.example.testing_lab2.controller

import com.example.testing_lab2.dto.CalculationRequest
import com.example.testing_lab2.dto.CalculationResponse
import com.example.testing_lab2.entity.CalculationHistory
import com.example.testing_lab2.service.CalculatorService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/calculator")
class CalculatorController(
    private val calculatorService: CalculatorService
) {

    @PostMapping("/calculate")
    fun calculate(@RequestBody request: CalculationRequest): CalculationResponse {
        val resultString = calculatorService.calculate(
            numA = request.numA,
            radixA = request.radixA,
            numB = request.numB,
            radixB = request.radixB,
            operation = request.operation
        )
        return CalculationResponse(result = resultString)
    }

    @GetMapping("/history")
    fun getHistory(
        @RequestParam operation: Char,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) afterTimestamp: LocalDateTime
    ): List<CalculationHistory> {
        return calculatorService.getHistory(operation, afterTimestamp)
    }

    @ExceptionHandler(ArithmeticException::class, IllegalArgumentException::class, NumberFormatException::class)
    fun handleCalculationExceptions(ex: Exception): ResponseEntity<Map<String, String>> {
        return ResponseEntity
            .badRequest()
            .body(mapOf("error" to (ex.message ?: "Произошла неизвестная ошибка")))
    }
}
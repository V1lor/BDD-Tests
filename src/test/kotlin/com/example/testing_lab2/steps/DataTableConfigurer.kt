package com.example.testing_lab2.steps

import com.example.testing_lab2.entity.CalculationHistory
import io.cucumber.java.DataTableType
import java.time.LocalDateTime

class DataTableConfigurer {

    @DataTableType
    fun calculationHistoryEntry(entry: Map<String, String>): CalculationHistory {
        return CalculationHistory(
            firstOperand = entry["firstOperand"]!!,
            firstOperandRadix = entry["firstOperandRadix"]!!.toInt(),
            secondOperand = entry["secondOperand"]!!,
            secondOperandRadix = entry["secondOperandRadix"]!!.toInt(),
            operation = entry["operation"]!![0],
            result = entry["result"]!!,
            calculationTimestamp = LocalDateTime.parse(entry["calculationTimestamp"])
        )
    }

    @DataTableType
    fun invalidCalculationInputEntry(entry: Map<String, String>): InvalidCalculationInput {
        return InvalidCalculationInput(
            numA = entry["numA"]!!,
            radixA = entry["radixA"]!!.toInt(),
            description = entry["description"]!!
        )
    }
}
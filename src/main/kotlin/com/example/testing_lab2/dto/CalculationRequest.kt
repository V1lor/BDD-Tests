package com.example.testing_lab2.dto

data class CalculationRequest(
    val numA: String,
    val radixA: Int,
    val numB: String,
    val radixB: Int,
    val operation: Char
)


  
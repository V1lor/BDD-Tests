package com.example.testing_lab2.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "calculation_history")
class CalculationHistory(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val firstOperand: String,

    @Column(nullable = false)
    val firstOperandRadix: Int,

    @Column(nullable = false)
    val secondOperand: String,

    @Column(nullable = false)
    val secondOperandRadix: Int,

    @Column(nullable = false)
    val operation: Char,

    @Column(nullable = false)
    val result: String,

    @Column(nullable = false)
    val calculationTimestamp: LocalDateTime = LocalDateTime.now()
)
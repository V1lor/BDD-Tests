package com.example.testing_lab2.steps

import com.example.testing_lab2.dto.CalculationRequest
import com.example.testing_lab2.entity.CalculationHistory
import com.example.testing_lab2.repository.CalculationHistoryRepository
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.cucumber.datatable.DataTable
import io.cucumber.java.ru.Дано
import io.cucumber.java.ru.Допустим
import io.cucumber.java.ru.И
import io.cucumber.java.ru.Когда
import io.cucumber.java.ru.Тогда
import io.cucumber.spring.CucumberContextConfiguration
import org.junit.jupiter.api.Assertions.assertEquals
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import java.time.LocalDateTime
import com.example.testing_lab2.steps.InvalidCalculationInput

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class CalculatorSteps {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: CalculationHistoryRepository

    private lateinit var lastResult: ResultActions

    private val objectMapper = ObjectMapper().registerModule(JavaTimeModule())

    companion object {
        @Container
        val container = PostgreSQLContainer<Nothing>("postgres:16-alpine").apply {
            withDatabaseName("testdb")
            withUsername("test")
            withPassword("test")
            start()
        }

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", container::getJdbcUrl)
            registry.add("spring.datasource.password", container::getPassword)
            registry.add("spring.datasource.username", container::getUsername)
        }
    }

    @Дано("в базе данных нет записей об операциях")
    fun `clear database`() {
        repository.deleteAll()
    }

    @Допустим("в базе данных сохранены следующие операции:")
    fun `save operations to database`(operations: List<CalculationHistory>) {
        repository.saveAll(operations)
    }

        @Когда("я отправляю POST-запрос на {string} с операндами {string}, {string}, системой счисления {string} и операцией {string}")
        fun `send POST request`(url: String, numA: String, numB: String, radix: String, operation: String) {
            val request = CalculationRequest(
                numA = numA,
                radixA = radix.toInt(),
                numB = numB,
                radixB = radix.toInt(),
                operation = operation[0]
            )

            lastResult = mockMvc.perform(
                post(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
        }

        @Когда("я отправляю GET-запрос на {string} с операцией {string} и датой {string}")
        fun `send GET request`(url: String, operation: String, afterTimestamp: String) {
            lastResult = mockMvc.perform(
                get(url)
                    .param("operation", operation)
                    .param("afterTimestamp", afterTimestamp)
            )
        }

        @Тогда("я получаю ответ со статусом {int} OK")
        fun `I receive a response with status OK`(status: Int) {
            lastResult.andExpect(status().isOk)
        }

        @Тогда("я получаю ответ со статусом {int} Bad Request")
        fun `I receive a response with status Bad Request`(status: Int) {
            lastResult.andExpect(status().isBadRequest)
        }

        @И("тело ответа содержит результат {string}")
        fun `response body contains result`(expectedResult: String) {
            lastResult.andExpect(jsonPath("$.result").value(expectedResult))
        }

        @И("в базе данных сохранена одна запись об операции с результатом {string}")
        fun `one record is saved in the database with result`(expectedResult: String) {
            val history = repository.findAll()
            assertEquals(1, history.size)
            assertEquals(expectedResult, history[0].result)
        }

        @И("тело ответа содержит список из {int} операции")
        fun `response body contains a list of operations`(count: Int) {
            lastResult.andExpect(jsonPath("$.length()").value(count))
        }

        @И("эта операция имеет результат {string}")
        fun `this operation has the result`(expectedResult: String) {
            lastResult.andExpect(jsonPath("$[0].result").value(expectedResult))
        }

        @Тогда("попытка выполнить вычисление с числами {string}, {string} и каждой из операций из списка {string} должна завершиться с ошибкой {int} Bad Request")
        fun `attempt to calculate with invalid operations should fail`(
            numA: String,
            numB: String,
            invalidOps: String,
            statusCode: Int
        ) {
            val operationList = invalidOps.split(", ")

            for (op in operationList) {
                println("Проверяю невалидную операцию: '$op'")

                val request = CalculationRequest(
                    numA = numA,
                    radixA = 10,
                    numB = numB,
                    radixB = 10,
                    operation = op[0]
                )

                mockMvc.perform(
                    post("/api/calculator/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                )
                    .andExpect(status().isBadRequest)
            }
        }

        @Тогда("проверка каждой из следующих невалидных комбинаций должна завершаться ошибкой {int} Bad Request:")
        fun `check invalid number formats`(statusCode: Int, invalidInputs: List<InvalidCalculationInput>) {
            println("--- Запуск проверки невалидных форматов чисел ---")
            for (input in invalidInputs) {
                println("Проверка: ${input.description}")

                val request = CalculationRequest(
                    numA = input.numA,
                    radixA = input.radixA,
                    numB = "1",
                    radixB = 10,
                    operation = '+'
                )

                mockMvc.perform(post("/api/calculator/calculate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest)
            }
            println("--- Проверка невалидных форматов чисел успешно завершена ---")
        }
    }
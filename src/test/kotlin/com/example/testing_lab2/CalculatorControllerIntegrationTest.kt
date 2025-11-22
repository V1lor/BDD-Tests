package com.example.testing_lab2

import com.example.testing_lab2.dto.CalculationRequest
import com.example.testing_lab2.dto.CalculationResponse
import com.example.testing_lab2.repository.CalculationHistoryRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import com.example.testing_lab2.entity.CalculationHistory
import org.springframework.test.web.servlet.get
import com.fasterxml.jackson.module.kotlin.readValue

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class CalculatorControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var repository: CalculationHistoryRepository

    @AfterEach
    fun cleanup() {
        repository.deleteAll()
    }

    private fun prepareHistoryData(history: List<CalculationHistory>) {
        repository.saveAll(history)
    }

    private fun readJsonFile(filePath: String): String {
        return this::class.java.classLoader.getResource(filePath)!!.readText()
    }

    companion object {
        @Container
        val postgresqlContainer = PostgreSQLContainer<Nothing>("postgres:16-alpine").apply {
            withDatabaseName("testdb")
            withUsername("test")
            withPassword("test")
        }

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgresqlContainer::getJdbcUrl)
            registry.add("spring.datasource.password", postgresqlContainer::getPassword)
            registry.add("spring.datasource.username", postgresqlContainer::getUsername)
        }
    }

    @Test
    @DisplayName("POST /api/calculator/calculate - должен выполнить сложение и сохранить в БД")
    fun `should perform addition and save to database`() {
        // Гарантируем чистую БД перед тестом
        repository.deleteAll()

        val requestJson = readJsonFile("testdata/addition_request.json")
        val expectedResponseJson = readJsonFile("testdata/addition_response.json")

        val requestObject = objectMapper.readValue(requestJson, CalculationRequest::class.java)
        val expectedResult = objectMapper.readValue(expectedResponseJson, CalculationResponse::class.java).result


        mockMvc.post("/api/calculator/calculate") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                content { json(expectedResponseJson) }
            }

        val historyEntries = repository.findAll()
        assertEquals(1, historyEntries.size)

        val entry = historyEntries[0]

        assertAll("Проверка сохраненной записи в БД",
            { assertEquals(requestObject.numA, entry.firstOperand, "Неверный первый операнд") },
            { assertEquals(requestObject.radixA, entry.firstOperandRadix, "Неверная с/с первого операнда") },
            { assertEquals(requestObject.numB, entry.secondOperand, "Неверный второй операнд") },
            { assertEquals(requestObject.radixB, entry.secondOperandRadix, "Неверная с/с второго операнда") },
            { assertEquals(requestObject.operation, entry.operation, "Неверная операция") },
            { assertEquals(expectedResult, entry.result, "Неверный результат") }
        )
    }

    @Test
    @DisplayName("GET /api/calculator/history - должен вернуть отфильтрованную историю операций из JSON")
    fun `should return filtered history`() {
        // Гарантируем чистую БД перед тестом
        repository.deleteAll()

        val historyJson = readJsonFile("testdata/history_data.json")
        val historyData: List<CalculationHistory> = objectMapper.readValue(historyJson)
        prepareHistoryData(historyData)

        val requestParamsJson = readJsonFile("testdata/history_request_params.json")
        val expectedResponseJson = readJsonFile("testdata/history_expected_response.json")

        val requestParams: Map<String, String> = objectMapper.readValue(requestParamsJson)

        mockMvc.get("/api/calculator/history") {
            param("operation", requestParams["operation"]!!)
            param("afterTimestamp", requestParams["afterTimestamp"]!!)
        }
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                content { json(expectedResponseJson, strict = false) }
            }
    }
}
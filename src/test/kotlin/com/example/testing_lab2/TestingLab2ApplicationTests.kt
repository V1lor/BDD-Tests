package com.example.testing_lab2

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@Import(TestcontainersConfiguration::class)
@SpringBootTest
class TestingLab2ApplicationTests {

	@Test
	fun contextLoads() {
	}

}

package com.example.testing_lab2

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<TestingLab2Application>().with(TestcontainersConfiguration::class).run(*args)
}

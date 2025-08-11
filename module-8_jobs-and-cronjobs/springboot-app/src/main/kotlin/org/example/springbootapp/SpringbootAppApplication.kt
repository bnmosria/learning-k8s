package org.example.springbootapp

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SpringbootAppApplication

fun main(args: Array<String>) {
	runApplication<SpringbootAppApplication>(*args)
}

package org.example.springbootapp.controller

import org.example.springbootapp.persistence.DemoEntity
import org.example.springbootapp.persistence.DemoRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController(private val repo: DemoRepository) {
    @GetMapping("/hello")
    fun sayHello(): String {
        val entity = DemoEntity(name = "K8s User")
        repo.save(entity)
        println("Saved entity: $entity")
        return "Hello from Kubernetes v2!"
    }

    @GetMapping("/hello/{id}")
    fun getDemo(@PathVariable id: Long): ResponseEntity<DemoEntity> {
        val entity = repo.findById(id)
            .orElseThrow { RuntimeException("Entity not found") }

        return ResponseEntity.ok(entity)
    }
}

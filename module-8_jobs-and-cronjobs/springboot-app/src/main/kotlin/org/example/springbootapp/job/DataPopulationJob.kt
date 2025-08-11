package org.example.springbootapp.job

import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import org.example.springbootapp.persistence.DemoEntity
import org.example.springbootapp.persistence.DemoRepository
import java.io.File

@Component
class DataPopulationJob(private val repo: DemoRepository) : CommandLineRunner {

    override fun run(vararg args: String?) {
        println("Starting data population job...")

        // Populate DB with sample data
        val entities = listOf(
            DemoEntity(name = "Alice"),
            DemoEntity(name = "Bob"),
            DemoEntity(name = "Charlie")
        )
        repo.saveAll(entities)
        println("Saved ${entities.size} entities.")

        // Generate CSV from DB data
        val allEntities = repo.findAll()
        val csvContent = StringBuilder("id,name\n")
        allEntities.forEach { csvContent.append("${it.id},${it.name}\n") }

        val file = File("/data/output.csv")
        file.writeText(csvContent.toString())

        println("CSV generated at /data/output.csv")

        // Exit application after job completes
        System.exit(0)
    }
}

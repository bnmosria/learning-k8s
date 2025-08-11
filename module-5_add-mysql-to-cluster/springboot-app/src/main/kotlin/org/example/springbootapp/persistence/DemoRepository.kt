package org.example.springbootapp.persistence

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface DemoRepository : CrudRepository<DemoEntity, Long>

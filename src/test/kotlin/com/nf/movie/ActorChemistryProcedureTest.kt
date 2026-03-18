package com.nf.movie

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.neo4j.harness.Neo4j
import org.neo4j.harness.Neo4jBuilders

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ActorChemistryProcedureTest {

    private lateinit var neo4j: Neo4j

    @BeforeAll
    fun setup() {
        neo4j = Neo4jBuilders.newInProcessBuilder()
            .withProcedure(ActorChemistryProcedure::class.java)
            .withFixture(
                """
                CREATE (alice:Person {name: 'Alice'})
                CREATE (bob:Person {name: 'Bob'})
                CREATE (cara:Person {name: 'Cara'})
                CREATE (dan:Person {name: 'Dan'})

                CREATE (m1:Movie {title: 'M1'})
                CREATE (m2:Movie {title: 'M2'})
                CREATE (m3:Movie {title: 'M3'})
                CREATE (m4:Movie {title: 'M4'})
                CREATE (m5:Movie {title: 'M5'})
                CREATE (m6:Movie {title: 'M6'})

                CREATE (alice)-[:ACTED_IN]->(m1)
                CREATE (bob)-[:ACTED_IN]->(m1)
                CREATE (cara)-[:ACTED_IN]->(m1)

                CREATE (alice)-[:ACTED_IN]->(m2)
                CREATE (bob)-[:ACTED_IN]->(m2)
                CREATE (alice)-[:ACTED_IN]->(m2)

                CREATE (alice)-[:ACTED_IN]->(m3)
                CREATE (cara)-[:ACTED_IN]->(m3)

                CREATE (bob)-[:ACTED_IN]->(m4)
                CREATE (cara)-[:ACTED_IN]->(m4)

                CREATE (alice)-[:ACTED_IN]->(m5)
                CREATE (dan)-[:ACTED_IN]->(m5)

                CREATE (bob)-[:ACTED_IN]->(m6)
                CREATE (dan)-[:ACTED_IN]->(m6)
                """
            )
            .build()
    }

    @AfterAll
    fun teardown() {
        neo4j.close()
    }

    private fun queryRows(cypher: String): List<Map<String, Any?>> {
        val db = neo4j.defaultDatabaseService()
        return db.beginTx().use { tx ->
            val result = tx.execute(cypher)
            val rows = mutableListOf<Map<String, Any?>>()
            while (result.hasNext()) {
                rows.add(result.next())
            }
            rows
        }
    }

    @Test
    fun `returns ranked actor pairs with deterministic ordering`() {
        val rows = queryRows(
            """
            CALL nf.movie.actorChemistry(10) YIELD actor1, actor2, count
            RETURN actor1, actor2, count
            """.trimIndent()
        )

        val simplified = rows.map {
            Triple(
                it["actor1"] as String,
                it["actor2"] as String,
                (it["count"] as Number).toLong()
            )
        }

        val expected = listOf(
            Triple("Alice", "Bob", 2L),
            Triple("Alice", "Cara", 2L),
            Triple("Bob", "Cara", 2L),
            Triple("Alice", "Dan", 1L),
            Triple("Bob", "Dan", 1L)
        )

        assertEquals(expected, simplified)
    }

    @Test
    fun `limit returns only top rows`() {
        val rowCount = queryRows(
            """
            CALL nf.movie.actorChemistry(2) YIELD actor1, actor2, count
            RETURN count(*) AS rowCount
            """.trimIndent()
        ).first()["rowCount"] as Number

        assertEquals(2L, rowCount.toLong())
    }

    @Test
    fun `non-positive limit returns empty stream`() {
        val zeroLimitCount = queryRows(
            """
            CALL nf.movie.actorChemistry(0) YIELD actor1, actor2, count
            RETURN count(*) AS rowCount
            """.trimIndent()
        ).first()["rowCount"] as Number

        val negativeLimitCount = queryRows(
            """
            CALL nf.movie.actorChemistry(-5) YIELD actor1, actor2, count
            RETURN count(*) AS rowCount
            """.trimIndent()
        ).first()["rowCount"] as Number

        assertEquals(0L, zeroLimitCount.toLong())
        assertEquals(0L, negativeLimitCount.toLong())
    }
}


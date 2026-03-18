package com.nf.movie

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.neo4j.harness.Neo4j
import org.neo4j.harness.Neo4jBuilders

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CareerSpanFunctionTest {

    private lateinit var neo4j: Neo4j

    @BeforeAll
    fun setup() {
        neo4j = Neo4jBuilders.newInProcessBuilder()
            .withFunction(CareerSpanFunction::class.java)
            .withFixture(
                """
                CREATE (tom:Person {name: 'Tom Hanks'})
                CREATE (m1:Movie {title: 'Movie A', released: 1994})
                CREATE (m2:Movie {title: 'Movie B', released: '2000'})
                CREATE (m3:Movie {title: 'Movie C', released: 'unknown'})
                CREATE (m4:Movie {title: 'Movie D'})
                CREATE (m5:Movie {title: 'Movie E', released: -3})
                CREATE (tom)-[:ACTED_IN]->(m1)
                CREATE (tom)-[:ACTED_IN]->(m2)
                CREATE (tom)-[:ACTED_IN]->(m3)
                CREATE (tom)-[:ACTED_IN]->(m4)
                CREATE (tom)-[:ACTED_IN]->(m5)

                CREATE (empty:Person {name: 'No Valid Years'})
                CREATE (bad1:Movie {title: 'Bad 1', released: 'n/a'})
                CREATE (bad2:Movie {title: 'Bad 2', released: -10})
                CREATE (empty)-[:ACTED_IN]->(bad1)
                CREATE (empty)-[:ACTED_IN]->(bad2)
                """
            )
            .build()
    }

    @AfterAll
    fun teardown() {
        neo4j.close()
    }

    private fun queryScalar(cypher: String, column: String): Any? {
        val db = neo4j.defaultDatabaseService()
        return db.beginTx().use { tx ->
            val result = tx.execute(cypher)
            if (result.hasNext()) result.next()[column] else null
        }
    }

    @Test
    fun `career span uses inclusive formula and ignores invalid years`() {
        val span = (queryScalar(
            "MATCH (p:Person {name: 'Tom Hanks'}) RETURN nf.movie.careerSpan(p) AS span",
            "span"
        ) as Number).toLong()

        // Valid years are 1994 and 2000, so inclusive span is 7 years.
        assertEquals(7L, span)
    }

    @Test
    fun `career span returns 0 when no valid years exist`() {
        val span = (queryScalar(
            "MATCH (p:Person {name: 'No Valid Years'}) RETURN nf.movie.careerSpan(p) AS span",
            "span"
        ) as Number).toLong()

        assertEquals(0L, span)
    }
}



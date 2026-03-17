package com.example.neo4j

import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.neo4j.harness.Neo4j
import org.neo4j.harness.Neo4jBuilders

/**
 * Integration test that spins up an **embedded Neo4j** instance,
 * loads our functions, seeds a tiny Movie Graph, and asserts the
 * popularity score is calculated correctly.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PopularityScoreFunctionTest {

    private lateinit var neo4j: Neo4j

    @BeforeAll
    fun setup() {
        neo4j = Neo4jBuilders.newInProcessBuilder()
            .withFunction(PopularityScoreFunction::class.java)
            .withFunction(GreetingFunction::class.java)
            .withFixture(
                """
                CREATE (tom:Person {name: 'Tom Hanks'})
                CREATE (m1:Movie  {title: 'Forrest Gump'})
                CREATE (m2:Movie  {title: 'Cast Away'})
                CREATE (m3:Movie  {title: 'The Green Mile'})
                CREATE (m4:Movie  {title: 'Toy Story'})
                CREATE (tom)-[:ACTED_IN]->(m1)
                CREATE (tom)-[:ACTED_IN]->(m2)
                CREATE (tom)-[:ACTED_IN]->(m3)
                CREATE (tom)-[:ACTED_IN]->(m4)

                CREATE (meg:Person {name: 'Meg Ryan'})
                CREATE (m5:Movie {title: 'Sleepless'})
                CREATE (meg)-[:ACTED_IN]->(m5)

                CREATE (critic1:Person {name: 'Critic One'})
                CREATE (critic2:Person {name: 'Critic Two'})
                CREATE (critic3:Person {name: 'Critic Three'})
                CREATE (critic4:Person {name: 'Critic Four'})
                CREATE (critic1)-[:REVIEWED {rating: 8.8}]->(m1)
                CREATE (critic2)-[:REVIEWED {rating: 7.8}]->(m2)
                CREATE (critic3)-[:REVIEWED {rating: 8.6}]->(m3)
                CREATE (critic4)-[:REVIEWED {rating: 6.8}]->(m5)

                CREATE (unknown:Person {name: 'Unknown Actor'})
                """
            )
            .build()
    }

    @AfterAll
    fun teardown() {
        neo4j.close()
    }

    /** Helper: run a Cypher query and return the first row's column value. */
    private fun queryScalar(cypher: String, column: String): Any? {
        val db = neo4j.defaultDatabaseService()
        val tx = db.beginTx()
        return tx.use {
            val result = tx.execute(cypher)
            if (result.hasNext()) result.next()[column] else null
        }
    }

    // ── Tests ──────────────────────────────────────────────────────────

    @Test
    fun `popularity score for Tom Hanks`() {
        val score = (queryScalar(
            "RETURN movie.popularityScore('Tom Hanks') AS score", "score"
        ) as Number).toDouble()
        assertEquals(25.2, score, 0.01, "Tom Hanks popularity score")
    }

    @Test
    fun `popularity score for Meg Ryan`() {
        val score = (queryScalar(
            "RETURN movie.popularityScore('Meg Ryan') AS score", "score"
        ) as Number).toDouble()
        assertEquals(6.8, score, 0.01)
    }

    @Test
    fun `popularity score for unknown actor returns 0`() {
        val score = (queryScalar(
            "RETURN movie.popularityScore('Unknown Actor') AS score", "score"
        ) as Number).toDouble()
        assertEquals(0.0, score, 0.01)
    }

    @Test
    fun `greet function works`() {
        val greeting = queryScalar(
            "RETURN movie.greet('World') AS g", "g"
        )
        assertEquals("Hello, World!", greeting)
    }
}

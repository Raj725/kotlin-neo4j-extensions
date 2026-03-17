package com.example.neo4j

// ── Neo4j API imports ──────────────────────────────────────────────────────
import org.neo4j.graphdb.GraphDatabaseService   // gives us access to the database
import org.neo4j.graphdb.Transaction             // for running internal queries
import org.neo4j.procedure.Context               // Neo4j injects dependencies here
import org.neo4j.procedure.Description           // documents the function in Neo4j
import org.neo4j.procedure.Name                  // names function parameters
import org.neo4j.procedure.UserFunction          // marks a method as a Cypher function

/**
 * # PopularityScoreFunction
 *
 * A **user-defined function** that Neo4j exposes to Cypher.
 *
 * ## What it does
 * Given an actor's name it calculates:
 *
 *     popularity = numberOfMovies × averageRating
 *
 * So an actor who appeared in 5 movies with an average rating of 8.0
 * would score 5 × 8.0 = **40.0**.
 *
 * ## How Neo4j discovers it
 * Neo4j scans any JAR in the `plugins/` folder for classes that contain
 * methods annotated with `@UserFunction` or `@Procedure`.  That's it —
 * no XML or YAML config needed.
 *
 * ## Movie-graph schema assumed
 * ```
 * (:Person {name})-[:ACTED_IN]->(:Movie {title})<-[:REVIEWED {rating}]-(:Person)
 * ```
 */
class PopularityScoreFunction {

    // ── Neo4j injects the database reference automatically ─────────────
    @JvmField                       // Kotlin needs this so Neo4j can see the field
    @Context
    var db: GraphDatabaseService? = null

    // ══════════════════════════════════════════════════════════════════════
    //  The actual function that Cypher can call
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Calculate an actor's popularity score.
     *
     * Usage in Cypher:
     * ```cypher
     * RETURN movie.popularityScore("Tom Hanks") AS score
     * ```
     *
     * @param actorName  the `name` property on a `:Person` node
     * @return           popularity score (Double), or 0.0 if the actor is
     *                   not found or has no rated movies
     */
    @UserFunction("movie.popularityScore")       // ← function name in Cypher
    @Description(
        "Calculates an actor's popularity score: numberOfMovies × averageRating. " +
        "Returns 0.0 when the actor is not found or has no rated movies."
    )
    fun popularityScore(
        @Name("actorName") actorName: String     // ← parameter name shown in docs
    ): Double {

        // ------------------------------------------------------------------
        // 1.  Open a read-only transaction so we can query the graph
        // ------------------------------------------------------------------
        val tx: Transaction = db!!.beginTx()

        return tx.use {  // `use` closes the transaction automatically

            // --------------------------------------------------------------
            // 2.  Run a Cypher query that finds:
            //       • how many acted-in movies have at least one rating
            //       • the average rating from REVIEWED relationships
            // --------------------------------------------------------------
            val cypher = """
                MATCH (:Person {name: ${'$'}actorName})-[:ACTED_IN]->(m:Movie)<-[r:REVIEWED]-()
                WHERE r.rating IS NOT NULL
                RETURN count(DISTINCT m) AS movieCount,
                       avg(r.rating)      AS avgRating
            """.trimIndent()

            val result = tx.execute(cypher, mapOf("actorName" to actorName))

            // --------------------------------------------------------------
            // 3.  Read the single result row
            // --------------------------------------------------------------
            if (result.hasNext()) {
                val row = result.next()

                val movieCount = (row["movieCount"] as? Number)?.toDouble() ?: 0.0
                val avgRating  = (row["avgRating"]  as? Number)?.toDouble() ?: 0.0

                // ----------------------------------------------------------
                // 4.  Popularity formula:  numberOfMovies × averageRating
                // ----------------------------------------------------------
                movieCount * avgRating
            } else {
                // Actor not found or zero matches → score is 0
                0.0
            }
        }
    }
}

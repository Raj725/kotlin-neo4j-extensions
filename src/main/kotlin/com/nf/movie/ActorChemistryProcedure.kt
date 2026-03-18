package com.nf.movie

import org.neo4j.graphdb.Direction
import org.neo4j.graphdb.GraphDatabaseService
import org.neo4j.graphdb.Label
import org.neo4j.graphdb.RelationshipType
import org.neo4j.procedure.Context
import org.neo4j.procedure.Description
import org.neo4j.procedure.Mode
import org.neo4j.procedure.Name
import org.neo4j.procedure.Procedure
import java.util.stream.Stream

/**
 * Streams actor pairs ranked by how many movies they appeared in together.
 *
 * Graph shape assumed:
 * (:Person {name})-[:ACTED_IN]->(:Movie)
 */
class ActorChemistryProcedure {

    @JvmField
    @Context
    var db: GraphDatabaseService? = null

    /**
     * Result row returned by the procedure.
     * Neo4j reads public fields from this class for YIELD columns.
     */
    data class ActorChemistryResult(
        @JvmField val actor1: String,
        @JvmField val actor2: String,
        @JvmField val count: Long
    )

    /**
     * Internal map key that keeps the pair order stable (actor1 <= actor2).
     */
    private data class ActorPair(val actor1: String, val actor2: String)

    @Procedure(name = "nf.movie.actorChemistry", mode = Mode.READ)
    @Description(
        "Ranks actor pairs by number of shared movies. " +
            "Returns actor1, actor2, count sorted by count DESC, actor1 ASC, actor2 ASC."
    )
    fun actorChemistry(
        @Name("limit") limit: Long
    ): Stream<ActorChemistryResult> {
        if (limit <= 0) return Stream.empty()

        val movieLabel = Label.label("Movie")
        val actedIn = RelationshipType.withName("ACTED_IN")
        val pairCounts = mutableMapOf<ActorPair, Long>()

        db!!.beginTx().use { tx ->
            val movies = tx.findNodes(movieLabel)

            while (movies.hasNext()) {
                val movie = movies.next()

                // Use a set so duplicate ACTED_IN relationships do not inflate one movie's contribution.
                val actorsInMovie = linkedSetOf<String>()
                for (relationship in movie.getRelationships(Direction.INCOMING, actedIn)) {
                    val actor = relationship.startNode
                    val actorName = actor.getProperty("name", null) as? String
                    if (!actorName.isNullOrBlank()) {
                        actorsInMovie.add(actorName)
                    }
                }

                if (actorsInMovie.size < 2) continue

                val sortedActors = actorsInMovie.sorted()
                for (i in 0 until sortedActors.size - 1) {
                    for (j in i + 1 until sortedActors.size) {
                        val pair = ActorPair(sortedActors[i], sortedActors[j])
                        pairCounts[pair] = (pairCounts[pair] ?: 0L) + 1L
                    }
                }
            }
        }

        val limited = pairCounts.entries
            .map { (pair, collaborationCount) ->
                ActorChemistryResult(pair.actor1, pair.actor2, collaborationCount)
            }
            .sortedWith(
                compareByDescending<ActorChemistryResult> { it.count }
                    .thenBy { it.actor1 }
                    .thenBy { it.actor2 }
            )
            .take(limit.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())

        return limited.stream()
    }
}


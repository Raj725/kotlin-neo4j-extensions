package com.example.neo4j

import org.neo4j.graphdb.Direction
import org.neo4j.graphdb.Node
import org.neo4j.graphdb.RelationshipType
import org.neo4j.procedure.Description
import org.neo4j.procedure.Name
import org.neo4j.procedure.UserFunction

/**
 * Calculates how long an actor's career spans based on the years of movies
 * connected by [:ACTED_IN] relationships.
 */
class CareerSpanFunction {

    @UserFunction("movie.careerSpan")
    @Description(
        "Returns the inclusive career span in years for an actor node, " +
            "based on connected Movie.released values. Invalid years are ignored."
    )
    fun careerSpan(
        @Name("actor") actor: Node?
    ): Long {
        if (actor == null) return 0

        val actedIn = RelationshipType.withName("ACTED_IN")
        val years = mutableListOf<Int>()

        // Walk from the actor to connected movies and collect valid release years.
        for (relationship in actor.getRelationships(Direction.OUTGOING, actedIn)) {
            val movie = relationship.endNode
            val parsedYear = parseYear(movie.getProperty("released", null))
            if (parsedYear != null) {
                years.add(parsedYear)
            }
        }

        if (years.isEmpty()) return 0

        val minYear = years.minOrNull() ?: return 0
        val maxYear = years.maxOrNull() ?: return 0

        // Inclusive span means both boundary years count.
        return (maxYear - minYear + 1).toLong()
    }

    /**
     * Converts a Movie.released value to a valid year.
     * Supports numbers and numeric strings and ignores everything else.
     */
    private fun parseYear(value: Any?): Int? {
        val year = when (value) {
            is Number -> value.toInt()
            is String -> value.trim().toIntOrNull()
            else -> null
        } ?: return null

        return if (year > 0) year else null
    }
}


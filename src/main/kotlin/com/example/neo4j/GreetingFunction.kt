package com.example.neo4j

import org.neo4j.procedure.Description
import org.neo4j.procedure.Name
import org.neo4j.procedure.UserFunction

/**
 * # GreetingFunction  (bonus example)
 *
 * A trivial function included as a **template** you can copy when
 * adding new functions to this plugin.
 *
 * Usage in Cypher:
 * ```cypher
 * RETURN movie.greet("Neo4j") AS greeting
 * // → "Hello, Neo4j!"
 * ```
 */
class GreetingFunction {

    /**
     * Returns a friendly greeting.
     *
     * This function doesn't query the graph — it shows that a
     * `@UserFunction` can be a pure computation too.
     */
    @UserFunction("movie.greet")
    @Description("Returns a friendly greeting string. Useful as a smoke-test after deploying the plugin.")
    fun greet(
        @Name("name") name: String
    ): String {
        return "Hello, $name!"
    }
}


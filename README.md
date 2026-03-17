# Neo4j Movie Graph – Popularity Score Function

A **Kotlin** user-defined function for Neo4j that calculates an actor's
popularity score from the Movie Graph.

```
popularity = numberOfRatedMovies × averageRating
```

---

## 📋 Prerequisites

| Tool   | Minimum version | Check command       |
|--------|-----------------|---------------------|
| Java   | 17              | `java -version`     |
| Maven  | 3.8+            | `mvn -version`      |
| Neo4j  | 5.x             | `neo4j version`     |

### Quick install (macOS – Homebrew)

```bash
brew install openjdk@17
brew install maven
brew install neo4j            # community edition
```

> **Tip:** Make sure `JAVA_HOME` points to Java 17+.

---

## 🗂 Project structure

```
.
├── pom.xml                                        # Maven build config
├── README.md
└── src
    ├── main/kotlin/com/nf/neo4j
    │   ├── PopularityScoreFunction.kt             # ★ Main function
    │   ├── CareerSpanFunction.kt                  # Career span helper
    │   └── GreetingFunction.kt                    # Bonus template
    └── test/kotlin/com/nf/neo4j
        ├── PopularityScoreFunctionTest.kt         # Integration tests
        └── CareerSpanFunctionTest.kt              # Function integration tests
```

---

## 🔨 Build the JAR

```bash
# From the project root:
mvn clean package -DskipTests
```

The fat JAR (with Kotlin stdlib bundled) is generated at:

```
target/nf-neo4j-movie-functions-1.0.0.jar
```

### Run tests (optional – needs ~30 s for embedded Neo4j)

```bash
mvn test
```

---

## 🚀 Deploy to Neo4j

### 1. Copy the JAR

```bash
# Find your Neo4j plugins directory:
#   Homebrew default : /usr/local/var/neo4j/plugins/
#   Neo4j Desktop    : check Settings → Open Folder → Plugins
#   Linux default    : /var/lib/neo4j/plugins/

cp target/nf-neo4j-movie-functions-1.0.0.jar  <NEO4J_PLUGINS_DIR>/
```

### 2. Allow the function (Neo4j 5.x security)

Edit **neo4j.conf** and add (or append to) the allowlist:

```properties
dbms.security.procedures.unrestricted=movie.*
```

### 3. Restart Neo4j

```bash
neo4j restart          # Homebrew / Linux service
# or click Restart in Neo4j Desktop
```

---

## 🎬 Seed the Movie Graph (if needed)

If your database is empty, paste this into the Neo4j Browser:

```cypher
CREATE (tom:Person   {name: 'Tom Hanks'})
CREATE (meg:Person   {name: 'Meg Ryan'})
CREATE (m1:Movie     {title: 'Forrest Gump',   rating: 8.8})
CREATE (m2:Movie     {title: 'Cast Away',      rating: 7.8})
CREATE (m3:Movie     {title: 'The Green Mile', rating: 8.6})
CREATE (m4:Movie     {title: 'Sleepless in Seattle', rating: 6.8})
CREATE (tom)-[:ACTED_IN]->(m1)
CREATE (tom)-[:ACTED_IN]->(m2)
CREATE (tom)-[:ACTED_IN]->(m3)
CREATE (meg)-[:ACTED_IN]->(m4)
```

> You can also run `:play movies` in Neo4j Browser to load the built-in
> movie dataset – just add a `rating` property to the Movie nodes.

---

## ✅ Use the function in Cypher

### Basic call

```cypher
RETURN movie.popularityScore("Tom Hanks") AS score
// → 25.2   (3 movies × avg 8.4)
```

### Rank all actors by popularity

```cypher
MATCH (p:Person)
RETURN p.name AS actor,
       movie.popularityScore(p.name) AS score
ORDER BY score DESC
```

### Smoke-test (bonus greeting function)

```cypher
RETURN movie.greet("Neo4j") AS greeting
// → "Hello, Neo4j!"
```

### List all registered functions from this plugin

```cypher
SHOW FUNCTIONS YIELD name WHERE name STARTS WITH 'movie.'
```

---

## ➕ Adding more functions / procedures

1. Create a new `.kt` file in `src/main/kotlin/com/nf/neo4j/`.
2. Annotate your method with `@UserFunction("movie.yourName")` or
   `@Procedure("movie.yourProcedure")`.
3. Rebuild (`mvn clean package -DskipTests`) and redeploy the JAR.

Use `GreetingFunction.kt` as a copy-paste template.

---

## 📝 Notes

* **Scope: `provided`** – The Neo4j dependency is only needed at compile
  time; Neo4j already has it at runtime. Never shade Neo4j itself into
  your JAR.
* **Fat JAR** – We use `maven-shade-plugin` to bundle the Kotlin stdlib
  so Neo4j can find it.
* **Formula** – Tweak `PopularityScoreFunction.kt` to change the scoring
  algorithm (e.g., weighted by release year).

---

## License

MIT – do whatever you want with this code.


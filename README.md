# NF Neo4j Extensions

Reusable Neo4j user-defined functions and procedures written in Kotlin.
This project builds a single JAR and currently ships movie graph extensions.

## Prerequisites

| Tool  | Minimum version | Check command   |
|-------|-----------------|-----------------|
| Java  | 17              | `java -version` |
| Maven | 3.8+            | `mvn -version`  |
| Neo4j | 5.x             | `neo4j version` |

## Quickstart

1. Build the extension JAR.
2. Copy it to Neo4j `plugins`.
3. Allow the `nf.*` namespace and restart Neo4j.
4. Load the Desktop sample movie dataset with `:play movies`.

Movie-specific function/procedure usage is documented in
`src/main/kotlin/com/nf/movie/README.md`.

## Libraries

| Library | Package | Cypher namespace | Status | Docs |
|---------|---------|------------------|--------|------|
| Movie | `com.nf.movie` | `nf.movie.*` | Available | `src/main/kotlin/com/nf/movie/README.md` |
| Graph | `com.nf.graph` | `nf.graph.*` | Planned | TBD |
| Analytics | `com.nf.analytics` | `nf.analytics.*` | Planned | TBD |

## Build

```bash
mvn clean package -DskipTests
```

Generated JAR:

```
target/nf-neo4j-extensions-1.0.0.jar
```

Run tests:

```bash
mvn test
```

## Deploy to Neo4j

Copy the JAR to your Neo4j plugins directory:

```bash
cp target/nf-neo4j-extensions-1.0.0.jar <NEO4J_PLUGINS_DIR>/
```

In `neo4j.conf`, allow the extension namespace:

```properties
dbms.security.procedures.unrestricted=nf.*
```

Restart Neo4j after changing config.

## Data Setup

Use Neo4j Desktop's sample movie dataset:

```cypher
:play movies
```

## Add More Libraries

- Keep shared package ownership under `com.nf`.
- Add domain libraries as subpackages (for example `com.nf.movie`).
- Expose Cypher APIs under `nf.<domain>.<name>`.

## License

MIT


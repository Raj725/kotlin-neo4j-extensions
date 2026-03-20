# Movie Extensions (`com.nf.movie`)

Movie graph extensions exposed under the `nf.movie.*` namespace.

## Available APIs

- `nf.movie.popularityScore(actorName :: STRING) :: FLOAT`
- `nf.movie.careerSpan(actor :: NODE) :: INTEGER`
- `nf.movie.actorChemistry(limit :: INTEGER) :: (actor1, actor2, count)`

## Dataset

Use the Neo4j Desktop sample movie dataset:

```cypher
:play movies
```

The functions/procedures assume the standard sample shape:

```text
(:Person)-[:ACTED_IN]->(:Movie {released})
(:Person)-[:REVIEWED {rating}]->(:Movie)
```

## Example Queries

### Popularity score for one actor

```cypher
RETURN nf.movie.popularityScore("Tom Hanks") AS score
```

### Rank actors by popularity

```cypher
MATCH (p:Person)
RETURN p.name AS actor, nf.movie.popularityScore(p.name) AS score
ORDER BY score DESC
```

### Career span from acted-in movies

```cypher
MATCH (p:Person {name: "Tom Hanks"})
RETURN nf.movie.careerSpan(p) AS spanYears
```

### Rank actors by Career span

```cypher
MATCH (p:Person)
RETURN p.name AS actor, nf.movie.careerSpan(p) AS spanYears
ORDER BY spanYears DESC
```

### Actor pair chemistry

```cypher
CALL nf.movie.actorChemistry(10) YIELD actor1, actor2, count
RETURN actor1, actor2, count
```

### List this library's APIs

```cypher
SHOW FUNCTIONS YIELD name WHERE name STARTS WITH "nf.movie."
```

```cypher
SHOW PROCEDURES YIELD name WHERE name STARTS WITH "nf.movie."
```


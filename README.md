# Cars GraphQL API

A Kotlin, Spring Boot 3, and PostgreSQL catalog API. The GraphQL schema exposes queries and mutations for cars, plus subscriptions for updates and deletions.

## Run locally

Use JDK 21 and a local PostgreSQL instance. This example starts one with Docker.

```sh
docker run --rm --name cars-db -e POSTGRES_DB=carsdb \
  -e POSTGRES_USER=cars -e POSTGRES_PASSWORD=cars -p 5432:5432 postgres:16-alpine

# In another terminal
CARS_DB_PASSWORD=cars ./gradlew bootRun
```

Set `CARS_DB_URL`, `CARS_DB_USER`, and `CARS_DB_PASSWORD` to use another database. Open [GraphiQL](http://localhost:8080/graphiql) or send requests to `http://localhost:8080/graphql`.

## Try a subscription

Create a car in GraphiQL and keep the returned ID.

```graphql
mutation {
  addCar(car: {brand: "Toyota", model: "Corolla", color: "Red", year: 2024, price: 24000}) {
    id
    color
  }
}
```

Run `subscription { carUpdated { id color } }` in one tab. Update the car from another tab, replacing the example ID with the ID returned above.

```graphql
mutation {
  updateCar(id: "1", car: {brand: "Toyota", model: "Corolla", color: "Blue", year: 2024, price: 24000}) {
    id
    color
  }
}
```

The subscriber receives the changed color over `ws://localhost:8080/graphql`. `deleteCar` returns a Boolean indicating whether a car was deleted, and `carDeleted` publishes the deleted record. Subscription events are kept in memory on the running server.

## Tests

```sh
./gradlew test
```

Tests run without a database. They cover controller behavior and exercise the actual Spring GraphQL schema, including a mutation followed by a subscription event.

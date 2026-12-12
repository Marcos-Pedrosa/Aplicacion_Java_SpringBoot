
Small Spring Boot application that I built to practice the main layers of a web backend: a JPA entity, repository, service, an MVC interface rendered with Thymeleaf, a REST API, and an HTTP client for an external API.

> **Note:** this is a learning project. The Pokémon data comes from the public [PokéAPI](https://pokeapi.co).

## What it does

- **Articles (CRUD)**: list, view, create, edit and delete articles, through a web interface (Thymeleaf) and through a REST API. Input is validated on the server (required name, non-negative quantity and price) and errors are shown next to each field.
- **Pokémon search**: type a name on the home page and the app queries the PokéAPI and shows a card with image, type, height and weight. Unknown names and API outages are handled with a clear message instead of a stack trace.

## Tech stack

- Java 17+, Spring Boot 3.5 (Web, Data JPA, Thymeleaf, Validation)
- H2 in-memory database (MySQL driver included for switching, see `application.properties`)
- JUnit 5, Mockito and MockMvc for tests
- Maven (wrapper included, nothing to install)

## Run it

```bash
./mvnw spring-boot:run        # on Windows: mvnw.cmd spring-boot:run
```

Then open <http://localhost:8080>. The database starts with five sample articles (`src/main/resources/import.sql`).

H2 console (development only): <http://localhost:8080/h2-console>, JDBC URL `jdbc:h2:mem:testdb`.

## Run the tests

```bash
./mvnw test
```

## Web pages

| URL | Description |
|---|---|
| `/` | Home page with the Pokémon search |
| `/articulo/lista` | List of articles |
| `/articulo/id/{id}` | Article detail |
| `/articulo/form` | Create article |
| `/articulo/form/id/{id}` | Edit article |
| `/pokemon/info/{nombre}` | Pokémon card |

Deleting an article is a `POST` (from the list page), not a link, so a crawler or a prefetch can never delete data.

## REST API

| Method | URL | Description | Success |
|---|---|---|---|
| GET | `/api/lista` | All articles | 200 |
| GET | `/api/articulo/{id}` | One article | 200 / 404 |
| POST | `/api/articulo` | Create (any `id` in the body is ignored) | 201 / 400 |
| PUT | `/api/articulo/{id}` | Update | 200 / 400 / 404 |
| DELETE | `/api/articulo/{id}` | Delete | 204 / 404 |

Example:

```bash
curl -X POST http://localhost:8080/api/articulo \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Webcam","cantidad":4,"enstock":true,"precio":29.90}'
```

## Project structure

```
src/main/java/com/example/miaplicacion3
├── configuration   RestTemplate bean (with timeouts)
├── controller      MVC controllers and REST controller
├── dto             Pokémon model for the PokéAPI response
├── entity          JPA entity (Articulo)
├── exception       Not-found and API-unavailable exceptions
├── repository      Spring Data JPA repository
└── service         Business logic
```


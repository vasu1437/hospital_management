# Backend — Spring Boot REST API

Run from this directory after starting MySQL and setting `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` in your terminal/IDE environment:

```powershell
mvn clean spring-boot:run
```

Java 25 and Maven 3.6.3+ are recommended. Spring Boot uses Hibernate to create/update the InnoDB tables for this student demo. Use `SEED_DEMO_DATA=true` to insert a small fictitious dataset into an empty database.

Base URL: `http://localhost:8080/api`

Main packages:
- `controller`: REST resource endpoints.
- `dto`: validated request and response records.
- `entity`: the five persistent JPA entities and enum statuses.
- `repository`: database access, constraints and pessimistic-lock queries.
- `service`: validation and appointment/slot business rules.
- `exception`: consistent safe API error responses.

Run tests with `mvn test`.

# inventory-platform — REST + SOAP, Java 11 → 21 migration target

A more complex migration demo than `product-catalog`: it combines REST and
SOAP in one app, and adds a genuine **library-incompatibility** scenario (not
just an outdated version) plus a **second, distinct** Spring Security removal
and a **plain dependency-hygiene** case. Target: **Java 21 / Spring Boot 3.5.5**.

## Endpoints

| Protocol | Path | Description |
|---|---|---|
| REST | `GET/POST /api/products`, `GET /api/products/{id}` | product catalog (validated) |
| REST | `GET/POST /api/orders`, `GET /api/orders/{id}` | place an order, checks stock |
| **SOAP** | `http://localhost:8080/services/inventory?wsdl` | `checkStock(code)`, `reserveStock(code, qty)` |

H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:inventory`).
Swagger UI: `http://localhost:8080/swagger-ui.html`.

## Migration work the agent must do

| Category | Where | Change |
|---|---|---|
| **Library incompatibility, not just outdated** | `pom.xml` | `cxf-spring-boot-starter-jaxws` 3.5.5 is built on `javax.servlet`. Spring Boot 3's embedded server is `jakarta.servlet`-based — the 3.x starter **cannot run on Boot 3 at all**. Must become `4.0.x`. |
| **Transitive namespace cascade** | `soap/InventoryService.java`, `InventoryServiceImpl.java`, `SoapConfig.java` | The CXF starter bump above transitively changes `javax.jws.*` → `jakarta.jws.*` and `javax.xml.ws.Endpoint` → `jakarta.xml.ws.Endpoint`. Note `org.apache.cxf.jaxws.EndpointImpl` does **not** move — only the JAX-WS standard type it implements does. A good test of whether the agent overreaches into unrelated CXF-package imports. |
| **Security rewrite #1** | `config/SecurityConfig.java` | `WebSecurityConfigurerAdapter` removed → `SecurityFilterChain` bean, lambda DSL. Must keep `/services/**` (SOAP) permitted alongside the REST/Swagger/H2 paths. |
| **Security rewrite #2 (distinct API)** | `config/MethodSecurityConfig.java` | `@EnableGlobalMethodSecurity` / `GlobalMethodSecurityConfiguration` removed → single `@EnableMethodSecurity` annotation, no superclass. Exercised by `@PreAuthorize` on `ProductService.create`. |
| **Library API break** | `pom.xml`, `config/OpenApiConfig.java` | springdoc `springdoc-openapi-ui` 1.7.0 → `springdoc-openapi-starter-webmvc-ui` 2.7.0+; `GroupedOpenApi` import moves package; `io.swagger.*` unchanged. |
| **Plain dependency hygiene (no forced break)** | `pom.xml` | `commons-lang3` pinned at `3.8.1`. Nothing fails if it's left alone — tests whether the agent upgrades it anyway, from knowledge, not from a compiler error. |
| Jakarta namespace | `model/*`, `dto/*`, `controller/*`, `exception/GlobalExceptionHandler.java` | `javax.persistence.*`, `javax.validation.*`, `javax.servlet.*` → `jakarta.*` |
| Deprecated API | `service/ProductService.java` | `new Integer(5)` → `Integer.valueOf(5)` |
| Test framework | 7 test classes | JUnit 4 → 5, including a `@SpringBootTest` SOAP **integration** test that calls the live endpoint via a CXF client proxy |
| Property migration | `application.properties` | two Boot-2-only properties to remove (build won't force this) |
| Version/build | `pom.xml` | parent 2.7.18 → 3.5.5, `java.version` 11 → 21, `junit-vintage-engine` removed |

## Test coverage (all JUnit 4)

| Layer | Classes |
|---|---|
| Service | ProductServiceTest, OrderServiceTest |
| Controller | ProductControllerTest, OrderControllerTest |
| Repository | ProductRepositoryTest, OrderRepositoryTest |
| **SOAP integration** | InventoryServiceSoapTest — boots the full app on a random port and calls the real SOAP endpoint through a CXF client, asserting `checkStock`/`reserveStock` actually work end-to-end |

The SOAP test is the strongest validation in this app: if the CXF upgrade or
the javax→jakarta rewrite is wrong, this is the test that will fail — a plain
compile success would not have caught a runtime SOAP wiring problem.

## Run the baseline (Java 11) first

```bash
cd inventory-platform
export JAVA_HOME=$(/usr/libexec/java_home -v 11)
mvn -q clean verify

mvn spring-boot:run
curl http://localhost:8080/api/products
curl http://localhost:8080/services/inventory?wsdl
```

I built this carefully but cannot run Maven in my own environment to confirm
the baseline compiles — **please run `mvn clean verify` on Java 11 yourself
before pointing the agent at it**, the same way you did for `product-catalog`.
If anything fails on the baseline, tell me the error and I'll fix it before
you spend agent iterations on it.

## Migrate with the agent

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

Point `MIGRATION_WORKSPACE` at this folder, then in `adk web`:

```
Analyze this repository and migrate it from Java 11 to Java 21 with a compatible Spring Boot version. Cover all needed changes: framework and library version upgrades, javax to jakarta imports, any library APIs that changed, removed, or became incompatible with the new stack (such as Spring Security configuration or the SOAP/CXF dependency), deprecated API replacements, obsolete or removed configuration properties, and test framework migration from JUnit 4 to JUnit 5. Apply the changes, validate with the tests, fix any failures, and produce a migration report listing every change made.
```

Given the added complexity (two Security rewrites, a SOAP namespace cascade,
and a library that's flatly incompatible rather than just outdated), I'd raise
`max_iterations` on `build_loop` to at least 8 for this app.

## What this app is testing beyond product-catalog

- Whether the agent recognizes a library as **incompatible with the new
  runtime stack**, not just "old" — the CXF starter is the test.
- Whether it correctly attributes a namespace change to its **root cause**
  (the pom.xml dependency bump), rather than treating `javax.jws`/`javax.xml.ws`
  as an isolated rename.
- Whether it can apply the **same removal pattern twice** with two different
  replacement shapes (`SecurityFilterChain` bean vs. a bare `@EnableMethodSecurity`
  annotation) without conflating them.
- Whether it upgrades a library **nobody asked it to touch** (commons-lang3) —
  the clearest signal of whether it's working from migration knowledge or only
  reacting to compiler errors.
- Whether SOAP, not just REST, survives the migration **behaviorally**, proven
  by an integration test that calls the live endpoint, not just a compile check.

✅ **Notes-style guide — “best order” to understand & wire this project**

---

### 0) Big picture flow (keep this mental model)

1. **Maven** resolves deps → compiles → runs tests → packages.
2. **Spring Boot** starts → component-scan → auto-config (web, JPA, etc.).
3. **Flyway** (if enabled) runs **before** JPA schema validation.
4. **HTTP request** hits Controller → Service → Repository → DB → DTO back.

---

### 1) Build/order of concern (Maven → Spring)

* **Maven phase order** (relevant bits): `compile` → `test` → `package`.
* **Plugins**: `maven-compiler-plugin` (Java 21 + annotation processors), `spring-boot-maven-plugin` (fat jar).
* **BOM**: imports Testcontainers versions; your test deps then omit `<version>`.

---

### 2) App startup order (Spring Boot)

1. `SpringApplication.run(...)`
2. **Component scan base**: `com.quarterwit.scrabbleplusbackend` (package of your main class)
   → finds `@Configuration`, `@Service`, `@Repository`, `@RestController`.
3. **Auto-config**: web, validation, JPA, HikariCP, etc.
4. **Flyway** runs (if `flyway.enabled: true`) → applies migrations.
5. **Hibernate** validates schema (`ddl-auto: validate`) after Flyway.
6. **Servlet container** starts (embedded Tomcat) on **port 8081** (per `application.yml`).

---

### 3) Request/response order (runtime)

`HTTP` → `PlayerController` → `PlayerService` → `PlayerRepository` (JPA) → `Player` entity ↔ DB
→ map to **record DTO** (`PlayerDTO`) → JSON → client.

---

### 4) Test execution order (practical)

* **Unit**: plain Mockito tests run fast (no Spring context).
* **Slice tests**: `@WebMvcTest` (controller-only), `@DataJpaTest` (JPA-only).
* **Full context**: `@SpringBootTest` (slowest, boots everything).
  Maven Surefire prints **`[INFO] Tests run …`** after each module/phase.

---

## 🔧 Concrete issues in your dump (fix these in order)

### A) **Package path mismatch (critical – beans won’t load)**

* File path: `shared\config\SecurityConfig.java`
* Declared package: `com.quarterwit.scrabbleplusbackend.shared.security`
* ✅ Fix one side so they **match** (either move file to `shared/security` or change `package` to `.shared.config`).

### B) **Empty classes (won’t compile or wire)**

* `auth/*`, `gameplay/*`, `lobby/*`, `shared/*` many **0-byte** files.
* ✅ Remove placeholders or add minimal class definitions; empty files can break builds or confuse IDEs.

### C) **Controller route vs tests**

* Controller: `@RequestMapping("/api/players")` → `GET /api/players/{id}`
* Test uses `/players/1`.
* ✅ Change test to `/api/players/1` **or** change controller base path.

### D) **Service API mismatch in tests**

* Your `PlayerService` has `get(Long id)` and `create(PlayerCreateRequest)`.
* Tests call `findById(1L)` and expect `create(...)` to return `Long`.
* ✅ Align tests **or** add methods:

    * `public PlayerDTO findById(Long id)` (delegate to `get`)
    * `public Long create(PlayerCreateRequest r)` (return `p.getId()`).

### E) **Entity constructor usage in tests**

* `Player` has **no all-args constructor** (only Lombok `@NoArgsConstructor`, getters/setters).
* Tests do `new Player(1L, "alice", 0)` and `new Player(null, "carol", 0)`.
* ✅ Options (pick one):

    1. Add Lombok: `@AllArgsConstructor` and/or `@Builder`.
    2. Provide a custom ctor.
    3. In tests, use setters:

       ```java
       var p = new Player();
       p.setId(1L); p.setUsername("alice"); p.setScore(0);
       ```

### F) **DTO field names vs tests**

* `PlayerDTO` fields: `id`, `username`, `score`.
* Test asserts `jsonPath("$.name")`.
* ✅ Use `$.username` **or** change record to `name` (and adjust code).

### G) **JPA schema order (Flyway + validate)**

* `application.yml` (dev): `hibernate.ddl-auto: validate` but **no Flyway migrations** in repo.
* With `validate`, app **fails** if tables don’t exist.
* ✅ Either:

    * Add migrations under `src/main/resources/db/migration` (e.g., `V1__init.sql`), **or**
    * Temporarily use `ddl-auto: update` for local bootstrapping (not for prod).

### H) **Case & naming conventions**

* Java classes should be **PascalCase** (`GameplayController`, not `gameplayController`).
* ✅ Rename those files/classes; mismatches can break component scan on some platforms/IDEs.

### I) **Security exposure**

* `SecurityFilterChain` currently `.anyRequest().permitAll()`.
* Spring Security prints dev password warning because default user may still be auto-configured in tests if Boot thinks security is active.
* ✅ Keep `/swagger-ui/**` open; decide auth for APIs later.

---

## ✅ Recommended “working order” to stabilize the project

1. **Fix package mismatch** (SecurityConfig path/package).
2. **Remove or fill empty files** (avoid 0-byte classes).
3. **Align controller path & tests** (`/api/players/{id}`).
4. **Make entity/test consistent** (constructors or setters; DTO field names).
5. **Service method parity** (add `findById` or update tests).
6. **Add Flyway migration** `V1__player.sql`:

   ```sql
   create table player (
     id bigserial primary key,
     username varchar(255) not null unique,
     score int not null default 0
   );
   ```
7. **Run**: `mvn clean test` → `mvn spring-boot:run`.
8. **(Optional) Add MapStruct mapper later** when mapping grows.
9. **(Optional) Add Redis config later** when caching is needed.

---

## 📎 Quick reference snippets

**PlayerService (minimal parity):**

```java
public PlayerDTO findById(Long id) { return get(id); }

public Long createReturningId(PlayerCreateRequest r) {
    var dto = create(r);
    return dto.id();
}
```

**Player test-friendly setup:**

```java
var p = new Player();
p.setId(1L);
p.setUsername("alice");
p.setScore(0);
```

**WebMvcTest URL fix:**

```java
mvc.perform(get("/api/players/1"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.username").value("alice"));
```![img_1.png](img_1.png)

**Package fix example (choose![img.png](img.png) one):**

```java
// EITHER move file to shared/security/SecurityConfig.java with:
package com.quarterwit.scrabbleplusbackend.shared.security;
// OR keep path shared/config and change to:
package com.quarterwit.scrabbleplusbackend.shared.config;
```

---

### TL;DR

* Understand order: **Maven build → Boot auto-config → Flyway → JPA validate → HTTP flow (Controller→Service→Repo)**.
* Fix **package mismatch**, **empty files**, **test/controller paths**, **entity constructors/DTO fields**, and **schema migration**.
* Then iterate (mappers, caching, security) once the core loop is green.

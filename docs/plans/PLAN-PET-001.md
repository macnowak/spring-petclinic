# Implementation Plan: GET /hello Smoke-Test Endpoint

## Phase 1: Persistence
SKIP — This endpoint is entirely stateless. No entities, repositories, schema migrations, or database access of any kind are required or permitted.

## Phase 2: Integration Clients
SKIP — No external service calls, REST clients, messaging, or third-party adapters are involved.

## Phase 3: Domain Logic
SKIP — The response is a static string constant. There is no business logic, no service layer, and no domain model participation. The controller returns the value directly.

## Phase 4: REST API

### 4.1 Create `HelloResponse.java` (DTO record)

**File**: `src/main/java/org/springframework/samples/petclinic/hello/HelloResponse.java`

```java
package org.springframework.samples.petclinic.hello;

record HelloResponse(String message) {}
```

- Java `record` — immutable, zero boilerplate, Jackson-serializable natively on Java 17+.
- Single field `message` of type `String` maps directly to `{ "message": "..." }` in JSON output.
- No JPA annotations, no Bean Validation annotations, no additional imports needed.

---

### 4.2 Create `HelloController.java`

**File**: `src/main/java/org/springframework/samples/petclinic/hello/HelloController.java`

```java
package org.springframework.samples.petclinic.hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HelloController {

    @GetMapping("/hello")
    HelloResponse hello() {
        return new HelloResponse("hello");
    }
}
```

Key decisions:
- `@RestController` (not `@Controller`) — combines `@Controller` + `@ResponseBody`, so Spring MVC serializes the return value via Jackson directly to JSON. No view resolver is consulted, which is consistent with not touching existing Thymeleaf/MVC controllers.
- Package-private class visibility — sufficient for Spring component scanning; signals this is not a public API surface.
- No constructor injection, no `@Autowired`, no fields — nothing to wire, keeping the class as minimal as possible.
- `@GetMapping("/hello")` — explicit HTTP method restriction; only `GET` is handled. Spring Boot's default error handling returns `405 Method Not Allowed` for other verbs automatically.
- Returns `new HelloResponse("hello")` — the literal string `"hello"` is inlined; no constants class needed for a single-use value.
- No `@InitBinder` / `setAllowedFields` needed — no request body, no form binding, no user-supplied input of any kind.

---

### 4.3 Create `HelloControllerTests.java`

**File**: `src/test/java/org/springframework/samples/petclinic/hello/HelloControllerTests.java`

```java
package org.springframework.samples.petclinic.hello;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HelloController.class)
class HelloControllerTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void helloReturns200WithJsonGreeting() throws Exception {
        mockMvc.perform(get("/hello"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.message").value("hello"));
    }
}
```

Key decisions:
- `@WebMvcTest(HelloController.class)` — loads only the web slice for `HelloController`. Spring Data repositories, JPA, DataSource, and all domain beans are excluded from the application context. This is the fastest possible test slice and satisfies the acceptance criterion that no DB context is loaded.
- No `@MockBean` declarations — `HelloController` has no dependencies to mock.
- `content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)` — checks `Content-Type: application/json` while tolerating charset suffix variations (e.g., `application/json;charset=UTF-8`) that different Spring Boot versions may append. This is more robust than an exact string match while still satisfying the acceptance criterion.
- `jsonPath("$.message").value("hello")` — verifies the exact JSON structure and field value as required.
- Single test method covers all three assertions in one HTTP interaction, which is idiomatic MockMvc usage and avoids redundant request overhead.

---

### 4.4 No build file changes

Neither `pom.xml` nor `build.gradle` / `build.gradle.kts` require modification:
- `spring-boot-starter-web` is already a declared dependency and transitively includes Jackson for JSON serialization.
- `spring-boot-test` and `spring-security-test` (if present) are already on the test classpath.
- No new Maven/Gradle dependencies are introduced, satisfying both the acceptance criteria and the CycloneDX SBOM constraint.

---

## Summary

Three new files are created — `HelloResponse.java` (a Java record DTO), `HelloController.java` (a `@RestController` with a single `GET /hello` mapping), and `HelloControllerTests.java` (a `@WebMvcTest` slice test) — all scoped to the `org.springframework.samples.petclinic.hello` package. No existing files, dependencies, or database schema are touched, and the endpoint is fully stateless.
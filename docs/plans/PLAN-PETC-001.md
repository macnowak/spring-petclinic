# Implementation Plan: GET /hello Diagnostic Endpoint

## Phase 1: Persistence
SKIP — No database access, no entities, no repositories, and no schema migrations are required. The endpoint returns a static in-memory response.

## Phase 2: Integration Clients
SKIP — No external service calls, REST clients, or third-party adapters are involved.

## Phase 3: Domain Logic
SKIP — There is no business logic, service layer, or domain model change. The response value `"hello"` is a static constant returned directly from the controller. No validators or binders are needed because the endpoint accepts no request body or user-supplied input.

---

## Phase 4: REST API

### 4.1 Production File

**Create** `src/main/java/org/springframework/samples/petclinic/system/HelloController.java`

- Declare the class as **package-private** (`class HelloController`, no `public` modifier) to match the convention established by `WelcomeController` and `CrashController` in the same package.
- Annotate with `@RestController`. This combines `@Controller` and `@ResponseBody`, signalling JSON-first intent and eliminating the need for per-method `@ResponseBody` annotations.
- Define a **package-private inner `record`** named `HelloResponse` with a single `String message` component. Using a `record` rather than a plain `Map` or a hand-written POJO gives strong typing, immutability, and GraalVM native-image friendliness with no extra reflection hints.
- Declare a single method `HelloResponse hello()` annotated with `@GetMapping("/hello")`. The method must also be package-private (no access modifier). It returns `new HelloResponse("hello")`.
- Spring MVC + Jackson (already on the classpath via `spring-boot-starter-web`) will handle:
  - Serialising `HelloResponse` to `{"message":"hello"}` automatically.
  - Responding with `405 Method Not Allowed` for POST/PUT/DELETE/PATCH because only `GET` is mapped.
  - Responding with `406 Not Acceptable` when the client sends `Accept: text/xml` because Jackson only produces `application/json` for this endpoint.
- **No changes** to `pom.xml` or `build.gradle` are needed.

```java
package org.springframework.samples.petclinic.system;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HelloController {

    record HelloResponse(String message) {}

    @GetMapping("/hello")
    HelloResponse hello() {
        return new HelloResponse("hello");
    }

}
```

Checkstyle v12 notes to observe:
- One top-level type per file — satisfied (`HelloResponse` is an inner record, not a second top-level type).
- File ends with a single newline.
- No wildcard imports.
- Package-private visibility is not flagged by standard Checkstyle rules; confirm the project's `checkstyle.xml` does not enforce `public` on controller classes (existing `CrashController` in the same package already proves it does not).

---

### 4.2 Unit Test File

**Create** `src/test/java/org/springframework/samples/petclinic/system/HelloControllerTests.java`

- Plain JUnit 5 test class — **no** `@SpringBootTest`, no Spring context. The controller is instantiated with `new HelloController()`.
- Single test method `helloReturnHelloResponse()` (or similar):
  - Call `controller.hello()`.
  - Assert the returned object equals `new HelloController.HelloResponse("hello")`. Because `HelloResponse` is a `record`, `equals()` is derived automatically from its components, so this assertion works without any custom matcher.
- This satisfies the acceptance criterion: *"controller is instantiated directly and the return value of hello() is asserted to equal a HelloResponse with message 'hello'."*
- No new test dependencies — JUnit 5 is already present via `spring-boot-starter-test`.

```java
package org.springframework.samples.petclinic.system;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HelloControllerTests {

    @Test
    void helloReturnsHelloResponse() {
        HelloController controller = new HelloController();
        HelloController.HelloResponse response = controller.hello();
        assertThat(response).isEqualTo(new HelloController.HelloResponse("hello"));
    }

}
```

---

### 4.3 Integration Test File

**Create** `src/test/java/org/springframework/samples/petclinic/system/HelloControllerIntegrationTests.java`

- Annotated with `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)`.
- Inject `TestRestTemplate` via `@Autowired` — provided automatically by Spring Boot's test infrastructure when `RANDOM_PORT` is used.
- Single test method `helloEndpointReturns200AndBody()`:
  - Call `restTemplate.getForEntity("/hello", String.class)`.
  - Assert response status is `HttpStatus.OK` (200).
  - Assert response body equals `{"message":"hello"}` (exact string match, or parse via `JsonPath`/`ObjectMapper` if the project's style prefers structured assertions).
  - Optionally assert `Content-Type` header contains `application/json`.
- No new dependencies — `TestRestTemplate` and `@SpringBootTest` ship with `spring-boot-starter-test`.

```java
package org.springframework.samples.petclinic.system;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HelloControllerIntegrationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void helloEndpointReturns200AndHelloBody() {
        ResponseEntity<String> response = restTemplate.getForEntity("/hello", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("{\"message\":\"hello\"}");
    }

}
```

---

## Summary

Three files are created — one production controller (`HelloController.java`) and two tests (`HelloControllerTests.java`, `HelloControllerIntegrationTests.java`) — all within the existing `org.springframework.samples.petclinic.system` package. No dependencies, no schema changes, and no build-file edits are required; Spring MVC and Jackson already on the classpath handle routing, serialisation, and the 405/406 error cases automatically.
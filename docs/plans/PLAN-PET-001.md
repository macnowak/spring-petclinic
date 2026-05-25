## Phase 1: Persistence
SKIP — No entities, repositories, or database migrations are required. The endpoint is stateless and returns a hardcoded in-memory value with no persistence dependency.

## Phase 2: Integration Clients
SKIP — No external service calls, REST clients, or third-party adapters are involved.

## Phase 3: Domain Logic
SKIP — There is no business logic, service layer involvement, or domain model changes. The response value `"hello"` is a static constant requiring no computation.

## Phase 4: REST API

### 4.1 — Controller: `HelloController`

**File:** `src/main/java/org/springframework/samples/petclinic/system/HelloController.java`

- Declare the class in package `org.springframework.samples.petclinic.system`, consistent with the existing `WelcomeController` and `CrashController` residents of that package.
- Annotate with `@RestController` (combines `@Controller` + `@ResponseBody`), which is the same serialisation path already exercised by `VetController`'s JSON response method. No additional Jackson configuration is needed.
- Define a package-private `record HelloResponse(String message)` as an inner type of the controller. A `record` is a pure in-memory DTO, fully supported by Jackson's existing object mapper on the classpath and by GraalVM native compilation.
- Expose a single method `HelloResponse hello()` annotated with `@GetMapping("/hello")`. The method body returns `new HelloResponse("hello")`. There are no parameters, no `@InitBinder`, no field whitelisting, and no `@PathVariable` or `@RequestParam` bindings — none are needed.
- No `@ResponseStatus` annotation is required; Spring MVC defaults to HTTP 200 for a normally-returning `@RestController` method.

### 4.2 — Test: `HelloControllerTest`

**File:** `src/test/java/org/springframework/samples/petclinic/system/HelloControllerTest.java`

- Annotate with `@WebMvcTest(HelloController.class)` to load only the MVC slice for this controller, keeping the test fast and free of any database or full application context setup.
- Inject `MockMvc` via `@Autowired`.
- Write a single test method (e.g., `helloEndpointReturns200WithJsonBody`) that performs the following assertions via `MockMvcResultMatchers`:
  - `status().isOk()` — asserts HTTP 200.
  - `content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)` — asserts `Content-Type: application/json`.
  - `content().json("{\"message\":\"hello\"}")` — asserts the exact response body, validating both key and value without being brittle to whitespace or field ordering.
- No mocked beans, `@MockBean` declarations, or security configuration are needed because the controller has no collaborators and the endpoint requires no authentication.

### 4.3 — Dependency & Build Verification

- Confirm that **no new entries** are added to `pom.xml` or `build.gradle`. All required libraries (`spring-web`, `jackson-databind`, `spring-test`, `spring-boot-test`) are already present as transitive dependencies of the existing Spring Boot starter stack.

---

## Summary

This story adds a single `HelloController` class (plus its inner `HelloResponse` record) to the `org.springframework.samples.petclinic.system` package, exposing `GET /hello` → `200 {"message":"hello"}`, along with a `@WebMvcTest` slice test that asserts the status, content type, and exact response body. No persistence, no service layer, and no new dependencies are touched.
## Phase 1: Persistence
SKIP — The endpoint is fully stateless. No new entities, repositories, schema migrations, or database interactions are required.

## Phase 2: Integration Clients
SKIP — No external services, REST clients, or adapters are involved.

## Phase 3: Domain Logic
SKIP — No business logic, service layer, or domain model changes are needed. The response is a static, fixed value with no computation.

## Phase 4: REST API

### 4.1 `HelloController.java` (new file)

**Path:** `src/main/java/org/springframework/samples/petclinic/system/HelloController.java`

- Declare package `org.springframework.samples.petclinic.system`
- Annotate class with `@RestController` (no `@RequestMapping` prefix needed)
- Define a package-private `record HelloResponse(String message)` as a nested type inside the class
- Add a single method `hello()` annotated with `@GetMapping("/hello")`, return type `HelloResponse`, returning `new HelloResponse("hello")`
- Class and method should be package-private (no `public` modifier on the class itself), consistent with `CrashController` and `WelcomeController` conventions in the `system` package
- No constructor injection, no `@Autowired`, no `InitBinder`, no field binding — the method body is a single return statement

### 4.2 `HelloControllerTests.java` (new file)

**Path:** `src/test/java/org/springframework/samples/petclinic/system/HelloControllerTests.java`

- Declare package `org.springframework.samples.petclinic.system`
- Annotate class with `@WebMvcTest(HelloController.class)` to load only the web slice for this controller, satisfying the no-DB-dependency requirement
- Inject `MockMvc` via `@Autowired`
- **Test method 1** — name: `helloEndpointReturns200WithHelloMessage` (or similarly descriptive per project naming conventions)
  - Perform `mockMvc.perform(get("/hello"))`
  - Assert `.andExpect(status().isOk())`
  - Assert `.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))`
  - Assert `.andExpect(jsonPath("$.message").value("hello"))`
- **Test method 2** — name: `postHelloReturns405`
  - Perform `mockMvc.perform(post("/hello"))`
  - Assert `.andExpect(status().isMethodNotAllowed())`
- Import only `org.springframework.test.web.servlet.MockMvc` and standard MockMvc static imports; no Spring Security test config needed since there is no auth dependency

### 4.3 Checkstyle compliance notes
- No wildcard imports
- Exactly one blank line between methods
- File ends with a newline character
- No trailing whitespace
- The nested record declaration must not violate any Checkstyle v12 visibility or ordering rules — place it before the method, after the class opening brace

---

## Summary
Two files are created: `HelloController.java` in the `system` package, which exposes `GET /hello` returning `{"message":"hello"}` via a `@RestController` and an inner Java record DTO, and `HelloControllerTests.java` using `@WebMvcTest` to assert HTTP 200 with the correct JSON body and HTTP 405 on POST. No persistence, service, or infrastructure changes are made.
## Phase 1: Persistence
SKIP — No entities, repositories, or DB migrations required. Both endpoints are stateless and perform no I/O.

## Phase 2: Integration Clients
SKIP — No external service calls, REST clients, or adapters required.

## Phase 3: Domain Logic
SKIP — No service layer or business logic required. The response is pure string construction (`"hello"` / `"hello " + name`) handled directly in the controller.

## Phase 4: REST API

### File to create
**`src/main/java/org/springframework/samples/petclinic/system/HelloController.java`**

**Class-level annotation:** `@RestController` — ensures all handler methods serialize return values directly to the response body as JSON via Jackson, with no view resolution.

**Inner record — `HelloResponse`:**
- Field: `String message`
- Used as the response DTO for the `GET /hello` endpoint (and eventually `POST /hello`)
- Declared as a `record` for immutability, zero boilerplate, and GraalVM native-image compatibility without reflection hints

**Handler method — `GET /hello`:**
- Annotation: `@GetMapping("/hello")`
- Return type: `HelloResponse`
- Body: `return new HelloResponse("hello");`
- Spring Boot's auto-configured Jackson `MappingJackson2HttpMessageConverter` serializes this to `{"message":"hello"}` and sets `Content-Type: application/json` automatically

### Test file to create
**`src/test/java/org/springframework/samples/petclinic/system/HelloControllerTest.java`**

- Annotated with `@WebMvcTest(HelloController.class)` to load only the web slice, keeping tests fast and focused
- Inject `MockMvc` via `@Autowired`
- **Test case 1 — HTTP status:** `GET /hello` → assert `status().isOk()` (HTTP 200)
- **Test case 2 — response body:** `GET /hello` → assert `jsonPath("$.message").value("hello")`
- **Test case 3 — Content-Type:** `GET /hello` → assert `content().contentType(MediaType.APPLICATION_JSON)`

No changes to `pom.xml`, `build.gradle`, or any existing file are required.

## Summary
This story adds a single `HelloController` class in the `system` package, containing a `HelloResponse` record DTO and a `GET /hello` handler that returns `{"message": "hello"}` with HTTP 200 and `Content-Type: application/json`. A focused `@WebMvcTest` slice test validates all three acceptance criteria (status, body, and content type).
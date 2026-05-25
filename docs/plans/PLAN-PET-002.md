## Phase 1: Persistence
SKIP — No entities, repositories, or DB migrations required. This endpoint is stateless with no persistence layer involvement.

## Phase 2: Integration Clients
SKIP — No external service calls, REST clients, or adapters required.

## Phase 3: Domain Logic
SKIP — No service layer or business logic required. The response is pure string concatenation (`"hello " + request.name()`), handled directly in the controller.

## Phase 4: REST API

### New File: `HelloController.java`
**Location:** `src/main/java/org/springframework/samples/petclinic/system/HelloController.java`

**Class-level annotation:** `@RestController` — ensures all handler methods serialise return values directly to JSON via Jackson (no view resolution).

**Inner record — `HelloRequest`:**
```java
record HelloRequest(String name) {}
```
Used as the `@RequestBody` parameter for the POST handler. Jackson deserialises the incoming JSON body into this record.

**Inner record — `HelloResponse`:**
```java
record HelloResponse(String message) {}
```
Reused as the response DTO for both GET (Story 1) and POST handlers. Jackson serialises it to `{"message": "..."}`.

**POST handler:**
- Method annotation: `@PostMapping(value = "/hello", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)`
- Signature: `public HelloResponse hello(@RequestBody HelloRequest request)`
- Body: `return new HelloResponse("hello " + request.name());`
- No `@InitBinder` — `@RequestBody` bypasses `WebDataBinder` entirely; the existing security-conscious binder pattern does not apply here.

**Note on `HelloResponse` placement:** The feature spec places both records as inner types of `HelloController`. Since Story 1's `GET /hello` is declared as already merged and also lives in this controller, `HelloResponse` will already exist as an inner record. The POST story only adds `HelloRequest` and the new handler method to the same controller class. If Story 1 has not yet been merged into the working branch, the full controller (including `GET /hello`, `HelloResponse`, and `HelloRequest`) must be created together.

### Test File: `HelloControllerTest.java`
**Location:** `src/test/java/org/springframework/samples/petclinic/system/HelloControllerTest.java`

**Test cases to implement:**

1. **`postHelloReturns200`** — POST `/hello` with body `{"name":"Alice"}`, assert HTTP 200.
2. **`postHelloReturnsPersonalisedGreeting`** — POST `/hello` with body `{"name":"Alice"}`, assert response body JSON field `message` equals `"hello Alice"`.
3. **`postHelloReturnsJsonContentType`** — POST `/hello` with valid body, assert `Content-Type` header contains `application/json`.
4. **`postHelloWithMalformedBodyReturns400`** — POST `/hello` with body `not-json`, assert HTTP 400 (validates Spring's default error handling).

**Test setup:** Use `@WebMvcTest(HelloController.class)` with `MockMvc` — consistent with the existing project test patterns, no Spring context or DB required.

---

## Summary
This story adds a `POST /hello` handler to `HelloController` in the `system` package, along with a `HelloRequest` record as the request DTO, which deserialises `{"name": "Alice"}` from the JSON body and returns `{"message": "hello Alice"}` using the existing `HelloResponse` record. No new dependencies, persistence, or service layer is introduced.
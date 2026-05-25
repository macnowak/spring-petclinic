/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.system;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes simple health-check / smoke-test endpoints.
 *
 * <p>
 * {@code GET /hello} returns {@code {"message":"hello"}} with HTTP 200 and
 * {@code Content-Type: application/json}. It has no service dependencies and is
 * intentionally kept trivial so that it can be used to verify that the Spring MVC
 * auto-configuration, Jackson serialization, and routing are all wired up correctly.
 *
 * <p>
 * {@code POST /hello} accepts {@code {"name":"<value>"}} as a JSON request body and
 * returns {@code {"message":"hello <value>"}} with HTTP 200, verifying that
 * {@code @RequestBody} deserialization via Jackson works correctly end-to-end.
 */
@RestController
class HelloController {

	@GetMapping(path = "/hello", produces = MediaType.APPLICATION_JSON_VALUE)
	HelloResponse hello() {
		return new HelloResponse("hello");
	}

	/**
	 * Returns a personalised greeting for the supplied {@code name}.
	 *
	 * <p>
	 * No {@code @InitBinder} is needed here: {@code @RequestBody} binding bypasses
	 * {@link org.springframework.web.bind.WebDataBinder} entirely — Jackson deserialises
	 * the JSON body directly into the {@link HelloRequest} record. {@code @Valid} is
	 * required to trigger Bean Validation on the record components so that a missing or
	 * blank {@code name} field is rejected with HTTP 400 before the handler body runs.
	 * @param request the deserialized JSON request body containing the caller's name
	 * @return a {@link HelloResponse} whose {@code message} field is
	 * {@code "hello <name>"}
	 */
	@PostMapping(path = "/hello", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	HelloResponse hello(@Valid @RequestBody HelloRequest request) {
		return new HelloResponse("hello " + request.name());
	}

	/**
	 * Request DTO for the {@code POST /hello} endpoint.
	 *
	 * <p>
	 * Declared as a {@code record} for immutability and zero-boilerplate
	 * deserialization. Jackson maps the top-level {@code "name"} JSON field to the
	 * {@code name} record component. {@code @NotBlank} ensures that a missing, null, or
	 * whitespace-only name is rejected with HTTP 400 rather than producing the
	 * nonsensical response {@code {"message":"hello null"}}.
	 *
	 * @param name the caller's name to include in the personalised greeting; must not be
	 * blank
	 */
	record HelloRequest(@NotBlank String name) {
	}

	/**
	 * Response DTO for the {@code GET /hello} and {@code POST /hello} endpoints.
	 *
	 * <p>
	 * Declared as a {@code record} for immutability and zero-boilerplate serialization.
	 * Jackson serializes {@code message} directly as a top-level JSON field, producing
	 * {@code {"message":"hello"}} or {@code {"message":"hello <name>"}}.
	 *
	 * @param message the greeting text included in the response body
	 */
	record HelloResponse(String message) {
	}

}

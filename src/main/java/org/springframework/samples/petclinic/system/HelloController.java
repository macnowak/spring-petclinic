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

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes a simple health-check / smoke-test endpoint.
 *
 * <p>
 * {@code GET /hello} returns {@code {"message":"hello"}} with HTTP 200 and
 * {@code Content-Type: application/json}. It has no service dependencies and is
 * intentionally kept trivial so that it can be used to verify that the Spring MVC
 * auto-configuration, Jackson serialization, and routing are all wired up correctly.
 */
@RestController
class HelloController {

	@GetMapping(path = "/hello", produces = MediaType.APPLICATION_JSON_VALUE)
	HelloResponse hello() {
		return new HelloResponse("hello");
	}

	/**
	 * Response DTO for the {@code GET /hello} endpoint.
	 *
	 * <p>
	 * Declared as a {@code record} for immutability and zero-boilerplate serialization.
	 * Jackson serializes {@code message} directly as a top-level JSON field, producing
	 * {@code {"message":"hello"}}. Records are fully GraalVM native-image compatible
	 * without additional reflection hints.
	 *
	 * @param message the greeting text included in the response body
	 */
	record HelloResponse(String message) {
	}

}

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
package org.springframework.samples.petclinic.hello;

/**
 * Response DTO for the {@code GET /hello} smoke-test endpoint.
 *
 * <p>
 * A Java record is used for immutability and zero boilerplate. Jackson serializes it
 * natively on Java 17+ without additional configuration, producing
 * {@code { "message": "..." }}.
 */
record HelloResponse(String message) {
}

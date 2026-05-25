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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link WebMvcTest} slice tests for {@link HelloController}.
 *
 * <p>
 * Each test maps to one acceptance criterion from the story so that failures point
 * directly to the broken requirement:
 * <ol>
 * <li>HTTP status is 200 OK</li>
 * <li>Response body contains {@code {"message":"hello"}}</li>
 * <li>Content-Type is {@code application/json}</li>
 * </ol>
 */
@WebMvcTest(HelloController.class)
class HelloControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void getHello_returnsHttp200() throws Exception {
		mockMvc.perform(get("/hello").accept(MediaType.APPLICATION_JSON)).andExpect(status().isOk());
	}

	@Test
	void getHello_responseBodyContainsHelloMessage() throws Exception {
		mockMvc.perform(get("/hello").accept(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.message").value("hello"));
	}

	@Test
	void getHello_contentTypeIsApplicationJson() throws Exception {
		mockMvc.perform(get("/hello").accept(MediaType.APPLICATION_JSON))
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

}

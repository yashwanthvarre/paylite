package com.paylite.merchant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.paylite.TestcontainersConfiguration;

/**
 * Integration test: the whole app starts, with a real PostgreSQL in a throwaway container.
 * MockMvc sends pretend HTTP requests to the controller, without a real network.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class MerchantApiIT {

	@Autowired
	MockMvc mockMvc;

	@Test
	void createsAndReadsAMerchant() throws Exception {
		String email = "riya-" + UUID.randomUUID() + "@example.com";

		String location = mockMvc.perform(post("/api/v1/merchants")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"name": "Riya Candles", "email": "%s"}
					""".formatted(email)))
			.andExpect(status().isCreated())
			.andExpect(header().exists("Location"))
			.andExpect(jsonPath("$.status").value("ACTIVE"))
			.andReturn().getResponse().getHeader("Location");

		mockMvc.perform(get(location))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.email").value(email))
			.andExpect(jsonPath("$.name").value("Riya Candles"));
	}

	@Test
	void rejectsDuplicateEmail() throws Exception {
		String body = """
			{"name": "Dup", "email": "dup-%s@example.com"}
			""".formatted(UUID.randomUUID());

		mockMvc.perform(post("/api/v1/merchants").contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isCreated());

		mockMvc.perform(post("/api/v1/merchants").contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isConflict());
	}

	@Test
	void unknownMerchantIs404() throws Exception {
		mockMvc.perform(get("/api/v1/merchants/" + UUID.randomUUID()))
			.andExpect(status().isNotFound());
	}
}

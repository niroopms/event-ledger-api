package com.ledger.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@BeforeEach
	void setup() {
	}


	@Test
	void shouldAcceptValidEvent() throws Exception {

		String request = """
				{
				  "eventId": "evt-100",
				  "accountId": "acct-1",
				  "type": "CREDIT",
				  "amount": 100,
				  "currency": "USD",
				  "eventTimestamp": "2026-05-25T10:00:00Z"
				}
				""";

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request)
				)
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.status")
				.value("EVENT_ACCEPTED"));
	}


	// Test Idempotency
	@Test
	void shouldIgnoreDuplicateEvent() throws Exception {

		String request = """
				{
				  "eventId": "evt-duplicate",
				  "accountId": "acct-1",
				  "type": "CREDIT",
				  "amount": 100,
				  "currency": "USD",
				  "eventTimestamp": "2026-05-25T10:00:00Z"
				}
				""";

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request)
				)
		.andExpect(status().isOk());

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request)
				)
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.status")
				.value("DUPLICATE_IGNORED"));
	}


	// Test Out-of-Order Event Arrival
	@Test
	void shouldHandleOutOfOrderEvents() throws Exception {

		String debitEvent = """
				{
				  "eventId": "evt-201",
				  "accountId": "acct-2",
				  "type": "DEBIT",
				  "amount": 50,
				  "currency": "USD",
				  "eventTimestamp": "2026-05-25T10:05:00Z"
				}
				""";

		String creditEvent = """
				{
				  "eventId": "evt-202",
				  "accountId": "acct-2",
				  "type": "CREDIT",
				  "amount": 100,
				  "currency": "USD",
				  "eventTimestamp": "2026-05-25T10:00:00Z"
				}
				""";

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(debitEvent)
				);

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(creditEvent)
				);

		mockMvc.perform(
				get("/accounts/acct-2/balance")
				)
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.balance")
				.value(50));
	}


	//Test Balance Computation
	@Test
	void shouldComputeBalanceCorrectly() throws Exception {

		String event1 = """
				{
				  "eventId": "evt-301",
				  "accountId": "acct-3",
				  "type": "CREDIT",
				  "amount": 200,
				  "currency": "USD",
				  "eventTimestamp": "2026-05-25T10:00:00Z"
				}
				""";

		String event2 = """
				{
				  "eventId": "evt-302",
				  "accountId": "acct-3",
				  "type": "DEBIT",
				  "amount": 75,
				  "currency": "USD",
				  "eventTimestamp": "2026-05-25T10:01:00Z"
				}
				""";

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(event1)
				);

		mockMvc.perform(
				post("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.content(event2)
				);

		mockMvc.perform(
				get("/accounts/acct-3/balance")
				)
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.balance")
				.value(125));
	}
	
	// Test Validation Errors
	@Test
	void shouldRejectInvalidRequest() throws Exception {

	    String invalidRequest = """
	            {
	              "eventId": "",
	              "accountId": "",
	              "type": "CREDIT",
	              "amount": -10,
	              "currency": "",
	              "eventTimestamp": null
	            }
	            """;

	    mockMvc.perform(
	                    post("/events")
	                            .contentType(MediaType.APPLICATION_JSON)
	                            .content(invalidRequest)
	            )
	            .andExpect(status().isBadRequest());
	}

}

package com.ledger.demo.dto;


import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

import com.ledger.demo.entity.EventType;

@Getter
@Setter
public class EventRequest {

	@NotBlank
	private String eventId;

	@NotBlank
	private String accountId;

	@NotNull
	private EventType type;

	@NotNull
	@Positive
	private BigDecimal amount;

	@NotBlank
	private String currency;

	@NotNull
	private Instant eventTimestamp;

	private String metadata;
}


package com.ledger.demo.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class EventResponse {

	private String eventId;
	private String status;
}



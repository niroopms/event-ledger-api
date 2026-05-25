package com.ledger.demo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ledger.demo.dto.EventRequest;
import com.ledger.demo.dto.EventResponse;
import com.ledger.demo.entity.AccountBalance;
import com.ledger.demo.entity.LedgerEvent;
import com.ledger.demo.repository.AccountBalanceRepository;
import com.ledger.demo.repository.EventRepository;
import com.ledger.demo.service.EventService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Event Ledger API", description = "APIs for ledger event processing")
public class EventController {

	@Autowired
	private final EventService eventService;
	@Autowired
	private final EventRepository eventRepository;
	@Autowired
	private final AccountBalanceRepository balanceRepository;

	@Operation(summary = "Submit transaction event")
	@PostMapping("/events")
	public ResponseEntity<EventResponse> createEvent(
			@Valid @RequestBody EventRequest request) {

		return ResponseEntity.ok(
				eventService.processEvent(request)
				);
	}


	@Operation(summary = "Get event by event ID")
	@GetMapping("/events/{id}")
	public ResponseEntity<LedgerEvent> getEvent(
			@PathVariable String id) {

		return eventRepository.findByEventId(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
	

	@Operation(summary = "Get paginated events for account")
	@GetMapping("/events")
	public List<LedgerEvent> getEvents(
			@RequestParam String account,
			@RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "5") int size) {

	    Pageable pageable = PageRequest.of(page, size);

		return eventRepository
				.findByAccountIdOrderByEventTimestampAsc(account, pageable);
	}


	@Operation(summary = "Get computed account balance")
	@GetMapping("/accounts/{accountId}/balance")
	public ResponseEntity<AccountBalance> getBalance(
			@PathVariable String accountId) {

		return balanceRepository.findById(accountId)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

}

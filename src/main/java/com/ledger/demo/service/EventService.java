package com.ledger.demo.service;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ledger.demo.dto.EventRequest;
import com.ledger.demo.dto.EventResponse;
import com.ledger.demo.entity.AccountBalance;
import com.ledger.demo.entity.EventType;
import com.ledger.demo.entity.LedgerEvent;
import com.ledger.demo.repository.AccountBalanceRepository;
import com.ledger.demo.repository.EventRepository;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class EventService {

	@Autowired
	private final EventRepository eventRepository;
	@Autowired
	private final AccountBalanceRepository balanceRepository;

	@Transactional
    public EventResponse processEvent(EventRequest request) {

        // IDEMPOTENCY CHECK
        if (eventRepository.findByEventId(request.getEventId()).isPresent()) {

            return new EventResponse(
                    request.getEventId(),
                    "DUPLICATE_IGNORED"
            );
        }

        LedgerEvent event = new LedgerEvent();

        event.setEventId(request.getEventId());
        event.setAccountId(request.getAccountId());
        event.setType(request.getType());
        event.setAmount(request.getAmount());
        event.setCurrency(request.getCurrency());
        event.setEventTimestamp(request.getEventTimestamp());

        eventRepository.save(event);

        // BALANCE UPDATE
        AccountBalance balance = balanceRepository
                .findById(request.getAccountId())
                .orElse(
                        new AccountBalance(
                                request.getAccountId(),
                                BigDecimal.ZERO
                        )
                );

        BigDecimal updatedBalance;

        if (request.getType() == EventType.CREDIT) {

            updatedBalance = balance.getBalance()
                    .add(request.getAmount());

        } else {

            updatedBalance = balance.getBalance()
                    .subtract(request.getAmount());
        }

        balance.setBalance(updatedBalance);

        balanceRepository.save(balance);

        return new EventResponse(
                request.getEventId(),
                "EVENT_ACCEPTED"
        );
    }


	/*
	 * @Transactional public void recomputeBalance(String accountId) {
	 * 
	 * List<LedgerEvent> events = eventRepository
	 * .findByAccountIdOrderByEventTimestampAsc(accountId);
	 * 
	 * BigDecimal balance = BigDecimal.ZERO;
	 * 
	 * for (LedgerEvent event : events) {
	 * 
	 * if (event.getType() == EventType.CREDIT) {
	 * 
	 * balance = balance.add(event.getAmount());
	 * 
	 * } else {
	 * 
	 * balance = balance.subtract(event.getAmount()); } }
	 * 
	 * AccountBalance accountBalance = balanceRepository .findById(accountId)
	 * .orElse( AccountBalance.builder() .accountId(accountId)
	 * .balance(BigDecimal.ZERO) .build() );
	 * 
	 * accountBalance.setBalance(balance);
	 * 
	 * balanceRepository.save(accountBalance); }
	 * 
	 * private LedgerEvent map(EventRequest request) {
	 * 
	 * return LedgerEvent.builder() .eventId(request.getEventId())
	 * .accountId(request.getAccountId()) .type(request.getType())
	 * .amount(request.getAmount()) .currency(request.getCurrency())
	 * .eventTimestamp(request.getEventTimestamp()) .metadata(request.getMetadata())
	 * .receivedAt(Instant.now()) .build(); }
	 */
}
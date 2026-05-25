package com.ledger.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import com.ledger.demo.entity.LedgerEvent;

import java.util.List;
import java.util.Optional;

public interface EventRepository
        extends JpaRepository<LedgerEvent, Long> {

    Optional<LedgerEvent> findByEventId(String eventId);

    List<LedgerEvent>
    findByAccountIdOrderByEventTimestampAsc(String accountId, Pageable pageable);
    
}

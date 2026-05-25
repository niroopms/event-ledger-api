package com.ledger.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
		name = "ledger_events",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = "event_id")
		}
		)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "event_id", nullable = false)
	private String eventId;

	@Column(name = "account_id", nullable = false)
	private String accountId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EventType type;

	@Column(nullable = false)
	private BigDecimal amount;

	@Column(nullable = false)
	private String currency;

	@Column(name = "event_timestamp", nullable = false)
	private Instant eventTimestamp;

	@Lob
	private String metadata;

	@Column(name = "received_at")
	private Instant receivedAt;
	
}
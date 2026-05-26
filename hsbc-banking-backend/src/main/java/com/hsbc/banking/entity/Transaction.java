package com.hsbc.banking.entity;

import com.hsbc.banking.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "transaction_id")
	private UUID transactionId;

	@Column(name = "reference_number", unique = true, nullable = false, length = 50)
	private String referenceNumber;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "source_account")
	private Account sourceAccount;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "destination_account")
	private Account destinationAccount;

	@Column(nullable = false, precision = 18, scale = 2)
	private BigDecimal amount;

	@Builder.Default
	@Column(length = 3)
	private String currency = "CNY";

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TransactionStatus status = TransactionStatus.PENDING;

	@Builder.Default
	@Column(name = "fraud_flag")
	private boolean fraudFlag = false;

	@Column(name = "idempotency_key", unique = true, length = 100)
	private String idempotencyKey;

	@Column(columnDefinition = "TEXT")
	private String remarks;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "initiated_by")
	private Employee initiatedBy;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}
}
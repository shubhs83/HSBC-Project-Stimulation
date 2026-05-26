package com.hsbc.banking.entity;

import com.hsbc.banking.enums.AccountStatus;
import com.hsbc.banking.enums.AccountType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

	@Id
	@Column(name = "account_number", columnDefinition = "CHAR(16)")
	private String accountNumber;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Enumerated(EnumType.STRING)
	@Column(name = "account_type", nullable = false)
	private AccountType accountType;

	@Builder.Default
	@Column(nullable = false, precision = 18, scale = 2)
	private BigDecimal balance = BigDecimal.ZERO;

	@Builder.Default
	@Column(length = 3)
	private String currency = "CNY";

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AccountStatus status = AccountStatus.ACTIVE;

	@Builder.Default
	@Column(name = "daily_transfer_used", precision = 18, scale = 2)
	private BigDecimal dailyTransferUsed = BigDecimal.ZERO;

	@Builder.Default
	@Column(name = "daily_reset_date")
	private LocalDate dailyResetDate = LocalDate.now();

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "opened_by")
	private Employee openedBy;

	@Column(name = "opened_at", nullable = false, updatable = false)
	private LocalDateTime openedAt;

	@PrePersist
	protected void onCreate() {
		openedAt = LocalDateTime.now();
	}

	public void debit(BigDecimal amount) {
		this.balance = this.balance.subtract(amount);
		this.dailyTransferUsed = this.dailyTransferUsed.add(amount);
	}

	public void credit(BigDecimal amount) {
		this.balance = this.balance.add(amount);
	}
}
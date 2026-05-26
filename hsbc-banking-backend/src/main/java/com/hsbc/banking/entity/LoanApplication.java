package com.hsbc.banking.entity;

import com.hsbc.banking.enums.LoanStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplication {

	@Id
	@Column(name = "loan_id", length = 30)
	private String loanId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@Column(name = "requested_amount", nullable = false, precision = 18, scale = 2)
	private BigDecimal requestedAmount;

	@Column(name = "approved_amount", precision = 18, scale = 2)
	private BigDecimal approvedAmount;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private LoanStatus status = LoanStatus.PENDING;

	@Column(name = "rejection_reason", length = 100)
	private String rejectionReason;

	@Column(name = "officer_remarks", columnDefinition = "TEXT")
	private String officerRemarks;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reviewed_by")
	private Employee reviewedBy;

	@Column(name = "reviewed_at")
	private LocalDateTime reviewedAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}
}
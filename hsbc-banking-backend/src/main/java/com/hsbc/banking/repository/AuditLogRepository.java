package com.hsbc.banking.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hsbc.banking.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog,UUID>{
	

}

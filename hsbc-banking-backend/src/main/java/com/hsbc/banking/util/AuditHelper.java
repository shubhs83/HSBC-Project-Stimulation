package com.hsbc.banking.util;

import com.hsbc.banking.entity.AuditLog;
import com.hsbc.banking.entity.Employee;
import com.hsbc.banking.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuditHelper {

	private final AuditLogRepository auditLogRepository;

	public void log(String eventType, String entityId, String entityType, Employee employee, HttpServletRequest request,
			Map<String, Object> payload) {
		AuditLog log = AuditLog.builder().eventType(eventType).entityId(entityId).entityType(entityType)
				.performedBy(employee).ipAddress(getClientIp(request)).userAgent(request.getHeader("User-Agent"))
				.payload(payload).build();
		auditLogRepository.save(log);
	}

	private String getClientIp(HttpServletRequest request) {
		String ip = request.getHeader("X-Forwarded-For");
		return (ip != null) ? ip : request.getRemoteAddr();
	}
}
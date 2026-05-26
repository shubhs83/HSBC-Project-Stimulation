package com.hsbc.banking.controller;

import com.hsbc.banking.dto.request.LoginRequest;
import com.hsbc.banking.dto.response.ApiResponse;
import com.hsbc.banking.dto.response.AuthResponse;
import com.hsbc.banking.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request,
			HttpServletRequest httpRequest) {

		AuthResponse response = authService.login(request, httpRequest);
		return ResponseEntity.ok(ApiResponse.success(response, "Login successful."));
	}

	@PostMapping("/refresh")
	public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestBody Map<String, String> body) {

		AuthResponse response = authService.refresh(body.get("refreshToken"));
		return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed."));
	}

	@PostMapping("/logout")
	public ResponseEntity<ApiResponse<Void>> logout() {
		return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully."));
	}
}
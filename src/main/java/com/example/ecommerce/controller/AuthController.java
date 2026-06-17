package com.example.ecommerce.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.dto.LoginRequest;
import com.example.ecommerce.dto.MessageResponse;
import com.example.ecommerce.dto.RegisterRequest;
import com.example.ecommerce.dto.UserResponse;
import com.example.ecommerce.service.AdminService;
import com.example.ecommerce.service.SessionService;
import com.example.ecommerce.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UserService userService;
	private final AdminService adminService;
	private final SessionService sessionService;

	public AuthController(UserService userService, AdminService adminService, SessionService sessionService) {
		this.userService = userService;
		this.adminService = adminService;
		this.sessionService = sessionService;
	}

	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
		return ResponseEntity.ok(userService.register(request));
	}

	@PostMapping("/login")
	public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
		if (adminService.matchesAdminCredentials(request)) {
			sessionService.setAdminAuthenticated(session, true);
			return ResponseEntity.ok(new UserResponse(request.getEmail(), "ADMIN"));
		}

		UserResponse user = userService.login(request);
		sessionService.setCurrentUserId(session, user.getId());
		return ResponseEntity.ok(user);
	}

	@PostMapping("/logout")
	public ResponseEntity<MessageResponse> logout(HttpSession session) {
		sessionService.clearSession(session);
		return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
	}

	@GetMapping("/me")
	public ResponseEntity<UserResponse> me(HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(userService.getUserById(userId));
	}
}

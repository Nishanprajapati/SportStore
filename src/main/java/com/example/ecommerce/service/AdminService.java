package com.example.ecommerce.service;

import org.springframework.stereotype.Service;

import com.example.ecommerce.config.AdminProperties;
import com.example.ecommerce.dto.LoginRequest;
import com.example.ecommerce.exception.UnauthorizedException;

@Service
public class AdminService {

	private final AdminProperties adminProperties;

	public AdminService(AdminProperties adminProperties) {
		this.adminProperties = adminProperties;
	}

	public boolean matchesAdminCredentials(LoginRequest request) {
		return adminProperties.getEmail().equals(request.getEmail())
				&& adminProperties.getPassword().equals(request.getPassword());
	}

	public void authenticate(LoginRequest request) {
		if (!matchesAdminCredentials(request)) {
			throw new UnauthorizedException("Invalid admin credentials");
		}
	}
}

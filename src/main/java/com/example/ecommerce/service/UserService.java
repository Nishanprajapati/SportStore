package com.example.ecommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ecommerce.config.AdminProperties;
import com.example.ecommerce.dto.LoginRequest;
import com.example.ecommerce.dto.RegisterRequest;
import com.example.ecommerce.dto.UserResponse;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.exception.UnauthorizedException;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.util.PhoneValidator;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordService passwordService;
	private final AdminProperties adminProperties;

	public UserService(UserRepository userRepository, PasswordService passwordService,
			AdminProperties adminProperties) {
		this.userRepository = userRepository;
		this.passwordService = passwordService;
		this.adminProperties = adminProperties;
	}

	public UserResponse register(RegisterRequest request) {
		if (!request.getPassword().equals(request.getConfirmPassword())) {
			throw new BadRequestException("Passwords do not match");
		}
		if (adminProperties.getEmail().equalsIgnoreCase(request.getEmail())) {
			throw new BadRequestException("This email cannot be used for registration");
		}
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email is already registered");
		}

		User user = new User();
		user.setFullName(request.getFullName());
		user.setEmail(request.getEmail());
		user.setPhone(PhoneValidator.normalizeNepaliPhone(request.getPhone()));
		user.setLocation(request.getLocation().trim());
		user.setPassword(passwordService.encode(request.getPassword()));

		User saved = userRepository.save(user);
		return toResponse(saved);
	}

	public UserResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

		if (!passwordService.matches(request.getPassword(), user.getPassword())) {
			throw new UnauthorizedException("Invalid email or password");
		}

		return toResponse(user);
	}

	public UserResponse getUserById(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return toResponse(user);
	}

	public User getUserEntity(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	public List<UserResponse> getAllUsers() {
		return userRepository.findAll().stream()
				.map(this::toResponse)
				.toList();
	}

	private UserResponse toResponse(User user) {
		UserResponse response = new UserResponse(user.getId(), user.getFullName(), user.getEmail());
		response.setPhone(user.getPhone());
		response.setLocation(user.getLocation());
		response.setRole("USER");
		return response;
	}
}

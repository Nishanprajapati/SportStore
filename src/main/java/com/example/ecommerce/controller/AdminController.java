package com.example.ecommerce.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.ecommerce.dto.ContactMessageResponse;
import com.example.ecommerce.dto.CategoryResponse;
import com.example.ecommerce.dto.AdminOrderResponse;
import com.example.ecommerce.dto.CreateCategoryRequest;
import com.example.ecommerce.dto.CreateProductRequest;
import com.example.ecommerce.dto.LoginRequest;
import com.example.ecommerce.dto.MessageResponse;
import com.example.ecommerce.dto.ProductResponse;
import com.example.ecommerce.dto.UserResponse;
import com.example.ecommerce.service.AdminService;
import com.example.ecommerce.service.CategoryService;
import com.example.ecommerce.service.ContactService;
import com.example.ecommerce.service.FileStorageService;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.service.ProductService;
import com.example.ecommerce.service.SessionService;
import com.example.ecommerce.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	private final AdminService adminService;
	private final SessionService sessionService;
	private final OrderService orderService;
	private final UserService userService;
	private final ProductService productService;
	private final FileStorageService fileStorageService;
	private final CategoryService categoryService;
	private final ContactService contactService;

	public AdminController(AdminService adminService, SessionService sessionService,
			OrderService orderService, UserService userService, ProductService productService,
			FileStorageService fileStorageService, CategoryService categoryService,
			ContactService contactService) {
		this.adminService = adminService;
		this.sessionService = sessionService;
		this.orderService = orderService;
		this.userService = userService;
		this.productService = productService;
		this.fileStorageService = fileStorageService;
		this.categoryService = categoryService;
		this.contactService = contactService;
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request,
			HttpSession session) {
		adminService.authenticate(request);
		sessionService.setAdminAuthenticated(session, true);
		return ResponseEntity.ok(Map.of("message", "Admin login successful", "email", request.getEmail()));
	}

	@PostMapping("/logout")
	public ResponseEntity<MessageResponse> logout(HttpSession session) {
		sessionService.clearAdminSession(session);
		return ResponseEntity.ok(new MessageResponse("Admin logged out successfully"));
	}

	@GetMapping("/me")
	public ResponseEntity<Map<String, Object>> me(HttpSession session) {
		sessionService.requireAdmin(session);
		return ResponseEntity.ok(Map.of("authenticated", true, "role", "ADMIN"));
	}

	@GetMapping("/orders")
	public ResponseEntity<List<AdminOrderResponse>> getAllOrders(HttpSession session) {
		sessionService.requireAdmin(session);
		return ResponseEntity.ok(orderService.getAllOrders());
	}

	@GetMapping("/users")
	public ResponseEntity<List<UserResponse>> getAllUsers(HttpSession session) {
		sessionService.requireAdmin(session);
		return ResponseEntity.ok(userService.getAllUsers());
	}

	@GetMapping("/contact-messages")
	public ResponseEntity<List<ContactMessageResponse>> getContactMessages(HttpSession session) {
		sessionService.requireAdmin(session);
		return ResponseEntity.ok(contactService.getAllMessages());
	}

	@GetMapping("/products")
	public ResponseEntity<List<ProductResponse>> getProducts(HttpSession session) {
		sessionService.requireAdmin(session);
		return ResponseEntity.ok(productService.getAllProducts());
	}

	@PostMapping("/categories")
	public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CreateCategoryRequest request,
			HttpSession session) {
		sessionService.requireAdmin(session);
		return ResponseEntity.ok(categoryService.createCategory(request.getName()));
	}

	@PostMapping(value = "/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ProductResponse> createProduct(@RequestPart("data") @Valid CreateProductRequest request,
			@RequestPart("image") MultipartFile image, HttpSession session) {
		sessionService.requireAdmin(session);
		request.setImageUrl(fileStorageService.store(image));
		return ResponseEntity.ok(productService.createProduct(request));
	}

	@DeleteMapping("/products/{id}")
	public ResponseEntity<MessageResponse> deleteProduct(@PathVariable Long id, HttpSession session) {
		sessionService.requireAdmin(session);
		productService.deleteProduct(id);
		return ResponseEntity.ok(new MessageResponse("Product deleted successfully"));
	}
}

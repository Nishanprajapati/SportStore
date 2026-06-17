package com.example.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.dto.CheckoutRequest;
import com.example.ecommerce.dto.OrderResponse;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.service.SessionService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;
	private final SessionService sessionService;

	public OrderController(OrderService orderService, SessionService sessionService) {
		this.orderService = orderService;
		this.sessionService = sessionService;
	}

	@PostMapping("/checkout")
	public ResponseEntity<OrderResponse> checkout(@Valid @RequestBody CheckoutRequest request,
			HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(orderService.checkout(userId, request.getPaymentMethod()));
	}

	@GetMapping
	public ResponseEntity<List<OrderResponse>> getOrders(HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(orderService.getOrders(userId));
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id, HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(orderService.getOrder(userId, id));
	}
}

package com.example.ecommerce.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.dto.CartSummaryResponse;
import com.example.ecommerce.dto.UpdateCartItemRequest;
import com.example.ecommerce.service.CartService;
import com.example.ecommerce.service.SessionService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

	private final CartService cartService;
	private final SessionService sessionService;

	public CartController(CartService cartService, SessionService sessionService) {
		this.cartService = cartService;
		this.sessionService = sessionService;
	}

	@GetMapping
	public ResponseEntity<CartSummaryResponse> getCart(HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(cartService.getCart(userId));
	}

	@PostMapping
	public ResponseEntity<CartSummaryResponse> addToCart(@Valid @RequestBody AddToCartRequest request,
			HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(cartService.addToCart(userId, request));
	}

	@PutMapping("/{id}")
	public ResponseEntity<CartSummaryResponse> updateCartItem(@PathVariable Long id,
			@Valid @RequestBody UpdateCartItemRequest request, HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(cartService.updateCartItem(userId, id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<CartSummaryResponse> removeCartItem(@PathVariable Long id, HttpSession session) {
		Long userId = sessionService.requireUserId(session);
		return ResponseEntity.ok(cartService.removeCartItem(userId, id));
	}
}

package com.example.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.dto.CartSummaryResponse;
import com.example.ecommerce.dto.UpdateCartItemRequest;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CartItemRepository;

@Service
public class CartService {

	private static final BigDecimal DELIVERY_FEE = new BigDecimal("5.00");

	private final CartItemRepository cartItemRepository;
	private final ProductService productService;
	private final UserService userService;

	public CartService(CartItemRepository cartItemRepository, ProductService productService, UserService userService) {
		this.cartItemRepository = cartItemRepository;
		this.productService = productService;
		this.userService = userService;
	}

	public CartSummaryResponse getCart(Long userId) {
		List<CartItemResponse> items = cartItemRepository.findByUserId(userId).stream()
				.map(CartItemResponse::from)
				.toList();
		return buildSummary(items);
	}

	@Transactional
	public CartSummaryResponse addToCart(Long userId, AddToCartRequest request) {
		User user = userService.getUserEntity(userId);
		Product product = productService.getProductEntity(request.getProductId());

		CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, product.getId())
				.orElseGet(() -> {
					CartItem item = new CartItem();
					item.setUser(user);
					item.setProduct(product);
					item.setQuantity(0);
					return item;
				});

		int newQuantity = cartItem.getQuantity() + request.getQuantity();
		if (newQuantity > product.getStock()) {
			throw new BadRequestException("Not enough stock available");
		}

		cartItem.setQuantity(newQuantity);
		cartItemRepository.save(cartItem);
		return getCart(userId);
	}

	@Transactional
	public CartSummaryResponse updateCartItem(Long userId, Long cartItemId, UpdateCartItemRequest request) {
		CartItem cartItem = getCartItemForUser(userId, cartItemId);

		if (request.getQuantity() > cartItem.getProduct().getStock()) {
			throw new BadRequestException("Not enough stock available");
		}

		cartItem.setQuantity(request.getQuantity());
		cartItemRepository.save(cartItem);
		return getCart(userId);
	}

	@Transactional
	public CartSummaryResponse removeCartItem(Long userId, Long cartItemId) {
		CartItem cartItem = getCartItemForUser(userId, cartItemId);
		cartItemRepository.delete(cartItem);
		return getCart(userId);
	}

	@Transactional
	public void clearCart(Long userId) {
		cartItemRepository.deleteByUserId(userId);
	}

	private CartItem getCartItemForUser(Long userId, Long cartItemId) {
		CartItem cartItem = cartItemRepository.findById(cartItemId)
				.orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

		if (!cartItem.getUser().getId().equals(userId)) {
			throw new ResourceNotFoundException("Cart item not found");
		}

		return cartItem;
	}

	private CartSummaryResponse buildSummary(List<CartItemResponse> items) {
		BigDecimal subtotal = items.stream()
				.map(CartItemResponse::getLineTotal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		BigDecimal deliveryFee = items.isEmpty() ? BigDecimal.ZERO : DELIVERY_FEE;
		BigDecimal total = subtotal.add(deliveryFee);

		return new CartSummaryResponse(items, subtotal, deliveryFee, total);
	}
}

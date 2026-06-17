package com.example.ecommerce.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.dto.AdminOrderResponse;
import com.example.ecommerce.dto.CartItemResponse;
import com.example.ecommerce.dto.CartSummaryResponse;
import com.example.ecommerce.dto.OrderItemResponse;
import com.example.ecommerce.dto.OrderResponse;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final CartItemRepository cartItemRepository;
	private final CartService cartService;
	private final UserService userService;
	private final ProductService productService;

	public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository,
			CartService cartService, UserService userService, ProductService productService) {
		this.orderRepository = orderRepository;
		this.cartItemRepository = cartItemRepository;
		this.cartService = cartService;
		this.userService = userService;
		this.productService = productService;
	}

	@Transactional
	public OrderResponse checkout(Long userId, String paymentMethod) {
		User user = userService.getUserEntity(userId);
		List<CartItem> cartItems = cartItemRepository.findByUserId(userId);

		if (cartItems.isEmpty()) {
			throw new BadRequestException("Cart is empty");
		}

		CartSummaryResponse summary = cartService.getCart(userId);

		Order order = new Order();
		order.setUser(user);
		order.setSubtotal(summary.getSubtotal());
		order.setDeliveryFee(summary.getDeliveryFee());
		order.setTotal(summary.getTotal());
		order.setStatus("COMPLETED");
		order.setPaymentMethod(paymentMethod);
		order.setCreatedAt(LocalDateTime.now());

		for (CartItem cartItem : cartItems) {
			if (cartItem.getProduct().getStock() < cartItem.getQuantity()) {
				throw new BadRequestException(
						"Not enough stock available for " + cartItem.getProduct().getName());
			}
		}

		for (CartItem cartItem : cartItems) {
			productService.decreaseStock(cartItem.getProduct().getId(), cartItem.getQuantity());

			OrderItem orderItem = new OrderItem();
			orderItem.setProduct(cartItem.getProduct());
			orderItem.setQuantity(cartItem.getQuantity());
			orderItem.setPrice(cartItem.getProduct().getPrice());
			order.addItem(orderItem);
		}

		Order saved = orderRepository.save(order);
		cartService.clearCart(userId);
		return toResponse(saved);
	}

	public List<OrderResponse> getOrders(Long userId) {
		return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
				.map(this::toResponse)
				.toList();
	}

	public OrderResponse getOrder(Long userId, Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found"));

		if (!order.getUser().getId().equals(userId)) {
			throw new ResourceNotFoundException("Order not found");
		}

		return toResponse(order);
	}

	@Transactional(readOnly = true)
	public List<AdminOrderResponse> getAllOrders() {
		return orderRepository.findAllByOrderByCreatedAtDesc().stream()
				.map(this::toAdminResponse)
				.toList();
	}

	private AdminOrderResponse toAdminResponse(Order order) {
		AdminOrderResponse response = new AdminOrderResponse();
		response.setId(order.getId());
		response.setCustomerName(order.getUser().getFullName());
		response.setCustomerEmail(order.getUser().getEmail());
		response.setCustomerPhone(order.getUser().getPhone());
		response.setCustomerLocation(order.getUser().getLocation());
		response.setPaymentMethod(order.getPaymentMethod());
		response.setSubtotal(order.getSubtotal());
		response.setDeliveryFee(order.getDeliveryFee());
		response.setTotal(order.getTotal());
		response.setStatus(order.getStatus());
		response.setCreatedAt(order.getCreatedAt());
		response.setItems(order.getItems().stream().map(item -> {
			OrderItemResponse itemResponse = new OrderItemResponse();
			itemResponse.setProductId(item.getProduct().getId());
			itemResponse.setProductName(item.getProduct().getName());
			itemResponse.setQuantity(item.getQuantity());
			itemResponse.setPrice(item.getPrice());
			return itemResponse;
		}).toList());
		return response;
	}

	private OrderResponse toResponse(Order order) {
		OrderResponse response = new OrderResponse();
		response.setId(order.getId());
		response.setSubtotal(order.getSubtotal());
		response.setDeliveryFee(order.getDeliveryFee());
		response.setTotal(order.getTotal());
		response.setStatus(order.getStatus());
		response.setPaymentMethod(order.getPaymentMethod());
		response.setCreatedAt(order.getCreatedAt());
		response.setItems(order.getItems().stream().map(item -> {
			OrderItemResponse itemResponse = new OrderItemResponse();
			itemResponse.setProductId(item.getProduct().getId());
			itemResponse.setProductName(item.getProduct().getName());
			itemResponse.setQuantity(item.getQuantity());
			itemResponse.setPrice(item.getPrice());
			return itemResponse;
		}).toList());
		return response;
	}
}

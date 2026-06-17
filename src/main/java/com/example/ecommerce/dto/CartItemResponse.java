package com.example.ecommerce.dto;

import java.math.BigDecimal;

import com.example.ecommerce.model.CartItem;

public class CartItemResponse {

	private Long id;
	private Long productId;
	private String productName;
	private BigDecimal price;
	private String imageUrl;
	private int quantity;
	private BigDecimal lineTotal;

	public static CartItemResponse from(CartItem item) {
		CartItemResponse response = new CartItemResponse();
		response.id = item.getId();
		response.productId = item.getProduct().getId();
		response.productName = item.getProduct().getName();
		response.price = item.getProduct().getPrice();
		response.imageUrl = item.getProduct().getImageUrl();
		response.quantity = item.getQuantity();
		response.lineTotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
		return response;
	}

	public Long getId() {
		return id;
	}

	public Long getProductId() {
		return productId;
	}

	public String getProductName() {
		return productName;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public int getQuantity() {
		return quantity;
	}

	public BigDecimal getLineTotal() {
		return lineTotal;
	}
}

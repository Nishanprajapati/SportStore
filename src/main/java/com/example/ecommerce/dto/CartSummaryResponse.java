package com.example.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartSummaryResponse {

	private List<CartItemResponse> items;
	private BigDecimal subtotal;
	private BigDecimal deliveryFee;
	private BigDecimal total;

	public CartSummaryResponse(List<CartItemResponse> items, BigDecimal subtotal, BigDecimal deliveryFee, BigDecimal total) {
		this.items = items;
		this.subtotal = subtotal;
		this.deliveryFee = deliveryFee;
		this.total = total;
	}

	public List<CartItemResponse> getItems() {
		return items;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public BigDecimal getDeliveryFee() {
		return deliveryFee;
	}

	public BigDecimal getTotal() {
		return total;
	}
}

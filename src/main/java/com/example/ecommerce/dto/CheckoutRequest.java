package com.example.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

public class CheckoutRequest {

	@NotBlank(message = "Payment method is required")
	private String paymentMethod;

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}
}

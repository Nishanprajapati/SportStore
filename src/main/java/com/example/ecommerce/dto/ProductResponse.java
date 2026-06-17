package com.example.ecommerce.dto;

import java.math.BigDecimal;

import com.example.ecommerce.model.Product;

public class ProductResponse {

	private Long id;
	private String name;
	private String description;
	private BigDecimal price;
	private String imageUrl;
	private Long categoryId;
	private String categoryName;
	private Integer stock;
	private boolean featured;

	public static ProductResponse from(Product product) {
		ProductResponse response = new ProductResponse();
		response.id = product.getId();
		response.name = product.getName();
		response.description = product.getDescription();
		response.price = product.getPrice();
		response.imageUrl = product.getImageUrl();
		response.stock = product.getStock();
		response.featured = product.isFeatured();
		if (product.getCategory() != null) {
			response.categoryId = product.getCategory().getId();
			response.categoryName = product.getCategory().getName();
		}
		return response;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public Integer getStock() {
		return stock;
	}

	public boolean isFeatured() {
		return featured;
	}
}

package com.example.ecommerce.dto;

import com.example.ecommerce.model.Category;

public class CategoryResponse {

	private Long id;
	private String name;

	public static CategoryResponse from(Category category) {
		CategoryResponse response = new CategoryResponse();
		response.id = category.getId();
		response.name = category.getName();
		return response;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}
}

package com.example.ecommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ecommerce.dto.CategoryResponse;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.model.Category;
import com.example.ecommerce.repository.CategoryRepository;

@Service
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	public List<CategoryResponse> getAllCategories() {
		return categoryRepository.findAll().stream()
				.map(CategoryResponse::from)
				.toList();
	}

	public Category getCategoryEntity(Long categoryId) {
		return categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found"));
	}

	public CategoryResponse createCategory(String name) {
		String trimmed = name.trim();
		if (categoryRepository.findByName(trimmed).isPresent()) {
			throw new BadRequestException("Category already exists");
		}

		Category category = new Category();
		category.setName(trimmed);
		return CategoryResponse.from(categoryRepository.save(category));
	}
}

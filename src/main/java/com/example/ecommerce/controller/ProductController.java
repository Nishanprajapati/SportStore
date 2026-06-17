package com.example.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.dto.ProductResponse;
import com.example.ecommerce.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	public ResponseEntity<List<ProductResponse>> getProducts(
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false, defaultValue = "false") boolean featured) {
		if (featured) {
			return ResponseEntity.ok(productService.getFeaturedProducts());
		}
		if (categoryId != null) {
			return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
		}
		return ResponseEntity.ok(productService.getAllProducts());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
		return ResponseEntity.ok(ProductResponse.from(productService.getProductEntity(id)));
	}
}

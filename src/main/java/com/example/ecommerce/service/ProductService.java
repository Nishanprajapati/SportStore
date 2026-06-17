package com.example.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.dto.CreateProductRequest;
import com.example.ecommerce.dto.ProductResponse;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartItemRepository;
import com.example.ecommerce.repository.OrderItemRepository;
import com.example.ecommerce.repository.ProductRepository;

@Service
public class ProductService {

	private final ProductRepository productRepository;
	private final CategoryService categoryService;
	private final CartItemRepository cartItemRepository;
	private final OrderItemRepository orderItemRepository;
	private final FileStorageService fileStorageService;

	public ProductService(ProductRepository productRepository, CategoryService categoryService,
			CartItemRepository cartItemRepository, OrderItemRepository orderItemRepository,
			FileStorageService fileStorageService) {
		this.productRepository = productRepository;
		this.categoryService = categoryService;
		this.cartItemRepository = cartItemRepository;
		this.orderItemRepository = orderItemRepository;
		this.fileStorageService = fileStorageService;
	}

	public List<ProductResponse> getAllProducts() {
		return productRepository.findAllByOrderByIdDesc().stream()
				.map(ProductResponse::from)
				.toList();
	}

	public List<ProductResponse> getFeaturedProducts() {
		return productRepository.findByFeaturedTrueOrderByIdDesc().stream()
				.map(ProductResponse::from)
				.toList();
	}

	public List<ProductResponse> getProductsByCategory(Long categoryId) {
		return productRepository.findByCategoryIdOrderByIdDesc(categoryId).stream()
				.map(ProductResponse::from)
				.toList();
	}

	public Product getProductEntity(Long productId) {
		return productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product not found"));
	}

	@Transactional
	public ProductResponse createProduct(CreateProductRequest request) {
		Product product = new Product();
		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setImageUrl(request.getImageUrl());
		product.setStock(request.getStock());
		product.setFeatured(request.isFeatured());
		product.setCategory(categoryService.getCategoryEntity(request.getCategoryId()));

		return ProductResponse.from(productRepository.save(product));
	}

	@Transactional
	public void decreaseStock(Long productId, int quantity) {
		Product product = getProductEntity(productId);
		if (product.getStock() < quantity) {
			throw new BadRequestException("Not enough stock available for " + product.getName());
		}
		product.setStock(product.getStock() - quantity);
		productRepository.save(product);
	}

	@Transactional
	public void deleteProduct(Long productId) {
		Product product = getProductEntity(productId);

		if (orderItemRepository.existsByProductId(productId)) {
			throw new BadRequestException("Cannot delete a product that has been ordered");
		}

		cartItemRepository.deleteByProductId(productId);
		fileStorageService.deleteIfStored(product.getImageUrl());
		productRepository.delete(product);
	}
}

package com.example.ecommerce.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.ecommerce.exception.BadRequestException;

@Service
public class FileStorageService {

	private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

	private final Path uploadDir;

	public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
		this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
		try {
			Files.createDirectories(this.uploadDir);
		} catch (IOException ex) {
			throw new IllegalStateException("Could not create upload directory", ex);
		}
	}

	public Path getUploadDir() {
		return uploadDir;
	}

	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new BadRequestException("Product image is required");
		}

		String contentType = file.getContentType();
		if (contentType == null || !contentType.startsWith("image/")) {
			throw new BadRequestException("Only image files are allowed");
		}

		String extension = resolveExtension(file.getOriginalFilename(), contentType);
		String filename = UUID.randomUUID() + extension;
		Path target = uploadDir.resolve(filename);

		try {
			file.transferTo(target);
		} catch (IOException ex) {
			throw new BadRequestException("Failed to store image");
		}

		return "/uploads/" + filename;
	}

	public void deleteIfStored(String imageUrl) {
		if (imageUrl == null || !imageUrl.startsWith("/uploads/")) {
			return;
		}

		String filename = imageUrl.substring("/uploads/".length());
		Path file = uploadDir.resolve(filename).normalize();
		if (!file.startsWith(uploadDir)) {
			return;
		}

		try {
			Files.deleteIfExists(file);
		} catch (IOException ex) {
			throw new BadRequestException("Failed to delete image file");
		}
	}

	private String resolveExtension(String originalFilename, String contentType) {
		if (originalFilename != null) {
			String lower = originalFilename.toLowerCase();
			for (String ext : ALLOWED_EXTENSIONS) {
				if (lower.endsWith(ext)) {
					return ext;
				}
			}
		}

		return switch (contentType) {
			case "image/png" -> ".png";
			case "image/gif" -> ".gif";
			case "image/webp" -> ".webp";
			default -> ".jpg";
		};
	}
}

package com.example.ecommerce.dto;

import java.time.LocalDateTime;

import com.example.ecommerce.model.ContactMessage;

public class ContactMessageResponse {

	private Long id;
	private String name;
	private String email;
	private String subject;
	private String message;
	private LocalDateTime createdAt;

	public static ContactMessageResponse from(ContactMessage contactMessage) {
		ContactMessageResponse response = new ContactMessageResponse();
		response.id = contactMessage.getId();
		response.name = contactMessage.getName();
		response.email = contactMessage.getEmail();
		response.subject = contactMessage.getSubject();
		response.message = contactMessage.getMessage();
		response.createdAt = contactMessage.getCreatedAt();
		return response;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public String getSubject() {
		return subject;
	}

	public String getMessage() {
		return message;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}

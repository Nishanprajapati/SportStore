package com.example.ecommerce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.ecommerce.dto.ContactMessageResponse;
import com.example.ecommerce.dto.ContactRequest;
import com.example.ecommerce.dto.MessageResponse;
import com.example.ecommerce.model.ContactMessage;
import com.example.ecommerce.repository.ContactMessageRepository;

@Service
public class ContactService {

	private final ContactMessageRepository contactMessageRepository;

	public ContactService(ContactMessageRepository contactMessageRepository) {
		this.contactMessageRepository = contactMessageRepository;
	}

	public MessageResponse saveMessage(ContactRequest request) {
		ContactMessage message = new ContactMessage();
		message.setName(request.getName());
		message.setEmail(request.getEmail());
		message.setSubject(request.getSubject());
		message.setMessage(request.getMessage());
		message.setCreatedAt(LocalDateTime.now());

		contactMessageRepository.save(message);
		return new MessageResponse("Message sent successfully");
	}

	public List<ContactMessageResponse> getAllMessages() {
		return contactMessageRepository.findAllByOrderByCreatedAtDesc().stream()
				.map(ContactMessageResponse::from)
				.toList();
	}
}

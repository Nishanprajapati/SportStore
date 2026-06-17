package com.example.ecommerce.dto;

public class UserResponse {

	private Long id;
	private String fullName;
	private String email;
	private String phone;
	private String location;
	private String role;

	public UserResponse() {
	}

	public UserResponse(Long id, String fullName, String email) {
		this.id = id;
		this.fullName = fullName;
		this.email = email;
		this.role = "USER";
	}

	public UserResponse(String email, String role) {
		this.email = email;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
}

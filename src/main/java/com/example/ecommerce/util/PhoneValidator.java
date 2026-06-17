package com.example.ecommerce.util;

import com.example.ecommerce.exception.BadRequestException;

public final class PhoneValidator {

	private static final String NEPAL_MOBILE_REGEX = "9\\d{9}";

	private PhoneValidator() {
	}

	public static String normalizeNepaliPhone(String phone) {
		if (phone == null || phone.isBlank()) {
			throw new BadRequestException("Phone number is required");
		}

		String cleaned = phone.trim().replaceAll("[\\s-]", "");

		if (cleaned.startsWith("+977")) {
			cleaned = cleaned.substring(4);
		} else if (cleaned.startsWith("977") && cleaned.length() >= 12) {
			cleaned = cleaned.substring(3);
		} else if (cleaned.startsWith("0") && cleaned.length() == 11) {
			cleaned = cleaned.substring(1);
		}

		if (!cleaned.matches(NEPAL_MOBILE_REGEX)) {
			throw new BadRequestException("Enter a valid Nepali mobile number (e.g. 9841234567)");
		}

		return cleaned;
	}
}

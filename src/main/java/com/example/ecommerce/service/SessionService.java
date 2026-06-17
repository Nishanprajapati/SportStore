package com.example.ecommerce.service;

import org.springframework.stereotype.Service;

import com.example.ecommerce.exception.UnauthorizedException;

import jakarta.servlet.http.HttpSession;

@Service
public class SessionService {

	public static final String USER_ID = "userId";
	public static final String ADMIN_AUTHENTICATED = "adminAuthenticated";

	public Long getCurrentUserId(HttpSession session) {
		return (Long) session.getAttribute(USER_ID);
	}

	public void setCurrentUserId(HttpSession session, Long userId) {
		session.setAttribute(USER_ID, userId);
	}

	public void setAdminAuthenticated(HttpSession session, boolean authenticated) {
		session.setAttribute(ADMIN_AUTHENTICATED, authenticated);
	}

	public boolean isAdminAuthenticated(HttpSession session) {
		return Boolean.TRUE.equals(session.getAttribute(ADMIN_AUTHENTICATED));
	}

	public void clearSession(HttpSession session) {
		session.invalidate();
	}

	public void clearAdminSession(HttpSession session) {
		session.removeAttribute(ADMIN_AUTHENTICATED);
	}

	public Long requireUserId(HttpSession session) {
		Long userId = getCurrentUserId(session);
		if (userId == null) {
			throw new UnauthorizedException("Please login to continue");
		}
		return userId;
	}

	public void requireAdmin(HttpSession session) {
		if (!isAdminAuthenticated(session)) {
			throw new UnauthorizedException("Admin access required");
		}
	}
}

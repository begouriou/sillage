package com.cideco.monitoring.filters;

import java.io.IOException;
import java.util.Base64;
import java.util.StringTokenizer;

import org.springframework.http.HttpHeaders;
import org.springframework.util.Assert;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BasicCredentialsFilter extends OncePerRequestFilter {

	private final String username;
	private final String password;

	public BasicCredentialsFilter(String username, String password) {
		Assert.hasLength(username, "Basic authentication username is required");
		Assert.hasLength(password, "Basic authentication password is required");
		this.username = username;
		this.password = password;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		if (!authenticates(request.getHeader(HttpHeaders.AUTHORIZATION))) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Incorrect authentication properties");
			return;
		}
		chain.doFilter(request, response);
	}

	private boolean authenticates(String header) {
		if (header == null) {
			return false;
		}
		var tokens = new StringTokenizer(header);
		if (!tokens.hasMoreTokens() || !"Basic".equalsIgnoreCase(tokens.nextToken()) || !tokens.hasMoreTokens()) {
			return false;
		}
		byte[] decoded;
		try {
			decoded = Base64.getDecoder().decode(tokens.nextToken());
		} catch (IllegalArgumentException ex) {
			return false;
		}
		String[] credentials = new String(decoded).split(":");
		return credentials.length == 2 && username.equals(credentials[0]) && password.equals(credentials[1]);
	}
}

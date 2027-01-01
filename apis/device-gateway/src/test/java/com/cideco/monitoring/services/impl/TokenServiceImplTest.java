package com.cideco.monitoring.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.GeneralSecurityException;

import org.apache.commons.codec.DecoderException;
import org.junit.jupiter.api.Test;

import com.cideco.monitoring.services.security.TokenService;
import com.cideco.monitoring.services.security.impl.TokenServiceImpl;

class TokenServiceImplTest {

	private final TokenService tokenService = new TokenServiceImpl();
	
	@Test
	void testNonce() {
		String nonce = tokenService.generateNonce("FP11223344556677");
		assertNotNull(nonce, "Generated Nonce is null");
		assertTrue(nonce.length() == 32, "Generated Nonce is not 32 chars length");
	}
	
	@Test
	void testSignature() throws GeneralSecurityException, DecoderException {
		String gsn = "1234567890";
		String key = "AABBCCDDEEFF00112233445566778899";
		String challenge = "Lorem ipsum dolor sit amet quam.";
		String signature = tokenService.getHashedSignature(gsn, key, challenge);
		System.out.println(signature);
		assertNotNull(signature, "Signature is null");
		assertEquals("0a75722c7b52c3e08769f6002609e00954f6a25884e8b7dbeb2bc2350b17f6ba", signature, "Bad hashed signature");
	}

	@Test
	void generateToken() {
		String token = tokenService.generateToken();
		System.out.println("Token : "+token);
		assertNotNull(token, "Generated Token is null");
		assertTrue(token.length() == 10, "Generated Token is not 10 chars length");
	}

}

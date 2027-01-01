package com.cideco.monitoring.services.security.impl;

import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.services.security.TokenService;

@Service
public class TokenServiceImpl implements TokenService {
	
	private static final String GENERATION_BASE = "AaBb0CcDdEe1FfGgHh2IiJjKk3LlMm4NnOoPp5QqRr6SsTt7UuVv8WwXxYy9Zz";
	private static final int CHALLENGE_LENGTH = 32;
	private static final int TOKEN_LENGTH = 10;

	private static final String SIGNATURE_PREFIX = "CIDECO+";
	private static final String SIGNATURE_SEP = "+";
	private static final String SIGNATURE_ALGORITHM = "HmacSHA256";
	
	private Map<String,String> challengesIndex = new HashMap<String,String>();

	
	@Value("${configuration.api.tokenValidity:-1}")
	private Long apiTokenValidity;
	
	private Random rand = new Random(Instant.now().toEpochMilli());
	
	@Override
	public String generateNonce(String deviceId) {
		String existingChallenge = challengesIndex.get(deviceId);
		if(existingChallenge == null) {
			char challenge[] = new char[CHALLENGE_LENGTH];
			for(int index=0; index < CHALLENGE_LENGTH; index++) {
				challenge[index] = GENERATION_BASE.charAt(rand.nextInt(GENERATION_BASE.length()));
			}
			existingChallenge = String.valueOf(challenge);
			challengesIndex.put(deviceId, existingChallenge);
		}
		return existingChallenge;
	}
	
	@Override
	public boolean checkSignature(String signature, CollectingPoint collectingPoint) throws GeneralSecurityException {
		Assert.notNull(signature, "Signature to check mut not be null");
		String challenge = challengesIndex.remove(collectingPoint.getDeviceId());
		if(!signature.isBlank() && challenge!=null) {
			String hash = getHashedSignature(collectingPoint.getDeviceId(), collectingPoint.getSecurity().getAppKey(), challenge);
			if(hash.equalsIgnoreCase(signature)) {
				return true;
			}
		}
		return false;
	}
	
	@Override
	public String getHashedSignature(String deviceId, String key, String challenge) throws GeneralSecurityException {
		String data = SIGNATURE_PREFIX+deviceId+SIGNATURE_SEP+challenge;
		SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), SIGNATURE_ALGORITHM);
	    Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
	    mac.init(secretKeySpec);
	    return Hex.encodeHexString(mac.doFinal(data.getBytes()));
	}
	
	@Override
	public String generateToken() {
		char token[] = new char[TOKEN_LENGTH];
		for(int index=0; index < TOKEN_LENGTH; index++) {
			token[index] = GENERATION_BASE.charAt(rand.nextInt(GENERATION_BASE.length()));
		}
		return String.valueOf(token);
	}
	
}

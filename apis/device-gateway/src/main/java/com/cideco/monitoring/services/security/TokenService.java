package com.cideco.monitoring.services.security;

import java.security.GeneralSecurityException;

import com.cideco.monitoring.install.CollectingPoint;


public interface TokenService {
	
	public String generateNonce(String deviceId);
	
	public String getHashedSignature(String deviceId, String securityKey, String nonce) throws GeneralSecurityException;
	
	public boolean checkSignature(String signature, CollectingPoint point) throws GeneralSecurityException;

	public String generateToken();

}

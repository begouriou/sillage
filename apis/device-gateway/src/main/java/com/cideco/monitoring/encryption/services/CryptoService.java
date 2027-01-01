package com.cideco.monitoring.encryption.services;

import com.cideco.monitoring.encryption.exceptions.CryptoException;
import com.cideco.monitoring.encryption.model.MessageFrame;

public interface CryptoService {

	public MessageFrame encryptContent(MessageFrame frame, String keyHex) throws CryptoException;
	
	public MessageFrame decryptContent(MessageFrame frame, String keyHex) throws CryptoException;
	
}

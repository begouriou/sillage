package com.cideco.monitoring.encryption.exceptions;

public class CryptoException extends Exception {

	private static final long serialVersionUID = 2657387612526938831L;
	
	public CryptoException(String message) {
		super(message);
	}
	
	public CryptoException(Throwable t) {
		super(t);
	} 

}

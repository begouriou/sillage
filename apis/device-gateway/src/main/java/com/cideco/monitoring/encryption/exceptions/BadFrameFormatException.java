package com.cideco.monitoring.encryption.exceptions;

public class BadFrameFormatException extends Exception {

	private static final long serialVersionUID = 6497636307587766624L;

	public BadFrameFormatException(String message) {
		super(message);
	}
	
	public BadFrameFormatException(String message, Throwable e) {
		super(message, e);
	}
}

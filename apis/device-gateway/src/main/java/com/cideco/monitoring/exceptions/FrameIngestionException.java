package com.cideco.monitoring.exceptions;

public class FrameIngestionException extends RuntimeException {

	public enum Reason {
		INVALID_INPUT, IDEMPOTENCY_CONFLICT
	}

	private final Reason reason;

	public FrameIngestionException(Reason reason, String message) {
		super(message);
		this.reason = reason;
	}

	public Reason reason() {
		return reason;
	}
}

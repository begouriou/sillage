package com.cideco.monitoring.controllers;

final class IngestionHeaders {
	static final String IDEMPOTENCY_KEY = "Idempotency-Key";
	static final String SEQUENCE = "X-Sequence";

	private IngestionHeaders() {
	}
}

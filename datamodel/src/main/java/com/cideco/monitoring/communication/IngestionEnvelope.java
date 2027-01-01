package com.cideco.monitoring.communication;

import java.time.Instant;

import com.cideco.monitoring.communication.enums.FrameType;

/**
 * Accepted input, independent of persistence and processing status.
 * The sequence, when supplied, belongs to the transmitter's stream.
 */
public record IngestionEnvelope(
		String id,
		FrameType format,
		String transmitterId,
		String transmitterPointGuid,
		Instant receivedAt,
		String body,
		Long sequence) {

	@Override
	public String toString() {
		return "IngestionEnvelope[id=" + id + ", format=" + format + ", receivedAt=" + receivedAt + "]";
	}
}

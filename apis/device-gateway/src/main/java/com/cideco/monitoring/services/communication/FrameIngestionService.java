package com.cideco.monitoring.services.communication;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.cideco.monitoring.communication.Frame;
import com.cideco.monitoring.communication.IngestionEnvelope;
import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.exceptions.FrameIngestionException;
import com.cideco.monitoring.exceptions.FrameIngestionException.Reason;
import com.cideco.monitoring.repositories.FrameRepository;

@Service
public class FrameIngestionService {

	private static final String KEYED_ID_PREFIX = "ingest:";

	private final FrameRepository frames;

	public FrameIngestionService(FrameRepository frames) {
		this.frames = frames;
	}

	public IngestionEnvelope accept(Frame frame, String key, Long sequence) {
		if (sequence != null && sequence < 0) {
			throw new FrameIngestionException(Reason.INVALID_INPUT, "Invalid sequence");
		}
		frame.setSequence(sequence);
		if (key == null) {
			if (frame.getGuid() != null && frame.getGuid().startsWith(KEYED_ID_PREFIX)) {
				throw new FrameIngestionException(Reason.INVALID_INPUT, "Reserved frame identifier");
			}
			// POST_API historically allows a caller-supplied Mongo identifier and saves by that id.
			return envelope(frame.getType() == FrameType.POST_API ? frames.save(frame) : frames.insert(frame));
		}
		if (key.isBlank() || key.length() > 200) {
			throw new FrameIngestionException(Reason.INVALID_INPUT, "Invalid idempotency key");
		}

		String point = frame.getType() == FrameType.DATALOGGER ? "" : frame.getTransmitterPointGuid();
		String scope = frame.getType() + "\n" + frame.getTransmitterId() + "\n" + point + "\n" + key;
		frame.setGuid(KEYED_ID_PREFIX + UUID.nameUUIDFromBytes(scope.getBytes(StandardCharsets.UTF_8)));
		try {
			return envelope(frames.insert(frame));
		} catch (DuplicateKeyException duplicate) {
			Frame accepted = frames.findById(frame.getGuid()).orElseThrow(() -> duplicate);
			if (!Objects.equals(accepted.getBody(), frame.getBody())
					|| !Objects.equals(accepted.getSequence(), sequence)) {
				throw new FrameIngestionException(Reason.IDEMPOTENCY_CONFLICT, "Idempotency key already used");
			}
			return envelope(accepted);
		}
	}

	private static IngestionEnvelope envelope(Frame frame) {
		return new IngestionEnvelope(frame.getGuid(), frame.getType(), frame.getTransmitterId(),
				frame.getTransmitterPointGuid(), frame.getDatetimeReception(), frame.getBody(), frame.getSequence());
	}
}

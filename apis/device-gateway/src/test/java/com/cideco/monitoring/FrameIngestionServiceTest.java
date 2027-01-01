package com.cideco.monitoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import com.cideco.monitoring.exceptions.FrameIngestionException;

import com.cideco.monitoring.communication.Frame;
import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.repositories.FrameRepository;
import com.cideco.monitoring.services.communication.FrameIngestionService;

class FrameIngestionServiceTest {

	@Test
	void retryUsesTheOriginalFrameAndLeavesProcessingStatusIntact() {
		FrameRepository repository = mock(FrameRepository.class);
		var stored = new AtomicReference<Frame>();
		when(repository.insert(any(Frame.class))).thenAnswer(invocation -> {
			Frame candidate = invocation.getArgument(0);
			if (stored.compareAndSet(null, candidate)) {
				return candidate;
			}
			assertEquals(stored.get().getGuid(), candidate.getGuid());
			throw new DuplicateKeyException("already inserted");
		});
		when(repository.findById(anyString())).thenAnswer(invocation -> Optional.of(stored.get()));

		var service = new FrameIngestionService(repository);
		var accepted = service.accept(frame("payload"), "batch-1", 42L);
		stored.get().setStatus(MessageStatus.INTEGRATED);
		var retry = frame("payload");
		retry.setDatetimeReception(accepted.receivedAt().plusSeconds(10));

		assertEquals(accepted, service.accept(retry, "batch-1", 42L));
		assertEquals(MessageStatus.INTEGRATED, stored.get().getStatus());
		var conflict = assertThrows(FrameIngestionException.class,
				() -> service.accept(frame("different"), "batch-1", 42L));
		assertEquals(FrameIngestionException.Reason.IDEMPOTENCY_CONFLICT, conflict.reason());
	}

	@Test
	void webhookWithoutKeyKeepsItsLegacyIdentifier() {
		FrameRepository repository = mock(FrameRepository.class);
		Frame frame = frame("payload");
		frame.setType(FrameType.POST_API);
		frame.setGuid("legacy-id");
		when(repository.save(frame)).thenReturn(frame);

		assertEquals("legacy-id", new FrameIngestionService(repository).accept(frame, null, null).id());
	}

	private Frame frame(String body) {
		return Frame.builder().type(FrameType.MONNIT).transmitterId("gateway")
				.transmitterPointGuid("point").datetimeReception(Instant.now())
				.status(MessageStatus.PENDING).body(body).build();
	}
}

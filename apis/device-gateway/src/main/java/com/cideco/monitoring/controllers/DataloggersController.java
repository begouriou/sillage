package com.cideco.monitoring.controllers;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMethod;

import com.cideco.monitoring.communication.Frame;
import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.gears.Device;
import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;
import com.cideco.monitoring.repositories.DeviceRepository;
import com.cideco.monitoring.exceptions.FrameIngestionException;
import com.cideco.monitoring.services.communication.FrameIngestionService;
import com.cideco.monitoring.services.install.CollectingPointService;
import com.cideco.ref.monitoring.DataSourceStatus;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping(value = "/dataloggers")
public class DataloggersController {

	private final DeviceRepository deviceRepository;

	private final FrameIngestionService frameIngestion;

	private final CollectingPointService collectingPointService;

	public DataloggersController(DeviceRepository deviceRepository,
			FrameIngestionService frameIngestion,
			CollectingPointService collectingPointService) {
		this.deviceRepository = deviceRepository;
		this.frameIngestion = frameIngestion;
		this.collectingPointService = collectingPointService;
	}

	@PostMapping("/{dataloggerId}/measures")
	public ResponseEntity<String> processMeasuresFromDataloggerFromPost(@PathVariable("dataloggerId") String dataloggerId,
			@RequestBody String body, @RequestHeader(name = IngestionHeaders.IDEMPOTENCY_KEY, required = false) String key,
            @RequestHeader(name = IngestionHeaders.SEQUENCE, required = false) Long sequence) {
		return processMeasuresFromDatalogger(dataloggerId, body, key, sequence);
	}

	@PutMapping("/{dataloggerId}/measures")
	public ResponseEntity<String> processMeasuresFromDataloggerFromPut(@PathVariable("dataloggerId") String dataloggerId,
			@RequestBody String body, @RequestHeader(name = IngestionHeaders.IDEMPOTENCY_KEY, required = false) String key,
            @RequestHeader(name = IngestionHeaders.SEQUENCE, required = false) Long sequence) {
		return processMeasuresFromDatalogger(dataloggerId, body, key, sequence);
	}

	/**
	 * Persist the message content of a datalogger.
	 * 
	 * @param dataloggerId dataloggerId
	 * @param body         body
	 * @return
	 * @throws NotFoundException
	 */
	private ResponseEntity<String> processMeasuresFromDatalogger(String dataloggerId, String body, String key, Long sequence) {
		if (dataloggerId.isBlank()) {
			log.error("Received message with no valid dataloggerId");
			return ResponseEntity.badRequest().build();
		}

		Optional<Device> device = deviceRepository.findById(dataloggerId);
		if (device.isEmpty()) {
			log.error("Can't find datalogger {}", dataloggerId);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		if (body != null && !body.isBlank()) {
			log.debug("Received measures from datalogger {}, body length {}", dataloggerId, body.length());
			try {
				Optional<CollectingPoint> dataloggerPoint = collectingPointService
						.findFirst(new CollectingPointFilter(dataloggerId, DataSourceStatus.ENABLED));
				Frame frame = Frame.builder()
						.datetimeReception(Instant.now())
						.status(MessageStatus.PENDING)
						.body(body)
						.type(FrameType.DATALOGGER)
						.transmitterId(dataloggerId)
						.transmitterPointGuid(dataloggerPoint.map(CollectingPoint::getGuid).orElse(null))
						.status(dataloggerPoint.isPresent() ? MessageStatus.PENDING : MessageStatus.IGNORED)
						.build();

				var accepted = frameIngestion.accept(frame, key, sequence);
				if (accepted.transmitterPointGuid() != null) {
					collectingPointService.setLastReception(dataloggerId, accepted.receivedAt());
				}
				return ResponseEntity.accepted().build();
			} catch (FrameIngestionException e) {
				throw e;
			} catch (Exception e) {
				log.error("Error during processing of a gateway communication from {}", dataloggerId, e);
			}
			return ResponseEntity.internalServerError().build();
		}

		log.error("Received empty or blank message for datalogger {}", dataloggerId);
		return ResponseEntity.badRequest().build();
	}

}

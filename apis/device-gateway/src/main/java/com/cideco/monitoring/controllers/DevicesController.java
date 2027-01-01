package com.cideco.monitoring.controllers;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cideco.monitoring.communication.DeviceCommand;
import com.cideco.monitoring.communication.DeviceCommandMetadata;
import com.cideco.monitoring.communication.Frame;
import com.cideco.monitoring.communication.enums.DeviceCommandStatus;
import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.exceptions.DataConversionException;
import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;
import com.cideco.monitoring.model.dto.filters.DeviceCommandFilter;
import com.cideco.monitoring.exceptions.FrameIngestionException;
import com.cideco.monitoring.services.communication.FrameIngestionService;
import com.cideco.monitoring.services.communication.DeviceCommandService;
import com.cideco.monitoring.services.communication.ResponseConverter;
import com.cideco.monitoring.services.install.CollectingPointService;
import com.cideco.monitoring.utils.Constants;
import com.cideco.ref.monitoring.DataSourceStatus;

@Slf4j
@RestController
@RequestMapping(value = "/devices", produces = "text/plain")
public class DevicesController {

	private final CollectingPointService collectingPointService;

	private final DeviceCommandService deviceCommandService;

	private final ResponseConverter responseConverter;

	private final FrameIngestionService frameIngestion;

	public DevicesController(CollectingPointService collectingPointService,
			DeviceCommandService deviceCommandService,
			ResponseConverter responseConverter,
			FrameIngestionService frameIngestion) {
		this.collectingPointService = collectingPointService;
		this.deviceCommandService = deviceCommandService;
		this.responseConverter = responseConverter;
		this.frameIngestion = frameIngestion;
	}

	/**
	 * Permits to have the filter loaded collectorDevice in all other methods
	 * 
	 * @param request
	 * @return
	 */
	@ModelAttribute("gatewayPoint")
	public CollectingPoint gatewayPoint(HttpServletRequest request) {
		return (CollectingPoint) request.getAttribute(Constants.ATTRNAME_GATWPOINT);
	}

	/**
	 * Sends to the gateway the list of sensor to manage
	 * 
	 * @param gatewayPoint init from filter
	 * @return
	 */
	@GetMapping("")
	public ResponseEntity<String> getInfos(@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {
		CollectingPointFilter filter = new CollectingPointFilter();
		filter.setGatewayPointGuid(gatewayPoint.getGuid());
		filter.setStatus(DataSourceStatus.ENABLED);
		List<CollectingPoint> sensorsOfGateway = collectingPointService.list(filter);
		if (!sensorsOfGateway.isEmpty()) {
			StringBuilder responseBody = new StringBuilder();
			sensorsOfGateway.forEach(s -> responseBody.append(s.getDeviceId()).append(Constants.ENDL));
			return ResponseEntity.ok(responseBody.toString());
		}
		return ResponseEntity.noContent().build();
	}

	/**
	 * Returns important infos for a specific deviceId (pending commands number,
	 * last configuration change date...)
	 * 
	 * @param deviceId
	 * @param gatewayPoint
	 * @return
	 */
	@GetMapping("/{deviceId}")
	public ResponseEntity<String> getInfosForDevice(@PathVariable String deviceId,
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {

		Optional<CollectingPoint> deviceColPtOpt = collectingPointService
				.findOne(new CollectingPointFilter(deviceId, DataSourceStatus.ENABLED));
		if (deviceColPtOpt.isPresent()) {
			CollectingPoint deviceColPt = deviceColPtOpt.get();
			if (!gatewayPoint.getGuid().equals(deviceColPt.getGatewayPointGuid())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			} else {
				DeviceCommandFilter filter = new DeviceCommandFilter(DeviceCommandStatus.PENDING);
				filter.setMetadata(new DeviceCommandMetadata(deviceColPt.getGuid(), deviceId));
				long nbCommandsPending = deviceCommandService.count(filter);
				StringBuilder responseBody = new StringBuilder(gatewayPoint.getDeviceId());
				responseBody.append(Constants.SP).append(deviceColPt.getLastConfigurationChange().getEpochSecond());
				responseBody.append(Constants.SP).append(nbCommandsPending).append(Constants.ENDL);
				return ResponseEntity.ok(responseBody.toString());
			}
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * Returns the network key of the chosen device
	 * 
	 * @param deviceId
	 * @param gatewayPoint
	 * @return
	 */
	@GetMapping("/{deviceId}/key")
	public ResponseEntity<String> getDeviceKey(@PathVariable String deviceId,
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {

		Optional<CollectingPoint> deviceColPtOpt = collectingPointService
				.findOne(new CollectingPointFilter(deviceId, DataSourceStatus.ENABLED));
		if (deviceColPtOpt.isPresent()) {
			CollectingPoint deviceColPt = deviceColPtOpt.get();
			if (!gatewayPoint.getGuid().equals(deviceColPt.getGatewayPointGuid())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			} else {
				return ResponseEntity.ok(deviceColPt.getSecurity().getNetworkKey() + Constants.ENDL);
			}
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * Ciphers and transmits the configuration of the chosen device
	 * 
	 * @param deviceId
	 * @param gatewayPoint
	 * @return
	 */
	@GetMapping("/{deviceId}/config")
	public ResponseEntity<String> getDeviceConfig(@PathVariable String deviceId,
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {

		Optional<CollectingPoint> deviceColPtOpt = collectingPointService
				.findOne(new CollectingPointFilter(deviceId, DataSourceStatus.ENABLED));
		if (deviceColPtOpt.isPresent()) {
			CollectingPoint deviceColPt = deviceColPtOpt.get();
			if (!gatewayPoint.getGuid().equals(deviceColPt.getGatewayPointGuid())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			} else {
				try {
					return ResponseEntity.ok(responseConverter.convertConfigurationContent(deviceColPt));
				} catch (Exception e) {
					log.error("Error during Device configuration content conversion to message body {} - {}", deviceId,
							deviceColPt.getConfiguration().toString(), e);
				}
				return ResponseEntity.internalServerError().build();
			}
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * Sends the next command to execute for a specific device
	 * 
	 * @param deviceId
	 * @param gatewayPoint
	 * @return
	 */
	@GetMapping("/{deviceId}/command")
	public ResponseEntity<String> getDeviceFirstCommand(@PathVariable String deviceId,
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {

		Optional<CollectingPoint> deviceColPtOpt = collectingPointService
				.findOne(new CollectingPointFilter(deviceId, DataSourceStatus.ENABLED));
		if (deviceColPtOpt.isPresent()) {
			CollectingPoint deviceColPt = deviceColPtOpt.get();
			if (!gatewayPoint.getGuid().equals(deviceColPt.getGatewayPointGuid())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			} else {
				Optional<DeviceCommand> commandOpt = deviceCommandService
						.findOne(new DeviceCommandFilter(deviceId, DeviceCommandStatus.PENDING, null));
				if (commandOpt.isEmpty()) {
					return ResponseEntity.noContent().build();
				}
				try {
					String bodyResponse = responseConverter.convertCommandContent(commandOpt.get(), deviceColPt);
					if (deviceCommandService.setStatus(commandOpt.get().getGuid(), DeviceCommandStatus.SENT)) {
						return ResponseEntity.ok(bodyResponse);
					}
				} catch (Exception e) {
					log.error("Error during Device command content conversion to message body {} - {}", deviceId,
							commandOpt.get().toString(), e);
				}
				return ResponseEntity.internalServerError().build();
			}
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * Permits to acknowledge a command that has been successfully executed by a
	 * device
	 * 
	 * @param deviceId
	 * @param ts
	 * @param gatewayPoint
	 * @return
	 */
	@DeleteMapping("/{deviceId}/command")
	public ResponseEntity<String> deleteDeviceCommand(@PathVariable String deviceId, @RequestParam("ts") Long ts,
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {
		Optional<CollectingPoint> deviceColPtOpt = collectingPointService
				.findOne(new CollectingPointFilter(deviceId, DataSourceStatus.ENABLED));
		if (deviceColPtOpt.isPresent()) {
			CollectingPoint deviceColPt = deviceColPtOpt.get();
			if (!gatewayPoint.getGuid().equals(deviceColPt.getGatewayPointGuid())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			} else {
				DeviceCommandFilter filter = new DeviceCommandFilter(deviceId, DeviceCommandStatus.SENT,
						Instant.ofEpochSecond(ts));
				if (deviceCommandService.setStatus(filter, DeviceCommandStatus.ACKNOWLEDGED) == 1) {
					long pendingCommandsNb = deviceCommandService
							.count(new DeviceCommandFilter(deviceId, DeviceCommandStatus.PENDING, null));
					if (pendingCommandsNb > 0) {
						return ResponseEntity.ok(pendingCommandsNb + Constants.ENDL);
					} else {
						return ResponseEntity.noContent().build();
					}
				}
				return ResponseEntity.badRequest().build();
			}
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * Sends the list of devices with configuration changes or pending commands
	 * since a chosen timestamp
	 * 
	 * @param since
	 * @param gatewayPoint
	 * @return
	 */
	@GetMapping("/changes")
	public ResponseEntity<String> getDeviceChanges(@RequestParam("since") Long since,
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint) {

		CollectingPointFilter filterSensorsPoints = new CollectingPointFilter(null, DataSourceStatus.ENABLED);
		filterSensorsPoints.setGatewayPointGuid(gatewayPoint.getGuid());
		List<CollectingPoint> sensorsPointsList = collectingPointService.list(filterSensorsPoints);
		Instant timeFrom = Instant.ofEpochSecond(since);
		StringBuilder responseBody = new StringBuilder();
		DeviceCommandFilter cmdFilter = new DeviceCommandFilter(DeviceCommandStatus.PENDING);
		for (CollectingPoint point : sensorsPointsList) {
			int cfg = point.getLastConfigurationChange().isAfter(timeFrom) ? 1 : 0;
			cmdFilter.setMetadata(new DeviceCommandMetadata(point.getGatewayPointGuid(), point.getDeviceId()));
			int cmd = (deviceCommandService.count(cmdFilter) > 0) ? 1 : 0;
			if (cfg + cmd > 0) {
				responseBody.append(point.getDeviceId()).append(Constants.SP).append(cfg).append(Constants.SP)//
						.append(cmd).append(Constants.ENDL);
			}
		}
		if (responseBody.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(responseBody.append(Constants.ENDL).toString());
	}

	/**
	 * Mark a list of sensor as ready to send their measures
	 * 
	 * @param gatewayPoint
	 * @param body
	 * @return
	 * @throws DataConversionException
	 * @throws NotFoundException
	 */
	@PostMapping("/messages")
	public ResponseEntity<String> processMessagesFromGateway(
			@ModelAttribute("gatewayPoint") CollectingPoint gatewayPoint, @RequestBody String body, @RequestHeader(name = IngestionHeaders.IDEMPOTENCY_KEY, required = false) String key,
            @RequestHeader(name = IngestionHeaders.SEQUENCE, required = false) Long sequence)
			throws DataConversionException {
		if (body != null && !body.isBlank()) {
			log.debug("Received messages for gateway {}, body length {}", gatewayPoint.getDeviceId(), body.length());
			try {
				Frame frame = Frame.builder().datetimeReception(Instant.now())
						.body(body)
						.status(MessageStatus.PENDING)
						.type(FrameType.ENCRYPTED_HTTP_GATEWAY)
						.transmitterId(gatewayPoint.getDeviceId())
						.transmitterPointGuid(gatewayPoint.getGuid()).build();
				var accepted = frameIngestion.accept(frame, key, sequence);
				collectingPointService.setLastReception(accepted.transmitterPointGuid(), accepted.receivedAt());
				return ResponseEntity.accepted().build();
			} catch (FrameIngestionException e) {
				throw e;
			} catch (Exception e) {
				log.error("Error during processing of a gateway communication from {}", gatewayPoint.getDeviceId(), e);
			}
			return ResponseEntity.internalServerError().build();
		}
		log.error("Received empty or blank message for gateway " + gatewayPoint.getDeviceId());
		return ResponseEntity.badRequest().build();
	}

}

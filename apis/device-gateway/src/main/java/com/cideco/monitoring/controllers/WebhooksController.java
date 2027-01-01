package com.cideco.monitoring.controllers;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cideco.monitoring.communication.Frame;
import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;
import com.cideco.monitoring.external.monnit.MonnitFrame;
import com.cideco.monitoring.external.monnit.MonnitGatewayMessage;
import com.cideco.monitoring.services.communication.FrameIngestionService;
import com.cideco.monitoring.services.install.CollectingPointService;
import com.cideco.ref.monitoring.DataSourceStatus;
import com.cideco.ref.utils.CommonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping(value = "/webhooks")
public class WebhooksController {

    private final ObjectMapper configMapper;

    private final CollectingPointService collectingPointService;

    private final FrameIngestionService frameIngestion;

    public WebhooksController(ObjectMapper configMapper,
            CollectingPointService collectingPointService,
            FrameIngestionService frameIngestion) {
        this.configMapper = configMapper;
        this.collectingPointService = collectingPointService;
        this.frameIngestion = frameIngestion;
    }

    /**
     * Persist the message content of a datalogger.
     * 
     * @param body body
     * @return response entity
     * @throws NotFoundException
     */
    @PostMapping("/monnit")
    public ResponseEntity<String> monnitWebhook(@RequestBody String body, @RequestHeader(name = IngestionHeaders.IDEMPOTENCY_KEY, required = false) String key,
            @RequestHeader(name = IngestionHeaders.SEQUENCE, required = false) Long sequence) {
        MonnitFrame monnitFrame;
        try {
            monnitFrame = configMapper.readValue(body, MonnitFrame.class);
            if (Objects.isNull(monnitFrame) || CollectionUtils.isEmpty(monnitFrame.getSensorMessages())) {
                return ResponseEntity.ok(null);
            }
        } catch (Exception e) {
            log.warn("Invalid Monnit webhook body, length {}, error {}", body.length(), e.getClass().getSimpleName());
            return ResponseEntity.badRequest().body("Invalid request body");
        }
        MonnitGatewayMessage gtwMessage = monnitFrame.getGatewayMessage();
        String gatewayName = gtwMessage.getGatewayName();
        String gatewayId = gtwMessage.getGatewayId();

        CollectingPointFilter filter = new CollectingPointFilter();
        filter.setStatus(DataSourceStatus.ENABLED);
        filter.setDeviceId(CommonUtils.MONNIT_PREFIX + gatewayId);

        Optional<CollectingPoint> gatewayPointOpt = collectingPointService.findFirst(filter);

        if (gatewayPointOpt.isEmpty()) {
            log.warn("CollectingPoint not found or disabled, ignore webhook message for gateway {}-{}",
                    gatewayId, gatewayName);
            return ResponseEntity.ok(null);
        }

        CollectingPoint gatewayPoint = gatewayPointOpt.get();

        Frame frame = Frame.builder()
                .transmitterId(gatewayPoint.getDeviceId())
                .transmitterPointGuid(gatewayPoint.getGuid())
                .datetimeReception(Instant.now())
                .type(FrameType.MONNIT)
                .status(MessageStatus.PENDING)
                .body(body)
                .build();

        var accepted = frameIngestion.accept(frame, key, sequence);

        log.info("Received Monnit webhook data for gateway {}-{} --> frame:{}",
                gatewayPoint.getDeviceId(),
                gatewayPoint.getName(),
                accepted.id());

        return ResponseEntity.ok(null);
    }

    /**
     * Persist the message content as an API call.
     * 
     * @param frame posted frame
     * @return response entity
     * @throws NotFoundException
     */
    @PostMapping("/api")
    public ResponseEntity<String> postFrame(@RequestBody PostFrameRequest request, @RequestHeader(name = IngestionHeaders.IDEMPOTENCY_KEY, required = false) String key,
            @RequestHeader(name = IngestionHeaders.SEQUENCE, required = false) Long sequence) {
        String gatewayPointGuid = request.transmitterPointGuid();

        CollectingPointFilter filter = new CollectingPointFilter();
        filter.setGuid(gatewayPointGuid);

        Optional<CollectingPoint> gatewayPointOpt = collectingPointService.findFirst(filter);

        if (gatewayPointOpt.isEmpty()) {
            log.warn("CollectingPoint not found or disabled, ignore frame for gateway point {}",
                    gatewayPointGuid);
            return ResponseEntity.ok(null);
        }

        CollectingPoint gatewayPoint = gatewayPointOpt.get();

        Frame frame = Frame.builder()
                .guid(request.guid())
                .transmitterId(gatewayPoint.getDeviceId())
                .transmitterPointGuid(gatewayPoint.getGuid())
                .datetimeReception(Instant.now())
                .type(FrameType.POST_API)
                .status(MessageStatus.PENDING)
                .body(request.body())
                .build();

        var accepted = frameIngestion.accept(frame, key, sequence);

        log.info("Received POST_API data for gateway {}-{} --> frame:{}",
                gatewayPoint.getDeviceId(),
                gatewayPoint.getName(),
                accepted.id());

        return ResponseEntity.ok(null);
    }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public record PostFrameRequest(String guid, String transmitterPointGuid, String body) {}
}

package com.cideco.monitoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.cideco.config.mongodb.MongoInitCollections;
import com.cideco.monitoring.communication.Frame;
import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.repositories.FrameRepository;
import com.cideco.monitoring.services.install.CollectingPointService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.version=integration-test",
        "configuration.security.dataloggers.user=test",
        "configuration.security.dataloggers.password=test",
        "configuration.security.webhooks.monnit.user=test",
        "configuration.security.webhooks.monnit.password=test",
        "configuration.security.webhooks.apiPost.user=test",
        "configuration.security.webhooks.apiPost.password=test"
})
class CimaAppApplicationTests {

    @LocalServerPort
    private int port;

    @MockitoBean
    private MongoInitCollections mongoInitCollections;

    @MockitoBean
    private CollectingPointService collectingPointService;

    @MockitoBean
    private FrameRepository frames;

    @Test
    void servesVersionThroughTheEmbeddedServer() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/version"))
                    .timeout(Duration.ofSeconds(5))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertEquals("device-gateway - integration-test", response.body());
        }
    }

    @Test
    void acceptsLegacyWebhookPayloadAndPreservesItsIdentifier() throws Exception {
        when(collectingPointService.findFirst(any())).thenReturn(Optional.of(
                CollectingPoint.builder().guid("point").deviceId("gateway").build()));
        when(frames.save(any(Frame.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String payload = """
                {"guid":"legacy-id","transmitterPointGuid":"point","body":"[]",
                 "type":"MONNIT","status":"INTEGRATED","transmitterId":"ignored"}
                """;

        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/webhooks/api"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Authorization", "Basic dGVzdDp0ZXN0")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            assertEquals(200, client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
        }

        var saved = ArgumentCaptor.forClass(Frame.class);
        verify(frames).save(saved.capture());
        assertEquals("legacy-id", saved.getValue().getGuid());
        assertEquals("gateway", saved.getValue().getTransmitterId());
        assertEquals("[]", saved.getValue().getBody());
        assertEquals(FrameType.POST_API, saved.getValue().getType());
        assertEquals(MessageStatus.PENDING, saved.getValue().getStatus());
    }
}

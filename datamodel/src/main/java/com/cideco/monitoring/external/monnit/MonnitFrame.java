package com.cideco.monitoring.external.monnit;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonnitFrame {

    private MonnitGatewayMessage gatewayMessage;
    private List<MonnitSensorMessage> sensorMessages;

}

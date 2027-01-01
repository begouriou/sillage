package com.cideco.monitoring.external.monnit;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonnitGatewayMessage {

    @JsonProperty("gatewayID")
    private String gatewayId;
    private String gatewayName;

    @JsonProperty("accountID")
    private String accountId;

    @JsonProperty("networkID")
    private String networkId;
    private String messageType;
    private String power;
    private String batteryLevel;
    private String date;
    private String count;
    private String signalStrength;
    private String pendingChange;

}

package com.cideco.monitoring.external.monnit;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
@AllArgsConstructor
public class MonnitSensorMessage {

    private static final String VALUES_SEPARATOR = "\\|";
    private static final DateTimeFormatter FORMAT_TOSTRINGDATE = com.cideco.ref.utils.CommonUtils
            .getInstantFormatter("yyyy-MM-dd HH:mm:ss");

    @JsonProperty("sensorID")
    private String sensorId;

    private String sensorName;

    @JsonProperty("applicationID")
    private String applicationId;

    @JsonProperty("networkID")
    private String networkId;

    @JsonProperty("dataMessageGUID")
    private String dataMessageGuid;
    private String state;
    private String messageDate;
    private String rawData;
    private String dataType;
    private String dataValue;
    private String plotValues;
    private String plotLabels;
    private String batteryLevel;
    private String signalStrength;
    private String pendingChange;
    private String voltage;

    public List<Double> parseValues() {
        return Arrays.stream(this.plotValues.split(VALUES_SEPARATOR))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(Double::valueOf)
                .toList();
    }

    public Instant parseDate() {
        return FORMAT_TOSTRINGDATE.parse(this.messageDate, Instant::from);
    }
}

package com.cideco.monitoring.communication;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.codec.binary.Hex;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.records.Measure;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "deviceMessages")
public class DeviceMessage implements Serializable {

	private static final long serialVersionUID = 5264943708500725243L;

	@Id
	protected String guid;

	protected Instant timestamp;

	protected List<Measure> measures;

	protected DeviceMessageMetadata metadata;

	protected String deviceId;

	protected DeviceStatusInfos status;

	protected Instant datetimeReception;

	protected String frameGuid;

	@Transient
	protected transient byte[] data;

	@Transient
	protected transient CollectingPoint collectingPoint;

	@Transient
	protected transient List<Double> parsedValues;

	@Transient
	protected Double[] values;

	@Transient
	protected transient Boolean historical;

	public DeviceMessage(Instant timestamp) {
		this.timestamp = timestamp;
		this.measures = new ArrayList<Measure>();
	}

	public DeviceMessage(Instant timestamp, DeviceMessageMetadata metadata) {
		this.timestamp = timestamp;
		this.measures = new ArrayList<Measure>();
		this.metadata = metadata;
	}

	public DeviceMessage(Instant timestamp, List<Measure> measures) {
		this.timestamp = timestamp;
		this.measures = measures;
	}

	public DeviceMessage(CollectingPoint collectingPoint, Instant timestamp) {
		this.timestamp = timestamp;
		this.initFromCollectingPoint(collectingPoint);
	}

	public void initFromCollectingPoint(CollectingPoint collPoint) {
		this.deviceId = collPoint.getDeviceId();
		this.metadata = new DeviceMessageMetadata(collPoint.getGuid(), collPoint.getGatewayPointGuid());
		this.metadata.setMonitoringProjectGuid(collPoint.getMonitoringProjectGuid());
		this.setCollectingPoint(collPoint);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("{");
		sb.append("guid: ").append(this.guid).append(", time:").append(timestamp.getEpochSecond());
		sb.append(", deviceId:").append(this.deviceId);
		if (this.metadata != null) {
			sb.append(", metadata: ").append(this.metadata.toString());
		}
		if (measures != null) {
			sb.append(",\"measures\": [");
			boolean sep = false;
			for (Measure measure : measures) {
				if (sep) {
					sb.append(",");
				}
				sb.append(measure.getOriginalValue());
				sep = true;
			}
			sb.append("]");
		} else if (this.data != null) {
			sb.append(", \"data\": ").append(Hex.encodeHexString(data));
		}
		if (this.status != null) {
			sb.append(", status: ").append(this.status.toString());
		}
		return sb.append("}").toString();
	}

	@JsonIgnore
	public String getResume() {
		return new StringBuilder().append(guid).append("_").append(this.getMetadata().getCollectingPointGuid())
				.append("_").append(Optional.ofNullable(timestamp).map(Instant::getEpochSecond).orElse(null))
				.toString();
	}

	public void addMeasure(Measure measure) {
		if (this.measures == null) {
			this.measures = new ArrayList<Measure>();
		}
		this.measures.add(measure);
	}

	public void addParsedValue(Double value) {
		if (this.parsedValues == null) {
			this.parsedValues = new ArrayList<Double>();
		}
		this.parsedValues.add(value);
	}

}

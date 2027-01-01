package com.cideco.monitoring.communication;

import com.cideco.monitoring.communication.enums.MessageClass;
import com.cideco.monitoring.communication.enums.MessageType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceMessageMetadata {

	protected MessageClass messageClass;

	protected MessageType type;

	protected String collectingPointGuid;

	protected String gatewayPointGuid;

	protected String monitoringProjectGuid;

	@Override
	public String toString() {
		return "{type:" + type + ", messageClass:" + messageClass + ", collectingPointGuid:" + collectingPointGuid
				+ ", gatewayPointGuid:" + gatewayPointGuid + ", monitoringProjectGuid:" + monitoringProjectGuid + "}";
	}

	public DeviceMessageMetadata(String collectingPointGuid) {
		this.collectingPointGuid = collectingPointGuid;
	}

	public DeviceMessageMetadata(String collectingPointGuid, String gatewayPointGuid) {
		this.collectingPointGuid = collectingPointGuid;
		this.gatewayPointGuid = gatewayPointGuid;
	}

	public DeviceMessageMetadata(MessageClass messageClass, MessageType type, String collectingPointGuid,
			String gatewayPointGuid) {
		this.messageClass = messageClass;
		this.type = type;
		this.collectingPointGuid = collectingPointGuid;
		this.gatewayPointGuid = gatewayPointGuid;
	}
}

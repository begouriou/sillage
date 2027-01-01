package com.cideco.monitoring.communication;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.cideco.monitoring.communication.enums.DeviceCommandStatus;
import com.cideco.monitoring.communication.enums.DeviceCommandType;

@Document(collection = "deviceCommands")
public class DeviceCommand {

	@Id
	protected String guid;

	protected DeviceCommandMetadata metadata;
	
	protected Instant timestamp;
	
	protected DeviceCommandStatus status;
	
	protected String targetDeviceId;
	
	public DeviceCommand() {}
	
	public DeviceCommand(Instant timestamp) {
		this.timestamp = timestamp;
	}
	
	public DeviceCommand(String collectingPointGuid, String deviceId, DeviceCommandType type, DeviceCommandStatus status) {
		this.metadata = new DeviceCommandMetadata(collectingPointGuid, deviceId, type);
		this.status = status;
	}
	

	@Override
	public String toString() {
		return "DeviceCommand [guid=" + guid + ", metadata=" + metadata.toString() + ", timestamp=" + timestamp + ", status="
				+ status + ", targetDeviceId=" + targetDeviceId + "]";
	}

	public String getGuid() {
		return guid;
	}

	public void setGuid(String guid) {
		this.guid = guid;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public DeviceCommandStatus getStatus() {
		return status;
	}

	public void setStatus(DeviceCommandStatus status) {
		this.status = status;
	}

	public String getTargetDeviceId() {
		return targetDeviceId;
	}

	public void setTargetDeviceId(String targetDeviceId) {
		this.targetDeviceId = targetDeviceId;
	}

	public DeviceCommandMetadata getMetadata() {
		return metadata;
	}

	public void setMetadata(DeviceCommandMetadata metadata) {
		this.metadata = metadata;
	}
	
}

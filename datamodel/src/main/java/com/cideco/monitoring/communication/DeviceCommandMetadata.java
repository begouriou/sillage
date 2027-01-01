package com.cideco.monitoring.communication;

import com.cideco.monitoring.communication.enums.DeviceCommandType;

public class DeviceCommandMetadata {

	protected String collectingPointGuid;
	
	protected String deviceId;
	
	protected DeviceCommandType type;
	
	
	public DeviceCommandMetadata() {}
	
	public DeviceCommandMetadata(String collectingPointGuid, String deviceId) {
		this.collectingPointGuid = collectingPointGuid;
		this.deviceId = deviceId;
	}
	
	public DeviceCommandMetadata(String collectingPointGuid, String deviceId, DeviceCommandType type) {
		this.collectingPointGuid = collectingPointGuid;
		this.deviceId = deviceId;
		this.type = type;
	}
	
	
	@Override
	public String toString() {
		return "{type:" + type + ", collectingPointGuid:" + collectingPointGuid
				+ ", deviceId:" + deviceId + ", type:" + type.toString() + "}";
	}

	public String getCollectingPointGuid() {
		return collectingPointGuid;
	}

	public void setCollectingPointGuid(String collectingPointGuid) {
		this.collectingPointGuid = collectingPointGuid;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public DeviceCommandType getType() {
		return type;
	}

	public void setType(DeviceCommandType type) {
		this.type = type;
	}

}

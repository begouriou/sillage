package com.cideco.monitoring.communication;

import java.util.Optional;

public class DeviceStatusInfos {

	private Long timestamp;
	private Float signalStrength;
	private Float batteryLevel;
	
	private Long uptime;
	private String version;
	private Boolean inCharge;

	public DeviceStatusInfos() {}
	
	public DeviceStatusInfos(Long timestamp, Number signalStrength, Number batteryLevel) {
		this.timestamp = timestamp;
		this.signalStrength = Optional.ofNullable(signalStrength).map(Number::floatValue).orElse(null);
		this.batteryLevel = Optional.ofNullable(batteryLevel).map(Number::floatValue).orElse(null);
	}
	
	@Override
	public String toString() {
		return "{timestamp:" + timestamp + ", uptime:" + uptime + ", version:" + version+ ", signalStrength:" + signalStrength + ", batteryLevel:" + batteryLevel + "}";
	}

	//GETTERS AND SETTERS
	public Long getUptime() {
		return uptime;
	}

	public void setUptime(Long uptime) {
		this.uptime = uptime;
	}

	public Long getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Long timestamp) {
		this.timestamp = timestamp;
	}

	public Float getSignalStrength() {
		return signalStrength;
	}

	public void setSignalStrength(Float signalStrength) {
		this.signalStrength = signalStrength;
	}

	public Float getBatteryLevel() {
		return batteryLevel;
	}

	public void setBatteryLevel(Float batteryLevel) {
		this.batteryLevel = batteryLevel;
	}

	public Boolean getInCharge() {
		return inCharge;
	}

	public void setInCharge(Boolean inCharge) {
		this.inCharge = inCharge;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}
	
}

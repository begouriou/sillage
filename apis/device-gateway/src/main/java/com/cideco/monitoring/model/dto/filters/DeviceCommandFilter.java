package com.cideco.monitoring.model.dto.filters;

import java.time.Instant;
import java.util.Collection;

import com.cideco.monitoring.communication.DeviceCommand;
import com.cideco.monitoring.communication.DeviceCommandMetadata;
import com.cideco.monitoring.communication.enums.DeviceCommandStatus;
import com.cideco.ref.monitoring.TimeFilter;

public class DeviceCommandFilter extends DeviceCommand {
	
	protected TimeFilter timeFilter;
	
	protected Collection<String> guids;
	protected Collection<String> devicesIds;
	
	public DeviceCommandFilter() {}
	
	public DeviceCommandFilter(String guid) {
		super();
		super.guid = guid;
	}
	
	public DeviceCommandFilter(DeviceCommandStatus status) {
		super();
		super.status = status;
	}
	
	public DeviceCommandFilter(String deviceId, DeviceCommandStatus status, Instant timestamp) {
		super(timestamp);
		super.status = status;
		DeviceCommandMetadata meta = new DeviceCommandMetadata(null, deviceId, null);
		super.metadata = meta;
	}

	public Collection<String> getGuids() {
		return guids;
	}

	public void setGuids(Collection<String> guids) {
		this.guids = guids;
	}

	public Collection<String> getDevicesIds() {
		return devicesIds;
	}

	public void setDevicesIds(Collection<String> devicesIds) {
		this.devicesIds = devicesIds;
	}

	public TimeFilter getTimeFilter() {
		return timeFilter;
	}

	public void setTimeFilter(TimeFilter timeFilter) {
		this.timeFilter = timeFilter;
	}

}

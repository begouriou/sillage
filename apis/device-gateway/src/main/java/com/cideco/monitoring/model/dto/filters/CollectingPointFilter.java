package com.cideco.monitoring.model.dto.filters;

import java.util.Collection;
import java.util.List;

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.ref.monitoring.DataSourceStatus;

public class CollectingPointFilter extends CollectingPoint {
	
	protected List<String> deviceTypeCodes;
	protected boolean excludeDeviceTypeCodes = false;
	
	protected Collection<String> guids;
	protected Collection<String> devicesIds;
	
	public CollectingPointFilter() {
		super(true);
	}
	
	public CollectingPointFilter(String guid) {
		super();
		super.guid = guid;
	}
	
	public CollectingPointFilter(String deviceId, DataSourceStatus status) {
		super(true);
		super.deviceId = deviceId;
		super.status = status;
	}

	public Collection<String> getGuids() {
		return guids;
	}

	public void setGuids(Collection<String> guids) {
		this.guids = guids;
	}

	public List<String> getDeviceTypeCodes() {
		return deviceTypeCodes;
	}

	public void setDeviceTypeCodes(List<String> deviceTypeCodes) {
		this.deviceTypeCodes = deviceTypeCodes;
	}

	public boolean isExcludeDeviceTypeCodes() {
		return excludeDeviceTypeCodes;
	}

	public void setExcludeDeviceTypeCodes(boolean excludeDeviceTypeCodes) {
		this.excludeDeviceTypeCodes = excludeDeviceTypeCodes;
	}

	public Collection<String> getDevicesIds() {
		return devicesIds;
	}

	public void setDevicesIds(Collection<String> devicesIds) {
		this.devicesIds = devicesIds;
	}
}

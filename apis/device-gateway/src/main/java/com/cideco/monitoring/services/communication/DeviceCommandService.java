package com.cideco.monitoring.services.communication;

import java.util.List;
import java.util.Optional;

import com.cideco.monitoring.communication.DeviceCommand;
import com.cideco.monitoring.communication.enums.DeviceCommandStatus;
import com.cideco.monitoring.model.dto.filters.DeviceCommandFilter;

public interface DeviceCommandService {
	
	public Optional<DeviceCommand> findOne(DeviceCommandFilter filter);
	
	public Long count(DeviceCommandFilter filter);
	
	public List<DeviceCommand> list(DeviceCommandFilter filter);
	
	public boolean setStatus(String guid, DeviceCommandStatus status);
	
	public long setStatus(DeviceCommandFilter filter, DeviceCommandStatus status);
}

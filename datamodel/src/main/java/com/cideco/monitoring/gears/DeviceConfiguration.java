package com.cideco.monitoring.gears;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceConfiguration {

	protected Long interval;

	private Boolean externalCollectProcess;

	protected String timeZone;

	public void update(DeviceConfiguration deviceConfigurationUpdate) {
		if (deviceConfigurationUpdate == null) {
			return;
		}
		if (deviceConfigurationUpdate.interval != null) {
			this.interval = deviceConfigurationUpdate.interval;
		}
		if (deviceConfigurationUpdate.externalCollectProcess != null) {
			this.externalCollectProcess = deviceConfigurationUpdate.externalCollectProcess;
		}
		if (deviceConfigurationUpdate.timeZone != null) {
			this.timeZone = deviceConfigurationUpdate.timeZone;
		}
	}

}

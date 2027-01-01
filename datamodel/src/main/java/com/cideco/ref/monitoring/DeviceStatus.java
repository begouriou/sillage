package com.cideco.ref.monitoring;

public enum DeviceStatus {
	
	INACTIVE("Inactive"), ACTIVE("Active"), OOO("Out of order"), TERMINATED("Terminated"), PENDING("Pending"), PROVISIONED("Provisioned");

	private final String label;
	
	private DeviceStatus(String label) {
		this.label = label;
	}
	
	public String getLabel() {
		return label;
	}
	
	public static DeviceStatus getStatusFromOrdinal(int ordinal) {
		return DeviceStatus.values()[ordinal];
	}
		
}
package com.cideco.ref.monitoring;

public enum DataSourceStatus {
	
	DISABLED("Disabled"), ENABLED("Enabled"), COMPLETED("Completed"), PENDING("Pending");

	private final String label;
	
	private DataSourceStatus(String label) {
		this.label = label;
	}
	
	public String getLabel() {
		return label;
	}
	
	public static DataSourceStatus getStatusFromOrdinal(int ordinal) {
		return DataSourceStatus.values()[ordinal];
	}
}

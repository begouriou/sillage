package com.cideco.monitoring.gears;

public class SecurityInfos {

	private String networkKey;
	
	private String uplinkKey;
	
	private String downlinkKey;
	
	private String appKey;

	public SecurityInfos() {}
	
	public SecurityInfos(String networkKey, String uplinkKey, String downlinkKey, String appKey) {
		this.networkKey = networkKey;
		this.uplinkKey = uplinkKey;
		this.downlinkKey = downlinkKey;
		this.appKey = appKey;
	}

	public String getNetworkKey() {
		return networkKey;
	}

	public void setNetworkKey(String networkKey) {
		this.networkKey = networkKey;
	}

	public String getUplinkKey() {
		return uplinkKey;
	}

	public void setUplinkKey(String uplinkKey) {
		this.uplinkKey = uplinkKey;
	}

	public String getDownlinkKey() {
		return downlinkKey;
	}

	public void setDownlinkKey(String downlinkKey) {
		this.downlinkKey = downlinkKey;
	}

	public String getAppKey() {
		return appKey;
	}

	public void setAppKey(String appKey) {
		this.appKey = appKey;
	}

}

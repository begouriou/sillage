package com.cideco.monitoring.install;

import java.time.Instant;

import org.springframework.data.mongodb.core.index.Indexed;

public class Installation {

	@Indexed
	protected Instant datetime;
	
	@Indexed
	protected InstallationStatus status;
	
	@Indexed
	protected InstallationType type;
	
	protected Instant realStart;
	
	protected Instant realEnd;
	
	protected String installerUserId;
	
	public Installation() {}

	
	public Instant getDatetime() {
		return datetime;
	}

	public void setDatetime(Instant datetime) {
		this.datetime = datetime;
	}

	public InstallationStatus getStatus() {
		return status;
	}

	public void setStatus(InstallationStatus status) {
		this.status = status;
	}


	public InstallationType getType() {
		return type;
	}

	public void setType(InstallationType type) {
		this.type = type;
	}

	
	public String getInstallerUserId() {
		return installerUserId;
	}

	public void setInstallerUserId(String installerUserId) {
		this.installerUserId = installerUserId;
	}

	public Instant getRealStart() {
		return realStart;
	}

	public void setRealStart(Instant realStart) {
		this.realStart = realStart;
	}

	public Instant getRealEnd() {
		return realEnd;
	}

	public void setRealEnd(Instant realEnd) {
		this.realEnd = realEnd;
	}

}

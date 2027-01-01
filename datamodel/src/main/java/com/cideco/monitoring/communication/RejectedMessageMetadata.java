package com.cideco.monitoring.communication;

import com.cideco.monitoring.communication.enums.MessageStatus;

public class RejectedMessageMetadata {

	protected String gatewayId;
	
	protected String gatewayPointGuid;

	protected MessageStatus status;
	
	protected String frameGuid;
	
	public RejectedMessageMetadata() {}
	
	public RejectedMessageMetadata(String gatewayId, String gatewayPointGuid, MessageStatus status, String frameGuid) {
		this.gatewayId = gatewayId;
		this.gatewayPointGuid = gatewayPointGuid;
		this.status = status;
		this.frameGuid = frameGuid;
	}
	
	public RejectedMessageMetadata(String gatewayPointGuid, MessageStatus status, String frameGuid) {
		this.gatewayPointGuid = gatewayPointGuid;
		this.status = status;
		this.frameGuid = frameGuid;
	}

	public String getGatewayPointGuid() {
		return gatewayPointGuid;
	}

	public void setGatewayPointGuid(String gatewayPointGuid) {
		this.gatewayPointGuid = gatewayPointGuid;
	}

	public String getGatewayId() {
		return gatewayId;
	}

	public void setGatewayId(String gatewayId) {
		this.gatewayId = gatewayId;
	}

	public MessageStatus getStatus() {
		return status;
	}

	public void setStatus(MessageStatus status) {
		this.status = status;
	}

}

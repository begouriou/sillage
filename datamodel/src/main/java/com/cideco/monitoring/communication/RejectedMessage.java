package com.cideco.monitoring.communication;

import java.io.Serializable;
import java.time.Instant;

import org.apache.commons.codec.binary.Hex;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.cideco.monitoring.communication.enums.MessageClass;
import com.cideco.monitoring.communication.enums.MessageStatus;
import com.cideco.monitoring.communication.enums.MessageType;
import com.cideco.monitoring.communication.enums.RejectedMessageCause;
import com.cideco.monitoring.install.CollectingPoint;

@Document(collection = "rejectedMessages")
public class RejectedMessage implements Serializable {

	private static final long serialVersionUID = 2687184854936885878L;

	@Id
	protected String guid;
	
	protected Instant timestamp;
	
	protected RejectedMessageMetadata metadata;
	
	protected String bodyHex;
	
	protected String result;
	
	protected MessageClass messageClass;
	
	protected MessageType messageType;
	
	protected String causeDetails;
	
	protected RejectedMessageCause cause;
	
	protected String deviceId;


	public RejectedMessage() {
		this.timestamp = Instant.now();
	}
	
	public RejectedMessage(CollectingPoint gatewayPoint, RejectedMessageCause cause, String frameGuid) {
		this.metadata = new RejectedMessageMetadata(gatewayPoint.getDeviceId(), gatewayPoint.getGuid(), MessageStatus.REJECTED, frameGuid);
		this.timestamp = Instant.now();
	}
	
	public RejectedMessage(RejectedMessageMetadata metadata) {
		this.metadata = metadata;
	}
	
	public RejectedMessage(DeviceMessage baseMessage, RejectedMessageCause cause, String frameGuid) {
		this.metadata = new RejectedMessageMetadata(baseMessage.getMetadata().getGatewayPointGuid(), MessageStatus.REJECTED, frameGuid);
		this.timestamp = baseMessage.getTimestamp();
		this.cause = cause;
		this.deviceId = baseMessage.getDeviceId();
		if(baseMessage.getData() != null) {
			this.bodyHex = Hex.encodeHexString(baseMessage.getData());
		}
		this.messageClass = baseMessage.getMetadata().getMessageClass();
		this.messageType = baseMessage.getMetadata().getType();
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("{\"gatewayPointGuid\":").append(metadata.getGatewayPointGuid()).append(",\"timestamp\":").append(timestamp.getEpochSecond())//
		.append(",\"cause\": ").append(this.getCause().toString()).append(",\"gatewayId\":").append(metadata.getGatewayId())//
		.append(",\"deviceId\":").append(this.getDeviceId()).append(",\"bodyHex\":").append(this.bodyHex);
		if(this.messageClass != null) {
			sb.append(",\"messageClass\":").append(this.messageClass).append(",\"messageType\":").append(this.messageType);
		}
		
		return sb.append("}").toString();
	}
	
	//GETTERS AND SETTERS

	public String getGuid() {
		return guid;
	}

	public void setGuid(String guid) {
		this.guid = guid;
	}

	public RejectedMessageMetadata getMetadata() {
		return metadata;
	}

	public void setMetadata(RejectedMessageMetadata metadata) {
		this.metadata = metadata;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public String getCauseDetails() {
		return causeDetails;
	}

	public void setCauseDetails(String causeDetails) {
		this.causeDetails = causeDetails;
	}

	public String getBodyHex() {
		return bodyHex;
	}

	public void setBodyHex(String bodyHex) {
		this.bodyHex = bodyHex;
	}

	public MessageType getMessageType() {
		return messageType;
	}

	public void setMessageType(MessageType messageType) {
		this.messageType = messageType;
	}

	public MessageClass getMessageClass() {
		return messageClass;
	}

	public void setMessageClass(MessageClass messageClass) {
		this.messageClass = messageClass;
	}

	public RejectedMessageCause getCause() {
		return cause;
	}

	public void setCause(RejectedMessageCause cause) {
		this.cause = cause;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

}

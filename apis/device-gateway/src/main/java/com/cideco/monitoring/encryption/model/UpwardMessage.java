package com.cideco.monitoring.encryption.model;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;

import org.apache.commons.codec.binary.Hex;

import com.cideco.monitoring.encryption.exceptions.BadFrameFormatException;

public class UpwardMessage extends MessageFrame {

	protected short inputNonce;
	
	protected String gatewayId;
	
	protected String gatewayPointGuid;
	
	public UpwardMessage() {
		super();
	}
	
	public static final UpwardMessage parseFromData(byte[] bytesArray) throws BadFrameFormatException {
		try {
			UpwardMessage frame = new UpwardMessage();
			frame.fullBody = bytesArray;
			ByteBuffer payload = ByteBuffer.wrap(bytesArray);
			frame.rawType = payload.getShort();
			frame.deviceSerial = payload.getInt();
			frame.timestamp = payload.getInt();
			frame.data = Arrays.copyOfRange(bytesArray, 10, bytesArray.length-MAC_SIZE_BYTES);
			frame.signature = Arrays.copyOfRange(bytesArray, bytesArray.length-MAC_SIZE_BYTES, bytesArray.length);
			return frame;
		} catch(Exception e) {
			if(e instanceof BadFrameFormatException) {
				throw (BadFrameFormatException)e;
			}
			throw new BadFrameFormatException("La trame n'a pas le format attendu: exception durant le parse ", e);
		}
	}

	
	
	@Override
	public int hashCode() {
		return Objects.hash(super.timestamp, super.rawType, super.deviceSerial);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		UpwardMessage other = (UpwardMessage) obj;
		return super.timestamp == other.timestamp && super.rawType == other.rawType &&
				super.deviceSerial == other.deviceSerial && Arrays.equals(super.data, other.data);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("UpwardMessage [gatewayId=");
		sb.append(gatewayId).append(", gatewaysPointGuid=").append(gatewayPointGuid).append(", rawType=").append(rawType).append(", deviceSerial=")//
		.append(deviceSerial).append(", timestamp=").append(timestamp).append(", data=").append(data!=null ? data.length : null);
		try {
			sb.append(", body=").append(this.toCommunicationMessageBody());
		} catch(Exception e) {}
		return sb.append("]").toString();
	}

	public final String getFullBodyHex() {
		return Hex.encodeHexString(this.fullBody);
	}
	
	public String getDeviceId() {
		String deviceIdStr = "0000000000";
		String val = String.valueOf(this.deviceSerial);
		return (deviceIdStr.substring(val.length()) + val);
	}
	
	public Instant getTimestamp() throws BadFrameFormatException {
		try {
			return Instant.ofEpochSecond(Integer.valueOf(this.timestamp).longValue());
		} catch (Exception e) {
			throw new BadFrameFormatException("La trame n'a pas le format attendu. Impossible de décoder le timestamp : "+e.getMessage());	
		}
	}

	public String getGatewayId() {
		return gatewayId;
	}

	public void setGatewayId(String gatewayId) {
		this.gatewayId = gatewayId;
	}

	public String getGatewayPointGuid() {
		return gatewayPointGuid;
	}

	public void setGatewayPointGuid(String gatewayPointGuid) {
		this.gatewayPointGuid = gatewayPointGuid;
	}

}

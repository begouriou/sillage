package com.cideco.monitoring.encryption.model;

import java.time.Instant;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;

import com.cideco.monitoring.encryption.exceptions.BadFrameFormatException;


public class DownwardMessage extends MessageFrame {

	protected byte[] nonce;
	
	public DownwardMessage() {
		super();
	}

	public static final DownwardMessage generate(String dataHex, short downwardMessageType, String deviceId, Instant instant) throws BadFrameFormatException {
		try {
			return generate(Hex.decodeHex(dataHex), downwardMessageType, deviceId, instant);
		} catch(DecoderException e) {
			throw new BadFrameFormatException("La trame n'a pas le format attendu. Exception durant le parse: "+e.getMessage());
		}
	}
	
	public static final DownwardMessage generate(byte[] data, short downwardMessageType, String deviceId, Instant instant) throws BadFrameFormatException {
		try {
			DownwardMessage frame = new DownwardMessage();
			frame.rawType = downwardMessageType;
			frame.data = data;
			frame.deviceSerial = Integer.valueOf(deviceId);
			frame.timestamp = Long.valueOf(instant.getEpochSecond()).intValue();
			return frame;
		} catch(Exception e) {
			throw new BadFrameFormatException("La trame n'a pas le format attendu. Exception durant le parse: "+e.getMessage());
		}
	}

	public void setDeviceSerial(String deviceId) {
		this.deviceSerial = Integer.valueOf(deviceId).intValue();
	}
	
}

package com.cideco.monitoring.encryption.model;

import java.nio.ByteBuffer;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;

public class MessageFrame {

	public static final int MAC_SIZE_BITS = 32;
	public static final int MAC_SIZE_BYTES = MAC_SIZE_BITS/8;
	public static final int IV_SIZE_BYTES = 12;
	public static final byte IV_START = (byte)-51;
	
	protected short rawType;
	
	protected int deviceSerial = -1;
	
	protected int timestamp;
	
	protected byte[] signature;
	
	protected byte[] data;
	
	protected byte[] fullBody;
	
	protected byte[] nonce;
	
	protected MessageFrame() {}
	
	public byte[] getNonce() throws DecoderException {
		if(this.nonce == null) {
			ByteBuffer bbiv = ByteBuffer.allocate(IV_SIZE_BYTES);
			bbiv.put(IV_START);
			bbiv.putShort(rawType); 
			bbiv.putInt(deviceSerial); 
			bbiv.putInt(timestamp);
			bbiv.put((byte)data.length);
			this.nonce = bbiv.array();
		}
		return this.nonce;
	}
	
	public String toCommunicationMessageBody() throws DecoderException {
		if(this.fullBody == null) {
			this.fullBody = new byte[IV_SIZE_BYTES-2+data.length+MAC_SIZE_BYTES];
			System.arraycopy(this.getNonce(), 1, this.fullBody, 0, IV_SIZE_BYTES-2);
			System.arraycopy(this.data, 0, this.fullBody, IV_SIZE_BYTES-2, this.data.length);
			System.arraycopy(this.signature, 0, this.fullBody, IV_SIZE_BYTES-2+this.data.length, signature.length);
		}
		return Hex.encodeHexString(this.fullBody);
	}
	
	public byte[] getData() {
		return this.data;
	}
	
	public void setSignature(byte[] mac) {
		this.signature = mac;
	}
	
	public byte[] getSignature() {
		return this.signature;
	}

	public void setData(byte[] data) {
		this.data = data;
	}

	public int getDeviceSerial() {
		return deviceSerial;
	}
	
	public short getRawType() {
		return this.rawType;
	}
	
}

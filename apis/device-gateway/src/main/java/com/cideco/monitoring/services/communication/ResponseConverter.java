package com.cideco.monitoring.services.communication;

import org.apache.commons.codec.DecoderException;

import com.cideco.monitoring.communication.DeviceCommand;
import com.cideco.monitoring.encryption.exceptions.BadFrameFormatException;
import com.cideco.monitoring.encryption.exceptions.CryptoException;
import com.cideco.monitoring.install.CollectingPoint;

public interface ResponseConverter {

	public String convertConfigurationContent(CollectingPoint collectingPoint) throws CryptoException, BadFrameFormatException, DecoderException;
	
	public String convertCommandContent(DeviceCommand command, CollectingPoint collectingPoint) throws CryptoException, BadFrameFormatException, DecoderException;
	
}

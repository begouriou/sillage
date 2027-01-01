package com.cideco.monitoring.services.communication.impl;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.cideco.monitoring.communication.DeviceCommand;
import com.cideco.monitoring.communication.enums.MessageClass;
import com.cideco.monitoring.encryption.exceptions.BadFrameFormatException;
import com.cideco.monitoring.encryption.exceptions.CryptoException;
import com.cideco.monitoring.encryption.model.DownwardMessage;
import com.cideco.monitoring.encryption.model.MessageFrame;
import com.cideco.monitoring.encryption.services.CryptoService;
import com.cideco.monitoring.gears.DeviceConfiguration;
import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.services.communication.ResponseConverter;
import com.cideco.monitoring.utils.Constants;
import com.cideco.monitoring.utils.MessageTypeConverter;

@Service
public class ResponseConverterImpl implements ResponseConverter {

	@Value("${app.config.enableEncryption:true}")
	private Boolean enableEncryption;
	
	private final CryptoService cryptoService;

	public ResponseConverterImpl(CryptoService cryptoService) {
		this.cryptoService = cryptoService;
	}
	
	
	@Override
	public String convertConfigurationContent(CollectingPoint collectingPoint) throws CryptoException, BadFrameFormatException, DecoderException {
		DeviceConfiguration configuration = collectingPoint.getConfiguration();
		StringBuilder bodySb = new StringBuilder();
		bodySb.append(configuration.getInterval());
		// for other fields, .append(Constants.SP).append(field.getValue().toString());
		String body;
		if(enableEncryption) {
			short configMessageRawType = MessageTypeConverter.toMessageRawType(MessageClass.CONFIG);
			MessageFrame frame = DownwardMessage.generate(Hex.encodeHexString(bodySb.toString().getBytes()), configMessageRawType, collectingPoint.getDeviceId(), collectingPoint.getLastConfigurationChange());
			frame = cryptoService.encryptContent(frame, collectingPoint.getSecurity().getDownlinkKey());
			body = frame.toCommunicationMessageBody()+Constants.ENDL;
		} else {
			body = bodySb.toString()+Constants.ENDL;
		}
		return body;
	}
	
	@Override
	public String convertCommandContent(DeviceCommand command, CollectingPoint collectingPoint) throws CryptoException, BadFrameFormatException, DecoderException {
		String body = command.getMetadata().getType().toString();
		if(enableEncryption) {
			short commandMessageRawType = MessageTypeConverter.toMessageRawType(MessageClass.COMMAND);
			MessageFrame frame = DownwardMessage.generate(Hex.encodeHexString(body.getBytes()), commandMessageRawType, collectingPoint.getDeviceId(), command.getTimestamp());
			frame = cryptoService.encryptContent(frame, collectingPoint.getSecurity().getDownlinkKey());
			body = frame.toCommunicationMessageBody();
		}
		return (body+Constants.ENDL);
	}

}

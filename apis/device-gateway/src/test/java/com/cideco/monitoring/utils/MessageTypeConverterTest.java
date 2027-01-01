package com.cideco.monitoring.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.junit.jupiter.api.Test;

import com.cideco.monitoring.communication.enums.MessageClass;
import com.cideco.monitoring.communication.enums.MessageType;
import com.cideco.monitoring.utils.MessageTypeConverter.MessageClassification;

class MessageTypeConverterTest {

	@Test
	void test() throws DecoderException {
		short notifStatusHexa = ByteBuffer.wrap(Hex.decodeHex("4001")).getShort();
		short messageStatusHexa = ByteBuffer.wrap(Hex.decodeHex("0001")).getShort();
		short messageDataHexa = ByteBuffer.wrap(Hex.decodeHex("0002")).getShort();
		short configHexa = ByteBuffer.wrap(Hex.decodeHex("8001")).getShort();
		
		MessageClassification classifNotifStatus = MessageClassification.of(MessageClass.NOTIFICATION, MessageType.STATUS);
		MessageClassification classifMessageStatus = MessageClassification.of(MessageClass.MESSAGE, MessageType.STATUS);
		MessageClassification classifMessageData = MessageClassification.of(MessageClass.MESSAGE, MessageType.DATA);
		MessageClassification classifConfig = MessageClassification.of(MessageClass.CONFIG, null);
		
		assertEquals(notifStatusHexa, MessageTypeConverter.toMessageRawType(MessageClass.NOTIFICATION, MessageType.STATUS));
		assertEquals(messageStatusHexa, MessageTypeConverter.toMessageRawType(MessageClass.MESSAGE, MessageType.STATUS));
		assertEquals(messageDataHexa, MessageTypeConverter.toMessageRawType(MessageClass.MESSAGE, MessageType.DATA));
		assertEquals(configHexa, MessageTypeConverter.toMessageRawType(MessageClass.CONFIG));
		
		assertTrue(classifNotifStatus.equals(MessageTypeConverter.fromMessageRawType(notifStatusHexa)));
		assertTrue(classifMessageStatus.equals(MessageTypeConverter.fromMessageRawType(messageStatusHexa)));
		assertTrue(classifMessageData.equals(MessageTypeConverter.fromMessageRawType(messageDataHexa)));
		assertTrue(classifConfig.equals(MessageTypeConverter.fromMessageRawType(configHexa)));
		
	}

}

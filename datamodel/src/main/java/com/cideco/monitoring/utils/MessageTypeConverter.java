package com.cideco.monitoring.utils;

import java.util.Objects;

import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import com.cideco.monitoring.communication.enums.MessageClass;
import com.cideco.monitoring.communication.enums.MessageType;

public class MessageTypeConverter {
	
	public static class MessageClassification {
		
		protected final MessageClass messageClass;
		protected final MessageType messageType;
		
		public static final MessageClassification of(MessageClass messageClass, MessageType messageType) {
			return new MessageClassification(messageClass, messageType);
		}
		
		protected MessageClassification(MessageClass messageClass, MessageType messageType) {
			this.messageClass = messageClass;
			this.messageType = messageType;
		}

		@Override
		public int hashCode() {
			return Objects.hash(messageClass, messageType);
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			MessageClassification other = (MessageClassification) obj;
			return messageClass == other.messageClass && messageType == other.messageType;
		}

		public MessageClass getMessageClass() {
			return messageClass;
		}

		public MessageType getMessageType() {
			return messageType;
		}
	}
	
	public static final MessageClassification fromMessageRawType(short rawType) {
		short messageClassOrdinal = (short)((rawType & 49152) >> 14);
		MessageClass messageClass = MessageClass.values()[messageClassOrdinal];
		MessageType messageType = null;
		if(MessageClass.MESSAGE.equals(messageClass) || MessageClass.NOTIFICATION.equals(messageClass)) {
			short messageTypeOrdinal = (short)(rawType & 16383);
			messageType = MessageType.values()[messageTypeOrdinal-1];
		}
		return MessageClassification.of(messageClass, messageType);
	}
	
	public static final short toMessageRawType(MessageClass messageClass) {
		return toMessageRawType(messageClass, null);
	}
	
	public static final short toMessageRawType(MessageClass messageClass, @Nullable MessageType type) {
		short messClassOrdinal = (short) (messageClass.ordinal() << 14);
		if(MessageClass.MESSAGE.equals(messageClass) || MessageClass.NOTIFICATION.equals(messageClass)) {
			Assert.notNull(type, "Type is mandatory for messages and notifications");
			messClassOrdinal |= (type.ordinal()+1);
		} else {
			messClassOrdinal |= 1;
		}
		return messClassOrdinal;
	}

}

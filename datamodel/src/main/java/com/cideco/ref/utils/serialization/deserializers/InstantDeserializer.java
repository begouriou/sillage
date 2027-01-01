package com.cideco.ref.utils.serialization.deserializers;

import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

public class InstantDeserializer extends JsonDeserializer<Instant> {

	@Override
	public Instant deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
		Long epochSec = null;
		try {
			epochSec = parser.getLongValue();
	    } catch(Exception e){}
		if(epochSec != null) {
			return Instant.ofEpochSecond(epochSec, 0);
		}
		String source = parser.getValueAsString();
		if(source.contains("Z")) {
			 return Instant.parse(source);
		} else {
			return DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(source, Instant::from);
		}
	}
	
	
	public static Instant deserialize(JsonNode node) throws IOException {
		Long epochSec = null;
		try {
			epochSec = node.asLong();
	    } catch(Exception e){}
		if(epochSec != null) {
			return Instant.ofEpochSecond(epochSec, 0);
		}
		String source = node.asText();
		if(source.contains("Z")) {
			 return Instant.parse(source);
		} else {
			return DateTimeFormatter.ISO_OFFSET_DATE_TIME.parse(source, Instant::from);
		}
	}

}


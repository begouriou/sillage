package com.cideco.monitoring.utils.serialization.deserializers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;


public class NaNPossibleDoubleValuesListDeserializer extends JsonDeserializer<ArrayList<Double>> {

	
	@Override
	public ArrayList<Double> deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
		
		ObjectCodec oc = parser.getCodec();
	    JsonNode node = oc.readTree(parser);
	    
		ArrayList<Double> vals = new ArrayList<Double>();

		if(node.isArray()) {
			Iterator<JsonNode> iter = node.elements();
			while(iter.hasNext()) {
				JsonNode currentDataNode = iter.next();
				vals.add(currentDataNode.asDouble(Double.NaN));
			}
		}
		return vals;
	}

}

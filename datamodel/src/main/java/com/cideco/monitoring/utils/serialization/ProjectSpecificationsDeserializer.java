package com.cideco.monitoring.utils.serialization;

import java.io.IOException;

import com.cideco.monitoring.management.specs.ProjectSpecifications;
import com.cideco.monitoring.management.specs.SwitchboardProjectSpecifications;
import com.cideco.monitoring.management.specs.SwitchboardType;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

public class ProjectSpecificationsDeserializer extends JsonDeserializer<ProjectSpecifications>{

	protected static final String TYPE_PROJECT = "type";
	protected static final String NBROWS = "nbRows";
	protected static final String NBMODULES = "nbModulesByRow";
	protected static final String MATERIAL = "mainMaterial";
	protected static final String AREATYPE = "areaType";
	
	@Override
	public ProjectSpecifications deserialize(JsonParser parser, DeserializationContext ctxt) throws IOException, JacksonException {
		final JsonNode tree = parser.getCodec().readTree(parser);
        JsonNode curNode = tree.get(NBROWS);
        if(curNode != null) {
        	Integer rows = curNode.asInt();
        	curNode = tree.get(NBMODULES);
        	SwitchboardType modules = curNode != null ? SwitchboardType.valueOf(curNode.asText()) : null;
        	curNode = tree.get(MATERIAL);
        	String material = curNode != null ? curNode.asText(null) : null;
        	SwitchboardProjectSpecifications spec = new SwitchboardProjectSpecifications(rows, modules, material);
        	if((curNode = tree.get(AREATYPE)) != null) {
        		spec.setAreaType(curNode.asText(null));
        	}
        	return spec;
    	}
        return null;
	}

}

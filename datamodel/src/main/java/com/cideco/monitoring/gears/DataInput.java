package com.cideco.monitoring.gears;

import java.util.List;

import com.cideco.ref.monitoring.DataInputType;

public class DataInput {

	protected String name;
	
	protected DataInputType type;
	
	protected List<String> compatibleModelsRestrictions;
	
	public DataInput() {}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public DataInputType getType() {
		return type;
	}

	public void setType(DataInputType type) {
		this.type = type;
	}

	public List<String> getCompatibleModelsRestrictions() {
		return compatibleModelsRestrictions;
	}

	public void setCompatibleModelsRestrictions(List<String> compatibleModelsRestrictions) {
		this.compatibleModelsRestrictions = compatibleModelsRestrictions;
	}
	
}

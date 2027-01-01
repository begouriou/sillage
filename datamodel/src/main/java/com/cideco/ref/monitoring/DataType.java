package com.cideco.ref.monitoring;


public class DataType {

	protected String name;

	protected String code;

	protected String dataUnits;

	protected Float precision;

	protected String description;

	protected String conversionEquation;

	protected boolean virtual = false;
	protected boolean displayable = true;

	// GETTERS AND SETTERS
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDataUnits() {
		return dataUnits;
	}

	public void setDataUnits(String dataUnits) {
		this.dataUnits = dataUnits;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getConversionEquation() {
		return conversionEquation;
	}

	public void setConversionEquation(String conversionEquation) {
		this.conversionEquation = conversionEquation;
	}

	public Float getPrecision() {
		return precision;
	}

	public void setPrecision(Float precision) {
		this.precision = precision;
	}

	public boolean isVirtual() {
		return virtual;
	}

	public void setVirtual(boolean virtual) {
		this.virtual = virtual;
	}

	public boolean isDisplayable() {
		return displayable;
	}

	public void setDisplayable(boolean displayable) {
		this.displayable = displayable;
	}

}

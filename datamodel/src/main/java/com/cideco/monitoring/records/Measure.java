package com.cideco.monitoring.records;

public class Measure {

	private Double originalValue;
	
	private Double value;
	
	private String dataTypeCode;
	
	private Integer channelNumber;
	
	private boolean ignore = false;
	
	public Measure() {}
	
	public Measure(Double originalValue) {
		this.originalValue = originalValue;
	}
	
	public Measure(Double originalValue, String dataTypeCode, Integer channelNumber) {
		this.originalValue = originalValue;
		this.dataTypeCode = dataTypeCode;
		this.channelNumber = channelNumber;
	}
	
	public Measure duplicateOriginalValueToValue() {
		this.value = this.originalValue;
		return this;
	}
	
	public Double getOriginalValue() {
		return originalValue;
	}
	public void setOriginalValue(Double originalValue) {
		this.originalValue = originalValue;
	}
	public Integer getChannelNumber() {
		return channelNumber;
	}
	public void setChannelNumber(Integer channelNumber) {
		this.channelNumber = channelNumber;
	}
	public Double getValue() {
		return value;
	}
	public void setValue(Double value) {
		this.value = value;
	}
	public String getDataTypeCode() {
		return dataTypeCode;
	}
	public void setDataTypeCode(String dataTypeCode) {
		this.dataTypeCode = dataTypeCode;
	}
	public boolean isIgnore() {
		return ignore;
	}
	public void setIgnore(boolean ignore) {
		this.ignore = ignore;
	}
}

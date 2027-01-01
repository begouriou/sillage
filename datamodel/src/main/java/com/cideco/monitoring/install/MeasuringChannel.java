package com.cideco.monitoring.install;

import com.cideco.ref.monitoring.DataType;


public class MeasuringChannel {
	
	protected DataType dataType;
	
	protected Integer number;

	public MeasuringChannel() {}
	
	public MeasuringChannel(Integer number, DataType dataType) {
		this.number = number;
		this.dataType = dataType;
	}

	public DataType getDataType() {
		return dataType;
	}

	public void setDataType(DataType dataType) {
		this.dataType = dataType;
	}

	public Integer getNumber() {
		return number;
	}

	public void setNumber(Integer number) {
		this.number = number;
	}

}

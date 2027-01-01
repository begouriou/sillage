package com.cideco.monitoring.exceptions;

import com.cideco.ref.exception.BadRequestHttpException;

public class DataConversionException extends BadRequestHttpException {


	private static final long serialVersionUID = 474325442459403757L;

	public DataConversionException(String message) {
		super(message);
	}
	
	public DataConversionException(Exception e) {
		super(e);
	}

}

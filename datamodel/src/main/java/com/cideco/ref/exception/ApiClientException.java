package com.cideco.ref.exception;

public class ApiClientException extends Exception {


	private static final long serialVersionUID = -1561725067368922896L;
	
	private int httpStatusCode = 500;

	public ApiClientException(String message) {
		super(message);
	}
	
	public ApiClientException(int statusCode, String message) {
		super(message);
		this.httpStatusCode = statusCode;
	}
	
	public ApiClientException(Throwable error) {
		super(error);
	}
	
	public ApiClientException(int statusCode, Throwable error) {
		super(error);
		this.httpStatusCode = statusCode;
	}
	
	public ApiClientException(String message, Throwable cause) {
        super(message, cause);
    }
	
	public ApiClientException(int statusCode, String message, Throwable cause) {
		super(message, cause);
		this.httpStatusCode = statusCode;
    }
	
	public int getHttpStatusCode() {
		return this.httpStatusCode;
	}
	
	
}

package com.cideco.ref.exception;


public class ForbiddenHttpException extends ApiClientException {

	private static final long serialVersionUID = -6502537518518722738L;
	private static final int CODE = 403;
	
	public ForbiddenHttpException(String message) {
		super(CODE, message);
	}
	
	public ForbiddenHttpException(Throwable error) {
		super(CODE, error);
	}
	
	public ForbiddenHttpException(String message, Throwable cause) {
        super(CODE, message, cause);
    }
	
}

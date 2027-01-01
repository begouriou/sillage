package com.cideco.ref.exception;


public class BadRequestHttpException extends ApiClientException {

	private static final long serialVersionUID = 6176882578816228071L;
	
	private static final int CODE = 400;

	public BadRequestHttpException(String message) {
		super(CODE, message);
	}
	
	public BadRequestHttpException(Throwable error) {
		super(CODE,error);
	}
	
	public BadRequestHttpException(String message, Throwable cause) {
        super(CODE, message, cause);
    }
	
}

package com.cideco.monitoring.exceptions;

import com.cideco.ref.exception.ForbiddenHttpException;

public class TokenException extends ForbiddenHttpException {

	private static final long serialVersionUID = -1955588539438015213L;

	public TokenException(String message) {
		super(message);
	}
}

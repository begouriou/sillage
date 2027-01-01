package com.cideco.monitoring.controllers;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.cideco.ref.exception.ApiClientException;
import com.cideco.monitoring.exceptions.FrameIngestionException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@ControllerAdvice
public class GlobalController {

    @ExceptionHandler(FrameIngestionException.class)
    public void handleFrameIngestionException(FrameIngestionException exception, HttpServletResponse response)
            throws IOException {
        int status = switch (exception.reason()) {
            case INVALID_INPUT -> HttpServletResponse.SC_BAD_REQUEST;
            case IDEMPOTENCY_CONFLICT -> HttpServletResponse.SC_CONFLICT;
        };
        response.sendError(status, exception.getMessage());
    }

    @ExceptionHandler(ApiClientException.class)
    public ResponseEntity<String> handleException(ApiClientException e, Model model) {
        log.error("Client API exception raised", e);
        return ResponseEntity.status(e.getHttpStatusCode()).body(e.getMessage());
    }

}

package com.cideco.monitoring.controllers;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("")
public class RootController {
	
	@Value("${app.version}")
	private String appVersion;
	
	@Value("${app.name}")
	private String appName;
	
	@GetMapping(value="/datetime")
	public ResponseEntity<String> getInstant() {
		return ResponseEntity.ok(String.valueOf(Instant.now().getEpochSecond()));
	}
	
	@GetMapping(value="/version")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok(appName + " - " + appVersion);
    }
	
}

package com.cideco.monitoring.controllers;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;
import com.cideco.monitoring.services.install.CollectingPointService;
import com.cideco.monitoring.services.security.TokenService;
import com.cideco.monitoring.utils.Constants;
import com.cideco.ref.monitoring.DataSourceStatus;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthorizationController {

	@Value("${configuration.registering.headerSignatureName:X-Signature}")
	private String headerSignatureName;

	private final CollectingPointService collectingPointService;

	private final TokenService tokenService;

	public AuthorizationController(CollectingPointService collectingPointService,
			TokenService tokenService) {
		this.collectingPointService = collectingPointService;
		this.tokenService = tokenService;
	}

	/**
	 * Permits to have the filter loaded gatewayId in all other methods
	 * 
	 * @param request
	 * @return gatewayId
	 */
	@ModelAttribute("gatewayId")
	public String gatewayId(HttpServletRequest request) {
		return (String) request.getAttribute(Constants.ATTRNAME_GATEWAYID);
	}

	/**
	 * Permits to have the header signature in all other methods
	 * 
	 * @param request
	 * @return signature
	 */
	@ModelAttribute("signature")
	public String signature(HttpServletRequest request) {
		return (String) request.getHeader(headerSignatureName);
	}

	/**
	 * Gateway get of a nonce to perform a challenge and then be allowed to post
	 * data
	 * 
	 * @param gatewayId
	 * @return
	 */
	@GetMapping(value = "/challenge")
	public ResponseEntity<String> requestNonceForRegistrationChallenge(@ModelAttribute("gatewayId") String gatewayId) {
		Optional<CollectingPoint> optColPoint = collectingPointService
				.findOne(new CollectingPointFilter(gatewayId, DataSourceStatus.ENABLED));
		log.debug("Request GET nonce from gateway " + gatewayId);
		if (optColPoint.isPresent()) {
			String nonce = tokenService.generateNonce(gatewayId);
			log.debug("Generate nonce : " + nonce);
			return ResponseEntity.ok(nonce + Constants.ENDL);
		}
		return ResponseEntity.notFound().build();
	}

	/**
	 * Validate the challenge and send access token to the gateway
	 * 
	 * @param gatewayId
	 * @return
	 */
	@GetMapping(value = "/token")
	public ResponseEntity<String> applyGatewayRegistrationWithChallenge(@ModelAttribute("gatewayId") String gatewayId,
			@ModelAttribute("signature") String signature) {
		if (signature != null) {
			Optional<CollectingPoint> optColPoint = collectingPointService
					.findOne(new CollectingPointFilter(gatewayId, DataSourceStatus.ENABLED));
			if (optColPoint.isPresent()) {
				CollectingPoint colPoint = optColPoint.get();
				log.debug(gatewayId + " response with signature " + signature);
				try {
					if (tokenService.checkSignature(signature, colPoint)) {
						boolean isDone = false;
						short maxTrySetToken = 5;
						do {
							colPoint.setToken(tokenService.generateToken());
							isDone = collectingPointService.setToken(colPoint.getGuid(), colPoint.getToken());
							maxTrySetToken--;
						} while (!isDone && maxTrySetToken > 0);
						if (!isDone) {
							log.error(
									"All generated token resulted in a duplicate token in database, check db content");
							return ResponseEntity.internalServerError().build();
						}
						log.debug("Token generated : " + colPoint.getToken());
						return ResponseEntity.ok(colPoint.getToken() + Constants.ENDL);
					} else {
						log.error("Bad signature, refuse to generate token for gateway " + gatewayId);
					}
				} catch (Exception e) {
					log.error("Error during signature checking for gateway " + gatewayId, e);
				}
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
			}
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
	}

}

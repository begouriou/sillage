package com.cideco.monitoring.filters;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;

import com.cideco.monitoring.utils.Constants;
import com.cideco.monitoring.utils.DeviceIdUtils;

@Slf4j
public class CheckGatewayIdFilter implements Filter {

	private final DeviceIdUtils deviceIdUtils = new DeviceIdUtils();
	private final String apiGatewayIdHeaderName;

	public CheckGatewayIdFilter(String apiGatewayIdHeaderName) {
		Assert.hasLength(apiGatewayIdHeaderName, "ApiGatewayIdHeaderName must be not null to enable filter");
		this.apiGatewayIdHeaderName = apiGatewayIdHeaderName;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;
		try {
			String gtwId = req.getHeader(this.apiGatewayIdHeaderName);
			if (deviceIdUtils.computeChecksum(gtwId)) {
				request.setAttribute(Constants.ATTRNAME_GATEWAYID, deviceIdUtils.formatDeviceIdWithPadding(gtwId));
			}
		} catch (Exception e) {
			log.error("(400), Bad request; Invalid gatewayId --> {}", e.getMessage());
			resp.sendError(HttpStatus.BAD_REQUEST.value());
			return;
		}
		chain.doFilter(request, response);
		return;

	}

}

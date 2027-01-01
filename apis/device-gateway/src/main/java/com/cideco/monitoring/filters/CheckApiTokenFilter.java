package com.cideco.monitoring.filters;

import java.io.IOException;
import java.util.Optional;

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

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;
import com.cideco.monitoring.services.install.CollectingPointService;
import com.cideco.monitoring.utils.Constants;
import com.cideco.ref.monitoring.DataSourceStatus;

@Slf4j
public class CheckApiTokenFilter implements Filter {

	private final String apiTokenHeaderName;
	private final CollectingPointService collectingPointService;

	public CheckApiTokenFilter(String apiTokenHeaderName, CollectingPointService collectingPointService) {
		Assert.hasLength(apiTokenHeaderName, "ApiTokenHeaderName must be not null to enable filter");
		this.apiTokenHeaderName = apiTokenHeaderName;
		this.collectingPointService = collectingPointService;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;
		String token = req.getHeader(this.apiTokenHeaderName);
		if (token == null || token.isBlank()) {
			log.error("Token header {} in request", token == null ? "not present" : "blank");
			resp.sendError(HttpStatus.BAD_REQUEST.value());
			return;
		} else {
			CollectingPointFilter filter = new CollectingPointFilter();
			filter.setToken(token);
			filter.setStatus(DataSourceStatus.ENABLED);
			Optional<CollectingPoint> colPtOpt = collectingPointService.findFirst(filter);
			if (colPtOpt.isPresent()) {
				CollectingPoint colPt = colPtOpt.get();
				request.setAttribute(Constants.ATTRNAME_GATEWAYID, colPt.getDeviceId());
				request.setAttribute(Constants.ATTRNAME_GATWPOINT, colPt);
			} else {
				log.warn("No collecting point matches the supplied token");
				resp.sendError(HttpStatus.UNAUTHORIZED.value());
				return;
			}
		}
		chain.doFilter(request, response);
		return;
	}

}

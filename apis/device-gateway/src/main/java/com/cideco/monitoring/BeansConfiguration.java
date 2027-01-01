package com.cideco.monitoring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cideco.monitoring.filters.CheckApiTokenFilter;
import com.cideco.monitoring.filters.CheckGatewayIdFilter;
import com.cideco.monitoring.filters.BasicCredentialsFilter;
import com.cideco.monitoring.services.install.CollectingPointService;

@Configuration
public class BeansConfiguration {

	private final CollectingPointService collectingPointService;

	public BeansConfiguration(CollectingPointService collectingPointService) {
		this.collectingPointService = collectingPointService;
	}

	@Value("${configuration.api.tokenHeaderName:X-Token}")
	private String apiTokenHeaderName;

	@Value("${configuration.api.gatewayIdHeaderName:X-Gateway}")
	private String apiGatewayIdHeaderName;

	@Value("${configuration.security.dataloggers.user}")
	private String dataloggerUsername;

	@Value("${configuration.security.dataloggers.password}")
	private String dataloggerPassword;

	@Value("${configuration.security.webhooks.monnit.user}")
	private String webhookMonnitUsername;

	@Value("${configuration.security.webhooks.monnit.password}")
	private String webhookMonnitPassword;

	@Value("${configuration.security.webhooks.apiPost.user}")
	private String webhookApiPostUsername;

	@Value("${configuration.security.webhooks.apiPost.password}")
	private String webhookApiPostPassword;

	@Bean
	public FilterRegistrationBean<CheckGatewayIdFilter> addFilterToCheckGatewayId() {
		FilterRegistrationBean<CheckGatewayIdFilter> registrationBean = new FilterRegistrationBean<>();

		registrationBean.setFilter(new CheckGatewayIdFilter(apiGatewayIdHeaderName));
		registrationBean.addUrlPatterns("/auth/*");
		registrationBean.setOrder(10);

		return registrationBean;
	}

	@Bean
	public FilterRegistrationBean<CheckApiTokenFilter> addFilterToCheckApiToken() {
		FilterRegistrationBean<CheckApiTokenFilter> registrationBean = new FilterRegistrationBean<>();

		registrationBean.setFilter(new CheckApiTokenFilter(apiTokenHeaderName, collectingPointService));
		registrationBean.addUrlPatterns("/devices/*");
		registrationBean.setOrder(11);

		return registrationBean;
	}

	@Bean
	public FilterRegistrationBean<BasicCredentialsFilter> addFilterToDataloggersSecurity() {
		FilterRegistrationBean<BasicCredentialsFilter> registrationBean = new FilterRegistrationBean<>();

		registrationBean.setFilter(new BasicCredentialsFilter(dataloggerUsername, dataloggerPassword));
		registrationBean.addUrlPatterns("/dataloggers/*");
		registrationBean.setOrder(12);

		return registrationBean;
	}

	@Bean
	public FilterRegistrationBean<BasicCredentialsFilter> addFilterToWebhookMonnitSecurity() {
		FilterRegistrationBean<BasicCredentialsFilter> registrationBean = new FilterRegistrationBean<>();

		registrationBean.setFilter(new BasicCredentialsFilter(webhookMonnitUsername, webhookMonnitPassword));
		registrationBean.addUrlPatterns("/webhooks/monnit");
		registrationBean.setOrder(13);

		return registrationBean;
	}

	@Bean
	public FilterRegistrationBean<BasicCredentialsFilter> addFilterToWebhookApiPostSecurity() {
		FilterRegistrationBean<BasicCredentialsFilter> registrationBean = new FilterRegistrationBean<>();

		registrationBean.setFilter(new BasicCredentialsFilter(webhookApiPostUsername, webhookApiPostPassword));
		registrationBean.addUrlPatterns("/webhooks/api");
		registrationBean.setOrder(1);

		return registrationBean;
	}

}

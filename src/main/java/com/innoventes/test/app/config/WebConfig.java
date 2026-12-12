package com.innoventes.test.app.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innoventes.test.app.interceptor.PostRequestPayloadInterceptor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the application interceptors.
 */
@Configuration
public class WebConfig {

	private static final String API_URL_PATTERN = "/api/v1/*";

	/**
	 * Registers {@link PostRequestPayloadInterceptor} for the API end points. The
	 * interceptor itself filters out every request that is not a POST carrying a
	 * JSON payload.
	 */
	@Bean
	public FilterRegistrationBean<PostRequestPayloadInterceptor> postRequestPayloadInterceptor(
			ObjectMapper objectMapper) {
		FilterRegistrationBean<PostRequestPayloadInterceptor> registrationBean = new FilterRegistrationBean<>(
				new PostRequestPayloadInterceptor(objectMapper));

		registrationBean.setName("postRequestPayloadInterceptor");
		registrationBean.addUrlPatterns(API_URL_PATTERN);
		return registrationBean;
	}
}

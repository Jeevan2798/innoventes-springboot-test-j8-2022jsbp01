package com.innoventes.test.app.interceptor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.innoventes.test.app.util.URLValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Task 5 - interceptor registered for POST requests only.
 * <p>
 * It inspects the JSON request payload and sets the {@code webSiteURL} field to
 * {@code null} when the supplied URL is not a valid one, so that the controller
 * and the persistence layer never see an unusable URL.
 * <p>
 * A {@code HandlerInterceptor} cannot be used here: its {@code preHandle} runs
 * before the message converters, but the servlet request body can only be read
 * once and a {@code HandlerInterceptor} has no way of replacing it. A filter
 * that wraps the request with {@link CachedBodyHttpServletRequest} is therefore
 * the correct extension point for rewriting a payload.
 */
@Slf4j
public class PostRequestPayloadInterceptor extends OncePerRequestFilter {

	private static final String WEB_SITE_URL_FIELD = "webSiteURL";

	private final ObjectMapper objectMapper;

	public PostRequestPayloadInterceptor(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	/**
	 * Restricts the interceptor to POST requests carrying a JSON payload.
	 */
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !HttpMethod.POST.name().equalsIgnoreCase(request.getMethod()) || !isJsonRequest(request);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		byte[] originalPayload = StreamUtils.copyToByteArray(request.getInputStream());
		byte[] inspectedPayload = resetInvalidWebSiteURL(originalPayload);

		filterChain.doFilter(new CachedBodyHttpServletRequest(request, inspectedPayload), response);
	}

	private byte[] resetInvalidWebSiteURL(byte[] payload) {
		if (payload.length == 0) {
			return payload;
		}

		try {
			JsonNode payloadNode = objectMapper.readTree(payload);
			if (payloadNode == null || !payloadNode.isObject()) {
				return payload;
			}

			ObjectNode payloadObjectNode = (ObjectNode) payloadNode;
			JsonNode webSiteURLNode = payloadObjectNode.get(WEB_SITE_URL_FIELD);
			if (webSiteURLNode == null || webSiteURLNode.isNull()) {
				return payload;
			}

			String webSiteURL = webSiteURLNode.isTextual() ? webSiteURLNode.textValue() : webSiteURLNode.toString();
			if (URLValidator.isValid(webSiteURL)) {
				return payload;
			}

			log.debug("Invalid webSiteURL [{}] received in the request payload. The field is set to null", webSiteURL);
			payloadObjectNode.putNull(WEB_SITE_URL_FIELD);
			return objectMapper.writeValueAsBytes(payloadObjectNode);
		} catch (IOException exception) {
			// The payload is not valid JSON. It is forwarded untouched so that the
			// message converters report the parsing problem in the usual way.
			log.debug("Request payload could not be parsed as JSON. It is forwarded as received", exception);
			return payload;
		}
	}

	private boolean isJsonRequest(HttpServletRequest request) {
		String contentType = request.getContentType();
		return contentType != null
				&& contentType.toLowerCase().startsWith(MediaType.APPLICATION_JSON_VALUE.toLowerCase());
	}
}

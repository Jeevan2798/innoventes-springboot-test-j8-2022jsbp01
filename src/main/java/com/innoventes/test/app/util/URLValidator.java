package com.innoventes.test.app.util;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.regex.Pattern;

/**
 * Small helper used to decide whether a String is a usable web site URL.
 * <p>
 * A value is accepted only when it carries a scheme (http, https or ftp) and a
 * host name with a top level domain, for example {@code https://innoventes.com}.
 * Scheme-less values such as {@code www.innoventes.com} are rejected because
 * they cannot be resolved without guessing the protocol.
 */
public final class URLValidator {

	private static final String SCHEME = "(?:https?|ftp)://";

	private static final String HOST = "(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}";

	private static final String PORT = "(?::\\d{1,5})?";

	private static final String PATH_QUERY_OR_FRAGMENT = "(?:[/?#]\\S*)?";

	private static final Pattern URL_PATTERN = Pattern
			.compile("^" + SCHEME + HOST + PORT + PATH_QUERY_OR_FRAGMENT + "$", Pattern.CASE_INSENSITIVE);

	private URLValidator() {
		super();
	}

	public static boolean isValid(String url) {
		if (url == null) {
			return false;
		}

		String trimmedURL = url.trim();
		if (trimmedURL.isEmpty() || !URL_PATTERN.matcher(trimmedURL).matches()) {
			return false;
		}

		try {
			URL parsedURL = new URL(trimmedURL);
			parsedURL.toURI();
			return parsedURL.getHost() != null && !parsedURL.getHost().isEmpty();
		} catch (MalformedURLException | URISyntaxException exception) {
			return false;
		}
	}
}

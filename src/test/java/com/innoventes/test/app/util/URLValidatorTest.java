package com.innoventes.test.app.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class URLValidatorTest {

	@Test
	void wellFormedURLsAreValid() {
		assertTrue(URLValidator.isValid("http://www.innoventes.com"));
		assertTrue(URLValidator.isValid("https://innoventes.com"));
		assertTrue(URLValidator.isValid("https://innoventes.co.in/careers"));
		assertTrue(URLValidator.isValid("https://innoventes.com:8443/careers?role=java"));
		assertTrue(URLValidator.isValid("  https://innoventes.com  "));
	}

	@Test
	void malformedURLsAreNotValid() {
		assertFalse(URLValidator.isValid(null));
		assertFalse(URLValidator.isValid(""));
		assertFalse(URLValidator.isValid("   "));
		assertFalse(URLValidator.isValid("not a url"));
		assertFalse(URLValidator.isValid("www.innoventes.com"));
		assertFalse(URLValidator.isValid("innoventes"));
		assertFalse(URLValidator.isValid("http://"));
		assertFalse(URLValidator.isValid("htp://innoventes.com"));
		assertFalse(URLValidator.isValid("https://innoventes"));
	}
}

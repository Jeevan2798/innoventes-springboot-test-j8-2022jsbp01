package com.innoventes.test.app.validation;

import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanyCodePatternTest {

	private final Pattern companyCodePattern = Pattern.compile(ValidationConstants.COMPANY_CODE_PATTERN);

	private boolean matches(String companyCode) {
		return companyCodePattern.matcher(companyCode).matches();
	}

	@Test
	void validCompanyCodesAreAccepted() {
		assertTrue(matches("AB12E"));
		assertTrue(matches("ab12e"));
		assertTrue(matches("Xy99N"));
		assertTrue(matches("xY00n"));
	}

	@Test
	void wrongLengthIsRejected() {
		assertFalse(matches(""));
		assertFalse(matches("AB12"));
		assertFalse(matches("AB12EN"));
	}

	@Test
	void wrongCharacterTypesAreRejected() {
		assertFalse(matches("A112E"));
		assertFalse(matches("ABC2E"));
		assertFalse(matches("AB1AE"));
		assertFalse(matches("AB12X"));
		assertFalse(matches("A-12E"));
	}
}

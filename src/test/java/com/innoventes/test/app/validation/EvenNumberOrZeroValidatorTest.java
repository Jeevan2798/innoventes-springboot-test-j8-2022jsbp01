package com.innoventes.test.app.validation;

import com.innoventes.test.app.validation.validator.EvenNumberOrZeroValidatorForInteger;
import com.innoventes.test.app.validation.validator.EvenNumberOrZeroValidatorForLong;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvenNumberOrZeroValidatorTest {

	private final EvenNumberOrZeroValidatorForInteger integerValidator = new EvenNumberOrZeroValidatorForInteger();

	private final EvenNumberOrZeroValidatorForLong longValidator = new EvenNumberOrZeroValidatorForLong();

	@Test
	void nullValueIsValidBecauseTheFieldIsNotMandatory() {
		assertTrue(integerValidator.isValid(null, null));
		assertTrue(longValidator.isValid(null, null));
	}

	@Test
	void zeroAndEvenNumbersAreValid() {
		assertTrue(integerValidator.isValid(0, null));
		assertTrue(integerValidator.isValid(2, null));
		assertTrue(integerValidator.isValid(150, null));
		assertTrue(longValidator.isValid(0L, null));
		assertTrue(longValidator.isValid(4_000_000_000L, null));
	}

	@Test
	void oddNumbersAreNotValid() {
		assertFalse(integerValidator.isValid(1, null));
		assertFalse(integerValidator.isValid(151, null));
		assertFalse(longValidator.isValid(3L, null));
		assertFalse(longValidator.isValid(4_000_000_001L, null));
	}

	@Test
	void negativeEvenNumbersSatisfyThisConstraint() {
		// Rejecting negative values is the job of @PositiveOrZero, not of this one
		assertTrue(integerValidator.isValid(-2, null));
		assertFalse(integerValidator.isValid(-3, null));
	}
}

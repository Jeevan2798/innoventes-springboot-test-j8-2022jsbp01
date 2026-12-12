package com.innoventes.test.app.validation.validator;

import com.innoventes.test.app.validation.constraints.EvenNumberOrZero;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * Validates {@link Long} fields annotated with {@link EvenNumberOrZero}.
 */
public class EvenNumberOrZeroValidatorForLong implements ConstraintValidator<EvenNumberOrZero, Long> {

	@Override
	public boolean isValid(Long value, ConstraintValidatorContext context) {
		if (value == null) {
			return true;
		}
		return value % 2 == 0;
	}
}

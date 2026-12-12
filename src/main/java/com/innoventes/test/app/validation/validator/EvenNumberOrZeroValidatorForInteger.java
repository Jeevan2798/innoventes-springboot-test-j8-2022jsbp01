package com.innoventes.test.app.validation.validator;

import com.innoventes.test.app.validation.constraints.EvenNumberOrZero;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * Validates {@link Integer} fields annotated with {@link EvenNumberOrZero}.
 */
public class EvenNumberOrZeroValidatorForInteger implements ConstraintValidator<EvenNumberOrZero, Integer> {

	@Override
	public boolean isValid(Integer value, ConstraintValidatorContext context) {
		if (value == null) {
			return true;
		}
		return value % 2 == 0;
	}
}

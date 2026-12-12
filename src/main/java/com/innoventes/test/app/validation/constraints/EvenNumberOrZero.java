package com.innoventes.test.app.validation.constraints;

import com.innoventes.test.app.validation.validator.EvenNumberOrZeroValidatorForInteger;
import com.innoventes.test.app.validation.validator.EvenNumberOrZeroValidatorForLong;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * The annotated element must be an even number or zero.
 * <p>
 * Supported types are {@link Integer} and {@link Long}. A {@code null} value is
 * considered valid, which keeps the constraint usable on non mandatory fields;
 * combine it with {@code @NotNull} when a value is required.
 */
@Documented
@Constraint(validatedBy = { EvenNumberOrZeroValidatorForInteger.class, EvenNumberOrZeroValidatorForLong.class })
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface EvenNumberOrZero {

	String message() default "{com.innoventes.test.app.validation.constraints.EvenNumberOrZero.message}";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}

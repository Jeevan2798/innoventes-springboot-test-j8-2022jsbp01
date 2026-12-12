package com.innoventes.test.app.validation;

/**
 * Holds the validation rules that are shared between the entity, the DTO and the
 * validators, so that a rule is declared exactly once.
 */
public final class ValidationConstants {

	private ValidationConstants() {
		super();
	}

	/**
	 * Company code format:
	 * <ul>
	 * <li>length should be 5 characters</li>
	 * <li>1st and 2nd characters should be alphabets (case insensitive)</li>
	 * <li>3rd and 4th characters should be numbers</li>
	 * <li>5th character should be E or N (case insensitive)</li>
	 * </ul>
	 */
	public static final String COMPANY_CODE_PATTERN = "^[A-Za-z]{2}[0-9]{2}[EeNn]$";

	public static final int COMPANY_NAME_MIN_LENGTH = 5;

	public static final int COMPANY_CODE_LENGTH = 5;
}

package com.innoventes.test.app.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;

import com.innoventes.test.app.validation.ValidationConstants;
import com.innoventes.test.app.validation.constraints.EvenNumberOrZero;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CompanyDTO {

	private Long id;

	@NotNull(message = "{company.name.mandatory}")
	@NotBlank(message = "{company.name.empty}")
	@Size(min = ValidationConstants.COMPANY_NAME_MIN_LENGTH, message = "{company.name.min.length}")
	private String companyName;

	@NotNull(message = "{company.email.mandatory}")
	@Email(message = "{company.email.invalid}")
	private String email;

	@PositiveOrZero(message = "{company.strength.positive.or.zero}")
	@EvenNumberOrZero(message = "{company.strength.even.or.zero}")
	private Integer strength;

	private String webSiteURL;

	@Pattern(regexp = ValidationConstants.COMPANY_CODE_PATTERN, message = "{company.code.invalid.format}")
	private String companyCode;
}

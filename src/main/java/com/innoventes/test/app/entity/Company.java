package com.innoventes.test.app.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.innoventes.test.app.validation.ValidationConstants;
import com.innoventes.test.app.validation.constraints.EvenNumberOrZero;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@Table(name = "company")
@Entity
public class Company extends BaseEntity {

	@Id
	@SequenceGenerator(sequenceName = "company_seq", allocationSize = 1, name = "company_seq")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "company_seq")
	private Long id;

	@NotNull(message = "{company.name.mandatory}")
	@NotBlank(message = "{company.name.empty}")
	@Size(min = ValidationConstants.COMPANY_NAME_MIN_LENGTH, message = "{company.name.min.length}")
	@Column(name = "company_name", nullable = false)
	private String companyName;

	@NotNull(message = "{company.email.mandatory}")
	@Email(message = "{company.email.invalid}")
	@Column(name = "email", nullable = false)
	private String email;

	@PositiveOrZero(message = "{company.strength.positive.or.zero}")
	@EvenNumberOrZero(message = "{company.strength.even.or.zero}")
	@Column(name = "strength")
	private Integer strength;

	@Column(name = "website_url")
	private String webSiteURL;

	@Pattern(regexp = ValidationConstants.COMPANY_CODE_PATTERN, message = "{company.code.invalid.format}")
	@Column(name = "company_code", unique = true, length = ValidationConstants.COMPANY_CODE_LENGTH)
	private String companyCode;
}

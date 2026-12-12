package com.innoventes.test.app.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.innoventes.test.app.dto.CompanyDTO;
import com.innoventes.test.app.entity.Company;
import com.innoventes.test.app.error.ApplicationErrorCodes;
import com.innoventes.test.app.exception.ResourceNotFoundException;
import com.innoventes.test.app.exception.ValidationException;
import com.innoventes.test.app.mapper.CompanyMapper;
import com.innoventes.test.app.repository.CompanyRepository;
import com.innoventes.test.app.service.CompanyService;
import com.innoventes.test.app.util.ServiceHelper;

@Service
public class CompanyServiceImpl implements CompanyService {

	private static final String COMPANY_CODE_FIELD = "companyCode";

	private static final String COMPANY_DTO_OBJECT_NAME = "companyDTO";

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private ServiceHelper serviceHelper;

	@Autowired
	private CompanyMapper companyMapper;

	@Autowired
	private ObjectMapper objectMapper;

	/**
	 * The {@code validator} bean declared in
	 * {@code com.innoventes.test.app.config.I18nConfigurations}, which resolves the
	 * constraint messages against the i18n message source.
	 */
	@Autowired
	@Qualifier("validator")
	private Validator validator;

	@Override
	public List<Company> getAllCompanies() {
		ArrayList<Company> companyList = new ArrayList<Company>();
		companyRepository.findAll().forEach(companyList::add);
		return companyList;
	}

	@Override
	public Company getCompanyById(Long id) {
		return companyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						String.format(serviceHelper.getLocalizedMessage(ApplicationErrorCodes.COMPANY_NOT_FOUND), id),
						ApplicationErrorCodes.COMPANY_NOT_FOUND));
	}

	@Override
	public Company getCompanyByCompanyCode(String companyCode) {
		return companyRepository.findByCompanyCode(companyCode)
				.orElseThrow(() -> new ResourceNotFoundException(
						String.format(
								serviceHelper
										.getLocalizedMessage(ApplicationErrorCodes.COMPANY_NOT_FOUND_FOR_COMPANY_CODE),
								companyCode),
						ApplicationErrorCodes.COMPANY_NOT_FOUND_FOR_COMPANY_CODE));
	}

	@Override
	public Company addCompany(Company company) throws ValidationException {
		validateUniqueCompanyCode(company, null);
		return companyRepository.save(company);
	}

	@Override
	public Company updateCompany(Long id, Company company) throws ValidationException {
		Company existingCompanyRecord = getCompanyById(id);
		validateUniqueCompanyCode(company, existingCompanyRecord.getId());
		company.setId(existingCompanyRecord.getId());
		return companyRepository.save(company);
	}

	@Override
	public Company patchCompany(Long id, Map<String, Object> fieldsToUpdate) throws ValidationException {
		Company existingCompanyRecord = getCompanyById(id);

		CompanyDTO patchedCompanyDTO = applyPatch(existingCompanyRecord, fieldsToUpdate);
		validate(patchedCompanyDTO);

		Company companyToUpdate = companyMapper.updateCompany(patchedCompanyDTO, existingCompanyRecord);
		validateUniqueCompanyCode(companyToUpdate, existingCompanyRecord.getId());

		return companyRepository.save(companyToUpdate);
	}

	@Override
	public void deleteCompany(Long id) {
		Company existingCompanyRecord = getCompanyById(id);
		companyRepository.deleteById(existingCompanyRecord.getId());
	}

	/**
	 * Copies the fields present in the request payload on to a DTO built from the
	 * record stored in the database. Only the properties present in the payload are
	 * overwritten, which gives the PATCH semantics, and the usual Jackson type
	 * conversion and unknown property checks still apply.
	 */
	private CompanyDTO applyPatch(Company existingCompanyRecord, Map<String, Object> fieldsToUpdate) {
		CompanyDTO existingCompanyDTO = companyMapper.getCompanyDTO(existingCompanyRecord);

		if (fieldsToUpdate == null || fieldsToUpdate.isEmpty()) {
			return existingCompanyDTO;
		}

		try {
			String payload = objectMapper.writeValueAsString(fieldsToUpdate);
			return objectMapper.readerForUpdating(existingCompanyDTO).readValue(payload);
		} catch (IOException exception) {
			throw new IllegalArgumentException(
					serviceHelper.getLocalizedMessage(ApplicationErrorCodes.INVALID_JSON_REQUEST_ERROR), exception);
		}
	}

	/**
	 * Runs every field constraint declared on {@link CompanyDTO} against the
	 * patched record, so that a partial update can not leave the record in an
	 * invalid state.
	 */
	private void validate(CompanyDTO companyDTO) throws ValidationException {
		BindingResult bindingResult = new BeanPropertyBindingResult(companyDTO, COMPANY_DTO_OBJECT_NAME);
		validator.validate(companyDTO, bindingResult);

		if (bindingResult.hasErrors()) {
			throw new ValidationException(bindingResult);
		}
	}

	/**
	 * The company code is optional but has to stay unique across the records.
	 *
	 * @param company      the record about to be persisted
	 * @param idToExclude  identifier of the record being updated, {@code null} while
	 *                     creating a new record
	 */
	private void validateUniqueCompanyCode(Company company, Long idToExclude) throws ValidationException {
		String companyCode = company.getCompanyCode();
		if (!StringUtils.hasText(companyCode)) {
			return;
		}

		boolean alreadyUsed = idToExclude == null ? companyRepository.existsByCompanyCode(companyCode)
				: companyRepository.existsByCompanyCodeAndIdNot(companyCode, idToExclude);

		if (alreadyUsed) {
			BindingResult bindingResult = new BeanPropertyBindingResult(company, COMPANY_DTO_OBJECT_NAME);
			bindingResult.rejectValue(COMPANY_CODE_FIELD, ApplicationErrorCodes.COMPANY_CODE_ALREADY_EXISTS,
					String.format(
							serviceHelper.getLocalizedMessage(ApplicationErrorCodes.COMPANY_CODE_ALREADY_EXISTS),
							companyCode));
			throw new ValidationException(bindingResult);
		}
	}
}

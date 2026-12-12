package com.innoventes.test.app.service;

import java.util.List;
import java.util.Map;

import com.innoventes.test.app.entity.Company;
import com.innoventes.test.app.exception.ValidationException;

public interface CompanyService {

	List<Company> getAllCompanies();

	Company getCompanyById(Long id);

	Company getCompanyByCompanyCode(String companyCode);

	Company addCompany(Company company) throws ValidationException;

	Company updateCompany(Long id, Company company) throws ValidationException;

	/**
	 * Applies a partial update on the company record identified by the given id.
	 *
	 * @param id             identifier of the record to update
	 * @param fieldsToUpdate the fields present in the request payload, every other
	 *                       field keeps its current value
	 */
	Company patchCompany(Long id, Map<String, Object> fieldsToUpdate) throws ValidationException;

	void deleteCompany(Long id);
}

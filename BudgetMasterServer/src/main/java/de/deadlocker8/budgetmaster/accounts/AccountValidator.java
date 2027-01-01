package de.deadlocker8.budgetmaster.accounts;

import de.deadlocker8.budgetmaster.categories.Category;
import de.deadlocker8.budgetmaster.utils.Strings;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

import java.time.LocalDate;


public class AccountValidator implements Validator
{
	public boolean supports(Class clazz)
	{
		return Category.class.equals(clazz);
	}

	public void validate(Object obj, Errors errors)
	{
		ValidationUtils.rejectIfEmptyOrWhitespace(errors, "name", Strings.WARNING_EMPTY_ACCOUNT_NAME);

		if(obj instanceof Account account)
		{
			final LocalDate startDate = account.getStartDate();
			final LocalDate endDate = account.getEndDate();
			if(startDate != null && endDate != null && startDate.isAfter(endDate))
			{
				errors.rejectValue("startDate", Strings.WARNING_ACCOUNT_START_DATE_AFTER_END_DATE);
			}
		}
	}
}
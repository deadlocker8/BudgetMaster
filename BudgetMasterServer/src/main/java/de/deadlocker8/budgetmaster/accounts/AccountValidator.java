package de.deadlocker8.budgetmaster.accounts;

import de.deadlocker8.budgetmaster.categories.Category;
import de.deadlocker8.budgetmaster.utils.Strings;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

import java.time.LocalDate;


public class AccountValidator implements Validator
{
	private static final double MIN_INTEREST_RATE = 0;
	private static final double MAX_INTEREST_RATE = 100;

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

			final Double interestRate = account.getInterestRate();
			if(interestRate != null && (interestRate.isNaN() || interestRate < MIN_INTEREST_RATE || interestRate > MAX_INTEREST_RATE))
			{
				errors.rejectValue("interestRate", Strings.WARNING_ACCOUNT_INTEREST_RATE_RANGE);
			}
		}
	}
}
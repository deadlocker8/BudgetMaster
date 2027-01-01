package de.deadlocker8.budgetmaster.unit;

import de.deadlocker8.budgetmaster.accounts.Account;
import de.deadlocker8.budgetmaster.accounts.AccountType;
import de.deadlocker8.budgetmaster.accounts.AccountValidator;
import de.deadlocker8.budgetmaster.utils.Strings;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AccountValidatorTest
{
	private static Errors validate(Account account)
	{
		final Errors errors = new BeanPropertyBindingResult(account, "NewAccount");
		new AccountValidator().validate(account, errors);
		return errors;
	}

	private static Errors validateDates(LocalDate startDate, LocalDate endDate)
	{
		final Account account = new Account("My account", "", AccountType.CUSTOM, endDate);
		account.setStartDate(startDate);
		return validate(account);
	}

	private static Errors validateInterestRate(Double interestRate)
	{
		final Account account = new Account("My account", "", AccountType.CUSTOM, null);
		account.setInterestRate(interestRate);
		return validate(account);
	}

	@Test
	void test_validAccount_noOptionalFields()
	{
		assertThat(validate(new Account("My account", "", AccountType.CUSTOM, null)).hasErrors()).isFalse();
	}

	@Test
	void test_emptyName()
	{
		assertThat(validate(new Account("", "", AccountType.CUSTOM, null)).hasFieldErrors("name")).isTrue();
	}

	@Test
	void test_dates_onlyStartDate()
	{
		assertThat(validateDates(LocalDate.of(2025, 1, 1), null).hasErrors()).isFalse();
	}

	@Test
	void test_dates_onlyEndDate()
	{
		assertThat(validateDates(null, LocalDate.of(2025, 1, 1)).hasErrors()).isFalse();
	}

	@Test
	void test_dates_startDateBeforeEndDate()
	{
		assertThat(validateDates(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)).hasErrors()).isFalse();
	}

	@Test
	void test_dates_startDateEqualsEndDate()
	{
		assertThat(validateDates(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1)).hasErrors()).isFalse();
	}

	@Test
	void test_dates_startDateAfterEndDate()
	{
		final Errors errors = validateDates(LocalDate.of(2025, 12, 31), LocalDate.of(2025, 1, 1));

		assertThat(errors.getErrorCount()).isOne();
		assertThat(errors.getFieldError("startDate").getCode()).isEqualTo(Strings.WARNING_ACCOUNT_START_DATE_AFTER_END_DATE);
	}

	@Test
	void test_interestRate_zero()
	{
		assertThat(validateInterestRate(0.0).hasErrors()).isFalse();
	}

	@Test
	void test_interestRate_hundred()
	{
		assertThat(validateInterestRate(100.0).hasErrors()).isFalse();
	}

	@Test
	void test_interestRate_manyDecimals()
	{
		assertThat(validateInterestRate(3.14159).hasErrors()).isFalse();
	}

	@Test
	void test_interestRate_negative()
	{
		final Errors errors = validateInterestRate(-0.01);

		assertThat(errors.getErrorCount()).isOne();
		assertThat(errors.getFieldError("interestRate").getCode()).isEqualTo(Strings.WARNING_ACCOUNT_INTEREST_RATE_RANGE);
	}

	@Test
	void test_interestRate_aboveHundred()
	{
		final Errors errors = validateInterestRate(100.01);

		assertThat(errors.getErrorCount()).isOne();
		assertThat(errors.getFieldError("interestRate").getCode()).isEqualTo(Strings.WARNING_ACCOUNT_INTEREST_RATE_RANGE);
	}

	@Test
	void test_interestRate_notANumber()
	{
		assertThat(validateInterestRate(Double.NaN).hasFieldErrors("interestRate")).isTrue();
	}
}

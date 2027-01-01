package de.deadlocker8.budgetmaster.unit;

import de.deadlocker8.budgetmaster.accounts.*;
import de.deadlocker8.budgetmaster.transactions.Transaction;
import de.deadlocker8.budgetmaster.transactions.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@ExtendWith(MockitoExtension.class)
class AccountTimelineServiceTest
{
	private static final LocalDate TODAY = LocalDate.of(2027, 6, 1);

	@Mock
	private AccountRepository accountRepository;

	@Mock
	private TransactionRepository transactionRepository;

	private AccountTimelineService accountTimelineService;

	@BeforeEach
	void beforeEach()
	{
		accountTimelineService = new AccountTimelineService(accountRepository, transactionRepository);
	}

	private static Account createAccount(String name, LocalDate startDate, LocalDate endDate)
	{
		final Account account = new Account(name, "", AccountType.CUSTOM, endDate);
		account.setStartDate(startDate);
		return account;
	}

	private static Transaction createTransaction(int amount)
	{
		final Transaction transaction = new Transaction();
		transaction.setAmount(amount);
		return transaction;
	}

	// expected interest

	@Test
	void test_calculateExpectedInterest_exactlyOneYear()
	{
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, 2.5, LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15)))
				.isCloseTo(25000.0, within(0.001));
	}

	@Test
	void test_calculateExpectedInterest_oneYearContainingLeapDay()
	{
		// 366 days, but still exactly one calendar year
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, 2.5, LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15)))
				.isCloseTo(AccountTimelineService.calculateExpectedInterest(1000000, 2.5, LocalDate.of(2025, 4, 15), LocalDate.of(2026, 4, 15)), within(0.001));
	}

	@Test
	void test_calculateExpectedInterest_yearlyCompounding()
	{
		// 10,000.00 * (1.025^2 - 1) = 506.25
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, 2.5, LocalDate.of(2027, 4, 15), LocalDate.of(2029, 4, 15)))
				.isCloseTo(50625.0, within(0.001));
	}

	@Test
	void test_calculateExpectedInterest_fullYearAndRemainingDays()
	{
		// 10,000.00 * (1.025^(1 + 15 / 365) - 1) = 260.41
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, 2.5, LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 30)))
				.isCloseTo(26040.66, within(0.01));
	}

	@Test
	void test_calculateExpectedInterest_lessThanOneYear()
	{
		// 10,000.00 * (1.025^(183 / 365) - 1) = 124.57
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, 2.5, LocalDate.of(2027, 4, 15), LocalDate.of(2027, 10, 15)))
				.isCloseTo(12457.08, within(0.01));
	}

	@Test
	void test_calculateExpectedInterest_zeroInterestRate()
	{
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, 0.0, LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15)))
				.isZero();
	}

	@Test
	void test_calculateExpectedInterest_noAmount()
	{
		assertThat(AccountTimelineService.calculateExpectedInterest(null, 2.5, LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15)))
				.isNull();
	}

	@Test
	void test_calculateExpectedInterest_noInterestRate()
	{
		assertThat(AccountTimelineService.calculateExpectedInterest(1000000, null, LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15)))
				.isNull();
	}

	// entries

	@Test
	void test_getEntries_noAccounts()
	{
		Mockito.when(accountRepository.findAllByTypeOrderByNameAsc(AccountType.CUSTOM)).thenReturn(List.of());

		assertThat(accountTimelineService.getEntries(TODAY)).isEmpty();
	}

	@Test
	void test_getEntries_onlyAccountsWithStartAndEndDateAndNotHidden()
	{
		final Account withBothDates = createAccount("both dates", LocalDate.of(2027, 1, 1), LocalDate.of(2028, 1, 1));
		final Account onlyStartDate = createAccount("only start date", LocalDate.of(2027, 1, 1), null);
		final Account onlyEndDate = createAccount("only end date", null, LocalDate.of(2028, 1, 1));
		final Account noDates = createAccount("no dates", null, null);
		final Account readOnly = createAccount("read only", LocalDate.of(2027, 2, 1), LocalDate.of(2028, 1, 1));
		readOnly.setAccountState(AccountState.READ_ONLY);
		final Account hidden = createAccount("hidden", LocalDate.of(2027, 1, 1), LocalDate.of(2028, 1, 1));
		hidden.setAccountState(AccountState.HIDDEN);

		Mockito.when(accountRepository.findAllByTypeOrderByNameAsc(AccountType.CUSTOM)).thenReturn(List.of(withBothDates, onlyStartDate, onlyEndDate, noDates, readOnly, hidden));
		Mockito.when(transactionRepository.findFirstByAccountOrTransferAccountOrderByDateAsc(ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(Optional.empty());

		assertThat(accountTimelineService.getEntries(TODAY))
				.extracting(AccountTimelineEntry::account)
				.containsExactly(withBothDates, readOnly);
	}

	@Test
	void test_getEntries_sortedByStartDateThenEndDateThenName()
	{
		final Account startsLater = createAccount("a starts later", LocalDate.of(2027, 3, 1), LocalDate.of(2027, 12, 1));
		final Account endsLater = createAccount("b ends later", LocalDate.of(2027, 1, 1), LocalDate.of(2028, 1, 1));
		final Account endsEarlierNameB = createAccount("B ends earlier", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 1));
		final Account endsEarlierNameA = createAccount("a ends earlier", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 1));

		Mockito.when(accountRepository.findAllByTypeOrderByNameAsc(AccountType.CUSTOM)).thenReturn(List.of(startsLater, endsLater, endsEarlierNameB, endsEarlierNameA));
		Mockito.when(transactionRepository.findFirstByAccountOrTransferAccountOrderByDateAsc(ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(Optional.empty());

		assertThat(accountTimelineService.getEntries(TODAY))
				.extracting(AccountTimelineEntry::account)
				.containsExactly(endsEarlierNameA, endsEarlierNameB, endsLater, startsLater);
	}

	@Test
	void test_getEntries_values()
	{
		final Account account = createAccount("Festgeld", LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15));
		account.setInterestRate(2.5);

		Mockito.when(accountRepository.findAllByTypeOrderByNameAsc(AccountType.CUSTOM)).thenReturn(List.of(account));
		// transfers from another account are stored with a negative amount
		Mockito.when(transactionRepository.findFirstByAccountOrTransferAccountOrderByDateAsc(account, account)).thenReturn(Optional.of(createTransaction(-1000000)));

		final List<AccountTimelineEntry> entries = accountTimelineService.getEntries(TODAY);

		assertThat(entries).hasSize(1);
		final AccountTimelineEntry entry = entries.get(0);
		assertThat(entry.account()).isEqualTo(account);
		assertThat(entry.initialAmount()).isEqualTo(1000000);
		assertThat(entry.status()).isEqualTo(AccountTimelineStatus.RUNNING);
		assertThat(entry.expectedInterest()).isCloseTo(25000.0, within(0.001));
	}

	@Test
	void test_getEntries_noTransactions()
	{
		final Account account = createAccount("Festgeld", LocalDate.of(2027, 4, 15), LocalDate.of(2028, 4, 15));
		account.setInterestRate(2.5);

		Mockito.when(accountRepository.findAllByTypeOrderByNameAsc(AccountType.CUSTOM)).thenReturn(List.of(account));
		Mockito.when(transactionRepository.findFirstByAccountOrTransferAccountOrderByDateAsc(account, account)).thenReturn(Optional.empty());

		final AccountTimelineEntry entry = accountTimelineService.getEntries(TODAY).get(0);
		assertThat(entry.initialAmount()).isNull();
		assertThat(entry.expectedInterest()).isNull();
	}
}

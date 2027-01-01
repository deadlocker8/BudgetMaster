package de.deadlocker8.budgetmaster.accounts;

import de.deadlocker8.budgetmaster.transactions.Transaction;
import de.deadlocker8.budgetmaster.transactions.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class AccountTimelineService
{
	private static final double DAYS_PER_YEAR = 365.0;

	private final AccountRepository accountRepository;
	private final TransactionRepository transactionRepository;

	@Autowired
	public AccountTimelineService(AccountRepository accountRepository, TransactionRepository transactionRepository)
	{
		this.accountRepository = accountRepository;
		this.transactionRepository = transactionRepository;
	}

	/**
	 * Returns all non-hidden accounts with start date and end date, sorted by start date.
	 */
	public List<AccountTimelineEntry> getEntries(LocalDate today)
	{
		return accountRepository.findAllByTypeOrderByNameAsc(AccountType.CUSTOM).stream()
				.filter(account -> account.getAccountState() != AccountState.HIDDEN)
				.filter(account -> account.getStartDate() != null && account.getEndDate() != null)
				.sorted(Comparator.comparing(Account::getStartDate)
						.thenComparing(Account::getEndDate)
						.thenComparing(Account::getName, String.CASE_INSENSITIVE_ORDER))
				.map(account -> createEntry(account, today))
				.toList();
	}

	private AccountTimelineEntry createEntry(Account account, LocalDate today)
	{
		final Integer initialAmount = getInitialAmount(account);
		final AccountTimelineStatus status = AccountTimelineStatus.determine(account.getStartDate(), account.getEndDate(), today);
		final Double expectedInterest = calculateExpectedInterest(initialAmount, account.getInterestRate(), account.getStartDate(), account.getEndDate());
		return new AccountTimelineEntry(account, initialAmount, status, expectedInterest);
	}

	/**
	 * The initial amount is the absolute amount of the earliest transaction of the account.
	 * Transfers into the account (e.g. from a checking account) are included.
	 */
	private Integer getInitialAmount(Account account)
	{
		return transactionRepository.findFirstByAccountOrTransferAccountOrderByDateAsc(account, account)
				.map(Transaction::getAmount)
				.map(Math::abs)
				.orElse(null);
	}

	/**
	 * Expected interest for the whole term with yearly compounding:
	 * amount * ((1 + rate / 100) ^ years - 1)
	 * <p>
	 * Full calendar years count as exactly one year each (leap days don't matter), remaining days as days / 365.
	 * Example: 15.04.2027 - 15.04.2028 is exactly 1 year, although it has 366 days.
	 *
	 * @return expected interest in cents or null if amount or interest rate are missing
	 */
	public static Double calculateExpectedInterest(Integer amount, Double interestRate, LocalDate startDate, LocalDate endDate)
	{
		if(amount == null || interestRate == null)
		{
			return null;
		}

		return amount * (Math.pow(1 + interestRate / 100, getTermInYears(startDate, endDate)) - 1);
	}

	private static double getTermInYears(LocalDate startDate, LocalDate endDate)
	{
		final long fullYears = ChronoUnit.YEARS.between(startDate, endDate);
		final long remainingDays = ChronoUnit.DAYS.between(startDate.plusYears(fullYears), endDate);
		return fullYears + remainingDays / DAYS_PER_YEAR;
	}
}

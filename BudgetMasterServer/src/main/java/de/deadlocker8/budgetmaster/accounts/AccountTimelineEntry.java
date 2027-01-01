package de.deadlocker8.budgetmaster.accounts;

/**
 * @param account          account with start date and end date
 * @param initialAmount    absolute amount of the account's first transaction in cents or null if the account has no transactions
 * @param status           status of the account compared to today
 * @param expectedInterest expected interest for the whole term in cents or null if initial amount or interest rate are missing
 */
public record AccountTimelineEntry(Account account, Integer initialAmount, AccountTimelineStatus status, Double expectedInterest)
{
}

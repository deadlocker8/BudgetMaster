package de.deadlocker8.budgetmaster.accounts;

/**
 * Formatted values of an {@link AccountTimelineEntry} for the table and the chart on the timeline page.
 * Empty strings are used for missing values.
 */
public record AccountTimelineRow(String name,
								 String amount,
								 String interestRate,
								 String startDate,
								 String endDate,
								 String startDateIso,
								 String endDateIso,
								 AccountTimelineStatus status,
								 String expectedInterest)
{
}

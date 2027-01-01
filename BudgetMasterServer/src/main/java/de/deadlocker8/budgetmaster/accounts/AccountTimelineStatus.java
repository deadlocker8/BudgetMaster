package de.deadlocker8.budgetmaster.accounts;

import de.deadlocker8.budgetmaster.services.HelpersService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum AccountTimelineStatus
{
	PLANNED("account.timeline.status.planned", "--color-blue", "#FFFFFF"),
	RUNNING("account.timeline.status.running", "--color-green", "#FFFFFF"),
	ENDS_SOON("account.timeline.status.endsSoon", "--color-yellow", "#212121"),
	ENDED("account.timeline.status.ended", "--color-grey", "#212121");

	private final String localizationKey;
	private final String colorVariable;
	private final String fontColor;

	AccountTimelineStatus(String localizationKey, String colorVariable, String fontColor)
	{
		this.localizationKey = localizationKey;
		this.colorVariable = colorVariable;
		this.fontColor = fontColor;
	}

	public String getLocalizationKey()
	{
		return localizationKey;
	}

	/**
	 * Name of the CSS variable holding the status color (resolved in the browser to support the dark theme).
	 */
	public String getColorVariable()
	{
		return colorVariable;
	}

	public String getFontColor()
	{
		return fontColor;
	}

	/**
	 * An account is active if today is between its start date and end date.
	 */
	public boolean isActive()
	{
		return this == RUNNING || this == ENDS_SOON;
	}

	public static AccountTimelineStatus determine(LocalDate startDate, LocalDate endDate, LocalDate today)
	{
		if(today.isBefore(startDate))
		{
			return PLANNED;
		}

		if(today.isAfter(endDate))
		{
			return ENDED;
		}

		final long remainingDays = ChronoUnit.DAYS.between(today, endDate);
		if(remainingDays <= HelpersService.ENDS_SOON_THRESHOLD_IN_DAYS)
		{
			return ENDS_SOON;
		}

		return RUNNING;
	}
}

package de.deadlocker8.budgetmaster.unit;

import de.deadlocker8.budgetmaster.accounts.AccountTimelineStatus;
import de.deadlocker8.budgetmaster.services.HelpersService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTimelineStatusTest
{
	private static final LocalDate START_DATE = LocalDate.of(2027, 4, 15);
	private static final LocalDate END_DATE = LocalDate.of(2028, 4, 15);

	@Test
	void test_determine_beforeStartDate()
	{
		assertThat(AccountTimelineStatus.determine(START_DATE, END_DATE, START_DATE.minusDays(1)))
				.isEqualTo(AccountTimelineStatus.PLANNED);
	}

	@Test
	void test_determine_onStartDate()
	{
		assertThat(AccountTimelineStatus.determine(START_DATE, END_DATE, START_DATE))
				.isEqualTo(AccountTimelineStatus.RUNNING);
	}

	@Test
	void test_determine_oneDayBeforeEndsSoonThreshold()
	{
		final LocalDate today = END_DATE.minusDays(HelpersService.ENDS_SOON_THRESHOLD_IN_DAYS + 1);
		assertThat(AccountTimelineStatus.determine(START_DATE, END_DATE, today))
				.isEqualTo(AccountTimelineStatus.RUNNING);
	}

	@Test
	void test_determine_onEndsSoonThreshold()
	{
		final LocalDate today = END_DATE.minusDays(HelpersService.ENDS_SOON_THRESHOLD_IN_DAYS);
		assertThat(AccountTimelineStatus.determine(START_DATE, END_DATE, today))
				.isEqualTo(AccountTimelineStatus.ENDS_SOON);
	}

	@Test
	void test_determine_onEndDate()
	{
		assertThat(AccountTimelineStatus.determine(START_DATE, END_DATE, END_DATE))
				.isEqualTo(AccountTimelineStatus.ENDS_SOON);
	}

	@Test
	void test_determine_afterEndDate()
	{
		assertThat(AccountTimelineStatus.determine(START_DATE, END_DATE, END_DATE.plusDays(1)))
				.isEqualTo(AccountTimelineStatus.ENDED);
	}

	@Test
	void test_determine_shortTermStartsWithinThreshold()
	{
		final LocalDate endDate = START_DATE.plusDays(10);
		assertThat(AccountTimelineStatus.determine(START_DATE, endDate, START_DATE))
				.isEqualTo(AccountTimelineStatus.ENDS_SOON);
	}

	@Test
	void test_isActive()
	{
		assertThat(AccountTimelineStatus.PLANNED.isActive()).isFalse();
		assertThat(AccountTimelineStatus.RUNNING.isActive()).isTrue();
		assertThat(AccountTimelineStatus.ENDS_SOON.isActive()).isTrue();
		assertThat(AccountTimelineStatus.ENDED.isActive()).isFalse();
	}
}
